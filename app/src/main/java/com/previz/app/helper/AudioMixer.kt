package com.previz.app.helper

/*
 * Copyright 2025 Wishy Clip Open Source Contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in
 * compliance with the License. You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License is
 * distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and limitations under the License.
 *
 * Adapted from WishyClip (https://github.com/wishissue/WishyClip).
 * This file has been modified for PreViz (package, naming, limits and integration with the PreViz project
 * model). It is no longer the original file. See the NOTICE file at the project root.
 */

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import java.io.File
import kotlin.math.max
import kotlin.math.min
import com.previz.app.datamodel.Project
import com.previz.app.datasource.ProjectStore

class AudioSample(val data: ByteArray, val ptsUs: Long, val flags: Int)

class EncodedAudio(val format: MediaFormat, val samples: List<AudioSample>)

class MixClip(val file: File, val startUs: Long, val trimStartUs: Long, val lengthUs: Long)

object AudioMixer {
    private const val RATE = 44100
    private const val CHANNELS = 2
    private const val TIMEOUT_US = 10_000L

    fun clipsFor(store: ProjectStore, project: Project, offsetFrames: Int): List<MixClip> {
        val fps = project.fps.coerceAtLeast(1)
        return project.audio.mapNotNull { c ->
            val f = store.audioFile(c.file)
            if (!f.exists() || c.frames <= 0) null
            else MixClip(
                f,
                (c.startFrame - offsetFrames).toLong() * 1_000_000L / fps,
                c.trim.toLong() * 1_000_000L / fps,
                c.frames.toLong() * 1_000_000L / fps
            )
        }
    }

    fun mixAndEncode(clips: List<MixClip>, totalDurationUs: Long): EncodedAudio? {
        if (clips.isEmpty() || totalDurationUs <= 0L) return null
        return try {
            val totalFrames = (totalDurationUs * RATE / 1_000_000L).toInt().coerceAtLeast(1)
            val mix = IntArray(totalFrames * CHANNELS)
            for (clip in clips) {
                try {
                    mixClip(mix, clip)
                } catch (e: Exception) {
                }
            }
            encodeAac(mix)
        } catch (e: Exception) {
            null
        }
    }

    private fun mixClip(mix: IntArray, clip: MixClip) {
        val extractor = MediaExtractor()
        extractor.setDataSource(clip.file.absolutePath)
        var audioIndex = -1
        for (i in 0 until extractor.trackCount) {
            if (extractor.getTrackFormat(i).getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true) {
                audioIndex = i
                break
            }
        }
        if (audioIndex < 0) { extractor.release(); return }
        extractor.selectTrack(audioIndex)
        val inFormat = extractor.getTrackFormat(audioIndex)
        val mime = inFormat.getString(MediaFormat.KEY_MIME) ?: run { extractor.release(); return }

        val trimStartUs = clip.trimStartUs
        val trimEndUs = trimStartUs + clip.lengthUs
        extractor.seekTo(trimStartUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)

        val decoder = MediaCodec.createDecoderByType(mime)
        decoder.configure(inFormat, null, null, 0)
        decoder.start()

        var srcRate = inFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE)
        var srcChannels = inFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
        val info = MediaCodec.BufferInfo()
        var inputDone = false
        var outputDone = false
        var lastDst = -1
        val totalFrames = mix.size / CHANNELS

        try {
            while (!outputDone) {
                if (!inputDone) {
                    val inIdx = decoder.dequeueInputBuffer(TIMEOUT_US)
                    if (inIdx >= 0) {
                        val buf = decoder.getInputBuffer(inIdx)!!
                        val size = extractor.readSampleData(buf, 0)
                        if (size < 0 || extractor.sampleTime > trimEndUs) {
                            decoder.queueInputBuffer(inIdx, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            decoder.queueInputBuffer(inIdx, 0, size, extractor.sampleTime, 0)
                            extractor.advance()
                        }
                    }
                }
                val outIdx = decoder.dequeueOutputBuffer(info, TIMEOUT_US)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        val f = decoder.outputFormat
                        srcRate = f.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                        srcChannels = f.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                    }
                    outIdx >= 0 -> {
                        val out = decoder.getOutputBuffer(outIdx)
                        if (out != null && info.size > 0) {
                            out.position(info.offset)
                            out.limit(info.offset + info.size)
                            val shorts = out.asShortBuffer()
                            val frameCount = shorts.remaining() / srcChannels.coerceAtLeast(1)
                            for (i in 0 until frameCount) {
                                val tUs = info.presentationTimeUs + i * 1_000_000L / srcRate
                                if (tUs < trimStartUs) continue
                                if (tUs >= trimEndUs) { outputDone = true; break }
                                val dstUs = clip.startUs + (tUs - trimStartUs)
                                val dst = (dstUs * RATE / 1_000_000L).toInt()
                                if (dst >= totalFrames) { outputDone = true; break }
                                if (dst <= lastDst) continue
                                val l = shorts.get(i * srcChannels).toInt()
                                val r = if (srcChannels >= 2) shorts.get(i * srcChannels + 1).toInt() else l
                                for (d in max(lastDst + 1, 0)..dst) {
                                    mix[d * CHANNELS] += l
                                    mix[d * CHANNELS + 1] += r
                                }
                                lastDst = dst
                            }
                        }
                        decoder.releaseOutputBuffer(outIdx, false)
                        if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) outputDone = true
                    }
                }
            }
        } finally {
            try { decoder.stop() } catch (_: Exception) {}
            decoder.release()
            extractor.release()
        }
    }

    private fun encodeAac(mix: IntArray): EncodedAudio? {
        val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, RATE, CHANNELS).apply {
            setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
            setInteger(MediaFormat.KEY_BIT_RATE, 128_000)
            setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384)
        }
        val encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
        encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        encoder.start()

        val samples = ArrayList<AudioSample>()
        var outFormat: MediaFormat? = null
        val info = MediaCodec.BufferInfo()
        var pos = 0
        var inputDone = false
        var outputDone = false
        try {
            while (!outputDone) {
                if (!inputDone) {
                    val inIdx = encoder.dequeueInputBuffer(TIMEOUT_US)
                    if (inIdx >= 0) {
                        val buf = encoder.getInputBuffer(inIdx)!!
                        buf.clear()
                        val ptsUs = (pos / CHANNELS).toLong() * 1_000_000L / RATE
                        val count = min(buf.capacity() / 2, mix.size - pos)
                        if (count <= 0) {
                            encoder.queueInputBuffer(inIdx, 0, 0, ptsUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            val sb = buf.asShortBuffer()
                            for (i in 0 until count) {
                                sb.put(mix[pos + i].coerceIn(-32768, 32767).toShort())
                            }
                            encoder.queueInputBuffer(inIdx, 0, count * 2, ptsUs, 0)
                            pos += count
                        }
                    }
                }
                val outIdx = encoder.dequeueOutputBuffer(info, TIMEOUT_US)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> outFormat = encoder.outputFormat
                    outIdx >= 0 -> {
                        val out = encoder.getOutputBuffer(outIdx)
                        if (out != null && info.size > 0 && info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG == 0) {
                            out.position(info.offset)
                            out.limit(info.offset + info.size)
                            val bytes = ByteArray(info.size)
                            out.get(bytes)
                            samples.add(AudioSample(bytes, info.presentationTimeUs, info.flags))
                        }
                        encoder.releaseOutputBuffer(outIdx, false)
                        if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) outputDone = true
                    }
                }
            }
        } finally {
            try { encoder.stop() } catch (_: Exception) {}
            encoder.release()
        }
        val f = outFormat ?: return null
        return EncodedAudio(f, samples)
    }
}

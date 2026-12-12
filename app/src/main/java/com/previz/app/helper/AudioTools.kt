package com.previz.app.helper

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.max
import com.previz.app.datamodel.AudioClip
import com.previz.app.datasource.ProjectStore
import com.previz.app.datamodel.newId
import com.previz.app.datamodel.seconds

class AudioRecorder(private val store: ProjectStore) {
    private var recorder: MediaRecorder? = null
    private var file: File? = null
    private var startedAt = 0L
    val amps = ArrayList<Int>()

    @Suppress("DEPRECATION")
    fun start(): Boolean {
        return try {
            val f = store.newAudioFile()
            val r = MediaRecorder()
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setAudioSamplingRate(44100)
            r.setAudioEncodingBitRate(96000)
            r.setOutputFile(f.path)
            r.prepare()
            r.start()
            recorder = r
            file = f
            startedAt = System.currentTimeMillis()
            amps.clear()
            true
        } catch (e: Exception) {
            recorder = null
            false
        }
    }

    fun sample(): Int {
        val a = try { recorder?.maxAmplitude ?: 0 } catch (e: Exception) { 0 }
        val v = (a / 327).coerceIn(0, 100)
        amps.add(v)
        return v
    }

    fun stop(): Triple<File, Float, List<Int>>? {
        val r = recorder ?: return null
        recorder = null
        val seconds = (System.currentTimeMillis() - startedAt) / 1000f
        return try {
            r.stop()
            r.release()
            val f = file
            if (f != null && seconds > 0.3f) Triple(f, seconds, amps.toList()) else { f?.delete(); null }
        } catch (e: Exception) {
            try { r.release() } catch (x: Exception) { }
            file?.delete()
            null
        }
    }
}

class ClipPlayer(private val store: ProjectStore) {
    private val active = HashMap<String, MediaPlayer>()

    fun start(clip: AudioClip, offsetMs: Int = 0) {
        stop(clip.id)
        val f = store.audioFile(clip.file)
        if (!f.exists()) return
        try {
            val mp = MediaPlayer()
            mp.setDataSource(f.path)
            mp.prepare()
            if (offsetMs > 0) mp.seekTo(offsetMs)
            mp.setOnCompletionListener { stop(clip.id) }
            mp.start()
            active[clip.id] = mp
        } catch (e: Exception) {
        }
    }

    fun stop(id: String) {
        active.remove(id)?.let {
            try { it.stop() } catch (e: Exception) { }
            it.release()
        }
    }

    fun stopAll() {
        active.keys.toList().forEach { stop(it) }
    }

    fun isActive(id: String): Boolean = active.containsKey(id)
}

class ImportedAudio(val file: File, val seconds: Float, val amps: List<Int>, val name: String)

fun importAudio(context: Context, store: ProjectStore, uri: Uri): ImportedAudio? {
    return try {
        val resolver = context.contentResolver
        var name = "Audio"
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) name = c.getString(0) ?: name
        }
        val ext = name.substringAfterLast('.', "m4a").take(5).ifBlank { "m4a" }
        val f = File(store.audioDir, newId() + "." + ext)
        val input = resolver.openInputStream(uri) ?: return null
        input.use { src -> f.outputStream().use { dst -> src.copyTo(dst) } }
        val retriever = MediaMetadataRetriever()
        val ms = try {
            retriever.setDataSource(f.path)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        } finally {
            retriever.release()
        }
        if (ms <= 0L) {
            f.delete()
            return null
        }
        ImportedAudio(f, ms / 1000f, decodeAmps(f, 48), name.substringBeforeLast('.').take(32))
    } catch (e: Exception) {
        null
    }
}

fun decodeAmps(file: File, bars: Int): List<Int> {
    val flat = List(bars) { 30 }
    val extractor = MediaExtractor()
    var codec: MediaCodec? = null
    return try {
        extractor.setDataSource(file.path)
        var track = -1
        for (i in 0 until extractor.trackCount) {
            val mime = extractor.getTrackFormat(i).getString(MediaFormat.KEY_MIME) ?: ""
            if (mime.startsWith("audio/")) {
                track = i
                break
            }
        }
        if (track < 0) return flat
        extractor.selectTrack(track)
        val format = extractor.getTrackFormat(track)
        val durationUs = if (format.containsKey(MediaFormat.KEY_DURATION)) format.getLong(MediaFormat.KEY_DURATION) else 0L
        if (durationUs <= 0L) return flat
        val decoder = MediaCodec.createDecoderByType(format.getString(MediaFormat.KEY_MIME) ?: return flat)
        codec = decoder
        decoder.configure(format, null, null, 0)
        decoder.start()
        val peaks = IntArray(bars)
        val info = MediaCodec.BufferInfo()
        var inputDone = false
        var outputDone = false
        var guard = 0
        while (!outputDone && guard < 40000) {
            guard++
            if (!inputDone) {
                val ix = decoder.dequeueInputBuffer(5000)
                if (ix >= 0) {
                    val buf = decoder.getInputBuffer(ix) ?: return flat
                    val n = extractor.readSampleData(buf, 0)
                    if (n < 0) {
                        decoder.queueInputBuffer(ix, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                        inputDone = true
                    } else {
                        decoder.queueInputBuffer(ix, 0, n, extractor.sampleTime, 0)
                        extractor.advance()
                    }
                }
            }
            val ox = decoder.dequeueOutputBuffer(info, 5000)
            if (ox >= 0) {
                val out = decoder.getOutputBuffer(ox)
                if (out != null && info.size > 0) {
                    val bar = ((info.presentationTimeUs.toDouble() / durationUs) * bars).toInt().coerceIn(0, bars - 1)
                    out.position(info.offset)
                    out.limit(info.offset + info.size)
                    val shorts = out.order(ByteOrder.nativeOrder()).asShortBuffer()
                    var peak = 0
                    while (shorts.hasRemaining()) peak = max(peak, abs(shorts.get().toInt()))
                    peaks[bar] = max(peaks[bar], peak)
                }
                decoder.releaseOutputBuffer(ox, false)
                if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) outputDone = true
            }
        }
        val top = max(peaks.maxOrNull() ?: 0, 1)
        peaks.map { (it * 100 / top).coerceIn(4, 100) }
    } catch (e: Exception) {
        flat
    } finally {
        try {
            codec?.stop()
            codec?.release()
        } catch (e: Exception) {
        }
        extractor.release()
    }
}

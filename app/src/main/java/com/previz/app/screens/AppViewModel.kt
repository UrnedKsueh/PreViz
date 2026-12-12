package com.previz.app.screens

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Collections
import com.previz.app.datasource.ActivityLog
import com.previz.app.datamodel.AppMode
import com.previz.app.datamodel.AudioClip
import com.previz.app.datasource.BrushStore
import com.previz.app.helper.DrawEngine
import com.previz.app.datasource.DriveAuth
import com.previz.app.datasource.DriveSync
import com.previz.app.helper.Images
import com.previz.app.datasource.LastSession
import com.previz.app.datamodel.Layer
import com.previz.app.datamodel.Panel
import com.previz.app.datasource.ProfileStore
import com.previz.app.datamodel.Project
import com.previz.app.datasource.ProjectStore
import com.previz.app.datasource.SettingsStore
import com.previz.app.ui.theme.Style
import com.previz.app.datasource.ThemeMode
import com.previz.app.ui.theme.UiStyle
import com.previz.app.datasource.WorkspaceConfig
import com.previz.app.datasource.WorkspaceStore
import com.previz.app.datamodel.newId
import com.previz.app.datasource.presetConfig

private val EXTENSION_RX = Regex("[a-z0-9]{2,4}")

class AppViewModel(app: Application) : AndroidViewModel(app) {
    val store = ProjectStore(app)
    val workspaceStore = WorkspaceStore(app)
    val brushStore = BrushStore(app)
    private val state = MutableStateFlow(store.load())
    val projects: StateFlow<List<Project>> = state.asStateFlow()
    val settingsStore = SettingsStore(app)
    private val themeState = MutableStateFlow(settingsStore.loadTheme())
    val themeMode: StateFlow<ThemeMode> = themeState.asStateFlow()
    init {
        Style.current = settingsStore.loadStyle()
    }

    fun setStyle(style: UiStyle) {
        Style.current = style
        settingsStore.saveStyle(style)
    }

    private val sessionState = MutableStateFlow(settingsStore.loadSession())
    val lastSession: StateFlow<LastSession?> = sessionState.asStateFlow()
    private val workspaceState = MutableStateFlow(workspaceStore.load())
    val workspace: StateFlow<WorkspaceConfig> = workspaceState.asStateFlow()

    private val undoStack = ArrayDeque<List<Project>>()
    private val redoStack = ArrayDeque<List<Project>>()
    private val saveLock = Mutex()

    var canUndo by mutableStateOf(false)
        private set
    var canRedo by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch(Dispatchers.IO) { store.cleanup(state.value) }
    }

    fun setTheme(mode: ThemeMode) {
        themeState.value = mode
        settingsStore.saveTheme(mode)
    }

    fun recordSession(projectId: String, panelId: String) {
        val s = LastSession(projectId, panelId)
        if (sessionState.value == s) return
        sessionState.value = s
        settingsStore.saveSession(s)
    }

    /** Removes temporary renders, exports and camera captures. Project data and panel images are untouched. */
    suspend fun clearCache(): Long = withContext(Dispatchers.IO) {
        val dir = getApplication<Application>().cacheDir
        var freed = 0L
        dir.listFiles()?.forEach { f ->
            freed += f.walkTopDown().filter { it.isFile }.sumOf { it.length() }
            f.deleteRecursively()
        }
        freed
    }

    /** Removes saved playback/resume position and any preview renders. */
    suspend fun clearReplay() = withContext(Dispatchers.IO) {
        File(getApplication<Application>().cacheDir, "replay").deleteRecursively()
        settingsStore.clearSession()
        sessionState.value = null
    }

    fun setWorkspace(c: WorkspaceConfig) {
        workspaceState.value = c
        workspaceStore.save(c)
    }

    private val modeState = MutableStateFlow(settingsStore.loadMode())
    val appMode: StateFlow<AppMode> = modeState.asStateFlow()

    /** Switches the editor mode: saves it, applies its docks and hides or shows the toolbar tools that belong to it. */
    @Suppress("UNUSED_PARAMETER")
    fun setMode(mode: AppMode) {
        // PreViz Animatic has a single mode, so there is nothing to switch
    }

    fun applyPreset(name: String) = setWorkspace(presetConfig(name, workspaceStore.loadCustom()))

    fun saveCustomPreset() {
        workspaceStore.saveCustom(workspaceState.value)
        setWorkspace(workspaceState.value.copy(preset = "Custom"))
    }

    fun project(id: String): Project? = state.value.firstOrNull { it.id == id }

    private fun refreshFlags() {
        canUndo = undoStack.isNotEmpty()
        canRedo = redoStack.isNotEmpty()
    }

    /**
     * One history for everything, in the order it happened: 'D' is a drawing stroke (kept by the drawing engine), 'P' is a
     * change to the project itself (a frame or audio track added or removed, a clip moved...). Undo and Redo walk this
     * list, so a mistaken + frame can be undone, and redone, right alongside strokes.
     */
    private val undoKinds = ArrayDeque<Char>()
    private val redoKinds = ArrayDeque<Char>()

    /** A drawing stroke (or other pixel edit) was just recorded by the engine. */
    fun noteDraw() {
        undoKinds.addLast('D')
        if (undoKinds.size > 100) undoKinds.removeFirst()
        redoKinds.clear()
    }

    /** The engine took its last record back (a cancelled stroke), so the matching entry goes too. */
    fun dropDraw() {
        val i = undoKinds.indexOfLast { it == 'D' }
        if (i >= 0) undoKinds.removeAt(i)
    }

    /** Undoes the latest thing done, whether it was a stroke or a change to the timeline. */
    fun undoAny(engine: DrawEngine?): Boolean {
        while (undoKinds.isNotEmpty()) {
            if (undoKinds.removeLast() == 'D') {
                if (engine?.undo() == true) { redoKinds.addLast('D'); return true }
            } else if (undoStack.isNotEmpty()) {
                undo(); redoKinds.addLast('P'); return true
            }
        }
        // history lost track (a new panel's engine, say): still undo whatever can be undone
        if (engine?.undo() == true) { redoKinds.addLast('D'); return true }
        if (undoStack.isNotEmpty()) { undo(); redoKinds.addLast('P'); return true }
        return false
    }

    fun redoAny(engine: DrawEngine?): Boolean {
        while (redoKinds.isNotEmpty()) {
            if (redoKinds.removeLast() == 'D') {
                if (engine?.redo() == true) { undoKinds.addLast('D'); return true }
            } else if (redoStack.isNotEmpty()) {
                redo(); undoKinds.addLast('P'); return true
            }
        }
        if (engine?.redo() == true) { undoKinds.addLast('D'); return true }
        if (redoStack.isNotEmpty()) { redo(); undoKinds.addLast('P'); return true }
        return false
    }

    private fun persist() {
        viewModelScope.launch(Dispatchers.IO) { saveLock.withLock { store.save(state.value) } }
    }

    private fun commit(list: List<Project>, record: Boolean) {
        if (record) {
            undoStack.addLast(state.value)
            if (undoStack.size > 40) undoStack.removeFirst()
            redoStack.clear()
            undoKinds.addLast('P')
            if (undoKinds.size > 100) undoKinds.removeFirst()
            redoKinds.clear()
        }
        state.value = list
        refreshFlags()
        persist()
    }

    fun mutate(projectId: String, record: Boolean = true, block: (Project) -> Project) {
        val now = System.currentTimeMillis()
        commit(state.value.map { if (it.id == projectId) block(it).copy(updatedAt = now) else it }, record)
        ActivityLog.mark(getApplication<Application>())
    }

    fun mutatePanel(projectId: String, panelId: String, record: Boolean = true, block: (Panel) -> Panel) {
        mutate(projectId, record) { p -> p.copy(panels = p.panels.map { if (it.id == panelId) block(it) else it }) }
    }

    fun createProject(name: String, fps: Int = 24, aspect: Float = 16f / 9f, panels: List<Panel> = emptyList()): String {
        val project = Project(name = name.ifBlank { "Untitled storyboard" }, fps = fps, aspect = aspect, panels = panels)
        commit(listOf(project) + state.value, false)
        return project.id
    }

    fun importProject(project: Project) {
        val unique = if (state.value.any { it.id == project.id }) project.copy(id = newId()) else project
        commit(listOf(unique) + state.value, false)
    }

    /** Swaps in a project that came back from the cloud, keeping its own updatedAt. */
    fun replaceProject(project: Project) {
        commit(state.value.map { if (it.id == project.id) project else it }, false)
    }

    suspend fun createFromImages(uris: List<Uri>): String {
        val context = getApplication<Application>()
        val template = Project(name = "Photo storyboard")
        val panels = withContext(Dispatchers.IO) {
            uris.mapNotNull { uri ->
                runCatching {
                    val frame = Images.toFrame(Images.fromUri(context, uri, 1600), template.frameW, template.frameH)
                    val file = store.saveBitmap(frame)
                    val thumb = store.saveBitmap(Images.toFrame(frame, 480, 270))
                    Panel(thumb = thumb, layers = listOf(Layer(name = "Photo", file = file)))
                }.getOrNull()
            }
        }
        return createProject("Photo storyboard", 24, 16f / 9f, panels)
    }

    private fun displayName(uri: Uri): String {
        val context = getApplication<Application>()
        return runCatching {
            context.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull() ?: "Audio"
    }

    /** Quick animatic: imports an .mp3 / .wav and builds blank panels timed to its length. */
    suspend fun createFromAudio(uri: Uri): String? {
        val context = getApplication<Application>()
        val built = withContext(Dispatchers.IO) {
            runCatching {
                val retriever = android.media.MediaMetadataRetriever()
                var durationMs: Long? = null
                try {
                    retriever.setDataSource(context, uri)
                    durationMs = retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
                } finally {
                    retriever.release()
                }
                val ms = durationMs ?: error("No duration")
                val label = displayName(uri)
                val ext = label.substringAfterLast('.', "mp3").lowercase().takeIf { it.matches(EXTENSION_RX) } ?: "mp3"
                val target = File(store.audioDir, newId() + "." + ext)
                (context.contentResolver.openInputStream(uri) ?: throw java.io.FileNotFoundException("Can't open the file")).use { input -> target.outputStream().use { input.copyTo(it) } }
                val fps = 24
                val total = Math.ceil(ms / 1000.0 * fps).toInt().coerceAtLeast(fps)
                val per = 3 * fps
                val count = Math.ceil(total.toDouble() / per).toInt().coerceIn(1, 60)
                val perPanel = if (count == 60) Math.ceil(total / 60.0).toInt() else per
                val panels = (0 until count).map { i ->
                    val frames = if (i == count - 1) (total - perPanel * i).coerceAtLeast(1) else perPanel
                    Panel(frames = frames, scene = "Scene 1", shot = "Shot %02d".format(i + 1))
                }
                val clip = AudioClip(
                    file = target.name, track = 0, startFrame = 0, frames = total,
                    label = label.substringBeforeLast('.'), kind = "Dialogue"
                )
                Triple(label.substringBeforeLast('.').ifBlank { "Quick animatic" }, panels, clip)
            }.getOrNull()
        } ?: return null
        val id = createProject(built.first, 24, 16f / 9f, built.second)
        mutate(id, false) { it.copy(audio = listOf(built.third)) }
        return id
    }

    /** Imports each page of a PDF as a panel. */
    suspend fun createFromPdf(uri: Uri): String? {
        val context = getApplication<Application>()
        val template = Project(name = "PDF storyboard")
        val panels = withContext(Dispatchers.IO) {
            runCatching {
                val temp = File(context.cacheDir, "import_" + newId() + ".pdf")
                (context.contentResolver.openInputStream(uri) ?: throw java.io.FileNotFoundException("Can't open the file")).use { input -> temp.outputStream().use { input.copyTo(it) } }
                val list = ArrayList<Panel>()
                try {
                    android.os.ParcelFileDescriptor.open(temp, android.os.ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
                        android.graphics.pdf.PdfRenderer(fd).use { renderer ->
                            for (i in 0 until minOf(renderer.pageCount, 30)) {
                                renderer.openPage(i).use { page ->
                                    val scale = 1600f / maxOf(page.width, page.height)
                                    val bmp = android.graphics.Bitmap.createBitmap(
                                        (page.width * scale).toInt().coerceAtLeast(1), (page.height * scale).toInt().coerceAtLeast(1),
                                        android.graphics.Bitmap.Config.ARGB_8888
                                    )
                                    bmp.eraseColor(android.graphics.Color.WHITE)
                                    page.render(bmp, null, null, android.graphics.pdf.PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                    val frame = Images.toFrame(bmp, template.frameW, template.frameH)
                                    val file = store.saveBitmap(frame)
                                    val thumb = store.saveBitmap(Images.toFrame(frame, 480, 270))
                                    list.add(Panel(thumb = thumb, layers = listOf(Layer(name = "Slide", file = file)), shot = "Shot %02d".format(i + 1)))
                                }
                            }
                        }
                    }
                } finally {
                    temp.delete()
                }
                list
            }.getOrNull()
        }
        if (panels.isNullOrEmpty()) return null
        return createProject("PDF storyboard", 24, 16f / 9f, panels)
    }

    fun renameProject(id: String, name: String) = mutate(id) { it.copy(name = name.ifBlank { it.name }) }

    fun deleteProject(id: String) {
        DriveAuth.markDeleted(getApplication<Application>(), id)
        commit(state.value.filter { it.id != id }, true)
    }

    fun removeSynced(id: String) = commit(state.value.filter { it.id != id }, false)

    val profile = MutableStateFlow(ProfileStore.load(app))

    fun setProfileDetails(name: String, bio: String) {
        profile.value = ProfileStore.saveDetails(getApplication<Application>(), name, bio)
        syncAfterProfileSave()
    }

    private var profileSyncRunning = false

    /** Saving profile changes pushes them to Drive right away, when Drive is connected and Auto sync is on. */
    private fun syncAfterProfileSave() {
        val context = getApplication<Application>()
        if (profileSyncRunning || !DriveAuth.wasConnected(context) || !DriveAuth.autoSync(context)) return
        profileSyncRunning = true
        DriveAuth.authorize(context) { r ->
            if (r is DriveAuth.Result.Token) {
                viewModelScope.launch {
                    val done = runCatching { DriveSync.run(context, this@AppViewModel, r.value, DriveAuth.includeAudio(context)) }
                    if (done.isSuccess) DriveAuth.setLastSync(context, System.currentTimeMillis())
                    profileSyncRunning = false
                }
            } else profileSyncRunning = false
        }
    }

    fun removeProfilePhoto() {
        profile.value = ProfileStore.removePhoto(getApplication<Application>())
        syncAfterProfileSave()
    }

    suspend fun setProfilePhotoBitmap(bmp: android.graphics.Bitmap) {
        profile.value = withContext(Dispatchers.IO) { ProfileStore.saveBitmap(getApplication<Application>(), bmp) }
        syncAfterProfileSave()
    }

    fun applyRemoteProfile(text: String) {
        profile.value = ProfileStore.apply(getApplication<Application>(), text)
    }

    private var autoSyncStarted = false

    fun autoSync() {
        val context = getApplication<Application>()
        if (autoSyncStarted || !DriveAuth.wasConnected(context) || !DriveAuth.autoSync(context)) return
        autoSyncStarted = true
        DriveAuth.authorize(context) { r ->
            if (r is DriveAuth.Result.Token) {
                viewModelScope.launch {
                    val done = runCatching { DriveSync.run(context, this@AppViewModel, r.value, DriveAuth.includeAudio(context)) }
                    if (done.isSuccess) DriveAuth.setLastSync(context, System.currentTimeMillis())
                }
            }
        }
    }

    fun addPanel(projectId: String, panel: Panel? = null, afterIndex: Int? = null): String {
        val base = project(projectId)?.panels
        val last = if (afterIndex != null) base?.getOrNull(afterIndex) else base?.lastOrNull()
        val made = panel ?: Panel(act = last?.act ?: "Act 1", scene = last?.scene ?: "Scene 1", shot = last?.shot ?: "Shot 01", colorIndex = last?.colorIndex ?: 0)
        mutate(projectId) { p ->
            val list = p.panels.toMutableList()
            if (afterIndex != null && afterIndex in list.indices) list.add(afterIndex + 1, made) else list.add(made)
            p.copy(panels = list)
        }
        return made.id
    }

    fun updatePanel(projectId: String, panel: Panel) = mutatePanel(projectId, panel.id) { panel }

    fun deletePanel(projectId: String, panelId: String) {
        mutate(projectId) { p -> p.copy(panels = p.panels.filter { it.id != panelId }) }
    }

    fun duplicatePanel(projectId: String, panelId: String) {
        mutate(projectId) { p ->
            val i = p.panels.indexOfFirst { it.id == panelId }
            if (i < 0) {
                p
            } else {
                val source = p.panels[i]
                val copy = source.copy(
                    id = newId(),
                    thumb = source.thumb?.let { store.copyImage(it) },
                    layers = source.layers.map { l -> l.copy(id = newId(), file = l.file?.let { store.copyImage(it) }) }
                )
                val list = p.panels.toMutableList()
                list.add(i + 1, copy)
                p.copy(panels = list)
            }
        }
    }

    fun movePanel(projectId: String, panelId: String, delta: Int) {
        mutate(projectId) { p ->
            val list = p.panels.toMutableList()
            val i = list.indexOfFirst { it.id == panelId }
            val j = i + delta
            if (i < 0 || j < 0 || j > list.lastIndex) {
                p
            } else {
                Collections.swap(list, i, j)
                p.copy(panels = list)
            }
        }
    }

    /** Drops the panel at [from] into position [to]. Used by drag to reorder in the panel strip. */
    fun movePanelTo(projectId: String, from: Int, to: Int) {
        if (from == to) return
        mutate(projectId) { p ->
            if (from !in p.panels.indices || to !in p.panels.indices) {
                p
            } else {
                val list = p.panels.toMutableList()
                list.add(to, list.removeAt(from))
                p.copy(panels = list)
            }
        }
    }

    fun applyLayerFiles(projectId: String, panelId: String, files: Map<String, String>, thumb: String?) {
        mutate(projectId, false) { p ->
            p.copy(
                globalLayers = p.globalLayers.map { l -> files[l.id]?.let { l.copy(file = it) } ?: l },
                panels = p.panels.map { panel ->
                    if (panel.id != panelId) panel
                    else panel.copy(
                        thumb = thumb ?: panel.thumb,
                        layers = panel.layers.map { l -> files[l.id]?.let { l.copy(file = it) } ?: l }
                    )
                }
            )
        }
    }

    fun trim(projectId: String, panelId: String, delta: Int, ripple: Boolean) {
        mutate(projectId) { p ->
            val i = p.panels.indexOfFirst { it.id == panelId }
            if (i < 0) {
                p
            } else {
                val cur = p.panels[i]
                val newFrames = (cur.frames + delta).coerceAtLeast(1)
                val applied = newFrames - cur.frames
                val list = p.panels.toMutableList()
                list[i] = cur.copy(frames = newFrames)
                if (!ripple && i < list.lastIndex) {
                    val next = list[i + 1]
                    list[i + 1] = next.copy(frames = (next.frames - applied).coerceAtLeast(1))
                }
                p.copy(panels = list)
            }
        }
    }

    fun snapEnd(projectId: String, panelId: String, radius: Int) {
        mutate(projectId) { p ->
            val i = p.panels.indexOfFirst { it.id == panelId }
            if (i < 0) {
                p
            } else {
                val starts = p.starts
                val end = starts[i + 1]
                val targets = p.markers.map { it.frame } + p.audio.map { it.startFrame } + p.audio.map { it.startFrame + it.frames }
                val best = targets.minByOrNull { kotlin.math.abs(it - end) }
                if (best == null || kotlin.math.abs(best - end) > radius || best <= starts[i]) {
                    p
                } else {
                    p.copy(panels = p.panels.mapIndexed { k, panel -> if (k == i) panel.copy(frames = best - starts[i]) else panel })
                }
            }
        }
    }

    fun undo() {
        val previous = undoStack.removeLastOrNull() ?: return
        redoStack.addLast(state.value)
        state.value = previous
        refreshFlags()
        persist()
    }

    fun redo() {
        val next = redoStack.removeLastOrNull() ?: return
        undoStack.addLast(state.value)
        state.value = next
        refreshFlags()
        persist()
    }
}

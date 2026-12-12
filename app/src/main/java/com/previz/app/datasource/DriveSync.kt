package com.previz.app.datasource

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import com.previz.app.screens.AppViewModel
import com.previz.app.screens.components.ImageRefresh
import com.previz.app.datamodel.Project
import com.previz.app.datamodel.newId

/** Two way sync with the hidden Drive folder. The newest updatedAt wins, one .PVF file per project. A deleted project leaves a small .DEL marker so other devices remove it too. When two devices edit the same project before syncing, the newer edit wins and the older one is kept as a copy named (conflict). */
object DriveSync {
    data class Summary(val uploaded: Int, val downloaded: Int, val same: Int, val removed: Int = 0, val conflicts: Int = 0)

    private val lock = Mutex()
    private const val MARKER = ".DEL"
    private const val PROFILE = "profile.json"
    private const val TAG = " (conflict)"

    private fun pull(context: Context, vm: AppViewModel, token: String, remote: DriveFile): Project {
        val tmp = File(PackageIO.exportDir(context), "dl_" + remote.id + ".PVF")
        try {
            DriveApi.download(token, remote.id, tmp)
            return PackageIO.import(context, vm.store, Uri.fromFile(tmp))
        } finally {
            tmp.delete()
        }
    }

    private suspend fun push(context: Context, vm: AppViewModel, token: String, project: Project, existingId: String?, includeAudio: Boolean) {
        withContext(Dispatchers.IO) {
            val file = PackageIO.export(context, vm.store, project, includeAudio)
            try { DriveApi.upload(token, existingId, project.id + ".PVF", project.updatedAt, file) } finally { file.delete() }
        }
    }

    private fun conflictCopy(project: Project): Project =
        project.copy(id = newId(), name = project.name.removeSuffix(TAG) + TAG, updatedAt = System.currentTimeMillis())

    suspend fun run(context: Context, vm: AppViewModel, token: String, includeAudio: Boolean): Summary = lock.withLock {
        val stamps = DriveAuth.syncedStamps(context).toMutableMap()
        try {
            sync(context, vm, token, includeAudio, stamps).also { ImageRefresh.version.intValue++ }
        } finally {
            DriveAuth.saveSyncedStamps(context, stamps)
        }
    }

    private suspend fun sync(context: Context, vm: AppViewModel, token: String, includeAudio: Boolean, stamps: MutableMap<String, Long>): Summary {
        var up = 0
        var down = 0
        var same = 0
        var removed = 0
        var conflicts = 0
        val listing = withContext(Dispatchers.IO) { DriveApi.listAppData(token) }
        val remote = listing.filter { it.name.endsWith(".PVF") }.associateBy { it.name }.toMutableMap()
        val markers = listing.filter { it.name.endsWith(MARKER) }.associateBy { it.name.removeSuffix(MARKER) }.toMutableMap()
        val local = vm.projects.value
        val localIds = local.map { it.id }.toSet()

        val pending = DriveAuth.pendingDeletes(context)
        val revived = pending.keys.filter { it in localIds }
        for ((id, time) in pending) {
            if (id in revived) continue
            withContext(Dispatchers.IO) {
                remote.remove(id + ".PVF")?.let { DriveApi.delete(token, it.id) }
                markers.remove(id)?.let { DriveApi.delete(token, it.id) }
                DriveApi.createMarker(token, id + MARKER, time)
            }
            markers[id] = DriveFile("", id + MARKER, time)
            stamps.remove(id)
        }
        DriveAuth.clearDeleted(context, pending.keys)

        for (p in local) {
            val name = p.id + ".PVF"
            val marker = markers[p.id]
            if (marker != null) {
                if (p.updatedAt <= marker.updatedAt) {
                    withContext(Dispatchers.Main) { vm.removeSynced(p.id) }
                    stamps.remove(p.id)
                    removed++
                    continue
                }
                if (marker.id.isNotEmpty()) withContext(Dispatchers.IO) { DriveApi.delete(token, marker.id) }
            }
            val r = remote[name]
            if (r == null) {
                push(context, vm, token, p, null, includeAudio)
                stamps[p.id] = p.updatedAt
                up++
                continue
            }
            if (r.updatedAt == p.updatedAt) {
                stamps[p.id] = p.updatedAt
                same++
                continue
            }
            val base = stamps[p.id] ?: 0L
            val clash = base > 0L && p.updatedAt > base && r.updatedAt > base
            if (p.updatedAt > r.updatedAt) {
                if (clash) {
                    val older = withContext(Dispatchers.IO) { pull(context, vm, token, r) }
                    val copy = conflictCopy(older)
                    withContext(Dispatchers.Main) { vm.importProject(copy) }
                    push(context, vm, token, copy, null, includeAudio)
                    stamps[copy.id] = copy.updatedAt
                    conflicts++
                }
                push(context, vm, token, p, r.id, includeAudio)
                stamps[p.id] = p.updatedAt
                up++
            } else {
                if (clash) {
                    val copy = conflictCopy(p)
                    withContext(Dispatchers.Main) { vm.importProject(copy) }
                    push(context, vm, token, copy, null, includeAudio)
                    stamps[copy.id] = copy.updatedAt
                    conflicts++
                }
                val fresh = withContext(Dispatchers.IO) { pull(context, vm, token, r) }
                withContext(Dispatchers.Main) { vm.replaceProject(fresh) }
                stamps[p.id] = r.updatedAt
                down++
            }
        }
        for ((name, r) in remote) {
            val id = name.removeSuffix(".PVF")
            if (id in localIds || id in markers) continue
            val fresh = withContext(Dispatchers.IO) { pull(context, vm, token, r) }
            withContext(Dispatchers.Main) { vm.importProject(fresh) }
            stamps[fresh.id] = r.updatedAt
            down++
        }
        syncProfile(context, vm, token, listing.firstOrNull { it.name == PROFILE })
        return Summary(up, down, same, removed, conflicts)
    }

    private suspend fun syncProfile(context: Context, vm: AppViewModel, token: String, remote: DriveFile?) {
        val mine = vm.profile.value
        if (remote == null || mine.updatedAt > remote.updatedAt) {
            if (mine.updatedAt == 0L) return
            withContext(Dispatchers.IO) {
                val file = File(PackageIO.exportDir(context), "profile_up.json")
                try {
                    file.writeText(ProfileStore.toJson(context))
                    DriveApi.upload(token, remote?.id, PROFILE, mine.updatedAt, file, "application/json")
                } finally {
                    file.delete()
                }
            }
        } else if (remote.updatedAt > mine.updatedAt) {
            val text = withContext(Dispatchers.IO) {
                val file = File(PackageIO.exportDir(context), "profile_dl.json")
                try {
                    DriveApi.download(token, remote.id, file)
                    file.readText()
                } finally {
                    file.delete()
                }
            }
            withContext(Dispatchers.Main) { vm.applyRemoteProfile(text) }
        }
    }
}

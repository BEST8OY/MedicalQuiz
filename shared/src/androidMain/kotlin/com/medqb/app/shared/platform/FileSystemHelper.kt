package com.medqb.app.shared.platform

import java.io.File

actual object FileSystemHelper {
    actual fun exists(path: String): Boolean {
        return File(path).exists()
    }

    actual fun getMediaFile(fileName: String): String? {
        return resolveSafeFile(StorageProvider.getMediaDirectory(), fileName)
    }

    actual fun resolveSafeFile(parentDir: String, relativePath: String): String? {
        if (parentDir.isBlank() || relativePath.isBlank()) return null
        val candidate = File(parentDir, relativePath)
        return if (isSafePath(parentDir, candidate.path) && candidate.isFile) {
            candidate.absolutePath
        } else {
            null
        }
    }

    actual fun readText(path: String): String? {
        val file = File(path)
        return if (file.exists() && file.canRead()) file.readText() else null
    }

    actual fun writeText(path: String, content: String) {
        val file = File(path)
        val tmpFile = File(path + ".tmp")
        file.parentFile?.mkdirs()
        tmpFile.writeText(content)
        if (!tmpFile.renameTo(file)) {
            try {
                file.writeText(content)
            } finally {
                tmpFile.delete()
            }
        }
    }

    actual fun copyFile(source: String, destination: String): Boolean {
        return try {
            val srcFile = File(source)
            val dstFile = File(destination)
            dstFile.parentFile?.mkdirs()
            srcFile.copyTo(dstFile, overwrite = true)
            true
        } catch (e: Exception) {
            Logger.e("FileSystemHelper", "Failed to copy file: $source -> $destination", e)
            false
        }
    }

    actual fun delete(path: String): Boolean {
        return try {
            File(path).delete()
        } catch (e: Exception) {
            Logger.e("FileSystemHelper", "Failed to delete: $path", e)
            false
        }
    }

    actual fun getDatabasePath(dbName: String): String {
        return "${StorageProvider.getDatabaseDirectory()}/$dbName"
    }

    actual fun listDatabases(): List<String> {
        return listDatabasesIn(StorageProvider.getDatabaseDirectory())
    }

    actual fun listDatabasesIn(directory: String): List<String> {
        val dir = File(directory)
        if (!dir.exists()) return emptyList()
        return dir.listFiles { file -> file.isFile && file.extension.equals("db", ignoreCase = true) }
            ?.map { it.name }
            ?.sorted()
            ?: emptyList()
    }

    actual fun isSafePath(parentDir: String, childPath: String): Boolean {
        if (parentDir.isBlank() || childPath.isBlank()) return false
        return try {
            val parentCanonical = File(parentDir).canonicalPath
            val childCanonical = File(childPath).canonicalPath
            isPathWithinDirectory(parentCanonical, childCanonical, File.separatorChar)
        } catch (e: Exception) {
            false
        }
    }
}

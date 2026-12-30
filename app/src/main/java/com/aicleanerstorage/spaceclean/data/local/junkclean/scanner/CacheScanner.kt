package com.aicleanerstorage.spaceclean.data.local.junkclean.scanner

import android.content.Context
import com.aicleanerstorage.spaceclean.data.local.storage.ScanDirectoryHelper
import com.aicleanerstorage.spaceclean.domain.model.junk.JunkCategory
import com.aicleanerstorage.spaceclean.domain.model.junk.JunkSource
import java.io.File

internal class CacheScanner(
    private val context: Context,
) : FileSystemJunkScanner() {
    override val category = JunkCategory.CACHE

    private val appCacheDirs =
        listOfNotNull(context.cacheDir, context.externalCacheDir) + context.externalCacheDirs.filterNotNull()

    override fun getRootDirectories(): List<File> = ScanDirectoryHelper.junkDirectories(context)

    override fun sourceOf(file: File): JunkSource =
        if (appCacheDirs.any { file.toPath().startsWith(it.toPath()) }) {
            JunkSource.AppCache
        } else {
            JunkSource.PublicStorage
        }
}

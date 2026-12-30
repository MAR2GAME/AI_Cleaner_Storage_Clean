package com.aicleanerstorage.spaceclean.domain.rule

import com.aicleanerstorage.spaceclean.domain.model.junk.JunkCategory
import com.aicleanerstorage.spaceclean.domain.model.junk.JunkFileModel

/**
 * 垃圾扫描结果的整理规则。
 *
 * 重复文件页独立处理重复文件，这里只消费重复文件元数据保护被保留的原件，
 * 不把重复文件本身并入垃圾清理结果；同一路径只保留第一条。具体扫描由 data
 * 层完成，规则本身不读文件系统。
 */
internal object JunkScanRule {
    /**
     * 过滤保留的原件与重复文件，并去重。
     *
     * @param files 各扫描器产出的原始文件。
     * @return 不含重复文件、同一路径唯一的列表。
     */
    fun normalize(files: List<JunkFileModel>): List<JunkFileModel> {
        val retainedPaths = files.mapNotNull { it.duplicate?.originalPath }.toSet()
        return files
            .filterNot { it.path in retainedPaths || it.category == JunkCategory.DUPLICATE }
            .distinctBy { it.path }
    }
}

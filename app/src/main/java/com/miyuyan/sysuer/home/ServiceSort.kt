package com.miyuyan.sysuer.home

import android.os.Build
import java.text.Collator
import java.util.Locale

enum class ServiceSortMode {
	CATEGORY,
	ALPHABET,
}

enum class ServiceLayoutMode {
	AUTO,
	FLOW,
	MULTI_COLUMN,
	GRID,
	LIST,
}

internal const val SERVICE_MULTI_COL_MIN_WIDTH_DP = 148f
internal const val SERVICE_GRID_MIN_WIDTH_DP = 96f
internal const val SERVICE_TILE_SPACING_DP = 8f

internal fun resolveServiceColumns(
	availableWidthDp: Float,
	minItemWidthDp: Float,
	spacingDp: Float = SERVICE_TILE_SPACING_DP,
	minColumns: Int = 2,
): Int {
	if (availableWidthDp <= 0f || minItemWidthDp <= 0f) return minColumns
	val count = ((availableWidthDp + spacingDp) / (minItemWidthDp + spacingDp)).toInt()
	return count.coerceAtLeast(minColumns)
}

internal object ServiceIndexHelper {
	const val COLLECT_KEY = "*"
	const val OTHER_KEY = "#"
	val ALPHABET_KEYS: List<String> = ('A'..'Z').map { it.toString() } + OTHER_KEY

	private val chinaCollator: Collator by lazy { Collator.getInstance(Locale.CHINA) }

	// GB2312 一级汉字拼音首字母边界字（覆盖 API 26–28 与 JVM 单元测试）
	private val pinyinBoundaries = arrayOf(
		'A' to "啊", 'B' to "芭", 'C' to "擦", 'D' to "搭",
		'E' to "蛾", 'F' to "发", 'G' to "噶", 'H' to "哈",
		'J' to "击", 'K' to "喀", 'L' to "垃", 'M' to "妈",
		'N' to "拿", 'O' to "哦", 'P' to "啪", 'Q' to "期",
		'R' to "然", 'S' to "撒", 'T' to "塌", 'W' to "挖",
		'X' to "昔", 'Y' to "压", 'Z' to "匝",
	)

	// API 29+ 优先使用系统内置 ICU Transliterator 获取更准确的汉字拼音（含二级/生僻字）
	private val transliterator: android.icu.text.Transliterator? by lazy {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
			runCatching { android.icu.text.Transliterator.getInstance("Han-Latin; Latin-ASCII") }.getOrNull()
		} else {
			null
		}
	}

	fun indexKeyOf(name: String?): String {
		val trimmed = name?.trim().orEmpty()
		if (trimmed.isEmpty()) return OTHER_KEY
		val first = trimmed[0]
		if (first in 'a'..'z' || first in 'A'..'Z') {
			return first.uppercaseChar().toString()
		}
		if (first in '0'..'9') return OTHER_KEY
		val pinyinFirst = transliterateFirstChar(first)
		if (pinyinFirst != null) return pinyinFirst
		return collatorInitial(first)
	}

	fun sortKeyOf(name: String?): String {
		val trimmed = name?.trim().orEmpty()
		if (trimmed.isEmpty()) return ""
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
			val result = runCatching { transliterator?.transliterate(trimmed) }.getOrNull()
			if (!result.isNullOrBlank()) return result.lowercase(Locale.ROOT)
		}
		return trimmed.lowercase(Locale.ROOT)
	}

	fun groupAlphabetically(items: List<ServiceConfig>): List<Pair<String, List<ServiceConfig>>> {
		if (items.isEmpty()) return emptyList()
		val buckets = linkedMapOf<String, MutableList<ServiceConfig>>()
		for (item in items) {
			val key = indexKeyOf(item.name)
			buckets.getOrPut(key) { mutableListOf() }.add(item)
		}
		val comparator = compareBy<ServiceConfig> { sortKeyOf(it.name) }
			.thenBy(chinaCollator) { it.name.orEmpty() }
		val orderedKeys = buckets.keys.sortedWith(
			compareBy<String> { if (it == OTHER_KEY) 1 else 0 }.thenBy { it }
		)
		return orderedKeys.map { key ->
			key to buckets.getValue(key).sortedWith(comparator)
		}
	}

	/**
	 * 为分类分组生成简短索引键（优先首字符，冲突时取前两个字符）。
	 */
	fun categoryIndexKeys(groups: List<Pair<String, List<ServiceConfig>>>): List<String> {
		val rawFirst = groups.map { [name, _] -> name.trim().take(1).uppercase(Locale.ROOT).ifEmpty { OTHER_KEY } }
		val counts = rawFirst.groupingBy { it }.eachCount()
		return groups.mapIndexed { index, [name, _] ->
			val base = rawFirst[index]
			if ((counts[base] ?: 0) > 1) {
				name.trim().take(2).uppercase(Locale.ROOT).ifEmpty { base }
			} else {
				base
			}
		}
	}

	private fun transliterateFirstChar(ch: Char): String? {
		if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
		val latin = runCatching { transliterator?.transliterate(ch.toString()) }.getOrNull() ?: return null
		val first = latin.trim().firstOrNull() ?: return null
		return if (first in 'a'..'z' || first in 'A'..'Z') {
			first.uppercaseChar().toString()
		} else {
			null
		}
	}

	private fun collatorInitial(ch: Char): String {
		val s = ch.toString()
		// 低于首个边界字“啊”视为非拼音汉字/符号
		if (chinaCollator.compare(s, pinyinBoundaries[0].second) < 0) return OTHER_KEY
		for (i in pinyinBoundaries.lastIndex downTo 0) {
			if (chinaCollator.compare(s, pinyinBoundaries[i].second) >= 0) {
				return pinyinBoundaries[i].first.toString()
			}
		}
		return OTHER_KEY
	}
}

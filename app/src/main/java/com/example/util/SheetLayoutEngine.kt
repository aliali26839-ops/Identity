package com.example.util

import com.example.model.ArrangementMode
import com.example.model.PageSizeSpec
import com.example.model.PlacedSlot
import com.example.model.RenderedSheetPage
import com.example.model.SheetEntry
import com.example.model.SheetPageConfig
import kotlin.math.max
import kotlin.math.min

/**
 * Physical millimeter layout engine supporting:
 * 1. Standard document blocks (Single or Two-sided IDs, Passports, Certificates).
 * 2. Multi-column grid wrapping when an item is repeated (`repeatCount > 1`).
 * 3. Multiple user sheets (`SheetPageConfig`), where each page has its own page size,
 *    orientation, rulers, and assigned documents (`entry.pageIndex`).
 */
object SheetLayoutEngine {
    const val MARGIN_MM = 8f
    const val GAP_MM = 5f
    const val PHOTO_GAP_MM = 3.5f
    const val RENDER_PAD_MM = 2.4f

    fun computePages(
        pageSize: PageSizeSpec,
        entries: List<SheetEntry>
    ): List<List<PlacedSlot>> {
        return computePagesForDimensions(
            pageW = pageSize.widthMm,
            pageH = pageSize.heightMm,
            entries = entries
        )
    }

    fun computeMultiSheetPages(
        pageConfigs: List<SheetPageConfig>,
        entries: List<SheetEntry>
    ): List<RenderedSheetPage> {
        val effectiveConfigs = pageConfigs.ifEmpty {
            listOf(SheetPageConfig(pageIndex = 0, pageSize = PageSizeSpec.A4))
        }
        val result = mutableListOf<RenderedSheetPage>()
        var displayNumber = 1

        for (config in effectiveConfigs) {
            val pageEntries = entries.filter { it.pageIndex == config.pageIndex }
            val subPages = computePagesForDimensions(
                pageW = config.effectiveWidthMm,
                pageH = config.effectiveHeightMm,
                entries = pageEntries
            )
            for (slots in subPages) {
                result.add(
                    RenderedSheetPage(
                        displayPageNumber = displayNumber++,
                        config = config,
                        slots = slots
                    )
                )
            }
        }
        return result
    }

    private fun computePagesForDimensions(
        pageW: Float,
        pageH: Float,
        entries: List<SheetEntry>
    ): List<List<PlacedSlot>> {
        val availW = pageW - 2f * MARGIN_MM
        val availH = pageH - 2f * MARGIN_MM

        val pages = mutableListOf<MutableList<PlacedSlot>>(mutableListOf())
        var y = MARGIN_MM

        for (entry in entries) {
            val (w, h) = entry.effectiveDimensionsMm()
            val sidesCount = if (entry.twoSided) 2 else 1
            val copies = entry.repeatCount.coerceIn(1, 60)

            val itemGap = if (!entry.twoSided && copies > 1 && w <= 65f) PHOTO_GAP_MM else GAP_MM

            var unitW: Float
            var unitH: Float
            if (entry.mode == ArrangementMode.STACKED) {
                unitW = w
                unitH = h * sidesCount + itemGap * (sidesCount - 1)
            } else {
                unitW = w * sidesCount + itemGap * (sidesCount - 1)
                unitH = h
            }

            val k = min(1f, min(availW / unitW, availH / unitH))
            unitW *= k
            unitH *= k
            val cw = w * k
            val ch = h * k
            val g = itemGap * k

            val maxCols = max(1, ((availW + g) / (unitW + g)).toInt())

            var remainingCopies = copies
            var copyIdx = 0

            while (remainingCopies > 0) {
                val colsInRow = min(remainingCopies, maxCols)
                val rowW = colsInRow * unitW + (colsInRow - 1) * g
                val rowH = unitH

                if (y + rowH > pageH - MARGIN_MM && y > MARGIN_MM) {
                    pages.add(mutableListOf())
                    y = MARGIN_MM
                }

                val currentPage = pages.last()
                val startXRight = (pageW + rowW) / 2f

                for (col in 0 until colsInRow) {
                    val unitX0 = startXRight - (col + 1) * unitW - col * g

                    for (side in 0 until sidesCount) {
                        val defaultSlotX = if (entry.mode == ArrangementMode.STACKED) {
                            unitX0
                        } else {
                            unitX0 + (sidesCount - 1 - side) * (cw + g)
                        }
                        val defaultSlotY = if (entry.mode == ArrangementMode.STACKED) {
                            y + side * (ch + g)
                        } else {
                            y
                        }

                        val key = SheetEntry.slotKey(side, copyIdx)
                        val customPos = entry.customSlotPositionsMm[key]
                        val finalX = customPos?.first?.coerceIn(0f, max(0f, pageW - cw)) ?: defaultSlotX
                        val finalY = customPos?.second?.coerceIn(0f, max(0f, pageH - ch)) ?: defaultSlotY

                        currentPage.add(
                            PlacedSlot(
                                entry = entry,
                                sideIndex = side,
                                copyIndex = copyIdx,
                                xMm = finalX,
                                yMm = finalY,
                                widthMm = cw,
                                heightMm = ch,
                                isCustomPositioned = customPos != null
                            )
                        )
                    }
                    copyIdx++
                }

                y += rowH + g
                remainingCopies -= colsInRow
            }
        }

        return pages
    }
}

package dk.rpix.launcher.helpers

import kotlin.math.min

/** A cell of the home screen grid, in pixels inside the grid area. */
data class GridCell(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    val width get() = right - left
    val height get() = bottom - top

    // the same rounding as android.graphics.Rect
    val centerX get() = (left + right) shr 1
    val centerY get() = (top + bottom) shr 1
}

/**
 * The geometry of the home screen grid: its cells, the icon size and the dock row.
 *
 * Pure Kotlin without Android types, so that it can be unit tested for any screen size and
 * any row and column count.
 */
class GridLayout private constructor(
    val columnCount: Int,
    val rowCount: Int,
    val cellWidth: Int,
    val cellHeight: Int,
    val iconSize: Int,
    val iconMargin: Int,
    /** The top of the dock row, which is always the last row. */
    val dockCellY: Int,
    val pageIndicatorsYPos: Int,
    /** The cells by column and row, in the order column by column. */
    val cells: Map<Pair<Int, Int>, GridCell>,
) {
    fun cell(column: Int, row: Int) = cells[column to row]

    companion object {
        /** The largest share of a cell that the margin on each side of an icon may take. */
        const val MAX_ICON_MARGIN_PERCENT = 15

        /**
         * Lays out a grid of [columnCount] × [rowCount] cells in an area of [width] × [height]
         * pixels, the screen minus the system bars and side margins.
         *
         * Cells that are wider than tall, or taller than wide, get extra margins so that their
         * content stays square. The icon fills the square minus [baseIconMargin] on each side,
         * at most [MAX_ICON_MARGIN_PERCENT] % of the cell, and is never larger than [maxIconSize].
         */
        fun calculate(
            width: Int,
            height: Int,
            columnCount: Int,
            rowCount: Int,
            baseIconMargin: Int,
            maxIconSize: Int,
        ): GridLayout {
            require(columnCount > 0 && rowCount > 0) { "The grid needs at least one row and column" }

            val cellWidth = width / columnCount
            val cellHeight = height / rowCount
            val extraXMargin = if (cellWidth > cellHeight) (cellWidth - cellHeight) / 2 else 0
            val extraYMargin = if (cellHeight > cellWidth) (cellHeight - cellWidth) / 2 else 0
            val cellSize = min(cellWidth, cellHeight)
            // The base margin only depends on the column count, so with few columns and many
            // rows (e.g. 2 × 10 in landscape) it was larger than the cell, and the icons got a
            // negative size and disappeared
            val cappedIconMargin = min(baseIconMargin, cellSize * MAX_ICON_MARGIN_PERCENT / 100)
            val iconSize = min(cellSize - 2 * cappedIconMargin, maxIconSize)
            val iconMargin = (cellSize - iconSize) / 2
            val pageIndicatorsYPos = (rowCount - 1) * cellHeight + extraYMargin
            val dockCellY = (rowCount - 1) * cellHeight

            val cells = LinkedHashMap<Pair<Int, Int>, GridCell>()
            for (column in 0 until columnCount) {
                for (row in 0 until rowCount) {
                    // the dock row keeps its full height
                    val yMargin = if (row == rowCount - 1) 0 else extraYMargin
                    cells[column to row] = GridCell(
                        left = column * cellWidth + extraXMargin,
                        top = row * cellHeight + yMargin,
                        right = (column + 1) * cellWidth - extraXMargin,
                        bottom = (row + 1) * cellHeight - yMargin,
                    )
                }
            }

            return GridLayout(
                columnCount = columnCount,
                rowCount = rowCount,
                cellWidth = cellWidth,
                cellHeight = cellHeight,
                iconSize = iconSize,
                iconMargin = iconMargin,
                dockCellY = dockCellY,
                pageIndicatorsYPos = pageIndicatorsYPos,
                cells = cells,
            )
        }

        /** The margin around an icon before it is capped: smaller when there are more columns. */
        fun baseIconMargin(iconSideMarginPx: Float, columnCount: Int) =
            (iconSideMarginPx * 5 / columnCount).toInt()
    }
}

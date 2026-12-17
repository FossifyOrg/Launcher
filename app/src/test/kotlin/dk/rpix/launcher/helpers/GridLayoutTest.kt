package dk.rpix.launcher.helpers

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GridLayoutTest {
    private data class Screen(val name: String, val widthDp: Int, val heightDp: Int, val density: Float) {
        fun rotated() = Screen("$name, landscape", heightDp, widthDp, density)
    }

    private val screens = listOf(
        Screen("phone", 411, 891, 2.625f),
        Screen("10\" tablet", 800, 1280, 2.25f),
        Screen("foldable", 673, 841, 2.625f),
    ).flatMap { listOf(it, it.rotated()) }

    private val counts = 2..15

    // The values HomeScreenGrid uses: the status bar on top, the navigation bar at the bottom,
    // normal_margin on each side, icon_side_margin and max_home_icon_size
    private fun Screen.px(dp: Int) = (dp * density).toInt()
    private fun Screen.gridWidth() = px(widthDp) - 2 * px(16)
    private fun Screen.gridHeight() = px(heightDp) - px(24) - px(48)
    private fun Screen.maxIconSize() = px(72)

    private fun Screen.layout(columns: Int, rows: Int) = GridLayout.calculate(
        width = gridWidth(),
        height = gridHeight(),
        columnCount = columns,
        rowCount = rows,
        baseIconMargin = GridLayout.baseIconMargin(10 * density, columns),
        maxIconSize = maxIconSize(),
    )

    /** Runs [check] for every screen and grid size and reports all failures together. */
    private fun forEveryGrid(check: (Screen, GridLayout, MutableList<String>) -> Unit) {
        val failures = mutableListOf<String>()
        for (screen in screens) {
            for (columns in counts) {
                for (rows in counts) {
                    val problems = mutableListOf<String>()
                    check(screen, screen.layout(columns, rows), problems)
                    problems.forEach { failures += "${screen.name}, $columns×$rows: $it" }
                }
            }
        }
        assertTrue(failures.take(20).joinToString("\n"), failures.isEmpty())
    }

    @Test
    fun everyCellExists() = forEveryGrid { _, layout, problems ->
        if (layout.cells.size != layout.columnCount * layout.rowCount) {
            problems += "${layout.cells.size} cells"
        }
    }

    @Test
    fun noCellIsOutsideTheGridArea() = forEveryGrid { screen, layout, problems ->
        layout.cells.forEach { (position, cell) ->
            if (cell.left < 0 || cell.top < 0 ||
                cell.right > screen.gridWidth() || cell.bottom > screen.gridHeight()
            ) {
                problems += "cell $position $cell is outside ${screen.gridWidth()}×${screen.gridHeight()}"
            }
            if (cell.width <= 0 || cell.height <= 0) {
                problems += "cell $position $cell is empty"
            }
        }
    }

    @Test
    fun cellsDoNotOverlap() = forEveryGrid { _, layout, problems ->
        val cells = layout.cells.entries.toList()
        for (i in cells.indices) {
            for (j in i + 1 until cells.size) {
                val a = cells[i].value
                val b = cells[j].value
                if (a.left < b.right && b.left < a.right && a.top < b.bottom && b.top < a.bottom) {
                    problems += "cells ${cells[i].key} and ${cells[j].key} overlap"
                }
            }
        }
    }

    @Test
    fun iconsAreAtMost72dp() = forEveryGrid { screen, layout, problems ->
        if (layout.iconSize > screen.maxIconSize()) problems += "icon size ${layout.iconSize}"
    }

    @Test
    fun iconsAreVisibleAndFillMostOfTheCell() = forEveryGrid { screen, layout, problems ->
        // at least 70 % of the cell, as the margin is at most 15 % on each side, unless the
        // icon has reached its maximum size
        val cellSize = minOf(layout.cellWidth, layout.cellHeight)
        if (layout.iconSize <= 0) {
            problems += "icon size ${layout.iconSize}"
        } else if (layout.iconSize < screen.maxIconSize() && layout.iconSize < cellSize * 70 / 100) {
            problems += "icon size ${layout.iconSize} in a cell of $cellSize"
        }
    }

    @Test
    fun fewColumnsAndManyRowsInLandscapeStillShowIcons() {
        // 2 columns and 10 rows on a phone in landscape gave a negative icon size
        val layout = GridLayout.calculate(
            width = 2255, height = 889, columnCount = 2, rowCount = 10,
            baseIconMargin = GridLayout.baseIconMargin(26.25f, 2), maxIconSize = 189
        )
        assertEquals(88, layout.cellHeight)
        // the margin is capped at 15 % of the 88 px cell
        assertEquals(62, layout.iconSize)
        assertEquals(13, layout.iconMargin)
    }

    @Test
    fun theUsualGridsKeepTheirIconSize() {
        // the cap must not change grids where the base margin already fits, e.g. a phone in
        // portrait with 4 to 6 columns: the icon is the cell minus twice the base margin
        val phone = screens.first()
        for (columns in 4..6) {
            val layout = phone.layout(columns, 6)
            val cellSize = minOf(layout.cellWidth, layout.cellHeight)
            val base = GridLayout.baseIconMargin(10 * phone.density, columns)
            assertEquals("$columns columns", minOf(cellSize - 2 * base, phone.maxIconSize()), layout.iconSize)
        }
    }

    @Test
    fun iconsFitInsideTheirCells() = forEveryGrid { _, layout, problems ->
        layout.cells.forEach { (position, cell) ->
            val (_, row) = position
            val iconLeft = cell.left + layout.iconMargin
            // drawn like HomeScreenGrid.drawItemInCell: docked icons sit at the bottom of the dock row
            val iconTop = if (row == layout.rowCount - 1) {
                layout.dockCellY + layout.cellHeight - layout.iconMargin - layout.iconSize
            } else {
                cell.top + layout.iconMargin
            }
            if (iconLeft < cell.left || iconLeft + layout.iconSize > cell.right ||
                iconTop < cell.top || iconTop + layout.iconSize > cell.bottom
            ) {
                problems += "the icon does not fit in cell $position $cell"
            }
        }
    }

    @Test
    fun theDockRowAndPageIndicatorsAreInsideTheGridArea() = forEveryGrid { screen, layout, problems ->
        if (layout.dockCellY < 0 || layout.dockCellY + layout.cellHeight > screen.gridHeight()) {
            problems += "dock row at ${layout.dockCellY}"
        }
        if (layout.pageIndicatorsYPos !in 0..screen.gridHeight()) {
            problems += "page indicators at ${layout.pageIndicatorsYPos}"
        }
        val dockCell = layout.cell(0, layout.rowCount - 1)
        if (dockCell?.top != layout.dockCellY) {
            problems += "the dock cell starts at ${dockCell?.top}, not ${layout.dockCellY}"
        }
    }

    @Test
    fun wideCellsAreSquaredWithSideMargins() {
        val layout = GridLayout.calculate(
            width = 1000, height = 400, columnCount = 2, rowCount = 2,
            baseIconMargin = 10, maxIconSize = 1000
        )
        assertEquals(GridCell(150, 0, 350, 200), layout.cell(0, 0))
        assertEquals(180, layout.iconSize)
        assertEquals(10, layout.iconMargin)
    }

    @Test
    fun tallCellsAreSquaredExceptTheDockRow() {
        val layout = GridLayout.calculate(
            width = 400, height = 1000, columnCount = 2, rowCount = 2,
            baseIconMargin = 10, maxIconSize = 1000
        )
        assertEquals(GridCell(0, 150, 200, 350), layout.cell(0, 0))
        assertEquals(GridCell(0, 500, 200, 1000), layout.cell(0, 1))
        assertEquals(500, layout.dockCellY)
        assertEquals(650, layout.pageIndicatorsYPos)
    }

    @Test
    fun theIconSizeIsCappedAndTheMarginGrows() {
        val layout = GridLayout.calculate(
            width = 1000, height = 1000, columnCount = 2, rowCount = 2,
            baseIconMargin = 10, maxIconSize = 100
        )
        assertEquals(100, layout.iconSize)
        assertEquals(200, layout.iconMargin)
    }

    @Test
    fun theBaseIconMarginShrinksWithMoreColumns() {
        assertEquals(50, GridLayout.baseIconMargin(50f, 5))
        assertEquals(25, GridLayout.baseIconMargin(50f, 10))
    }
}

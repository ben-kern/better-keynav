package com.dpadwarrior.betterkeynav.accessibility.hints

import org.junit.Assert.assertEquals
import org.junit.Test

class HintTargetCollectorTest {

    private class FakeNode(
        val id: String,
        val bounds: HintBounds,
        val focusable: Boolean = false,
        val clickable: Boolean = false,
        val visible: Boolean = true,
        val children: List<FakeNode> = emptyList(),
    )

    private object FakeSource : HintNodeSource<FakeNode> {
        override fun children(node: FakeNode) = node.children
        override fun isFocusable(node: FakeNode) = node.focusable
        override fun isClickable(node: FakeNode) = node.clickable
        override fun isVisibleToUser(node: FakeNode) = node.visible
        override fun bounds(node: FakeNode) = node.bounds
    }

    private val screen = HintBounds(0, 0, 1000, 1000)
    private val collector = HintTargetCollector(FakeSource, rowBucketPx = 50)

    private fun box(left: Int, top: Int, size: Int = 40) = HintBounds(left, top, left + size, top + size)

    private fun root(vararg children: FakeNode, bounds: HintBounds = screen) =
        FakeNode("root", bounds, children = children.toList())

    private fun window(
        root: FakeNode,
        isActive: Boolean = true,
        isSystemUi: Boolean = false,
        layer: Int = 0,
        bounds: HintBounds = root.bounds,
    ) = HintWindow(root, isActive, isSystemUi, layer, bounds)

    private fun List<HintTarget<FakeNode>>.ids() = map { it.node.id }

    @Test
    fun `given focus mode, when collecting, then only focusable nodes are targets`() {
        val tree = root(
            FakeNode("focusable", box(0, 0), focusable = true),
            FakeNode("clickableOnly", box(100, 0), clickable = true),
            FakeNode("neither", box(200, 0)),
        )

        val targets = collector.collect(listOf(window(tree)), includeClickable = false)

        assertEquals(listOf("focusable"), targets.ids())
    }

    @Test
    fun `given click mode, when collecting, then clickable-only nodes are included too`() {
        val tree = root(
            FakeNode("focusable", box(0, 0), focusable = true),
            FakeNode("clickableOnly", box(100, 0), clickable = true),
            FakeNode("neither", box(200, 0)),
        )

        val targets = collector.collect(listOf(window(tree)), includeClickable = true)

        assertEquals(listOf("focusable", "clickableOnly"), targets.ids())
    }

    @Test
    fun `given invisible or zero-size nodes, when collecting, then they are skipped`() {
        val tree = root(
            FakeNode("hidden", box(0, 0), focusable = true, visible = false),
            FakeNode("empty", HintBounds(100, 0, 100, 40), focusable = true),
            FakeNode("shown", box(200, 0), focusable = true),
        )

        val targets = collector.collect(listOf(window(tree)), includeClickable = true)

        assertEquals(listOf("shown"), targets.ids())
    }

    @Test
    fun `given a hidden container, when collecting, then its visible children are still found`() {
        val tree = root(
            FakeNode(
                "container", box(0, 0, size = 500), clickable = true, visible = false,
                children = listOf(FakeNode("child", box(10, 10), clickable = true)),
            ),
        )

        val targets = collector.collect(listOf(window(tree)), includeClickable = true)

        assertEquals(listOf("child"), targets.ids())
    }

    @Test
    fun `given nodes out of order, when collecting, then sorted by row then left`() {
        val tree = root(
            FakeNode("row2Right", box(500, 120), focusable = true),
            FakeNode("row1Right", box(500, 0), focusable = true),
            FakeNode("row2Left", box(0, 110), focusable = true),
            FakeNode("row1Left", box(0, 10), focusable = true),
        )

        val targets = collector.collect(listOf(window(tree)), includeClickable = false)

        assertEquals(listOf("row1Left", "row1Right", "row2Left", "row2Right"), targets.ids())
    }

    @Test
    fun `given slightly misaligned items in one row bucket, when collecting, then ordered left to right`() {
        // Both tops fall in the 0..49 bucket even though "right" sits higher.
        val tree = root(
            FakeNode("left", box(0, 30), focusable = true),
            FakeNode("right", box(500, 5), focusable = true),
        )

        val targets = collector.collect(listOf(window(tree)), includeClickable = false)

        assertEquals(listOf("left", "right"), targets.ids())
    }

    @Test
    fun `given a clickable child with the same bounds as its clickable parent, when collecting, then only the parent is kept`() {
        val tree = root(
            FakeNode(
                "tile", box(0, 0, size = 100), clickable = true,
                children = listOf(FakeNode("tileInner", box(0, 0, size = 100), clickable = true)),
            ),
        )

        val targets = collector.collect(listOf(window(tree)), includeClickable = true)

        assertEquals(listOf("tile"), targets.ids())
    }

    @Test
    fun `given a non-active non-system-ui window, when collecting, then it is ignored`() {
        val active = root(FakeNode("app", box(0, 0), focusable = true))
        val otherApp = FakeNode("otherRoot", screen, children = listOf(FakeNode("other", box(0, 500), focusable = true)))

        val targets = collector.collect(
            listOf(window(active), window(otherApp, isActive = false, isSystemUi = false, layer = 1)),
            includeClickable = true,
        )

        assertEquals(listOf("app"), targets.ids())
    }

    @Test
    fun `given a heads-up system ui window over the app, when collecting, then both windows contribute and covered app nodes are dropped`() {
        val headsUpBounds = HintBounds(0, 0, 1000, 200)
        val app = root(
            FakeNode("appTopBar", box(0, 50), focusable = true), // under the heads-up
            FakeNode("appContent", box(0, 600), focusable = true),
        )
        val headsUp = FakeNode(
            "headsUpRoot", headsUpBounds,
            children = listOf(
                FakeNode("notification", HintBounds(0, 0, 1000, 150), clickable = true),
                FakeNode("replyAction", HintBounds(800, 150, 1000, 190), clickable = true),
            ),
        )

        val targets = collector.collect(
            listOf(
                window(app, layer = 0),
                window(headsUp, isActive = false, isSystemUi = true, layer = 2, bounds = headsUpBounds),
            ),
            includeClickable = true,
        )

        assertEquals(listOf("notification", "replyAction", "appContent"), targets.ids())
    }

    @Test
    fun `given a system ui window below the active window, when collecting, then active nodes are not treated as occluded`() {
        val shade = root(FakeNode("qsTile", box(0, 20), clickable = true))
        val statusBar = FakeNode(
            "statusBarRoot", HintBounds(0, 0, 1000, 100),
            children = listOf(FakeNode("statusIcon", box(900, 0), clickable = true)),
        )

        val targets = collector.collect(
            listOf(
                window(shade, layer = 5),
                window(statusBar, isActive = false, isSystemUi = true, layer = 1, bounds = statusBar.bounds),
            ),
            includeClickable = true,
        )

        // The status bar icon sits under the (higher) shade window, so only the tile remains.
        assertEquals(listOf("qsTile"), targets.ids())
    }

    @Test
    fun `given no windows, when collecting, then no targets`() {
        assertEquals(emptyList<HintTarget<FakeNode>>(), collector.collect(emptyList(), includeClickable = true))
    }
}

package com.handsai.app

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

data class UiElement(
    val index: Int,
    val label: String,
    val bounds: String,
    val clickable: Boolean,
    val scrollable: Boolean
)

class HandsAccessibilityService : AccessibilityService() {
    companion object {
        @Volatile var instance: HandsAccessibilityService? = null
            private set
        @Volatile var currentElements: List<UiElement> = emptyList()
            private set
        private var nodeIds: List<String> = emptyList()

        fun refreshTree() { instance?.readActiveTree() }

        fun tapElement(index: Int): Boolean = instance?.tapIndexed(index) ?: false
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        readActiveTree()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED ||
            event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            readActiveTree()
        }
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    fun readActiveTree() {
        val root = rootInActiveWindow ?: run {
            currentElements = emptyList()
            nodeIds = emptyList()
            return
        }
        val output = mutableListOf<UiElement>()
        val ids = mutableListOf<String>()
        walk(root, output, ids, 0)
        currentElements = output
        nodeIds = ids
        root.recycle()
    }

    private fun walk(
        node: AccessibilityNodeInfo,
        output: MutableList<UiElement>,
        ids: MutableList<String>,
        depth: Int
    ) {
        if (depth > 35 || output.size >= 250) return
        val text = node.text?.toString().orEmpty()
        val desc = node.contentDescription?.toString().orEmpty()
        val viewId = node.viewIdResourceName.orEmpty()
        val label = listOf(text, desc, viewId).filter { it.isNotBlank() }
            .distinct().joinToString(" | ")
        if (label.isNotBlank() || node.isClickable || node.isScrollable) {
            val rect = Rect()
            node.getBoundsInScreen(rect)
            val index = output.size
            output += UiElement(
                index = index,
                label = label.ifBlank { "(unlabelled element)" },
                bounds = "${rect.left},${rect.top},${rect.right},${rect.bottom}",
                clickable = node.isClickable,
                scrollable = node.isScrollable
            )
            ids += viewId
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            walk(child, output, ids, depth + 1)
            child.recycle()
        }
    }

    private fun tapIndexed(index: Int): Boolean {
        val root = rootInActiveWindow ?: return false
        val node = findCandidate(root, index)
        val result = node?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true
        node?.recycle()
        root.recycle()
        return result
    }

    // Rebuild the same stable traversal order before acting; indexes are short-lived.
    private fun findCandidate(root: AccessibilityNodeInfo, wanted: Int): AccessibilityNodeInfo? {
        var counter = 0
        fun visit(node: AccessibilityNodeInfo, depth: Int): AccessibilityNodeInfo? {
            if (depth > 35) return null
            val text = node.text?.toString().orEmpty()
            val desc = node.contentDescription?.toString().orEmpty()
            val id = node.viewIdResourceName.orEmpty()
            if (text.isNotBlank() || desc.isNotBlank() || id.isNotBlank() || node.isClickable || node.isScrollable) {
                if (counter == wanted) return AccessibilityNodeInfo.obtain(node)
                counter++
            }
            for (i in 0 until node.childCount) {
                val child = node.getChild(i) ?: continue
                val found = visit(child, depth + 1)
                child.recycle()
                if (found != null) return found
            }
            return null
        }
        return visit(root, 0)
    }
}

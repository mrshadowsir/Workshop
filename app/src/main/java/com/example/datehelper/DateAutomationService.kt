package com.example.datehelper

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DateAutomationService : AccessibilityService() {

    companion object {
        var instance: DateAutomationService? = null
    }

    private enum class Stage { AUTO_OFF, OPEN_DATE, PICK_DAY, CONFIRM, AUTO_ON, EXIT }

    private val h = Handler(Looper.getMainLooper())
    private val tick = Runnable { runStep() }
    private var stage = Stage.AUTO_OFF
    private var attempts = 0
    private var navClicks = 0

    private val autoLabels = listOf(
        "Auto-set time", "Automatic date & time", "Automatic date and time",
        "Set automatically", "Use network-provided time", "Automatic time"
    )
    private val confirmLabels = listOf("OK", "Done", "Set", "Save", "Apply", "Select")

    override fun onServiceConnected() {
        instance = this
        Automation.connected.value = true
    }

    override fun onUnbind(intent: Intent?): Boolean {
        instance = null
        Automation.connected.value = false
        return super.onUnbind(intent)
    }

    override fun onInterrupt() {}

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (Automation.task != null) schedule(300)
    }

    fun begin() {
        stage = if (Automation.task == Automation.Task.AUTO_ON) Stage.AUTO_ON else Stage.AUTO_OFF
        attempts = 0
        navClicks = 0
        schedule(1200)
    }

    private fun schedule(ms: Long) {
        h.removeCallbacks(tick)
        h.postDelayed(tick, ms)
    }

    private fun retry() {
        attempts++
        if (attempts > 30) fail() else schedule(500)
    }

    private fun fail() {
        h.removeCallbacks(tick)
        Automation.finish(false)
    }

    private fun advance(s: Stage, delay: Long) {
        stage = s
        attempts = 0
        schedule(delay)
    }

    private fun runStep() {
        if (Automation.task == null) return
        val root = rootInActiveWindow
        if (root == null) { retry(); return }

        when (stage) {
            Stage.AUTO_OFF -> {
                val sw = findAutoSwitch(root)
                if (sw == null) { retry(); return }
                if (sw.isChecked) { clickNode(sw); retry() }
                else advance(Stage.OPEN_DATE, 400)
            }
            Stage.OPEN_DATE -> {
                val row = findDateRow(root)
                if (row == null) { retry(); return }
                clickNode(row)
                advance(Stage.PICK_DAY, 900)
            }
            Stage.PICK_DAY -> {
                val day = findDayNode(root)
                if (day != null) {
                    clickNode(day)
                    advance(Stage.CONFIRM, 700)
                } else {
                    val next = findByDesc(root, "next month")
                    if (next != null && navClicks < 2) {
                        clickNode(next)
                        navClicks++
                        schedule(700)
                    } else retry()
                }
            }
            Stage.CONFIRM -> {
                val btn = findButton(root)
                if (btn != null) {
                    clickNode(btn)
                    advance(Stage.EXIT, 800)
                } else if (attempts >= 4) {
                    advance(Stage.EXIT, 300)
                } else retry()
            }
            Stage.AUTO_ON -> {
                val sw = findAutoSwitch(root)
                if (sw == null) { retry(); return }
                if (!sw.isChecked) { clickNode(sw); retry() }
                else advance(Stage.EXIT, 400)
            }
            Stage.EXIT -> {
                h.removeCallbacks(tick)
                performGlobalAction(GLOBAL_ACTION_BACK)
                h.postDelayed({ Automation.finish(true) }, 700)
            }
        }
    }

    // ---------- helpers ----------
    private fun walk(n: AccessibilityNodeInfo?, depth: Int = 0, f: (AccessibilityNodeInfo) -> Unit) {
        if (n == null || depth > 30) return
        f(n)
        for (i in 0 until n.childCount) walk(n.getChild(i), depth + 1, f)
    }

    private fun clickNode(n: AccessibilityNodeInfo): Boolean {
        var c: AccessibilityNodeInfo? = n
        var d = 0
        while (c != null && d < 6) {
            if (c.isClickable && c.isEnabled) {
                return c.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
            c = c.parent
            d++
        }
        return false
    }

    private fun findCheckable(n: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        var res: AccessibilityNodeInfo? = null
        walk(n) { if (res == null && it.isCheckable) res = it }
        return res
    }

    private fun findAutoSwitch(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        for (label in autoLabels) {
            val nodes = root.findAccessibilityNodeInfosByText(label) ?: continue
            for (n in nodes) {
                val t = n.text?.toString()?.trim()
                if (t == null || !t.equals(label, true)) continue
                var p: AccessibilityNodeInfo? = n
                var d = 0
                while (p != null && d < 4) {
                    val sw = findCheckable(p)
                    if (sw != null) return sw
                    p = p.parent
                    d++
                }
            }
        }
        return null
    }

    private fun findDateRow(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        var res: AccessibilityNodeInfo? = null
        walk(root) {
            val t = it.text?.toString()?.trim()
            if (res == null && t != null &&
                (t.equals("Date", true) || t.equals("Set date", true))
            ) res = it
        }
        return res
    }

    private fun findByDesc(root: AccessibilityNodeInfo, part: String): AccessibilityNodeInfo? {
        var res: AccessibilityNodeInfo? = null
        walk(root) {
            val s = "${it.contentDescription ?: ""} ${it.text ?: ""}"
            if (res == null && s.contains(part, true)) res = it
        }
        return res
    }

    private fun findButton(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        var res: AccessibilityNodeInfo? = null
        walk(root) {
            val t = it.text?.toString()?.trim()
            if (res == null && t != null && confirmLabels.any { l -> t.equals(l, true) }) res = it
        }
        return res
    }

    private fun findDayNode(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val t = Automation.target
        val day = t.get(Calendar.DAY_OF_MONTH)
        val year = t.get(Calendar.YEAR).toString()
        val monthEn = SimpleDateFormat("MMMM", Locale.ENGLISH).format(t.time)
        val monthLoc = SimpleDateFormat("MMMM", Locale.getDefault()).format(t.time)
        val re = Regex("(^|\\D)0?$day(\\D|$)")
        val monthChanged = t.get(Calendar.MONTH) != Calendar.getInstance().get(Calendar.MONTH)

        var exact: AccessibilityNodeInfo? = null
        var textOnly: AccessibilityNodeInfo? = null
        walk(root) {
            val s = "${it.contentDescription ?: ""} ${it.text ?: ""}"
            if (exact == null && s.contains(year) &&
                (s.contains(monthEn, true) || s.contains(monthLoc, true)) &&
                re.containsMatchIn(s)
            ) exact = it
            val isEdit = it.className?.toString()?.contains("EditText") == true
            if (textOnly == null && !isEdit && it.text?.toString()?.trim() == day.toString()) textOnly = it
        }
        if (exact != null) return exact
        return if (!monthChanged || navClicks >= 1) textOnly else null
    }
}

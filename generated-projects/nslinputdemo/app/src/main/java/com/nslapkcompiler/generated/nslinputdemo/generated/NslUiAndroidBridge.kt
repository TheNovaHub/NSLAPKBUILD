package com.nslapkcompiler.generated.nslinputdemo.generated

import android.content.Context
import android.graphics.Color
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Renders every screen tree accumulated in [NslUiRegistry.roots] (built
 * by the generated `nslUi(...)` calls in this same file) into real
 * Android Views inside [container]. Call [render] once, after `main()`
 * has run and populated [NslUiRegistry].
 */
object NslUiAndroidBridge {

    fun render(context: Context, container: ViewGroup) {
        container.removeAllViews()
        if (NslUiRegistry.roots.isEmpty()) {
            container.addView(placeholder(context, "(UI bloki topilmadi)"))
            return
        }
        for (screen in NslUiRegistry.roots.flatten()) {
            container.addView(build(context, screen))
        }
    }

    private fun build(context: Context, node: NslUiNode): View {
        val props = node.properties
        val view: View = when (node.kind) {
            "SCREEN", "APP", "PANEL", "COLUMN" -> container(context, node, vertical = true)
            "ROW" -> container(context, node, vertical = false)
            "BUTTON" -> button(context, props)
            "TEXT", "LABEL" -> TextView(context).apply { text = textOf(props, "TEXT", "VALUE", "LABEL") }
            "INPUT", "TEXTFIELD", "EDITTEXT" -> EditText(context).apply {
                hint = textOf(props, "HINT", "PLACEHOLDER")
                textOf(props, "TEXT", "VALUE")?.let { setText(it) }
            }
            "CHECKBOX" -> android.widget.CheckBox(context).apply {
                text = textOf(props, "TEXT", "LABEL") ?: ""
                isChecked = truthy(props["CHECKED"])
            }
            else -> unsupported(context, node)
        }
        applySize(context, view, props)
        applyPadding(context, view, props)
        val id = (props["ID"] as? String)?.trim()
        if (!id.isNullOrEmpty()) registerUpdatable(id, view)
        return view
    }

    private fun container(context: Context, node: NslUiNode, vertical: Boolean): LinearLayout {
        val layout = LinearLayout(context).apply {
            orientation = if (vertical) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            )
        }
        for (child in node.children) layout.addView(build(context, child))
        return layout
    }

    private fun button(context: Context, props: MutableMap<String, Any?>): Button {
        val b = Button(context).apply { text = textOf(props, "TEXT", "LABEL") ?: "Button" }
        val clickTarget = (props["CLICK"] as? String)?.trim()
        val id = (props["ID"] as? String)?.trim()
        b.setOnClickListener {
            when {
                !id.isNullOrEmpty() && NslUiRegistry.onClickHandlers.containsKey(id) -> {
                    try {
                        NslUiRegistry.click(id)
                    } catch (e: Exception) {
                        Log.w("NslUiAndroidBridge", "ONCLICK '$id' failed: ${e.message}")
                    }
                }
                !clickTarget.isNullOrEmpty() -> {
                    // See the class doc comment: CLICK[FunctionName] dispatch
                    // by name is not wired in compiled apps yet.
                    Log.w(
                        "NslUiAndroidBridge",
                        "CLICK[$clickTarget] is not supported in compiled apps yet " +
                            "(only ONCLICK[\"id\"]{...} is); tap ignored.",
                    )
                }
                else -> Unit
            }
        }
        return b
    }

    private fun unsupported(context: Context, node: NslUiNode): View {
        val layout = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        layout.addView(placeholder(context, "[${node.kind}] qo'llab-quvvatlanmaydi"))
        for (child in node.children) layout.addView(build(context, child))
        return layout
    }

    private fun placeholder(context: Context, message: String): TextView = TextView(context).apply {
        text = message
        setTextColor(Color.RED)
        gravity = Gravity.START
    }

    private fun textOf(props: Map<String, Any?>, vararg names: String): String? {
        for (name in names) if (props.containsKey(name)) return nslStr(props[name])
        return null
    }

    private fun applySize(context: Context, view: View, props: Map<String, Any?>) {
        val lp = (view.layoutParams as? LinearLayout.LayoutParams)
            ?: LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        props["WIDTH"]?.let { lp.width = dimension(context, it, lp.width) }
        props["HEIGHT"]?.let { lp.height = dimension(context, it, lp.height) }
        props["MARGIN"]?.let { v -> dp(context, v)?.let { lp.setMargins(it, it, it, it) } }
        view.layoutParams = lp
    }

    private fun applyPadding(context: Context, view: View, props: Map<String, Any?>) {
        val v = props["PADDING"] ?: return
        val p = dp(context, v) ?: return
        view.setPadding(p, p, p, p)
    }

    private fun dimension(context: Context, value: Any?, fallback: Int): Int = when {
        value is String && (value.equals("MATCH", true) || value.equals("FILL", true)) -> ViewGroup.LayoutParams.MATCH_PARENT
        value is String && value.equals("WRAP", true) -> ViewGroup.LayoutParams.WRAP_CONTENT
        else -> dp(context, value) ?: fallback
    }

    private fun dp(context: Context, value: Any?): Int? {
        val n = when (value) {
            is Long -> value.toDouble()
            is Double -> value
            is String -> value.toDoubleOrNull()
            else -> null
        } ?: return null
        return (n * context.resources.displayMetrics.density).toInt()
    }

    private fun truthy(x: Any?): Boolean = when (x) {
        null -> false
        is Boolean -> x
        is Long -> x != 0L
        is Double -> x != 0.0
        is String -> x.isNotEmpty()
        is List<*> -> x.isNotEmpty()
        else -> true
    }

    private fun registerUpdatable(id: String, view: View) {
        NslUiRegistry.onUpdateHandlers[id] = { props ->
            when (view) {
                is Button -> textOf(props, "TEXT", "LABEL")?.let { view.text = it }
                is TextView -> textOf(props, "TEXT", "VALUE", "LABEL")?.let { view.text = it }
                is EditText -> textOf(props, "TEXT", "VALUE")?.let { view.setText(it) }
                is android.widget.CheckBox -> props["CHECKED"]?.let { view.isChecked = truthy(it) }
            }
            props["VISIBLE"]?.let { view.visibility = if (truthy(it)) View.VISIBLE else View.GONE }
        }
    }
}
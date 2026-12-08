package bylaev.nonce.app

import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import bylaev.nonce.core.engine.NonceGenerationConfig
import bylaev.nonce.core.engine.NonceLayoutGenerator
import bylaev.nonce.core.engine.SecureBoundedRandom
import bylaev.nonce.core.engine.SpacePolicy
import bylaev.nonce.core.model.*
import bylaev.nonce.core.ui.KeyboardSessionController
import bylaev.nonce.core.ui.KeyboardSessionResult

/** Android IME adapter; commits directly to InputConnection and never buffers text. */
class NonceInputMethodService : InputMethodService() {
    private lateinit var settings: NonceSettingsStore
    private lateinit var session: KeyboardSessionController
    private var shifted = false
    private var status: TextView? = null

    override fun onCreate() {
        super.onCreate()
        settings = NonceSettingsStore(this)
        session = newSession(if (settings.isNonceEnabled()) LayoutMode.NONCE else LayoutMode.NORMAL)
    }

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4), dp(4), dp(4), dp(4))
            setBackgroundColor(Color.LTGRAY)
        }
        status = TextView(this).apply {
            text = "Nonce Keyboard"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(Color.DKGRAY)
        }
        root.addView(status, matchWrap())
        val controls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        controls.addView(button("Normal") { setMode(LayoutMode.NORMAL) }, weighted())
        controls.addView(button("Nonce") { settings.setNonceEnabled(true); setMode(LayoutMode.NONCE) }, weighted())
        controls.addView(button("Reset") { settings.resetToNormal(); setMode(LayoutMode.NORMAL) }, weighted())
        controls.addView(button("↻") {
            if (settings.isNonceEnabled()) {
                if (session.regenerateManually() is KeyboardSessionResult.Success) render(root)
            } else status?.text = "Enable Nonce first"
        }, weighted())
        root.addView(controls, matchWrap())
        render(root)
        return root
    }

    private fun render(root: LinearLayout) {
        while (root.childCount > 2) root.removeViewAt(2)
        val layout = session.currentLayout() ?: return
        layout.rows.forEach { row ->
            val rowView = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
            row.keyIds.forEach { id ->
                val key = layout.keys.firstOrNull { it.id == id } ?: return@forEach
                val label = if (shifted) key.variants.firstOrNull { KeyModifier.SHIFT in it.modifiers }?.output ?: key.label else key.label
                rowView.addView(button(label) { handle(key.action, key.variants) },
                    LinearLayout.LayoutParams(0, dp(44), 1f).apply { setMargins(dp(1), dp(1), dp(1), dp(1)) })
            }
            root.addView(rowView, matchWrap())
        }
        status?.text = "Mode: ${layout.mode} · ${if (shifted) "Shift" else "Normal"}"
    }

    private fun handle(action: KeyAction, variants: List<KeyVariant>) {
        val connection = currentInputConnection ?: return
        when (action) {
            is KeyAction.TextInput -> {
                val output = if (shifted) variants.firstOrNull { KeyModifier.SHIFT in it.modifiers }?.output ?: action.text else action.text
                connection.commitText(output, 1)
                shifted = false
            }
            KeyAction.Space -> { connection.commitText(" ", 1); shifted = false }
            KeyAction.Backspace -> {
                val before = connection.getTextBeforeCursor(2, 0)?.toString().orEmpty()
                val count = if (before.isEmpty()) 1 else Character.charCount(before.codePointBefore(before.length))
                connection.deleteSurroundingText(count, 0)
            }
            KeyAction.Enter -> connection.commitText("\n", 1)
            KeyAction.Shift -> shifted = !shifted
            KeyAction.SwitchMode -> setMode(if (session.currentLayout()?.mode == LayoutMode.NONCE) LayoutMode.NORMAL else LayoutMode.NONCE)
            KeyAction.SwitchSymbols -> status?.text = "Symbol layer selection pending"
        }
        currentInputView?.let { if (it is LinearLayout) render(it) }
    }

    private fun setMode(mode: LayoutMode) {
        if (mode == LayoutMode.NONCE) settings.setNonceEnabled(true)
        session = newSession(mode)
        currentInputView?.let { if (it is LinearLayout) render(it) }
    }

    private fun newSession(mode: LayoutMode): KeyboardSessionController {
        val config = NonceGenerationConfig(
            enabled = settings.isNonceEnabled(),
            spacePolicy = SpacePolicy.MOVABLE_WITHIN_ALPHABETIC_ROW,
            allowManualRegeneration = true
        )
        return KeyboardSessionController(createLayout(), NonceLayoutGenerator(SecureBoundedRandom()), config).also {
            it.start(if (mode == LayoutMode.NONCE && config.enabled) mode else LayoutMode.NORMAL)
        }
    }

    private fun createLayout(): KeyboardLayout {
        val keys = mutableListOf<KeyDefinition>()
        val rows = mutableListOf<KeyboardRow>()
        fun row(id: String, kind: RowKind, defs: List<KeyDefinition>) {
            keys += defs
            rows += KeyboardRow(RowId(id), kind, defs.map { it.id })
        }
        row("numeric", RowKind.NUMERIC, ('0'..'9').map {
            KeyDefinition(KeyId("digit.$it"), it.toString(), KeyAction.TextInput(it.toString()))
        })
        val extra = listOf("?", ":", "_", "-", "/", "~", "=", "%", "#", "+", "(", ")")
        row("additional", RowKind.ADDITIONAL, extra.mapIndexed { i, s ->
            KeyDefinition(KeyId("extra.$i"), s, KeyAction.TextInput(s))
        })
        val letters = ('a'..'z').toList() + listOf('ñ', 'á', 'é', 'í', 'ó', 'ú')
        val alpha = letters.map { ch ->
            val s = ch.toString()
            KeyDefinition(KeyId("letter.$s"), s, KeyAction.TextInput(s),
                listOf(KeyVariant(setOf(KeyModifier.SHIFT), s.uppercase())))
        } + KeyDefinition(KeyId("space"), "Space", KeyAction.Space)
        row("alphabetic", RowKind.ALPHABETIC, alpha)
        row("controls", RowKind.CONTROL, listOf(
            KeyDefinition(KeyId("shift"), "⇧", KeyAction.Shift),
            KeyDefinition(KeyId("symbols"), "?123", KeyAction.SwitchSymbols),
            KeyDefinition(KeyId("backspace"), "⌫", KeyAction.Backspace),
            KeyDefinition(KeyId("enter"), "↵", KeyAction.Enter)
        ))
        return KeyboardLayout("nonce.android.ime.es", 1, LayoutMode.NORMAL, keys, rows)
    }

    private fun button(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        textSize = 11f
        setAllCaps(false)
        setPadding(dp(1), 0, dp(1), 0)
        setOnClickListener { action() }
    }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun matchWrap() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    private fun weighted() = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
}

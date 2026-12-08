package bylaev.nonce.app

import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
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
import java.util.Locale

/** Direct InputConnection adapter: no typed-text buffer, history, suggestions or logs. */
class NonceInputMethodService : InputMethodService() {
    private lateinit var settings: NonceSettingsStore
    private lateinit var session: KeyboardSessionController
    private var keyboardRoot: LinearLayout? = null
    private var shifted = false
    private var symbolsMode = false
    private var status: TextView? = null
    private var activeMode: LayoutMode = LayoutMode.NORMAL

    override fun onCreate() {
        super.onCreate()
        settings = NonceSettingsStore(this)
        activeMode = if (settings.isNonceEnabled()) LayoutMode.NONCE else LayoutMode.NORMAL
        session = newSession(activeMode)
    }

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4), dp(4), dp(4), dp(4))
            setBackgroundColor(Color.LTGRAY)
        }
        keyboardRoot = root
        status = TextView(this).apply {
            text = "Nonce Keyboard"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(Color.DKGRAY)
            contentDescription = "Nonce Keyboard status"
        }
        root.addView(status, matchWrap())

        val controls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        controls.addView(button("Normal") { setMode(LayoutMode.NORMAL) }, weighted())
        controls.addView(button("Nonce") { setMode(LayoutMode.NONCE) }, weighted())
        controls.addView(button("Reset") { settings.resetToNormal(); setMode(LayoutMode.NORMAL) }, weighted())
        controls.addView(button("↻") {
            when (val result = session.regenerateManually()) {
                is KeyboardSessionResult.Success -> renderKeyboard()
                is KeyboardSessionResult.Failure -> status?.text = "Manual regeneration unavailable"
            }
        }, weighted())
        root.addView(controls, matchWrap())
        renderKeyboard()
        return root
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        refreshModeFromSettings()
        shifted = false
        symbolsMode = false
        // Android calls this when the IME view is about to become visible.
        // Refresh after the input view is attached to the IME window.
        renderKeyboard()
        keyboardRoot?.requestLayout()
        keyboardRoot?.invalidate()
    }

    override fun onWindowShown() {
        super.onWindowShown()
        // Some device IME implementations recreate/show the window separately
        // from input startup. Re-read preferences before rendering.
        refreshModeFromSettings()
        renderKeyboard()
        keyboardRoot?.requestLayout()
        keyboardRoot?.invalidate()
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        refreshModeFromSettings()
        shifted = false
        symbolsMode = false
        // No editor text is read here. Sensitive fields use the same direct path;
        // the service does not retain or log their contents.
        renderKeyboard()
    }

    private fun renderKeyboard() {
        val root = keyboardRoot ?: return
        while (root.childCount > 2) root.removeViewAt(2)
        val layout = session.currentLayout() ?: return
        val visibleRows = if (symbolsMode) {
            layout.rows.filter { it.kind == RowKind.SYMBOLS || it.kind == RowKind.CONTROL }
        } else {
            layout.rows.filter { it.kind != RowKind.SYMBOLS }
        }

        visibleRows.forEach { row ->
            val rowView = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            row.keyIds.forEach keyLoop@{ id ->
                val key = layout.keys.firstOrNull { it.id == id } ?: return@keyLoop
                val shiftedOutput = key.variants.firstOrNull { KeyModifier.SHIFT in it.modifiers }?.output
                val label = if (shifted && shiftedOutput != null) shiftedOutput else key.label
                rowView.addView(
                    button(label) { handle(key.action, key.variants) },
                    LinearLayout.LayoutParams(0, dp(44), 1f).apply {
                        setMargins(dp(1), dp(1), dp(1), dp(1))
                    }
                )
            }
            root.addView(rowView, matchWrap())
        }
        val mode = layout.mode.name
        val field = if (currentInputEditorInfo?.inputType?.and(EditorInfo.TYPE_MASK_CLASS) == EditorInfo.TYPE_CLASS_TEXT) {
            "Text field"
        } else "Input field"
        val state = if (symbolsMode) "Symbols" else if (shifted) "Shift" else "Letters"
        status?.text = field + " · " + mode + " · " + state
    }

    private fun handle(action: KeyAction, variants: List<KeyVariant>) {
        val connection = currentInputConnection ?: return
        when (action) {
            is KeyAction.TextInput -> {
                val output = if (shifted) {
                    variants.firstOrNull { KeyModifier.SHIFT in it.modifiers }?.output ?: action.text
                } else action.text
                connection.commitText(output, 1)
                shifted = false
            }
            KeyAction.Space -> {
                connection.commitText(" ", 1)
                shifted = false
            }
            KeyAction.Backspace -> {
                // Delegate deletion to the target editor. Do not read selected or
                // surrounding text (which could contain passwords or other secrets).
                connection.sendKeyEvent(android.view.KeyEvent(
                    android.view.KeyEvent.ACTION_DOWN,
                    android.view.KeyEvent.KEYCODE_DEL
                ))
                connection.sendKeyEvent(android.view.KeyEvent(
                    android.view.KeyEvent.ACTION_UP,
                    android.view.KeyEvent.KEYCODE_DEL
                ))
            }
            KeyAction.Enter -> performEnterAction(connection)
            KeyAction.Shift -> shifted = !shifted
            KeyAction.SwitchMode -> {
                setMode(if (session.currentLayout()?.mode == LayoutMode.NONCE) LayoutMode.NORMAL else LayoutMode.NONCE)
            }
            KeyAction.SwitchSymbols -> {
                symbolsMode = !symbolsMode
                shifted = false
            }
        }
        renderKeyboard()
    }

    private fun performEnterAction(connection: android.view.inputmethod.InputConnection) {
        val options = currentInputEditorInfo?.imeOptions ?: EditorInfo.IME_ACTION_UNSPECIFIED
        val action = options and EditorInfo.IME_MASK_ACTION
        val suppressAction = options and EditorInfo.IME_FLAG_NO_ENTER_ACTION != 0
        if (!suppressAction) {
            when (action) {
                EditorInfo.IME_ACTION_GO,
                EditorInfo.IME_ACTION_SEARCH,
                EditorInfo.IME_ACTION_SEND,
                EditorInfo.IME_ACTION_NEXT,
                EditorInfo.IME_ACTION_DONE,
                EditorInfo.IME_ACTION_PREVIOUS -> {
                    connection.performEditorAction(action)
                    return
                }
            }
        }
        connection.commitText("\n", 1)
    }

    private fun refreshModeFromSettings() {
        val requestedMode = if (settings.isNonceEnabled()) LayoutMode.NONCE else LayoutMode.NORMAL
        if (requestedMode != activeMode) {
            activeMode = requestedMode
            session = newSession(requestedMode)
            shifted = false
            symbolsMode = false
        }
    }

    private fun setMode(mode: LayoutMode) {
        settings.setNonceEnabled(mode == LayoutMode.NONCE)
        activeMode = mode
        session = newSession(mode)
        shifted = false
        symbolsMode = false
        renderKeyboard()
    }

    private fun newSession(mode: LayoutMode): KeyboardSessionController {
        val config = NonceGenerationConfig(
            enabled = settings.isNonceEnabled(),
            spacePolicy = SpacePolicy.MOVABLE_WITHIN_ALPHABETIC_ROW,
            allowManualRegeneration = true
        )
        return KeyboardSessionController(
            createLayout(),
            NonceLayoutGenerator(SecureBoundedRandom()),
            config
        ).also {
            it.start(if (mode == LayoutMode.NONCE && config.enabled) mode else LayoutMode.NORMAL)
        }
    }

    private fun createLayout(): KeyboardLayout {
        val keys = mutableListOf<KeyDefinition>()
        val rows = mutableListOf<KeyboardRow>()

        fun addRow(id: String, kind: RowKind, definitions: List<KeyDefinition>) {
            keys += definitions
            rows += KeyboardRow(RowId(id), kind, definitions.map { it.id })
        }

        addRow("numeric", RowKind.NUMERIC, ('0'..'9').map {
            KeyDefinition(KeyId("digit.$it"), it.toString(), KeyAction.TextInput(it.toString()))
        })
        val additional = listOf("?", ":", "_", "-", "/", "~", "=", "%", "#", "+", "(", ")")
        addRow("additional", RowKind.ADDITIONAL, additional.mapIndexed { index, symbol ->
            KeyDefinition(KeyId("extra.$index"), symbol, KeyAction.TextInput(symbol))
        })

        val letters = ('a'..'z').toList() + listOf('ñ', 'á', 'é', 'í', 'ó', 'ú')
        val alphabetic = letters.map { character ->
            val value = character.toString()
            KeyDefinition(
                KeyId("letter.$value"),
                value,
                KeyAction.TextInput(value),
                listOf(KeyVariant(setOf(KeyModifier.SHIFT), value.uppercase(Locale.ROOT)))
            )
        } + KeyDefinition(KeyId("space"), "Space", KeyAction.Space)
        addRow("alphabetic", RowKind.ALPHABETIC, alphabetic)

        val symbolValues = listOf("!", "@", "$", "&", "*", "'", "\"", ";", ",", ".", "<", ">",
            "[", "]", "{", "}", "\\", "|", "^")
        symbolValues.chunked(10).forEachIndexed { index, values ->
            addRow("symbols.$index", RowKind.SYMBOLS, values.mapIndexed { symbolIndex, symbol ->
                val keyIndex = index * 10 + symbolIndex
                KeyDefinition(KeyId("symbol.$keyIndex"), symbol, KeyAction.TextInput(symbol))
            })
        }

        addRow("controls", RowKind.CONTROL, listOf(
            KeyDefinition(KeyId("shift"), "⇧", KeyAction.Shift),
            KeyDefinition(KeyId("symbols"), if (symbolsMode) "ABC" else "?123", KeyAction.SwitchSymbols),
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
        contentDescription = label
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )
    private fun weighted() = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
}

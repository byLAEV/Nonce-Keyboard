package bylaev.nonce.app

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import bylaev.nonce.core.engine.NonceGenerationConfig
import bylaev.nonce.core.engine.NonceLayoutGenerator
import bylaev.nonce.core.engine.SecureBoundedRandom
import bylaev.nonce.core.engine.SpacePolicy
import bylaev.nonce.core.model.KeyAction
import bylaev.nonce.core.model.KeyDefinition
import bylaev.nonce.core.model.KeyId
import bylaev.nonce.core.model.KeyModifier
import bylaev.nonce.core.model.KeyVariant
import bylaev.nonce.core.model.KeyboardLayout
import bylaev.nonce.core.model.KeyboardRow
import bylaev.nonce.core.model.LayoutMode
import bylaev.nonce.core.model.RowId
import bylaev.nonce.core.model.RowKind
import bylaev.nonce.core.ui.KeyboardRenderer
import bylaev.nonce.core.ui.KeyboardSessionController
import bylaev.nonce.core.ui.KeyboardSessionResult

/**
 * Minimal visual sandbox. It demonstrates native rendering and semantic
 * key dispatch only; it is not an Android IME and does not insert or retain text.
 */
class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var keyboardHost: LinearLayout
    private lateinit var session: KeyboardSessionController
    private lateinit var settingsStore: NonceSettingsStore

    private val config = NonceGenerationConfig(
        enabled = true,
        spacePolicy = SpacePolicy.MOVABLE_WITHIN_ALPHABETIC_ROW,
        allowManualRegeneration = true
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        settingsStore = NonceSettingsStore(this)
        session = lastNonConfigurationInstance as? KeyboardSessionController
            ?: createSession(if (settingsStore.isNonceEnabled()) LayoutMode.NONCE else LayoutMode.NORMAL)
        buildScreen()
        renderKeyboard()
    }

    /** Preserve the active keyboard session across Activity configuration changes. */
    override fun onRetainNonConfigurationInstance(): Any = session

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(6), dp(6), dp(6), dp(6))
            setBackgroundColor(Color.WHITE)
        }

        root.addView(TextView(this).apply {
            text = "Nonce Keyboard · Prototype"
            textSize = 18f
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(8))
        }, matchWrap())

        status = TextView(this).apply {
            textSize = 13f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, dp(8))
        }
        root.addView(status, matchWrap())

        val controls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        controls.addView(makeButton("NORMAL") { switchMode(LayoutMode.NORMAL) }, weighted())
        controls.addView(makeButton("Nonce ON/OFF") {
            val enable = !settingsStore.isNonceEnabled()
            settingsStore.setNonceEnabled(enable)
            switchMode(if (enable) LayoutMode.NONCE else LayoutMode.NORMAL)
        }, weighted())
        controls.addView(makeButton("Regenerate") {
            when (val result = session.regenerateManually()) {
                is KeyboardSessionResult.Success -> renderKeyboard("Nonce layout regenerated")
                is KeyboardSessionResult.Failure -> status.text = "Regeneration blocked: ${result.error}"
            }
        }, weighted())
        controls.addView(makeButton("Reset") {
            settingsStore.resetToNormal()
            switchMode(LayoutMode.NORMAL)
            renderKeyboard("Local settings reset")
        }, weighted())
        root.addView(controls, matchWrap())

        keyboardHost = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(10), 0, 0)
        }
        root.addView(keyboardHost, matchWrap())
        setContentView(root)
    }

    private fun renderKeyboard(message: String? = null) {
        val layout = session.currentLayout() ?: return
        val model = KeyboardRenderer.render(layout)
        keyboardHost.removeAllViews()
        status.text = message ?: "Mode: ${model.mode} · Visual test only"

        model.rows.forEach { row ->
            val chunkSize = when (row.kind) {
                RowKind.NUMERIC -> 5
                RowKind.ADDITIONAL -> 6
                RowKind.ALPHABETIC -> 10
                RowKind.CONTROL -> 4
                RowKind.SYMBOLS -> 6
            }
            row.keys.chunked(chunkSize).forEach { chunk ->
                val rowView = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER
                }
                chunk.forEach { key ->
                    val button = makeButton(key.label) {
                        when (key.action) {
                            KeyAction.SwitchMode -> switchMode(
                                if (session.currentLayout()?.mode == LayoutMode.NONCE) LayoutMode.NORMAL else LayoutMode.NONCE
                            )
                            else -> status.text = semanticDescription(key.action)
                        }
                    }
                    button.contentDescription = key.accessibilityLabel
                    rowView.addView(button, LinearLayout.LayoutParams(0, dp(44), key.widthWeight.toFloat()).apply {
                        setMargins(dp(1), dp(1), dp(1), dp(1))
                    })
                }
                keyboardHost.addView(rowView, matchWrap())
            }
        }
    }

    private fun switchMode(mode: LayoutMode) {
        if (mode == LayoutMode.NONCE && !settingsStore.isNonceEnabled()) {
            status.text = "Nonce is disabled in local settings"
            return
        }
        session.endSession()
        session = createSession(mode)
        renderKeyboard()
    }

    private fun createSession(mode: LayoutMode): KeyboardSessionController {
        val sessionConfig = config.copy(enabled = settingsStore.isNonceEnabled())
        return KeyboardSessionController(
            normalLayout = createDemoLayout(),
            generator = NonceLayoutGenerator(SecureBoundedRandom()),
            config = sessionConfig
        ).also { controller ->
            when (val result = controller.start(mode)) {
                is KeyboardSessionResult.Success -> Unit
                is KeyboardSessionResult.Failure -> {
                    settingsStore.resetToNormal()
                    controller.start(LayoutMode.NORMAL)
                }
            }
        }
    }

    private fun semanticDescription(action: KeyAction): String = when (action) {
        is KeyAction.TextInput -> "Text key action (not inserted in this prototype)"
        KeyAction.Space -> "Space action (not inserted in this prototype)"
        KeyAction.Backspace -> "Backspace action (no text field in this prototype)"
        KeyAction.Enter -> "Enter action (no text field in this prototype)"
        KeyAction.Shift -> "Shift action"
        KeyAction.SwitchMode -> "Mode switch"
        KeyAction.SwitchSymbols -> "Symbol row action"
    }

    private fun makeButton(label: String, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            textSize = 12f
            setAllCaps(false)
            setPadding(dp(2), 0, dp(2), 0)
            setOnClickListener { action() }
        }

    private fun createDemoLayout(): KeyboardLayout {
        val keys = mutableListOf<KeyDefinition>()
        val rows = mutableListOf<KeyboardRow>()

        fun addRow(id: String, kind: RowKind, definitions: List<KeyDefinition>) {
            keys += definitions
            rows += KeyboardRow(RowId(id), kind, definitions.map { it.id })
        }

        addRow("numeric", RowKind.NUMERIC, ('0'..'9').map { digit ->
            KeyDefinition(KeyId("digit.$digit"), digit.toString(), KeyAction.TextInput(digit.toString()))
        })
        val additionalSymbols = listOf("?", ":", "_", "-", "/", "~", "=", "%", "#", "+", "(", ")")
        addRow("additional", RowKind.ADDITIONAL, additionalSymbols.mapIndexed { i, symbol ->
            KeyDefinition(KeyId("symbol.extra.$i"), symbol, KeyAction.TextInput(symbol))
        })

        val baseLetters = ('a'..'z').toList() + listOf('ñ', 'á', 'é', 'í', 'ó', 'ú')
        val letters = baseLetters.map { letter ->
            val lower = letter.toString()
            KeyDefinition(
                KeyId("letter.$lower"),
                lower,
                KeyAction.TextInput(lower),
                listOf(KeyVariant(setOf(KeyModifier.SHIFT), lower.uppercase()))
            )
        }
        addRow("alphabetic", RowKind.ALPHABETIC, letters + KeyDefinition(KeyId("space"), "Space", KeyAction.Space))

        addRow("controls", RowKind.CONTROL, listOf(
            KeyDefinition(KeyId("shift"), "Shift", KeyAction.Shift),
            KeyDefinition(KeyId("symbols"), "?123", KeyAction.SwitchSymbols),
            KeyDefinition(KeyId("backspace"), "⌫", KeyAction.Backspace),
            KeyDefinition(KeyId("enter"), "↵", KeyAction.Enter)
        ))

        return KeyboardLayout(
            id = "prototype.qwerty.es",
            schemaVersion = 1,
            mode = LayoutMode.NORMAL,
            keys = keys,
            rows = rows
        )
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
    private fun matchWrap() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    private fun weighted() = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
}

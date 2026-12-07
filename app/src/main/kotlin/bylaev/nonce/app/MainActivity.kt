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

    private val config = NonceGenerationConfig(
        enabled = true,
        spacePolicy = SpacePolicy.MOVABLE_WITHIN_ALPHABETIC_ROW,
        allowManualRegeneration = true
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        session = KeyboardSessionController(
            normalLayout = createDemoLayout(),
            generator = NonceLayoutGenerator(SecureBoundedRandom()),
            config = config
        )
        session.start(LayoutMode.NORMAL)
        buildScreen()
        renderKeyboard()
    }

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
        controls.addView(makeButton("NONCE") { switchMode(LayoutMode.NONCE) }, weighted())
        controls.addView(makeButton("Regenerate") {
            when (val result = session.regenerateManually()) {
                is KeyboardSessionResult.Success -> renderKeyboard("Nonce layout regenerated")
                is KeyboardSessionResult.Failure -> status.text = "Regeneration blocked: ${result.error}"
            }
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
            // Wrap long logical rows into compact visual lines without changing
            // the row's key order, IDs or semantic actions in the core model.
            val visualChunks = if (row.kind == RowKind.ALPHABETIC) row.keys.chunked(9)
                else listOf(row.keys)

            visualChunks.forEach { chunk ->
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
        when (val result = session.changeMode(mode)) {
            is KeyboardSessionResult.Success -> renderKeyboard()
            is KeyboardSessionResult.Failure -> status.text = "Mode change blocked: ${result.error}"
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
        addRow("additional", RowKind.ADDITIONAL, listOf("!", "@", "#", "$", "%", "&", "*", "(", ")").mapIndexed { i, symbol ->
            KeyDefinition(KeyId("symbol.extra.$i"), symbol, KeyAction.TextInput(symbol))
        })

        val letters = ('a'..'z').map { letter ->
            KeyDefinition(
                KeyId("letter.$letter"),
                letter.toString(),
                KeyAction.TextInput(letter.toString()),
                listOf(KeyVariant(setOf(KeyModifier.SHIFT), letter.uppercase()))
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

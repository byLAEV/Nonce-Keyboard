package bylaev.nonce.app

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView

/** Preferences screen opened by Android from the installed input-method settings. */
class ImeSettingsActivity : Activity() {
    private lateinit var settings: NonceSettingsStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        settings = NonceSettingsStore(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP
            setPadding(dp(24), dp(24), dp(24), dp(24))
        }

        root.addView(TextView(this).apply {
            text = "Nonce Keyboard"
            textSize = 24f
        }, match())

        root.addView(TextView(this).apply {
            text = "Configuración del teclado"
            textSize = 16f
            setPadding(0, dp(16), 0, dp(16))
        }, match())

        root.addView(Switch(this).apply {
            text = "Activar distribución Nonce"
            textSize = 16f
            isChecked = settings.isNonceEnabled()
            setOnCheckedChangeListener { _, checked ->
                settings.setNonceEnabled(checked)
            }
        }, match())

        root.addView(TextView(this).apply {
            text = "La selección de Nonce Keyboard como teclado actual se realiza desde los ajustes de Android o el selector de teclados. Esta opción solo elige el modo de distribución."
            textSize = 14f
            setPadding(0, dp(20), 0, 0)
        }, match())

        setContentView(root)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun match() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )
}
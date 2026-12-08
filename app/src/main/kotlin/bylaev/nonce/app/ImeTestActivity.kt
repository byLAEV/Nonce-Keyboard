package bylaev.nonce.app

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

/** Emulator-only manual smoke-test target that requests the system IME. */
class ImeTestActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }
        root.addView(TextView(this).apply {
            text = "Nonce IME remote smoke test"
            textSize = 20f
            gravity = Gravity.CENTER
        })
        val editor = EditText(this).apply {
            contentDescription = "IME_TEST_EDITOR"
            hint = "Tap or type here"
            inputType = android.text.InputType.TYPE_CLASS_TEXT
            isSingleLine = true
            requestFocus()
        }
        root.addView(editor, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))
        setContentView(root)
        editor.post {
            editor.requestFocus()
            (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
                .showSoftInput(editor, InputMethodManager.SHOW_IMPLICIT)
        }
    }
}
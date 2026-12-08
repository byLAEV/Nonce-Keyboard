package bylaev.nonce.core.ui

import bylaev.nonce.core.model.KeyAction
import bylaev.nonce.core.model.KeyId

/**
 * Translates a key identifier resolved by the active session into a typed
 * semantic input event. The adapter never receives or stores accumulated text.
 */
sealed interface KeyboardInputEvent {
    data class InsertText(val text: String) : KeyboardInputEvent
    data object InsertSpace : KeyboardInputEvent
    data object DeleteBackward : KeyboardInputEvent
    data object Submit : KeyboardInputEvent
    data object ToggleShift : KeyboardInputEvent
    data object ToggleMode : KeyboardInputEvent
    data object ToggleSymbols : KeyboardInputEvent
}

fun interface KeyboardInputSink {
    fun onInput(event: KeyboardInputEvent)
}

class SemanticInputAdapter(
    private val session: KeyboardSessionController,
    private val sink: KeyboardInputSink
) {
    /** Returns false for unknown/inactive key IDs; dispatches one event otherwise. */
    fun dispatch(keyId: KeyId): Boolean {
        val action = session.actionFor(keyId) ?: return false
        val event = when (action) {
            is KeyAction.TextInput -> KeyboardInputEvent.InsertText(action.text)
            KeyAction.Space -> KeyboardInputEvent.InsertSpace
            KeyAction.Backspace -> KeyboardInputEvent.DeleteBackward
            KeyAction.Enter -> KeyboardInputEvent.Submit
            KeyAction.Shift -> KeyboardInputEvent.ToggleShift
            KeyAction.SwitchMode -> KeyboardInputEvent.ToggleMode
            KeyAction.SwitchSymbols -> KeyboardInputEvent.ToggleSymbols
        }
        sink.onInput(event)
        return true
    }
}

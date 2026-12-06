package bylaev.nonce.core.engine

import bylaev.nonce.core.model.*

/** Reference layouts for Stage 3 tests. These are fixtures, not the production generator. */
object NonceLayoutFixtures {
    val frequentSymbols = listOf("?", ":", "_", "-", "/", "~", "=", "%", "#", "+", "(", ")")

    private fun textKey(id: String, text: String) =
        KeyDefinition(KeyId(id), text, KeyAction.TextInput(text))

    fun conventional(): KeyboardLayout {
        val letters = "qwertyuiopasdfghjklñzxcvbnm".map { textKey("letter.$it", it.toString()) }
        val digits = ('0'..'9').map { textKey("digit.$it", it.toString()) }
        val symbols = frequentSymbols.map { symbol -> textKey("symbol." + symbol.codePointAt(0).toString(16), symbol) }
        val space = KeyDefinition(KeyId("control.space"), "Space", KeyAction.Space)
        val backspace = KeyDefinition(KeyId("control.backspace"), "Backspace", KeyAction.Backspace)
        val enter = KeyDefinition(KeyId("control.enter"), "Enter", KeyAction.Enter)
        val extras = listOf(
            KeyDefinition(KeyId("control.shift"), "Shift", KeyAction.Shift),
            KeyDefinition(KeyId("control.mode"), "Mode", KeyAction.SwitchMode),
            KeyDefinition(KeyId("control.symbols"), "Symbols", KeyAction.SwitchSymbols)
        )
        val keys = letters + digits + symbols + listOf(space, backspace, enter) + extras
        val alphabetic = (letters.take(10) + space + letters.drop(10)).map { it.id }
        return KeyboardLayout(
            id = "fixture.conventional", schemaVersion = 1, mode = LayoutMode.NORMAL,
            keys = keys,
            rows = listOf(
                KeyboardRow(RowId("row.numeric"), RowKind.NUMERIC, digits.map { it.id }),
                KeyboardRow(RowId("row.additional-symbols"), RowKind.ADDITIONAL, symbols.map { it.id }),
                KeyboardRow(RowId("row.alphabetic"), RowKind.ALPHABETIC, alphabetic),
                KeyboardRow(RowId("row.control"), RowKind.CONTROL, listOf(backspace.id, enter.id) + extras.map { it.id })
            )
        )
    }

    fun nonceLettersReordered(): KeyboardLayout {
        val normal = conventional()
        val row = normal.rows.single { it.kind == RowKind.ALPHABETIC }
        val letters = row.keyIds.filter { id ->
            normal.keys.single { it.id == id }.action is KeyAction.TextInput
        }.reversed()
        var index = 0
        val order = row.keyIds.map { id ->
            if (id == KeyId("control.space")) id else letters[index++]
        }
        return normal.copy(
            id = "fixture.nonce.letters-reordered", mode = LayoutMode.NONCE,
            rows = normal.rows.map { if (it.id == row.id) it.copy(keyIds = order) else it }
        )
    }

    fun nonceSpaceMoved(): KeyboardLayout {
        val normal = conventional()
        val row = normal.rows.single { it.kind == RowKind.ALPHABETIC }
        val letters = row.keyIds.filterNot { it == KeyId("control.space") }
        val order = letters.take(5) + KeyId("control.space") + letters.drop(5)
        return normal.copy(
            id = "fixture.nonce.space-moved", mode = LayoutMode.NONCE,
            rows = normal.rows.map { if (it.id == row.id) it.copy(keyIds = order) else it }
        )
    }

    fun duplicatePlacement(): KeyboardLayout {
        val layout = conventional()
        val row = layout.rows.single { it.kind == RowKind.ALPHABETIC }
        return layout.copy(rows = layout.rows.map {
            if (it.id == row.id) it.copy(keyIds = it.keyIds + it.keyIds.first()) else it
        })
    }

    fun missingDigit(): KeyboardLayout {
        val layout = conventional()
        val id = KeyId("digit.4")
        return layout.copy(
            keys = layout.keys.filterNot { it.id == id },
            rows = layout.rows.map { row ->
                if (row.kind == RowKind.NUMERIC) row.copy(keyIds = row.keyIds.filterNot { it == id }) else row
            }
        )
    }

    fun nonDigitInNumericRow(): KeyboardLayout {
        val layout = conventional()
        val numeric = layout.rows.single { it.kind == RowKind.NUMERIC }
        val alphabetic = layout.rows.single { it.kind == RowKind.ALPHABETIC }
        val letter = KeyId("letter.q")
        return layout.copy(rows = layout.rows.map { row ->
            when (row.id) {
                numeric.id -> row.copy(keyIds = row.keyIds + letter)
                alphabetic.id -> row.copy(keyIds = row.keyIds.filterNot { it == letter })
                else -> row
            }
        })
    }

    fun spaceOutsideAlphabeticRow(): KeyboardLayout {
        val layout = conventional()
        return layout.copy(rows = layout.rows.map { row ->
            when (row.kind) {
                RowKind.ALPHABETIC -> row.copy(keyIds = row.keyIds.filterNot { it == KeyId("control.space") })
                RowKind.CONTROL -> row.copy(keyIds = row.keyIds + KeyId("control.space"))
                else -> row
            }
        })
    }

    fun missingEnter(): KeyboardLayout {
        val layout = conventional()
        return layout.copy(
            keys = layout.keys.filterNot { it.action == KeyAction.Enter },
            rows = layout.rows.map { row ->
                if (row.kind == RowKind.CONTROL) row.copy(keyIds = row.keyIds.filterNot { it == KeyId("control.enter") }) else row
            }
        )
    }

    fun duplicateSpaceAction(): KeyboardLayout {
        val layout = conventional()
        val duplicate = KeyDefinition(KeyId("control.space.copy"), "Space copy", KeyAction.Space)
        return layout.copy(
            keys = layout.keys + duplicate,
            rows = layout.rows.map { row ->
                if (row.kind == RowKind.CONTROL) row.copy(keyIds = row.keyIds + duplicate.id) else row
            }
        )
    }
}

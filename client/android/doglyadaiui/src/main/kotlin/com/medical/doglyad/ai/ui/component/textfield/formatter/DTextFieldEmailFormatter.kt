package com.medical.doglyad.ai.ui

class DTextFieldEmailFormatter constructor() : DTextFieldFormatterInterface {
    override fun format(
        currentValue: String,
        proposedValue: String,
    ): String = buildString {
        var isAtSignPresent = false
        for (character in proposedValue) {
            when {
                character == '@' && !isAtSignPresent -> {
                    append(
                        character,
                    )
                    isAtSignPresent = true
                }
                isAtSignPresent ->
                    if (character in domainCharacters)
                        append(
                            character,
                        )
                character in localPartCharacters ->
                    append(
                        character,
                    )
            }
        }
    }

    private companion object {
        private const val localPartCharacters =
            "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789.!#$%&'*+-/=?^_`{|}~"
        private const val domainCharacters =
            "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789.-"
    }
}

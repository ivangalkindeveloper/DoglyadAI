package com.medical.doglyad.ai.neuralmodel

class DNeuralModelError
private constructor(
    val code: Code,
) :
    Exception(
        code.name,
    ) {
    enum class Code {
        unavailable,
        proposalPromptUnavailable,
    }

    companion object {
        val unavailable: DNeuralModelError
            get() =
                DNeuralModelError(
                    Code.unavailable,
                )

        val proposalPromptUnavailable: DNeuralModelError
            get() =
                DNeuralModelError(
                    Code.proposalPromptUnavailable,
                )
    }
}

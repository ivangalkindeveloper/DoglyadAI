package com.medical.doglyad.ai.neuralmodel

fun DNeuralDictationUnit.Companion.fromWord(
    word: String,
    localization: DNeuralUltrasoundDictationLocalization,
): DNeuralDictationUnit? =
    DNeuralDictationUnit.entries.firstOrNull {
        val key =
            when (it) {
                DNeuralDictationUnit.millimeter ->
                    DNeuralUltrasoundDictationLocalizationKey.unitMillimeter
                DNeuralDictationUnit.centimeter ->
                    DNeuralUltrasoundDictationLocalizationKey.unitCentimeter
                DNeuralDictationUnit.meter -> DNeuralUltrasoundDictationLocalizationKey.unitMeter
                DNeuralDictationUnit.gram -> DNeuralUltrasoundDictationLocalizationKey.unitGram
                DNeuralDictationUnit.kilogram ->
                    DNeuralUltrasoundDictationLocalizationKey.unitKilogram
                DNeuralDictationUnit.milliliter ->
                    DNeuralUltrasoundDictationLocalizationKey.unitMilliliter
                DNeuralDictationUnit.liter -> DNeuralUltrasoundDictationLocalizationKey.unitLiter
                DNeuralDictationUnit.percent ->
                    DNeuralUltrasoundDictationLocalizationKey.unitPercent
            }
        localization.matches(
            key,
            word,
        )
    }

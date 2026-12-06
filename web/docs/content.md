# Содержимое и источники лендинга

## Магазины

В `web/src/config.js` используются адреса из `backend/main/config/production/application.json`. Это конфигурационные адреса, их публикация в магазинах не подтверждена проверками сайта. Для замены нужны три полные HTTPS-ссылки, включая ссылки с редиректом, если они используются.

```js
export const storeLinks = {
  apple: "https://apps.apple.com/app/id6794941559",
  google: "https://play.google.com/store/apps/details?id=com.medical.doglyad.ai",
  rustore: "https://www.rustore.ru/catalog/app/com.medical.doglyad.ai",
};
```

Все три магазина используют один компонент: одинаковые радиусы, фон, отступы и типографику. Первая и последняя секции используют общие стили кнопок, включая состояния наведения и нажатия. При наведении меняется заливка без цветной обводки; прозрачный контур сохраняет прежние размеры. Значки занимают фиксированную колонку, поэтому длина названия не меняет левый отступ и расстояние до текста. Знак Apple остаётся белым и извлечён из официального SVG-бейджа. Цветной Google Play взят из [Wikimedia Commons](https://commons.wikimedia.org/wiki/File:Google_Play_2022_icon.svg). Сине-белый RuStore извлечён из [официального двухцветного бейджа](https://www.rustore.ru/help/icons/logo-color-dark.svg). Фирменные цвета магазинов сохранены по запросу пользователя. Все три SVG находятся в `web/assets/stores/`, внешние запросы для показа кнопок не нужны.

## Юридические документы

«Политика конфиденциальности» и «Условия использования» открываются в нативном `dialog`. Тексты входят в `web/src/data/legal-content.js` и готовы до открытия окна. `DOMParser` выбирает нужную языковую версию, содержимое вставляется непосредственно в диалог. Вложенный iframe и дополнительная загрузка страницы при открытии не используются. Ссылки между документами переключают содержимое этого же окна. Крестик, Escape и нажатие вне окна закрывают диалог. Документ прокручивается независимо от лендинга. После закрытия сохраняются позиция страницы и фокус кнопки.

Файлы в `web/legal/` и тексты в `web/src/data/legal-content.js` точно соответствуют `docs/legal/`, включая даты редакций и обе языковые версии. При отображении диалога название приложения в текстовых узлах приводится к «Догляд AI» или «Doglyad AI». Адреса ссылок и исходные документы сохраняются. После изменения исходных документов обновите копию:

```sh
npm --prefix web run sync-assets
```

Этот же скрипт обновляет favicon и данные тарифов. Тест проверяет совпадение юридических файлов с оригиналами. Для статической публикации достаточно содержимого `web/`.

## Цены

Две карточки Base и Pro используют рублёвые цены из `backend/main/config/production/billing.json`, лимиты и доступность функций из `application.json`, модели из `ultrasound_examination_neural_models.json`. Долларовые цены взяты из итоговой таблицы расчёта от 2026-11-15 в `secrets/pricing/subscription_pricing_calculator.md`: Base — $2 / $5 / $28 / $54, Pro — $3 / $10 / $57 / $108 за неделю, месяц, полгода и год соответственно. Только эти публичные суммы сохранены в `usdAmountsMinor` в `web/scripts/sync-assets.mjs`; исходный документ не входит в сайт и не нужен для его сборки или проверки.

`web/scripts/sync-assets.mjs` сохраняет обе валюты и нужные публичные поля в `web/src/data/pricing-data.js`. RU показывает RUB, EN — USD. Переключение языка сохраняет выбранный период. Проверки сверяют RUB с конфигурацией и проверяют все восемь сумм USD.

Раздел «Цены» расположен после единой секции бенефитов, перед возможностями. Ссылки верхнего бара и индикаторы страниц следуют тому же порядку.

По умолчанию выбрана неделя: Base — 149 ₽ / $2 и до 15 генераций в день, Pro — 249 ₽ / $3 и до 40 генераций. Переключатель показывает полную стоимость за неделю, месяц, полгода или год. Годовой платёж не делится на месяцы. Окончательная цена зависит от магазина и региона и отображается в приложении. Кнопки «Оформить Base» и «Оформить Pro» ведут к скачиванию приложения, где оформляется подписка. На узком экране карточки листаются горизонтально.

Карточка Pro повторяет оформление финальной карточки: тёмный фон `grayscaleHeader`, общий слой `download-glow` с размытым фиолетово-розовым свечением и светлый текст. Вторичные подписи используют `grayscaleLine`, галочки — `primaryBackgroundStrong`. Карточки моделей с `entitlement: pro` используют тот же фон и слой свечения: MedGemma 1.5 4B, MedGemma 27B и Hulu-Med 32B.

В основу структуры положены [Linear](https://linear.app/pricing), [Granola](https://www.granola.ai/pricing) и [Notion](https://www.notion.com/pricing): явная цена и период, короткий список возможностей, общий переключатель оплаты. Цвета и компоненты соответствуют дизайну приложения.

## Модели и источники

Список соответствует доступным моделям в `backend/main/config/production/ultrasound_examination_neural_models.json`. Описания обучения основаны на карточках разработчиков. Возможности базовых моделей не заявлены как измеренное качество Doglyad AI.

- [Google MedGemma 4B](https://huggingface.co/google/medgemma-4b-it)
- [Google MedGemma 1.5 4B](https://huggingface.co/google/medgemma-1.5-4b-it)
- [Google MedGemma 27B](https://huggingface.co/google/medgemma-27b-it)
- [Hulu-Med 7B](https://huggingface.co/ZJU-AI4H/Hulu-Med-7B)
- [Hulu-Med 32B](https://huggingface.co/ZJU-AI4H/Hulu-Med-32B)

## Интеграции

Раздел расположен после медицинских моделей. Вкладки iOS, Android и «Сервер» разделяют платформенную доступность. Карточки различают распознавание речи, заполнение полей и доставку протокола. На узких экранах карточки листаются горизонтально без полосы прокрутки. Перетаскивание и клавиши ленты работают только при наличии горизонтального переполнения.

| Инструмент | Где используется | Роль |
|---|---|---|
| SpeechAnalyzer | iOS 26+ | Локальная потоковая диктовка на поддерживаемом устройстве и языке |
| SFSpeechRecognizer | iOS | Системное распознавание с обязательной поддержкой локального режима |
| SpeechRecognizer | Android 13+ | Локальное распознавание с установленной языковой моделью |
| WhisperKit | iOS и Android | iOS: Whisper large-v3 Turbo, вариант `large-v3-v20240930_626MB`. Android: многоязычная Whisper Base, `argmaxinc/models/openai_whisper-base` |
| Foundation Models | Совместимые устройства Apple Intelligence | Извлечение данных из текста и заполнение полей на устройстве |
| Gemini Nano | Совместимые устройства Android | Заполнение полей через ML Kit с поддержкой структурированного вывода |
| T-one | Сервер, русская речь на обоих клиентах | Распознавание завершённой аудиозаписи на CPU основного сервера |
| Рабочая почта | Сервер | Отправка протокола со снимками через SMTP |

Наличие интеграций и варианты Whisper проверены по `DSpeechFactory`, `DSpeechWhisperKitModel`, `DNeuralUltrasoundModelFactory` обоих клиентов и `backend/main/SPEECH.md`. Название Apple API — `SFSpeechRecognizer`; интеграции с названием `SFSpeechAnalyzer` в проекте нет. Доступность зависит от устройства, ОС, языка и загруженных моделей. Android WhisperKit дополнительно ограничен проверкой ARM64 и страниц памяти 4 КБ в фабрике клиента.

Внешние описания сверены с документацией [SpeechAnalyzer](https://developer.apple.com/documentation/speech/speechanalyzer), [SFSpeechRecognizer](https://developer.apple.com/documentation/speech/sfspeechrecognizer), [Foundation Models](https://developer.apple.com/documentation/foundationmodels), [Gemini Nano / ML Kit](https://developers.google.com/ml-kit/genai/prompt/android), [T-one](https://huggingface.co/t-tech/T-one) и [вариантом WhisperKit](https://huggingface.co/argmaxinc/whisperkit-coreml/tree/main/openai_whisper-large-v3-v20240930_626MB).

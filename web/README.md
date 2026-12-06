# Догляд AI — сайт продукта

Статический лендинг мобильного приложения на HTML, CSS и JavaScript с версиями RU и EN. Сборка и установка зависимостей не нужны. Публикация планируется после выхода приложений в магазины.

## Запуск

Команды выполняются из корня репозитория. Для локального сервера нужен Python 3, для скриптов и тестов — Node.js 22+ и npm.

```sh
npm --prefix web run dev
```

Откройте [localhost:4173](http://localhost:4173). Для остановки сервера нажмите Ctrl+C. Можно запустить тот же сервер без npm:

```sh
python3 -m http.server 4173 --bind 127.0.0.1 --directory web
```

## Структура

```text
web/
├── index.html
├── package.json
├── README.md
├── src/
│   ├── app.js
│   ├── config.js
│   ├── components/
│   │   ├── benefits.js
│   │   ├── carousel.js
│   │   ├── features.js
│   │   ├── language.js
│   │   ├── legal.js
│   │   ├── phone.js
│   │   └── pricing.js
│   ├── shared/
│   │   ├── gradient-motion.js
│   │   ├── motion.js
│   │   ├── navigation.js
│   │   ├── phone-motion.js
│   │   └── pointer-motion.js
│   ├── data/
│   │   ├── content.js
│   │   ├── legal-content.js
│   │   └── pricing-data.js
│   └── styles/
│       ├── tokens.css
│       ├── fonts.css
│       └── main.css
├── assets/
│   ├── flags/
│   ├── fonts/
│   ├── icons/
│   ├── screens/
│   │   └── en/
│   ├── stores/
│   ├── app-icon.png
│   ├── assistant.png
│   ├── stars.png
│   └── favicon.svg
├── legal/
│   ├── privacy-policy/
│   ├── terms-and-conditions/
│   ├── fonts/
│   ├── document.js
│   └── styles.css
├── scripts/
│   └── sync-assets.mjs
├── tests/
│   ├── interaction.test.mjs
│   ├── phone.test.mjs
│   ├── pricing.test.mjs
│   └── site.test.mjs
└── docs/
    ├── design.md
    └── content.md
```

`index.html` задаёт структуру семи секций и исходный русский текст. `src/app.js` подключает компоненты, применяет язык и управляет навигацией страницы.

`src/components/` содержит поведение отдельных элементов: бенефиты, горизонтальные ленты, вкладки возможностей, моделей и интеграций, список языков, юридический диалог, демо телефона и тарифы. Компоненты используют данные из `src/data/` и общие функции из `src/shared/`.

`src/shared/` содержит расчёт прокрутки, анимации и реакцию телефонов на мышь. `src/styles/` хранит палитру мобильной дизайн-системы, подключения Montserrat и адаптивные стили. `assets/` содержит изображения, иконки и шрифты. JavaScript подключается напрямую как ES-модули.

## Где вносить изменения

| Задача | Файлы |
|---|---|
| Тексты RU/EN и метаданные | `web/src/data/content.js`; исходный русский текст также в `web/index.html` |
| Ссылки на магазины и юридические документы | `web/src/config.js` |
| Цвета | `web/src/styles/tokens.css` |
| Вёрстка, компоненты и адаптивность | `web/index.html`, `web/src/styles/main.css` |
| Сценарий демо телефона | `web/src/components/phone.js` |
| Снимки в разделе возможностей | `web/assets/screens/` для RU, `web/assets/screens/en/` для EN; переключение — `web/src/components/features.js` |
| Общие анимации телефонов | `web/src/shared/phone-motion.js` |
| Движение фоновых градиентов от курсора | `web/src/shared/gradient-motion.js`; общий обработчик курсора — `web/src/shared/pointer-motion.js` |
| Цены, лимиты и функции | Конфигурация `backend/main/config/production/`, затем `sync-assets` |
| Публичные цены USD | `usdAmountsMinor` в `web/scripts/sync-assets.mjs`, затем `sync-assets` |
| Юридические тексты | `docs/legal/`, затем `sync-assets` |

## Обновление материалов

```sh
npm --prefix web run sync-assets
```

Скрипт копирует документы и их ресурсы из `docs/legal/` в `web/legal/`, обновляет `src/data/legal-content.js`, `src/data/pricing-data.js` и `assets/favicon.svg`. Сгенерированные файлы хранятся в репозитории. Редактируйте их источники, затем запускайте скрипт. Снимки в `assets/screens/` обновляются отдельно.

## Проверки

```sh
npm --prefix web run check
```

Команда проверяет синтаксис точки входа и запускает все тесты через встроенный `node:test`. Отдельный запуск тестов:

```sh
npm --prefix web test
```

Проверки охватывают локализацию, навигацию, взаимодействия, цикл телефона, конфигурацию тарифов и моделей, юридические документы, пути ресурсов и импорты модулей. Они не запускают браузер и не заменяют визуальную проверку.

## Публикация и документация

Корень сайта — `web/`. Для статического хостинга нужны `index.html`, `src/`, `assets/` и `legal/`. Пути относительные, поэтому сайт можно разместить в корне домена или в подпапке. `scripts/`, `tests/`, `docs/`, `README.md` и `package.json` не нужны на хостинге.

- [Дизайн, анимации и поведение](docs/design.md)
- [Источники материалов, цены, модели и интеграции](docs/content.md)

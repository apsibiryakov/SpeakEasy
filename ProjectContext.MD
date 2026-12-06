# SpeakEasy — Контекст разработки

## О проекте
Android-приложение для альтернативной и дополнительной коммуникации (АДК / AAC) в альбомной ориентации (`sensorLandscape`).

## Стек и архитектура
- **Язык / UI:** Kotlin, Jetpack Compose (Material 3), Coil 3
- **База данных:** Room (SQLite, версия 7)
- **Сериализация:** `kotlinx-serialization-json` (полиморфные параметры действий и чтение стартового каталога)
- **DI:** Hilt (KSP, мультибиндинг `@IntoMap` для `ActionHandler`)
- **Архитектура:** Clean Architecture + MVVM + Repository + Unidirectional Data Flow (UDF)
- **Корневой пакет:** `ru.speakeasy`

## Структура пакетов
- `ru.speakeasy.data.db` — база данных `AppDatabase` (v7), сущности (`TalkItemEntity` с уникальным `code` и флагом `isActive`, `VoiceStrategyEntity`, `CardActionEntity`), проекция `TalkItemEntityWithType`, маппер `CardActionMapper`, модель `StarterCatalogItem`, DAO и инициализатор `DatabaseSeeder` (читает `assets/starter_catalog.json`).
- `ru.speakeasy.data.media` — `MediaStorageManager` (изолированная папка `speakeasy_media` и разрешение `res://...`) и `AudioPlaybackManager` (озвучка через `CUSTOM_RECORDING`, `BUILT_IN_RAW` или `TTS`).
- `ru.speakeasy.data.repository` — `TalkRepository` (включая `assignUniqueAutoCode`) и модель `CardDetails`.
- `ru.speakeasy.domain.action` — полиморфные действия `CardAction` (`SpeakCardAction`, `LaunchAppCardAction`), обработчики `ActionHandler<T>` и диспетчер `CardActionExecutor`.
- `ru.speakeasy.di` — модули Hilt (`DatabaseModule`, `ActionModule`).
- `ru.speakeasy.ui` — `TalkViewModel` (`TalkUiState`), компоненты (`components/TalkCardImage.kt`), экраны (`screens/TalkCardMainScreen.kt`, `screens/TalkCardSimpleScreen.kt`) и тема (`theme/`).

## Текущий статус (Реализовано и протестировано)
- **Слой данных и бизнес-логика:** полный цикл работы с карточками, уникальными кодами `code` (с защитой от коллизий), флагом видимости `isActive`, медиафайлами, гибридной озвучкой и полиморфными действиями.
- **Стартовый каталог (`assets/starter_catalog.json` + `DatabaseSeeder`):** декларативное дерево стартовых категорий и карточек с автоматическим поиском картинок `res://card_<code>`.
- **UI, графика и навигация:**
   - Адаптивная иконка приложения (`ic_launcher`) и набор стартовых иллюстраций в `res/drawable`.
   - Прозрачный фон контейнера изображений (`TalkCardImage`) для растровых и векторных картинок без серых полос по бокам.
   - `TalkCardMainScreen`: дизайн папок с верхним корешком и спокойной пастельной заливкой для категорий, чистый белый вид для обычных карточек.
   - `TalkCardSimpleScreen`: экран фокусировки с закрытием по кнопке возврата слева вверху и жестам свайпа влево или вниз.
   - UI-тесты Compose с `HiltTestRunner` (`TalkScreensTest`).

## План следующих шагов
1. Реализовать режим родителя / редактора карточек (Parental Mode):
   - Защищённый вход в режим редактирования (удержание кнопки настроек / родительский контроль).
   - Просмотр всех карточек уровня (включая скрытые `isActive = false`) и быстрое переключение их активности.
   - Создание и редактирование карточек и категорий (название, уникальный `code`, родительская папка, порядок).
   - Выбор картинок из галереи с копированием в `MediaStorageManager`.
   - Запись голоса с микрофона (`AudioRecorderManager`) для стратегии `CUSTOM_RECORDING`.
   - Настройка действий карточки (`SpeakCardAction`, `LaunchAppCardAction`).
2. Реализовать управление стратегиями озвучки (просмотр и добавление профилей голоса).

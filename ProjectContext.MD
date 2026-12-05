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
- **UI и навигация:** принудительная горизонтальная ориентация `sensorLandscape`, экраны `TalkCardMainScreen` и `TalkCardSimpleScreen` (с закрытием по кнопке назад и жестам свайпа влево/вниз), UI-тесты Compose с `HiltTestRunner`.

## План следующих шагов
1. Реализовать режим родителя / редактора карточек (Parental Mode):
    - Переход в режим редактирования (например, по долгому нажатию на кнопку настроек/замка).
    - Просмотр всех карточек уровня (включая скрытые `isActive = false`) и быстрое переключение их активности.
    - Создание и редактирование карточек и категорий (название, уникальный `code`, родительская папка, порядок).
    - Выбор картинок из галереи с копированием в `MediaStorageManager`.
    - Запись голоса с микрофона (`AudioRecorderManager`) для стратегии `CUSTOM_RECORDING`.
    - Настройка действий карточки (`SpeakCardAction`, `LaunchAppCardAction`).
2. Реализовать управление стратегиями озвучки (просмотр и добавление профилей голоса).

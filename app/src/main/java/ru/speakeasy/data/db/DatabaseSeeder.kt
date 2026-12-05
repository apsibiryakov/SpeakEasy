package ru.speakeasy.data.db

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.json.Json
import ru.speakeasy.data.media.MediaStorageManager
import ru.speakeasy.data.repository.TalkRepository
import ru.speakeasy.domain.action.SpeakCardAction
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabaseSeeder @Inject constructor(
    @ApplicationContext private val context: Context,
    private val talkItemDao: TalkItemDao,
    private val voiceStrategyDao: VoiceStrategyDao,
    private val repository: TalkRepository
) {
    private val jsonParser = Json { ignoreUnknownKeys = true }
    suspend fun seedIfEmpty() {
        if (talkItemDao.getRootItemsOnce().isNotEmpty()) return

        // 1. Системные стратегии озвучки
        val ttsId = voiceStrategyDao.insertStrategy(
            VoiceStrategyEntity(
                id = 1L,
                name = "Синтезатор речи",
                engineType = VoiceEngineType.TTS,
                isSystem = true
            )
        )
        voiceStrategyDao.insertStrategy(
            VoiceStrategyEntity(
                id = 2L,
                name = "Записанный голос",
                engineType = VoiceEngineType.CUSTOM_RECORDING,
                isSystem = true
            )
        )
        voiceStrategyDao.insertStrategy(
            VoiceStrategyEntity(
                id = 3L,
                name = "Женский голос",
                engineType = VoiceEngineType.BUILT_IN_RAW,
                resourcePrefix = "female_",
                isSystem = true
            )
        )

        // 2. Json из папки assets
        val jsonText = context.assets.open("starter_catalog.json")
            .bufferedReader()
            .use { it.readText() }

        val rootItems = jsonParser.decodeFromString<List<StarterCatalogItem>>(jsonText)

        // 3. Рекурсивное сохранение дерева карточек
        insertCatalogNodes(nodes = rootItems, parentId = null, defaultStrategyId = ttsId)

    }

    private suspend fun insertCatalogNodes(
        nodes: List<StarterCatalogItem>,
        parentId: Long?,
        defaultStrategyId: Long
    ) {
        nodes.forEachIndexed { index, node ->
            val resolvedImagePath = resolveImageResource(node)

            val entity = TalkItemEntity(
                code = node.code,
                title = node.title,
                parentId = parentId,
                sortOrder = index + 1,
                imagePath = resolvedImagePath,
                isActive = node.isActive

            )

            val speakAction = SpeakCardAction(
                speechText = node.speech,
                voiceStrategyId = defaultStrategyId,
                sortOrder = 1
            )
            val savedId = repository.saveCardWithActions(
                item = entity,
                actions = listOf(speakAction)
            )

            if (node.children.isNotEmpty()) {
                insertCatalogNodes(
                    nodes = node.children,
                    parentId = savedId,
                    defaultStrategyId = defaultStrategyId
                )
            }
        }
    }

    /*
     * Ищет картинку в res/drawable: сначала по явному полю image из JSON,
     * а если оно не задано — по шаблону "card_<code>".
     */
    private fun resolveImageResource(node: StarterCatalogItem): String? {
        val candidateName = node.image?.takeIf { it.isNotBlank() } ?: "card_${node.code}"
        val resId = context.resources.getIdentifier(candidateName, "drawable", context.packageName)
        return if (resId != 0) "${MediaStorageManager.RES_PREFIX}$candidateName" else null
    }

}

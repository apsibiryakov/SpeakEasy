package ru.speakeasy.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.speakeasy.data.db.TalkItemEntity
import ru.speakeasy.data.db.TalkItemEntityWithType
import ru.speakeasy.ui.components.TalkCardImage

private val CategoryFolderBorder = Color(0xFF8D7B68)
private val CategoryFolderFill = Color(0xFFF7F3EE)
private val CategoryFolderText = Color(0xFF3E362E)

@Composable
fun TalkCardMainScreen(
    currentCategory: TalkItemEntity?,
    items: List<TalkItemEntityWithType>,
    onItemClick: (TalkItemEntityWithType) -> Unit,
    onNavigateUpClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Верхняя панель: индикатор Current Category слева вверху
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CurrentCategoryBadge(
                category = currentCategory,
                onClick = onNavigateUpClick
            )
        }

        // Основная область: горизонтальная сетка в 2 строки
        if (items.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "В этой категории пока нет карточек",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyHorizontalGrid(
                rows = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(4.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(
                    items = items,
                    key = { it.item.id }
                ) { itemWithType ->
                    TalkGridCard(
                        itemWithType = itemWithType,
                        onClick = { onItemClick(itemWithType) },
                        modifier = Modifier
                            .fillMaxHeight()
                            .aspectRatio(1.1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CurrentCategoryBadge(
    category: TalkItemEntity?,
    onClick: () -> Unit
) {
    val isRoot = category == null
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isRoot) {
            MaterialTheme.colorScheme.surfaceVariant
        } else {
            CategoryFolderBorder.copy(alpha = 0.15f)
        },
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = !isRoot, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!isRoot) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад",
                    tint = CategoryFolderBorder,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = category?.title ?: "Все карточки",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isRoot) MaterialTheme.colorScheme.onSurfaceVariant else CategoryFolderBorder
            )
        }
    }
}

@Composable
private fun TalkGridCard(
    itemWithType: TalkItemEntityWithType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCategory = itemWithType.isCategory

    if (isCategory) {
        // Дизайн категории: папка с корешком сверху и мягкой заливкой
        Column(
            modifier = modifier
                .clip(
                    RoundedCornerShape(
                        topStart = 12.dp,
                        topEnd = 16.dp,
                        bottomStart = 16.dp,
                        bottomEnd = 16.dp
                    )
                )
                .clickable(onClick = onClick)
        ) {
            // Верхний корешок папки
            Row(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.42f)
                        .height(12.dp)
                        .background(
                            color = CategoryFolderBorder,
                            shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)
                        )
                )
            }

            // Основное тело папки
            Surface(
                shape = RoundedCornerShape(
                    topStart = 0.dp,
                    topEnd = 16.dp,
                    bottomStart = 16.dp,
                    bottomEnd = 16.dp
                ),
                color = CategoryFolderFill,
                border = BorderStroke(2.dp, CategoryFolderBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    TalkCardImage(
                        imagePath = itemWithType.item.imagePath,
                        contentDescription = itemWithType.item.title,
                        isCategory = true,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = itemWithType.item.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = CategoryFolderText
                    )
                }
            }
        }
    } else {
        // Дизайн обычной карточки: чистый белый фон и ровная сплошная рамка
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 2.dp,
            modifier = modifier
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onClick)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                TalkCardImage(
                    imagePath = itemWithType.item.imagePath,
                    contentDescription = itemWithType.item.title,
                    isCategory = false,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = itemWithType.item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

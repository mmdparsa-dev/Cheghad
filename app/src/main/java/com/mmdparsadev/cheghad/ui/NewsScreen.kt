package com.mmdparsadev.cheghad.ui

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.NewsArticle
import com.mmdparsadev.cheghad.data.models.NewsCategory
import com.mmdparsadev.cheghad.data.repository.NewsRepository
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import androidx.compose.foundation.lazy.grid.items as gridItems

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsScreen(
    innerPadding: PaddingValues,
    digitType: String = "fa",
    newsArticles: List<NewsArticle>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    disabledCategories: Set<String> = emptySet(),
    disabledAgencies: Set<String> = emptySet(),
    newsEnabled: Boolean = true,
    bookmarkedIds: Set<String>? = null,
    onToggleBookmark: ((String) -> Unit)? = null,
    onOpenAgenciesSettings: () -> Unit = {}
) {
    val context = LocalContext.current
    val isTv = isTvDevice()
    val isEnglish = digitType == "en"
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(NewsCategory.All) }
    var selectedAgencyId by remember { mutableStateOf<String?>(null) }
    var showOnlyBookmarks by remember { mutableStateOf(false) }
    var localBookmarkedIds by remember { mutableStateOf(setOf<String>()) }
    val activeBookmarks = bookmarkedIds ?: localBookmarkedIds
    var selectedArticleForDetail by remember { mutableStateOf<NewsArticle?>(null) }

    val toggleBookmark: (String) -> Unit = { id ->
        if (onToggleBookmark != null) {
            onToggleBookmark(id)
        } else {
            localBookmarkedIds =
                if (id in localBookmarkedIds) localBookmarkedIds - id else localBookmarkedIds + id
        }
    }

    val openErrorMessage = stringResource(R.string.news_open_error)
    val openArticleSafely: (String) -> Unit = { rawUrl ->
        val parsed = rawUrl.toHttpUrlOrNull()
        if (parsed != null && (parsed.scheme == "http" || parsed.scheme == "https")) {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, rawUrl.toUri()))
            } catch (_: Exception) {
                Toast.makeText(context, openErrorMessage, Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, openErrorMessage, Toast.LENGTH_SHORT).show()
        }
    }

    val allAgenciesDisabled = remember(disabledAgencies) {
        disabledAgencies.size >= NewsRepository.AGENCIES.size
    }
    val allCategoriesDisabled = remember(disabledCategories) {
        disabledCategories.size >= NewsCategory.entries.count { it != NewsCategory.All }
    }

    val filteredArticles = remember(
        newsArticles,
        selectedCategory,
        selectedAgencyId,
        searchQuery,
        showOnlyBookmarks,
        activeBookmarks,
        disabledCategories,
        disabledAgencies
    ) {
        newsArticles.filter { article ->
            val notDisabledCategory = !disabledCategories.contains(article.category.name)
            val notDisabledAgency = !disabledAgencies.contains(article.agency.id)
            val matchesCategory =
                selectedCategory == NewsCategory.All || article.category == selectedCategory
            val matchesAgency = selectedAgencyId == null || article.agency.id == selectedAgencyId
            val matchesSearch = searchQuery.isEmpty() ||
                    article.title.contains(searchQuery, ignoreCase = true) ||
                    article.summary.contains(searchQuery, ignoreCase = true) ||
                    article.agency.nameFa.contains(searchQuery, ignoreCase = true) ||
                    article.agency.nameEn.contains(searchQuery, ignoreCase = true)
            val matchesBookmark = !showOnlyBookmarks || activeBookmarks.contains(article.id)

            notDisabledCategory && notDisabledAgency && matchesCategory && matchesAgency && matchesSearch && matchesBookmark
        }.sortedByDescending { it.pubTimestamp }
    }

    if (!newsEnabled || allAgenciesDisabled || allCategoriesDisabled) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.widthIn(max = 560.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Newspaper,
                    contentDescription = null,
                    modifier = Modifier.size(if (isTv) 96.dp else 80.dp),
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = stringResource(R.string.news_disabled_status),
                    fontSize = if (isTv) 22.sp else 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.news_enable_description),
                    fontSize = if (isTv) 15.sp else 14.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )
                Spacer(modifier = Modifier.height(32.dp))

                val enableBtnFocus = rememberTvFocusState(
                    isTv = isTv,
                    focusedScale = 1.05f,
                    focusedBorderWidth = 2.5.dp,
                    unfocusedBorderWidth = 0.dp,
                    focusedBorderColor = MaterialTheme.colorScheme.inversePrimary,
                    unfocusedBorderColor = Color.Transparent
                )
                Button(
                    onClick = onOpenAgenciesSettings,
                    interactionSource = enableBtnFocus.interactionSource,
                    border = if (enableBtnFocus.isFocused) BorderStroke(
                        enableBtnFocus.borderWidth,
                        enableBtnFocus.borderColor
                    ) else null,
                    modifier = Modifier.scale(enableBtnFocus.scale),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.news_enable_action))
                }
            }
        }
    } else {
        ExpressivePullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (isTv) 32.dp else 16.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.news_title),
                            fontSize = if (isTv) 22.sp else 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(R.string.news_subtitle),
                            fontSize = if (isTv) 13.sp else 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }

                    TvFocusableIconButton(
                        onClick = { showOnlyBookmarks = !showOnlyBookmarks },
                        isTv = isTv,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (showOnlyBookmarks) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                    ) {
                        Icon(
                            imageVector = if (showOnlyBookmarks) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = stringResource(R.string.news_bookmarks),
                            tint = if (showOnlyBookmarks) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp)),
                    placeholder = {
                        Text(
                            stringResource(R.string.news_search_placeholder),
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                val categories = remember(disabledCategories) {
                    listOf(
                        NewsCategory.All to R.string.news_category_all,
                        NewsCategory.Economic to R.string.news_category_economic,
                        NewsCategory.CurrencyGold to R.string.news_category_currency,
                        NewsCategory.Bourse to R.string.news_category_bourse,
                        NewsCategory.Crypto to R.string.news_category_crypto,
                        NewsCategory.World to R.string.news_category_world
                    ).filter { (cat, _) ->
                        cat == NewsCategory.All || !disabledCategories.contains(
                            cat.name
                        )
                    }
                }

                LaunchedEffect(categories) {
                    if (categories.none { it.first == selectedCategory }) {
                        selectedCategory = NewsCategory.All
                    }
                }

                val selectedCategoryIndex =
                    categories.indexOfFirst { it.first == selectedCategory }.coerceAtLeast(0)

                ExpressiveConnectedButtonGroup(
                    itemsCount = categories.size,
                    selectedIndex = selectedCategoryIndex,
                    onSelect = { selectedCategory = categories[it].first },
                    scrollable = true,
                    height = 40.dp,
                    spacing = 4.dp
                ) { index, isSelected ->
                    Text(
                        text = stringResource(categories[index].second),
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                val activeAgencies = remember(disabledAgencies) {
                    NewsRepository.AGENCIES.filter { agency -> !disabledAgencies.contains(agency.id) }
                }
                val agencyItems =
                    listOf(null to stringResource(R.string.news_agency_all)) + activeAgencies.map {
                        it.id to if (isEnglish) it.nameEn else it.nameFa
                    }

                LaunchedEffect(agencyItems) {
                    if (selectedAgencyId != null && agencyItems.none { it.first == selectedAgencyId }) {
                        selectedAgencyId = null
                    }
                }

                val selectedAgencyIndex =
                    agencyItems.indexOfFirst { it.first == selectedAgencyId }.coerceAtLeast(0)

                ExpressiveConnectedButtonGroup(
                    itemsCount = agencyItems.size,
                    selectedIndex = selectedAgencyIndex,
                    onSelect = { selectedAgencyId = agencyItems[it].first },
                    scrollable = true,
                    height = 36.dp,
                    spacing = 4.dp
                ) { index, isSelected ->
                    Text(
                        text = agencyItems[index].second,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                AnimatedContent(
                    targetState = Triple(filteredArticles, selectedCategory, selectedAgencyId),
                    transitionSpec = {
                        val emphasizedEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
                        (slideInHorizontally(
                            animationSpec = tween(
                                300,
                                easing = emphasizedEasing
                            )
                        ) { width -> (width * 0.05f).toInt() } + fadeIn(animationSpec = tween(300)))
                            .togetherWith(
                                slideOutHorizontally(
                                    animationSpec = tween(
                                        300,
                                        easing = emphasizedEasing
                                    )
                                ) { width -> -(width * 0.05f).toInt() } + fadeOut(
                                    animationSpec = tween(
                                        150
                                    )
                                )
                            )
                    },
                    label = "NewsListAnimation"
                ) { (articles, _, _) ->
                    if (articles.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Article,
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = stringResource(R.string.news_no_results),
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        val articleItemContent: @Composable (NewsArticle) -> Unit = { article ->
                            val isBookmarked = activeBookmarks.contains(article.id)
                            NewsArticleCard(
                                article = article,
                                isEnglish = isEnglish,
                                isBookmarked = isBookmarked,
                                onBookmarkToggle = { toggleBookmark(article.id) },
                                onShare = {
                                    val shareIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "${article.title}\n\n${article.link}"
                                        )
                                        type = "text/plain"
                                    }
                                    context.startActivity(
                                        Intent.createChooser(
                                            shareIntent,
                                            article.title
                                        )
                                    )
                                },
                                onClick = { selectedArticleForDetail = article }
                            )
                        }

                        if (isTv) {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp)
                            ) {
                                gridItems(articles, key = { it.id }) { article ->
                                    articleItemContent(article)
                                }
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(bottom = 24.dp)
                            ) {
                                items(articles, key = { it.id }) { article ->
                                    articleItemContent(article)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedArticleForDetail?.let { article ->
        NewsArticleDetailBottomSheet(
            article = article,
            isEnglish = isEnglish,
            isTv = isTv,
            onOpenArticle = { url -> openArticleSafely(url) },
            onDismiss = { selectedArticleForDetail = null }
        )
    }
}

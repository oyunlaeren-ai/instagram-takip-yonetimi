package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.FollowUserEntity
import com.example.data.local.entities.SavedFilterEntity
import com.example.data.local.entities.TagEntity
import com.example.domain.model.RelationshipTab
import com.example.domain.model.SortOption
import com.example.domain.model.TimeFilter
import com.example.domain.model.UserRelationshipItem
import com.example.ui.components.UserRowItem
import com.example.ui.theme.BentoBlue
import com.example.ui.theme.BentoDarkCard1
import com.example.ui.theme.BentoNeutral
import com.example.ui.theme.BentoPrimaryBlue
import com.example.ui.theme.BentoPurple
import com.example.ui.theme.BentoRose
import com.example.ui.theme.IgBrandGradient
import com.example.ui.theme.IgEmerald
import com.example.ui.theme.IgPink
import com.example.ui.theme.IgPurple
import com.example.ui.theme.IgRed
import com.example.ui.theme.IgViolet

@Composable
fun RelationshipListScreen(
    currentTab: RelationshipTab,
    users: List<UserRelationshipItem>,
    selectedUsernames: Set<String>,
    searchQuery: String,
    timeFilter: TimeFilter,
    sortOption: SortOption,
    tags: List<TagEntity>,
    selectedTagId: Long?,
    savedFilters: List<SavedFilterEntity>,
    onTabSelected: (RelationshipTab) -> Unit,
    onSearchChange: (String) -> Unit,
    onTimeFilterChange: (TimeFilter) -> Unit,
    onSortChange: (SortOption) -> Unit,
    onTagFilterChange: (Long?) -> Unit,
    onSaveFilterClick: () -> Unit,
    onApplySavedFilter: (SavedFilterEntity) -> Unit,
    onToggleSelectUser: (String) -> Unit,
    onSelectAll: (List<UserRelationshipItem>) -> Unit,
    onClearSelection: () -> Unit,
    onAddToBatchQueue: () -> Unit,
    onBatchTagClick: () -> Unit,
    onBatchListClick: () -> Unit,
    onOpenUserDetail: (FollowUserEntity) -> Unit,
    onOpenInstagram: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    var showSortOptions by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Tab Selector Row (Scrollable) in Bento Header Container
        ScrollableTabRow(
            selectedTabIndex = currentTab.ordinal,
            containerColor = if (isDark) BentoDarkCard1 else BentoNeutral,
            edgePadding = 16.dp,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[currentTab.ordinal]),
                    color = if (isDark) IgPink else BentoPrimaryBlue
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("relationship_tab_row")
        ) {
            RelationshipTab.entries.forEach { tab ->
                val isSelected = currentTab == tab
                Tab(
                    selected = isSelected,
                    onClick = { onTabSelected(tab) },
                    text = {
                        Text(
                            text = tab.title,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                            fontSize = 13.sp,
                            color = if (isSelected) (if (isDark) IgPink else BentoPrimaryBlue) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    modifier = Modifier.testTag("tab_${tab.name.lowercase()}")
                )
            }
        }

        // Subheader Description & Count
        Surface(
            color = if (isDark) BentoDarkCard1.copy(alpha = 0.5f) else BentoBlue.copy(alpha = 0.35f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = currentTab.shortDesc,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${users.size} Hesap",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isDark) IgPink else BentoPrimaryBlue
                )
            }
        }

        // Search Bar & Filter Chips
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Kullanıcı adı veya isim ara...", fontSize = 13.sp) },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Temizle")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (isDark) IgPink else BentoPrimaryBlue,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("input_search_users")
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Time filter chips & Sort button & Saved Filters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TimeFilter.entries.forEach { tf ->
                    FilterChip(
                        selected = timeFilter == tf,
                        onClick = { onTimeFilterChange(tf) },
                        label = { Text(tf.title, fontSize = 11.sp) },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (isDark) IgPink.copy(alpha = 0.2f) else BentoBlue,
                            selectedLabelColor = if (isDark) IgPink else BentoPrimaryBlue
                        )
                    )
                }

                // Sort toggle chip
                FilterChip(
                    selected = showSortOptions,
                    onClick = { showSortOptions = !showSortOptions },
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Sort, contentDescription = null, modifier = Modifier.size(14.dp))
                    },
                    label = { Text(sortOption.title, fontSize = 11.sp) }
                )

                // Save Current Filter Preset Button
                FilterChip(
                    selected = false,
                    onClick = onSaveFilterClick,
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(14.dp), tint = IgEmerald)
                    },
                    label = { Text("Filtreyi Kaydet", fontSize = 11.sp, color = IgEmerald) }
                )

                // Saved Filters Chips
                savedFilters.forEach { filter ->
                    FilterChip(
                        selected = false,
                        onClick = { onApplySavedFilter(filter) },
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.size(14.dp), tint = IgPurple)
                        },
                        label = { Text(filter.title, fontSize = 11.sp) }
                    )
                }
            }

            // Expanded Sort options
            if (showSortOptions) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SortOption.entries.forEach { opt ->
                        FilterChip(
                            selected = sortOption == opt,
                            onClick = {
                                onSortChange(opt)
                                showSortOptions = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            label = { Text(opt.title, fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (isDark) IgViolet.copy(alpha = 0.2f) else BentoPurple,
                                selectedLabelColor = if (isDark) IgViolet else BentoPrimaryBlue
                            )
                        )
                    }
                }
            }
        }

        // Multi-Selection Floating Action Bento Bar
        if (selectedUsernames.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) BentoDarkCard1 else BentoRose
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${selectedUsernames.size} hesap seçildi",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = if (isDark) IgPink else IgRed
                        )

                        IconButton(onClick = onClearSelection, modifier = Modifier.size(28.dp)) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Seçimi Temizle", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onAddToBatchQueue,
                            colors = ButtonDefaults.buttonColors(containerColor = if (isDark) IgPink else IgRed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("btn_add_to_queue")
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("İşlem Kuyruğu", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onBatchTagClick,
                            colors = ButtonDefaults.buttonColors(containerColor = IgPurple),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Label, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Tag Ekle", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onBatchListClick,
                            colors = ButtonDefaults.buttonColors(containerColor = BentoPrimaryBlue),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.List, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Listeye Ekle", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // User List or Empty State
        if (users.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Kayıt Bulunamadı",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (searchQuery.isNotBlank()) "Arama kriterinize uygun hesap bulunamadı." else "Bu kategoride gösterilecek hesap verisi yok.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = if (selectedUsernames.size == users.size) "Seçimi Kaldır" else "Tümünü Seç",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) IgPink else BentoPrimaryBlue,
                            modifier = Modifier
                                .padding(vertical = 4.dp)
                                .testTag("btn_select_all")
                        )
                    }
                }

                items(users, key = { it.user.username }) { item ->
                    UserRowItem(
                        user = item.user,
                        isSelected = selectedUsernames.contains(item.user.username),
                        onToggleSelect = onToggleSelectUser,
                        onClickDetail = onOpenUserDetail,
                        onOpenInstagram = onOpenInstagram
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

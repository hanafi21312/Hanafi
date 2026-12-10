package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.HadithItem
import com.example.data.content.HadithSeedData
import com.example.data.local.BookmarkEntity
import com.example.ui.theme.ArabicText
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalSahlimThemePalette
import com.example.ui.theme.SahlimEmptyState
import com.example.ui.theme.SahlimGlassCard
import com.example.ui.theme.SahlimSkeletonList

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HadithScreen(
    hadithList: List<HadithItem>,
    isLoading: Boolean,
    bookmarks: List<BookmarkEntity>,
    onSelectBookLoadRemote: (String) -> Unit,
    onToggleBookmark: (HadithItem, Boolean) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalSahlimThemePalette.current
    var selectedBookId by remember { mutableStateOf("all") }
    var searchQuery by remember { mutableStateOf("") }
    var onlyBookmarked by remember { mutableStateOf(false) }

    val bookmarkedIds = remember(bookmarks) {
        bookmarks.filter { it.type == "HADITH" }.map { it.refId }.toSet()
    }

    val filtered = remember(hadithList, selectedBookId, searchQuery, onlyBookmarked, bookmarkedIds) {
        val q = searchQuery.trim().lowercase()
        hadithList.filter { h ->
            (selectedBookId == "all" || h.bookId == selectedBookId) &&
                (!onlyBookmarked || h.id in bookmarkedIds) &&
                (q.isBlank() ||
                    h.translationId.lowercase().contains(q) ||
                    h.narrator.lowercase().contains(q) ||
                    h.category.lowercase().contains(q) ||
                    h.number.toString() == q)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Perpustakaan Hadis") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { onlyBookmarked = !onlyBookmarked }) {
                        Icon(
                            imageVector = if (onlyBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Filter Bookmark",
                            tint = if (onlyBookmarked) palette.accentColor else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedVisibility(visible = isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari isi hadis, perawi, kategori, atau nomor...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedBookId == "all",
                        onClick = { selectedBookId = "all" },
                        label = { Text("Semua Kitab") }
                    )
                }
                items(HadithSeedData.sixBooks) { book ->
                    FilterChip(
                        selected = selectedBookId == book.id,
                        onClick = {
                            selectedBookId = book.id
                            onSelectBookLoadRemote(book.id)
                        },
                        label = { Text(book.name) },
                        trailingIcon = {
                            Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.height(14.dp))
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (isLoading && filtered.isEmpty()) {
                SahlimSkeletonList(count = 4)
            } else if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    SahlimEmptyState(
                        title = if (onlyBookmarked) "Belum Ada Hadis di Bookmark" else "Hadis Tidak Ditemukan",
                        subtitle = if (onlyBookmarked) {
                            "Ketuk ikon bookmark pada hadis pilihan untuk menyimpannya di sini."
                        } else {
                            "Coba ubah kata kunci pencarian atau pilih kitab lain."
                        },
                        actionLabel = "Reset Filter",
                        onAction = {
                            searchQuery = ""
                            onlyBookmarked = false
                            selectedBookId = "all"
                        }
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { h ->
                        val isBm = h.id in bookmarkedIds
                        val bmScale by animateFloatAsState(
                            targetValue = if (isBm) 1.18f else 1f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
                            label = "hadith_bm_bounce"
                        )
                        SahlimGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 20.dp
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${h.bookName} • No. ${h.number}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Perawi: ${h.narrator}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            color = EmeraldSuccess.copy(alpha = 0.14f),
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = h.grade,
                                                color = EmeraldSuccess,
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        IconButton(onClick = { onToggleBookmark(h, isBm) }) {
                                            Icon(
                                                imageVector = if (isBm) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                contentDescription = "Bookmark Hadis",
                                                tint = if (isBm) palette.accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.scale(bmScale)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                ArabicText(text = h.arabic, fontSize = 22.sp, modifier = Modifier.fillMaxWidth())
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(text = h.translationId, style = MaterialTheme.typography.bodyLarge)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Kategori: ${h.category}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

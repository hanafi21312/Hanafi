package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.DuaItem
import com.example.data.content.DuasAndDhikrData
import com.example.data.local.BookmarkEntity
import com.example.ui.theme.ArabicText
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.SahlimEmptyState
import com.example.ui.theme.SahlimGlassCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuasScreen(
    bookmarks: List<BookmarkEntity>,
    onSpeakDua: (DuaItem) -> Unit,
    onToggleFavorite: (DuaItem, Boolean) -> Unit,
    onBack: () -> Unit
) {
    val categories = remember {
        listOf("Semua", "Favorit") + DuasAndDhikrData.allDuas.map { it.category }.distinct()
    }
    var selectedCategory by remember { mutableStateOf("Semua") }
    var searchQuery by remember { mutableStateOf("") }

    val favIds = remember(bookmarks) {
        bookmarks.filter { it.type == "DOA" }.map { it.refId }.toSet()
    }

    val filtered = remember(selectedCategory, searchQuery, favIds) {
        val q = searchQuery.trim().lowercase()
        DuasAndDhikrData.allDuas.filter { dua ->
            val catMatch = when (selectedCategory) {
                "Semua" -> true
                "Favorit" -> dua.id in favIds
                else -> dua.category == selectedCategory
            }
            val searchMatch = q.isBlank() ||
                dua.title.lowercase().contains(q) ||
                dua.translation.lowercase().contains(q) ||
                dua.category.lowercase().contains(q)
            catMatch && searchMatch
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Perpustakaan Doa & Zikir") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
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
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari doa atau zikir...") },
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
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    SahlimEmptyState(
                        title = if (selectedCategory == "Favorit") "Belum Ada Doa Favorit" else "Doa Tidak Ditemukan",
                        subtitle = if (selectedCategory == "Favorit") {
                            "Ketuk ikon hati pada doa pilihan Anda untuk menyimpannya di daftar favorit."
                        } else {
                            "Coba ubah kata kunci pencarian atau pilih kategori lain."
                        },
                        actionLabel = "Lihat Semua Doa",
                        onAction = {
                            selectedCategory = "Semua"
                            searchQuery = ""
                        }
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { dua ->
                        val isFav = dua.id in favIds
                        val heartScale by animateFloatAsState(
                            targetValue = if (isFav) 1.2f else 1f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
                            label = "dua_fav_bounce"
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
                                            text = dua.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Text(
                                            text = dua.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = { onSpeakDua(dua) }) {
                                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Dengarkan Bacaan")
                                        }
                                        IconButton(onClick = { onToggleFavorite(dua, isFav) }) {
                                            Icon(
                                                imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                contentDescription = "Favoritkan Doa",
                                                tint = if (isFav) CrimsonError else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.scale(heartScale)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                ArabicText(text = dua.arabic, fontSize = 23.sp, modifier = Modifier.fillMaxWidth())
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = dua.latin,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontStyle = FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(text = dua.translation, style = MaterialTheme.typography.bodyLarge)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Sumber: ${dua.source}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DialectCatalog
import com.example.model.GulfCountry
import com.example.ui.components.SponsoredAdCard
import com.example.ui.components.SponsoredAdPlacement

@Composable
fun EncyclopediaScreen(
    discoveredPhraseIds: Set<Int>,
    modifier: Modifier = Modifier
) {
    var selectedCountry by remember { mutableStateOf<GulfCountry?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showSponsoredAd by rememberSaveable { mutableStateOf(true) }

    val filteredPhrases = remember(selectedCountry, searchQuery) {
        DialectCatalog.allPhrases.filter { item ->
            val matchesCountry = selectedCountry == null ||
                item.country == selectedCountry ||
                selectedCountry in item.sharedCountries
            val q = searchQuery.trim()
            val matchesSearch = q.isEmpty() ||
                item.phrase.contains(q) ||
                item.correctMeaning.contains(q) ||
                item.funExplanation.contains(q)
            matchesCountry && matchesSearch
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "موسوعة اللهجات الخليجية (120 عبارة)",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "اكتشفت ${discoveredPhraseIds.size} من 120 عبارة أثناء اللعب • 20 عبارة لكل دولة خليجية",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("encyclopedia_search_input"),
                    placeholder = { Text("ابحث عن كلمة أو معنى خليجي...") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "بحث")
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCountry == null,
                            onClick = { selectedCountry = null },
                            label = { Text("الكل (120)") },
                            modifier = Modifier.testTag("encyclopedia_filter_all")
                        )
                    }
                    items(GulfCountry.entries) { country ->
                        FilterChip(
                            selected = selectedCountry == country,
                            onClick = { selectedCountry = country },
                            label = { Text("${country.flagEmoji} ${country.shortName}") },
                            modifier = Modifier.testTag("encyclopedia_filter_${country.name.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = country.accentColor,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            if (showSponsoredAd) {
                item {
                    SponsoredAdCard(
                        placement = SponsoredAdPlacement.ENCYCLOPEDIA,
                        onDismiss = { showSponsoredAd = false }
                    )
                }
            }

            if (filteredPhrases.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = "🔍", style = MaterialTheme.typography.displayMedium)
                            Text(
                                text = "لم نعثر على عبارة مطابقة لبحثك",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            } else {
                items(filteredPhrases, key = { it.id }) { phrase ->
                    val isDiscovered = phrase.id in discoveredPhraseIds
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "« ${phrase.phrase} »",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (isDiscovered) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text(
                                                text = "مُكتشفة ✓",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    Surface(
                                        color = phrase.country.accentColor.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(
                                            text = "${phrase.country.flagEmoji} ${phrase.country.shortName}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = phrase.country.accentColor,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = phrase.correctMeaning,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (phrase.sharedCountries.isNotEmpty()) {
                                Text(
                                    text = "مشتركة مع: ${phrase.sharedCountries.joinToString("، ") { "${it.flagEmoji} ${it.shortName}" }}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }

                            Text(
                                text = "💬 «${phrase.exampleSentence}»",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = phrase.funExplanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

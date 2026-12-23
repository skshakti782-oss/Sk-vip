package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GameMode
import com.example.data.WingoResultEntity
import com.example.ui.components.BigSmallChip
import com.example.ui.components.ColorDotChip
import com.example.ui.components.DateTimeFmt
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MonospacePeriodTag
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.VipCard
import com.example.ui.components.WingoNumberBall
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.HairlineBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateText

@Composable
fun ResultsScreen(
    allResults: List<WingoResultEntity>,
    initialMode: String
) {
    var modeFilter by remember(initialMode) { mutableStateOf("ALL") }
    var attrFilter by remember { mutableStateOf("ALL") }
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(allResults, modeFilter, attrFilter, searchQuery) {
        allResults.filter { entry ->
            val modeOk = modeFilter == "ALL" || entry.gameMode == modeFilter
            val attrOk = when (attrFilter) {
                "BIG" -> entry.sizeLabel == "BIG"
                "SMALL" -> entry.sizeLabel == "SMALL"
                "RED" -> entry.primaryColor == "RED"
                "GREEN" -> entry.primaryColor == "GREEN"
                "VIOLET" -> entry.hasViolet
                else -> true
            }
            val q = searchQuery.trim()
            val queryOk = q.isEmpty() ||
                entry.periodNumber.contains(q, ignoreCase = true) ||
                entry.number.toString() == q
            modeOk && attrOk && queryOk
        }
    }

    val modes = listOf("ALL" to "All Modes", GameMode.WINGO_30S to "Wingo 30s", GameMode.WINGO_1M to "Wingo 1m")
    val attrs = listOf("ALL", "BIG", "SMALL", "GREEN", "RED", "VIOLET")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Result History",
                subtitle = "Showing ${filtered.size} of ${allResults.size} historical records"
            )
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search period number or digit (0–9)") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = PureWhite,
                    unfocusedContainerColor = PureWhite,
                    focusedBorderColor = ElectricBlue,
                    unfocusedBorderColor = HairlineBlue
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("results_search_input")
            )
        }

        // Mode Filter Row
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(modes) { (key, label) ->
                    FilterChip(
                        selected = modeFilter == key,
                        onClick = { modeFilter = key },
                        label = { Text(label, fontWeight = FontWeight.SemiBold) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricBlue,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
            }
        }

        // Attribute Filter Row
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(attrs) { key ->
                    FilterChip(
                        selected = attrFilter == key,
                        onClick = { attrFilter = key },
                        label = { Text(key, fontWeight = FontWeight.SemiBold) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricBlue.copy(alpha = 0.14f),
                            selectedLabelColor = ElectricBlue
                        )
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                VipCard {
                    EmptyStateView(
                        title = "No matching results",
                        subtitle = "Try clearing the search query or selecting a different filter chip.",
                        icon = Icons.Rounded.FilterList
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { entry ->
                VipCard(padding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        WingoNumberBall(number = entry.number, size = 40.dp)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                StatusPill(
                                    label = if (entry.gameMode == GameMode.WINGO_30S) "30S" else "1M",
                                    tone = "INFO"
                                )
                                MonospacePeriodTag(period = entry.periodNumber)
                            }
                            Text(
                                text = "${DateTimeFmt.formatDateTime(entry.recordedAtMillis)} • ${if (entry.source == "ADMIN_ENTRY") "Admin Entry" else "Practice"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateText
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            BigSmallChip(entry.sizeLabel)
                            ColorDotChip(entry.primaryColor, entry.hasViolet)
                        }
                    }
                }
            }
        }
    }
}

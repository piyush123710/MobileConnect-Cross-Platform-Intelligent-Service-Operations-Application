package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CategoryPassStat
import com.example.data.ValidationScenarioEntity
import com.example.ui.BatchRunState
import com.example.ui.OverviewSnapshot
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.OpsCard
import com.example.ui.components.PassRateRingChart
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.LocalOpsColors
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MonoMetricStyle

@Composable
fun QaSuiteScreen(
    overview: OverviewSnapshot,
    scenarios: List<ValidationScenarioEntity>,
    categoryStats: List<CategoryPassStat>,
    qaQuery: String,
    qaCategoryFilter: String,
    qaPlatformFilter: String,
    qaRunState: BatchRunState,
    runningScenarioId: Long?,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onPlatformChange: (String) -> Unit,
    onRunFullSuite: () -> Unit,
    onScenarioClick: (ValidationScenarioEntity) -> Unit,
    onRunSingleScenario: (ValidationScenarioEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ops = LocalOpsColors.current
    val categories = listOf("All", "Performance", "API Integration", "Reliability", "UI Responsiveness", "Data Sync")
    val platforms = listOf("All", "Android", "iOS", "React Native", "Flutter")

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "CROSS-PLATFORM QA",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "${overview.totalScenarios} Validation Scenarios",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                Button(
                    onClick = onRunFullSuite,
                    enabled = !qaRunState.isRunning,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("qa_run_suite_button"),
                ) {
                    Icon(Icons.Filled.PlaylistPlay, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (qaRunState.isRunning) "Running..." else "Run All")
                }
            }
        }

        // Pass Rate Ring + Category Breakdown Card
        item {
            OpsCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    PassRateRingChart(
                        passed = overview.passedScenarios,
                        warning = overview.warningScenarios,
                        failed = overview.failedScenarios,
                        total = overview.totalScenarios,
                        modifier = Modifier.size(96.dp),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Passed", style = MaterialTheme.typography.bodySmall, color = ops.success)
                            Text("${overview.passedScenarios}", style = MonoMetricStyle, color = ops.success)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Warnings", style = MaterialTheme.typography.bodySmall, color = ops.warning)
                            Text("${overview.warningScenarios}", style = MonoMetricStyle, color = ops.warning)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Failed", style = MaterialTheme.typography.bodySmall, color = ops.danger)
                            Text("${overview.failedScenarios}", style = MonoMetricStyle, color = ops.danger)
                        }

                        if (categoryStats.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .padding(vertical = 2.dp)
                                    .background(ops.border)
                            )
                            Text(
                                text = "${categoryStats.size} test domains • 4 target runtimes",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // Batch Progress HUD
        if (qaRunState.isRunning) {
            item {
                OpsCard(contentPadding = PaddingValues(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = qaRunState.message,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "${(qaRunState.progress * 100).toInt()}%",
                                style = MonoMetricStyle,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { qaRunState.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp)),
                        )
                    }
                }
            }
        }

        // Search & Filters
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = qaQuery,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_qa_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    },
                    trailingIcon = {
                        if (qaQuery.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_clear_search))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = ops.border,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("qa_search_input"),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = qaCategoryFilter == cat,
                            onClick = { onCategoryChange(cat) },
                            label = { Text(cat, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    platforms.forEach { plat ->
                        FilterChip(
                            selected = qaPlatformFilter == plat,
                            onClick = { onPlatformChange(plat) },
                            label = { Text(plat, style = MaterialTheme.typography.labelMedium) },
                        )
                    }
                }
            }
        }

        // Scenario rows
        if (scenarios.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No matching scenarios",
                    subtitle = "Try adjusting the category, platform, or search filters.",
                )
            }
        } else {
            items(scenarios, key = { "qa_${it.id}" }) { scenario ->
                val isRunning = runningScenarioId == scenario.id
                OpsCard(
                    onClick = { onScenarioClick(scenario) },
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = scenario.scenarioCode,
                                    style = MonoCodeStyle,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = "${scenario.priority} • ${scenario.targetPlatform}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = scenario.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${scenario.category} • ${scenario.assertionsPassed}/${scenario.assertionsTotal} assertions • ${scenario.durationMs}ms",
                                style = MonoCodeStyle.copy(fontSize = 10.sp),
                                color = ops.subtleText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            SemanticStatusPill(status = scenario.status)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = formatRelativeTime(scenario.lastRunAt),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                IconButton(
                                    onClick = { onRunSingleScenario(scenario) },
                                    enabled = runningScenarioId == null && !qaRunState.isRunning,
                                    modifier = Modifier.testTag("run_qa_${scenario.scenarioCode.lowercase()}"),
                                ) {
                                    if (isRunning) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = stringResource(R.string.cd_run_scenario),
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

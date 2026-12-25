package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Api
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.PlatformCount
import com.example.data.ServiceTicketEntity
import com.example.data.SyncLogEntity
import com.example.ui.AppTab
import com.example.ui.BatchRunState
import com.example.ui.OverviewSnapshot
import com.example.ui.components.HttpMethodBadge
import com.example.ui.components.KpiBentoCard
import com.example.ui.components.OpsCard
import com.example.ui.components.PlatformDistributionCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.StatusPill
import com.example.ui.components.ThroughputSparkline
import com.example.ui.components.formatNumber
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.LocalOpsColors
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MonoMetricStyle

@Composable
fun OverviewScreen(
    overview: OverviewSnapshot,
    platformBreakdown: List<PlatformCount>,
    recentTickets: List<ServiceTicketEntity>,
    recentSyncLogs: List<SyncLogEntity>,
    throughputSeries: List<Float>,
    apiSyncState: BatchRunState,
    onNavigateTab: (AppTab) -> Unit,
    onSyncAllApis: () -> Unit,
    onOpenScreenCatalog: () -> Unit,
    onOpenProfileSheet: () -> Unit,
    onTicketClick: (ServiceTicketEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ops = LocalOpsColors.current
    val previewHero = if (LocalInspectionMode.current) painterResource(R.drawable.img_ops_hero_1798197244643) else null
    val previewAvatar = if (LocalInspectionMode.current) painterResource(R.drawable.img_operator_avatar_1798197247008) else null

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Executive top bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "OPERATIONS CONSOLE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "MobileConnect",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                Surface(
                    onClick = onOpenProfileSheet,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, ops.border),
                    modifier = Modifier.testTag("profile_avatar_button"),
                ) {
                    AsyncImage(
                        model = R.drawable.img_operator_avatar_1798197247008,
                        contentDescription = stringResource(R.string.cd_operator_avatar),
                        placeholder = previewAvatar,
                        error = previewAvatar,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape),
                    )
                }
            }
        }

        // Hero Banner
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, ops.border.copy(alpha = 0.5f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(178.dp),
                ) {
                    AsyncImage(
                        model = R.drawable.img_ops_hero_1798197244643,
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        placeholder = previewHero,
                        error = previewHero,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(ops.heroScrimStart, ops.heroScrimEnd)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            StatusPill(
                                text = stringResource(R.string.hero_badge),
                                color = Color(0xFF7DD3FC),
                                containerColor = Color(0x330EA5E9),
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "${formatNumber(overview.totalCustomers)} Indexed Records",
                                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 21.sp),
                                color = ops.heroOnSurface,
                            )
                            Text(
                                text = stringResource(R.string.hero_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = ops.heroSubtitle,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onSyncAllApis,
                                enabled = !apiSyncState.isRunning,
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier.testTag("hero_sync_all_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CloudSync,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (apiSyncState.isRunning) "Syncing..." else "Sync All APIs",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }

                            OutlinedButton(
                                onClick = onOpenScreenCatalog,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0x55FFFFFF)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                modifier = Modifier.testTag("hero_screens_catalog_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.GridView,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "32 Screens",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sync progress indicator if active
        if (apiSyncState.isRunning) {
            item {
                OpsCard(contentPadding = PaddingValues(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = apiSyncState.message,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "${(apiSyncState.progress * 100).toInt()}%",
                                style = MonoMetricStyle,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { apiSyncState.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp)),
                        )
                    }
                }
            }
        }

        // 2x2 KPI Bento Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    KpiBentoCard(
                        label = "Customer Records",
                        value = formatNumber(overview.totalCustomers),
                        subtitle = "${formatNumber(overview.activeCustomers)} active",
                        icon = Icons.Filled.People,
                        accentColor = ops.info,
                        accentContainer = ops.infoContainer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_customers"),
                        onClick = { onNavigateTab(AppTab.RECORDS) },
                    )
                    KpiBentoCard(
                        label = "Open Tickets",
                        value = formatNumber(overview.openTickets),
                        subtitle = "${overview.criticalTickets} critical SLA",
                        icon = Icons.Filled.ConfirmationNumber,
                        accentColor = if (overview.criticalTickets > 0) ops.danger else ops.warning,
                        accentContainer = if (overview.criticalTickets > 0) ops.dangerContainer else ops.warningContainer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_tickets"),
                        onClick = { onNavigateTab(AppTab.RECORDS) },
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    KpiBentoCard(
                        label = "REST Workflows",
                        value = "${overview.healthyEndpoints}/${overview.totalEndpoints}",
                        subtitle = "${overview.avgLatencyMs}ms avg latency",
                        icon = Icons.Filled.Api,
                        accentColor = ops.success,
                        accentContainer = ops.successContainer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_apis"),
                        onClick = { onNavigateTab(AppTab.APIS) },
                    )
                    KpiBentoCard(
                        label = "QA Pass Rate",
                        value = if (overview.totalScenarios > 0) {
                            "${(overview.passedScenarios * 100) / overview.totalScenarios}%"
                        } else "0%",
                        subtitle = "${overview.passedScenarios}/${overview.totalScenarios} passed",
                        icon = Icons.Filled.VerifiedUser,
                        accentColor = ops.purple,
                        accentContainer = ops.purpleContainer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_qa"),
                        onClick = { onNavigateTab(AppTab.QA) },
                    )
                }
            }
        }

        // Throughput Sparkline Card
        item {
            OpsCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Sync Throughput (req/min)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Live Java backend microservice window",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Bolt,
                                contentDescription = null,
                                tint = ops.success,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "${throughputSeries.lastOrNull()?.toInt() ?: 0}/m",
                                style = MonoMetricStyle,
                                color = ops.success,
                            )
                        }
                    }

                    ThroughputSparkline(
                        values = throughputSeries,
                        lineColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(108.dp),
                    )
                }
            }
        }

        // Cross-Platform Footprint
        if (platformBreakdown.isNotEmpty()) {
            item {
                PlatformDistributionCard(
                    breakdown = platformBreakdown,
                    totalRecords = overview.totalCustomers,
                )
            }
        }

        // Priority Service Queue preview
        item {
            SectionHeader(
                title = "Priority Service Queue",
                trailing = {
                    TextButton(
                        onClick = { onNavigateTab(AppTab.RECORDS) },
                        modifier = Modifier.testTag("overview_view_queue_button"),
                    ) {
                        Text("View all")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            )
        }

        items(recentTickets, key = { "ticket_${it.id}" }) { ticket ->
            OpsCard(
                onClick = { onTicketClick(ticket) },
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(42.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                when (ticket.priority) {
                                    "Critical" -> ops.danger
                                    "High" -> ops.warning
                                    else -> ops.info
                                }
                            )
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = ticket.ticketCode,
                                style = MonoCodeStyle,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "• ${ticket.slaHoursRemaining}h SLA",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = ticket.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${ticket.customerName} • ${ticket.assignee}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    SemanticStatusPill(status = ticket.status)
                }
            }
        }

        // Recent Sync Activity
        item {
            SectionHeader(
                title = "Recent Sync Audit",
                trailing = {
                    TextButton(onClick = { onNavigateTab(AppTab.APIS) }) {
                        Text("Inspect APIs")
                    }
                }
            )
        }

        item {
            OpsCard(contentPadding = PaddingValues(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    recentSyncLogs.take(5).forEachIndexed { idx, log ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            HttpMethodBadge(method = log.method)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = log.endpointPath,
                                    style = MonoCodeStyle,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = log.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${log.latencyMs}ms",
                                    style = MonoMetricStyle.copy(fontSize = 11.sp),
                                    color = ops.success,
                                )
                                Text(
                                    text = formatRelativeTime(log.timestamp),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        if (idx < recentSyncLogs.take(5).lastIndex) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(ops.border.copy(alpha = 0.65f))
                            )
                        }
                    }
                }
            }
        }
    }
}

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CustomerRecordEntity
import com.example.data.ServiceTicketEntity
import com.example.ui.CustomerFilterState
import com.example.ui.RecordSubTab
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.OpsCard
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.StatusPill
import com.example.ui.components.formatNumber
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.LocalOpsColors
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MonoMetricStyle
import java.util.Locale

@Composable
fun RecordsScreen(
    subTab: RecordSubTab,
    customers: List<CustomerRecordEntity>,
    matchedCustomerCount: Int,
    customerFilter: CustomerFilterState,
    tickets: List<ServiceTicketEntity>,
    ticketQuery: String,
    ticketStatusFilter: String,
    onSelectSubTab: (RecordSubTab) -> Unit,
    onCustomerQueryChange: (String) -> Unit,
    onCustomerStatusChange: (String) -> Unit,
    onCustomerPlatformChange: (String) -> Unit,
    onLoadMoreCustomers: () -> Unit,
    onTicketQueryChange: (String) -> Unit,
    onTicketStatusChange: (String) -> Unit,
    onCustomerClick: (CustomerRecordEntity) -> Unit,
    onTicketClick: (ServiceTicketEntity) -> Unit,
    onCreateCustomer: () -> Unit,
    onCreateTicket: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ops = LocalOpsColors.current
    val customerStatuses = listOf("All", "Active", "Pending", "Syncing", "Escalated")
    val platforms = listOf("All", "Android", "iOS", "React Native", "Flutter")
    val ticketStatuses = listOf("All", "Open", "In Progress", "Escalated", "Resolved")

    Column(modifier = modifier.fillMaxSize()) {
        // Header + segmented switcher
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "SQLITE DIRECTORY",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = if (subTab == RecordSubTab.CUSTOMERS) {
                            "${formatNumber(matchedCustomerCount)} Customers"
                        } else {
                            "${formatNumber(tickets.size)} Service Tickets"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                Button(
                    onClick = { if (subTab == RecordSubTab.CUSTOMERS) onCreateCustomer() else onCreateTicket() },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("records_create_button"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (subTab == RecordSubTab.CUSTOMERS) "Customer" else "Ticket")
                }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                RecordSubTab.entries.forEachIndexed { index, tab ->
                    SegmentedButton(
                        selected = subTab == tab,
                        onClick = { onSelectSubTab(tab) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = RecordSubTab.entries.size),
                        modifier = Modifier.testTag("records_subtab_${tab.name.lowercase(Locale.US)}"),
                    ) {
                        Text(tab.label, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            val currentQuery = if (subTab == RecordSubTab.CUSTOMERS) customerFilter.query else ticketQuery
            OutlinedTextField(
                value = currentQuery,
                onValueChange = {
                    if (subTab == RecordSubTab.CUSTOMERS) onCustomerQueryChange(it) else onTicketQueryChange(it)
                },
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_records_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                trailingIcon = {
                    if (currentQuery.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                if (subTab == RecordSubTab.CUSTOMERS) onCustomerQueryChange("") else onTicketQueryChange("")
                            }
                        ) {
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
                    .testTag("records_search_input"),
            )

            // Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (subTab == RecordSubTab.CUSTOMERS) {
                    customerStatuses.forEach { status ->
                        FilterChip(
                            selected = customerFilter.status == status,
                            onClick = { onCustomerStatusChange(status) },
                            label = { Text(status, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                            modifier = Modifier.testTag("filter_status_${status.lowercase(Locale.US)}"),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(28.dp)
                            .align(Alignment.CenterVertically)
                            .background(ops.border)
                    )
                    platforms.drop(1).forEach { platform ->
                        val selected = customerFilter.platform == platform
                        FilterChip(
                            selected = selected,
                            onClick = { onCustomerPlatformChange(if (selected) "All" else platform) },
                            label = { Text(platform, style = MaterialTheme.typography.labelMedium) },
                        )
                    }
                } else {
                    ticketStatuses.forEach { status ->
                        FilterChip(
                            selected = ticketStatusFilter == status,
                            onClick = { onTicketStatusChange(status) },
                            label = { Text(status, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                        )
                    }
                }
            }
        }

        // Scrollable Results
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (subTab == RecordSubTab.CUSTOMERS) {
                if (customers.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No matching customer records",
                            subtitle = "Try clearing your search or choosing another status or platform filter.",
                        )
                    }
                } else {
                    items(customers, key = { "cust_${it.id}" }) { record ->
                        CustomerRowCard(record = record, onClick = { onCustomerClick(record) })
                    }
                    if (customers.size < matchedCustomerCount) {
                        item {
                            OutlinedButton(
                                onClick = onLoadMoreCustomers,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .testTag("load_more_customers_button"),
                            ) {
                                Icon(Icons.Filled.ExpandMore, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Showing ${customers.size} of ${formatNumber(matchedCustomerCount)} • Load 40 more",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                }
            } else {
                if (tickets.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No matching service tickets",
                            subtitle = "Create a new ticket or adjust the status filter above.",
                        )
                    }
                } else {
                    items(tickets, key = { "tix_${it.id}" }) { ticket ->
                        TicketRowCard(ticket = ticket, onClick = { onTicketClick(ticket) })
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerRowCard(
    record: CustomerRecordEntity,
    onClick: () -> Unit,
) {
    val ops = LocalOpsColors.current
    val initials = record.fullName
        .split(" ")
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")

    OpsCard(
        onClick = onClick,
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
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = record.fullName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Text(
                        text = record.recordCode,
                        style = MonoCodeStyle.copy(fontSize = 10.5.sp),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = "${record.organization} • ${record.region}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(0.5.dp, ops.border),
                    ) {
                        Text(
                            text = record.platform,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                    Text(
                        text = "${record.tier} • ${String.format(Locale.US, "%.1f", record.slaScore)}% SLA",
                        style = MonoMetricStyle.copy(fontSize = 10.5.sp),
                        color = ops.subtleText,
                        maxLines = 1,
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SemanticStatusPill(status = record.status)
                Text(
                    text = "${record.activeServices} svc",
                    style = MonoCodeStyle.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun TicketRowCard(
    ticket: ServiceTicketEntity,
    onClick: () -> Unit,
) {
    val ops = LocalOpsColors.current
    OpsCard(
        onClick = onClick,
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = ticket.ticketCode,
                        style = MonoCodeStyle,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    SemanticStatusPill(status = ticket.priority)
                }
                SemanticStatusPill(status = ticket.status)
            }

            Text(
                text = ticket.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${ticket.customerName} (${ticket.customerCode})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                StatusPill(
                    text = "${ticket.slaHoursRemaining}h left",
                    color = if (ticket.slaHoursRemaining <= 4) ops.danger else ops.info,
                    containerColor = if (ticket.slaHoursRemaining <= 4) ops.dangerContainer else ops.infoContainer,
                    showDot = false,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = ticket.endpointRef,
                    style = MonoCodeStyle.copy(fontSize = 10.5.sp),
                    color = ops.subtleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${ticket.assignee} • ${formatRelativeTime(ticket.updatedAt)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

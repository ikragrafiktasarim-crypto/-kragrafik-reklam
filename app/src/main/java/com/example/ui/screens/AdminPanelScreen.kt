package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.*
import com.example.ui.components.IkraTopAppBar
import com.example.ui.components.OrderStatusBadge
import com.example.ui.theme.*
import com.example.ui.viewmodel.AdminViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    viewModel: AdminViewModel,
    onBackClick: () -> Unit,
    onTrackOrderClick: (String) -> Unit
) {
    val isAuthenticated by viewModel.isAdminAuthenticated.collectAsState()
    val authError by viewModel.adminAuthError.collectAsState()
    val pinInput by viewModel.adminPinInput.collectAsState()

    val allOrders by viewModel.allOrders.collectAsState()
    val allCategories by viewModel.allCategories.collectAsState()
    val allServices by viewModel.allServices.collectAsState()
    val allProfiles by viewModel.allProfiles.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            IkraTopAppBar(
                title = "İKRA Yönetici Paneli",
                showBackButton = true,
                onBackClick = onBackClick,
                actions = {
                    if (isAuthenticated) {
                        IconButton(onClick = { viewModel.logoutAdmin() }) {
                            Icon(imageVector = Icons.Default.Logout, contentDescription = "Çıkış Yap", tint = Color.White)
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (!isAuthenticated) {
                // Admin PIN Entry Mode
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(NavyPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = LogoOrange, modifier = Modifier.size(36.dp))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Yönetici Paneli Girişi",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, color = NavyPrimary)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Lütfen yönetici şifrenizi (PIN) giriniz.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondaryLight
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { viewModel.adminPinInput.value = it },
                        label = { Text("Yönetici PIN Kodu") },
                        placeholder = { Text("1234") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = NavyPrimary,
                            unfocusedBorderColor = CardBorder
                        ),
                        singleLine = true
                    )

                    if (authError.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = authError, color = Color.Red, style = MaterialTheme.typography.bodySmall)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { viewModel.authenticateAdmin(pinInput) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, LogoOrange.copy(alpha = 0.5f))
                    ) {
                        Text("Giriş Yap", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White))
                    }
                }
            } else {
                // Admin Management Tabs Mode (5 Tabs)
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    ScrollableTabRow(
                        selectedTabIndex = selectedTabIndex,
                        containerColor = NavyPrimary,
                        contentColor = Color.White,
                        edgePadding = 12.dp
                    ) {
                        Tab(
                            selected = selectedTabIndex == 0,
                            onClick = { selectedTabIndex = 0 },
                            text = { Text("Dashboard", fontWeight = FontWeight.Bold) },
                            icon = { Icon(Icons.Default.Dashboard, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                        Tab(
                            selected = selectedTabIndex == 1,
                            onClick = { selectedTabIndex = 1 },
                            text = { Text("Siparişler (${allOrders.size})", fontWeight = FontWeight.Bold) },
                            icon = { Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                        Tab(
                            selected = selectedTabIndex == 2,
                            onClick = { selectedTabIndex = 2 },
                            text = { Text("Müşteriler (${allProfiles.size})", fontWeight = FontWeight.Bold) },
                            icon = { Icon(Icons.Default.People, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                        Tab(
                            selected = selectedTabIndex == 3,
                            onClick = { selectedTabIndex = 3 },
                            text = { Text("Hizmet Kataloğu", fontWeight = FontWeight.Bold) },
                            icon = { Icon(Icons.Default.Category, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                        Tab(
                            selected = selectedTabIndex == 4,
                            onClick = { selectedTabIndex = 4 },
                            text = { Text("Supabase Ayarları", fontWeight = FontWeight.Bold) },
                            icon = { Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                    }

                    when (selectedTabIndex) {
                        0 -> AdminDashboardTab(
                            allOrders = allOrders,
                            allProfiles = allProfiles,
                            onNavigateToOrders = { selectedTabIndex = 1 }
                        )
                        1 -> AdminOrdersTab(
                            viewModel = viewModel,
                            allOrders = allOrders,
                            onTrackOrderClick = onTrackOrderClick
                        )
                        2 -> AdminCustomersTab(profiles = allProfiles)
                        3 -> AdminServicesTab(viewModel = viewModel, categories = allCategories, services = allServices)
                        4 -> AdminSupabaseTab(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

// Tab 0: Admin Dashboard Overview
@Composable
fun AdminDashboardTab(
    allOrders: List<Order>,
    allProfiles: List<Profile>,
    onNavigateToOrders: () -> Unit
) {
    val totalCustomers = allProfiles.size
    val totalOrders = allOrders.size
    val pendingOrders = allOrders.count {
        it.status == OrderStatus.RECEIVED ||
        it.status == OrderStatus.DESIGNING ||
        it.status == OrderStatus.PENDING_APPROVAL ||
        it.status == OrderStatus.QUOTING
    }
    val productionOrders = allOrders.count {
        it.status == OrderStatus.IN_PRODUCTION ||
        it.status == OrderStatus.PRINTING
    }
    val readyOrders = allOrders.count { it.status == OrderStatus.READY }
    val deliveredOrders = allOrders.count { it.status == OrderStatus.DELIVERED }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Yönetim Paneli Özet Göstergeleri",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black, color = NavyPrimary)
        )

        // Stat Grid Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DashboardStatCard(
                title = "Toplam Müşteri",
                count = totalCustomers.toString(),
                icon = Icons.Default.People,
                backgroundColor = Color(0xFFE3F2FD),
                contentColor = Color(0xFF1565C0),
                modifier = Modifier.weight(1f)
            )
            DashboardStatCard(
                title = "Toplam Sipariş",
                count = totalOrders.toString(),
                icon = Icons.Default.ShoppingBag,
                backgroundColor = Color(0xFFFFF3E0),
                contentColor = Color(0xFFE65100),
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DashboardStatCard(
                title = "Bekleyen / Onay",
                count = pendingOrders.toString(),
                icon = Icons.Default.HourglassTop,
                backgroundColor = Color(0xFFFFF8E1),
                contentColor = Color(0xFFF57F17),
                modifier = Modifier.weight(1f)
            )
            DashboardStatCard(
                title = "Üretimde",
                count = productionOrders.toString(),
                icon = Icons.Default.PrecisionManufacturing,
                backgroundColor = Color(0xFFEDE7F6),
                contentColor = Color(0xFF512DA8),
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DashboardStatCard(
                title = "Teslime Hazır",
                count = readyOrders.toString(),
                icon = Icons.Default.CheckCircle,
                backgroundColor = Color(0xFFE8F5E9),
                contentColor = Color(0xFF2E7D32),
                modifier = Modifier.weight(1f)
            )
            DashboardStatCard(
                title = "Teslim Edildi",
                count = deliveredOrders.toString(),
                icon = Icons.Default.LocalShipping,
                backgroundColor = Color(0xFFE0F2F1),
                contentColor = Color(0xFF00695C),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Quick Order Search & Navigation Button
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateToOrders() },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = NavyPrimary),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Tüm Siparişleri ve Durumları Yönet",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                    )
                    Text(
                        text = "Arama yapın, sipariş durumunu, ödeme ve teslimat tarihini güncelleyin.",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.8f))
                    )
                }
                Icon(
                    imageVector = Icons.Default.ArrowForwardIos,
                    contentDescription = null,
                    tint = LogoOrange,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun DashboardStatCard(
    title: String,
    count: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        border = androidx.compose.foundation.BorderStroke(1.dp, contentColor.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = contentColor)
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(contentColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
                }
            }

            Text(
                text = count,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black, color = contentColor)
            )
        }
    }
}

// Tab 1: Admin Orders Management List & Filters
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminOrdersTab(
    viewModel: AdminViewModel,
    allOrders: List<Order>,
    onTrackOrderClick: (String) -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedStatusFilter by viewModel.selectedStatusFilter.collectAsState()
    val selectedOrderDetails by viewModel.selectedOrderDetails.collectAsState()

    val editingPaymentStatus by viewModel.editingPaymentStatus.collectAsState()
    val editingDeliveryDate by viewModel.editingDeliveryDate.collectAsState()
    val editingAdminNotes by viewModel.editingAdminNotes.collectAsState()
    val newStatusSelection by viewModel.newStatusSelection.collectAsState()

    var showManagementModal by remember { mutableStateOf(false) }

    // Filter logic
    val filteredOrders = remember(allOrders, searchQuery, selectedStatusFilter) {
        allOrders.filter { order ->
            val matchesSearch = searchQuery.isBlank() ||
                    order.orderCode.contains(searchQuery, ignoreCase = true) ||
                    order.customerName.contains(searchQuery, ignoreCase = true) ||
                    order.customerPhone.contains(searchQuery, ignoreCase = true) ||
                    order.companyName.contains(searchQuery, ignoreCase = true)

            val matchesStatus = selectedStatusFilter == null || order.status == selectedStatusFilter

            matchesSearch && matchesStatus
        }
    }

    if (showManagementModal && selectedOrderDetails != null) {
        val fullOrder = selectedOrderDetails!!
        val order = fullOrder.order
        val items = fullOrder.items

        AlertDialog(
            onDismissRequest = { showManagementModal = false },
            title = {
                Column {
                    Text("Sipariş Yönetimi - ${order.orderCode}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = NavyPrimary))
                    Text("Müşteri: ${order.customerName} (${order.customerPhone})", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondaryLight))
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Service Details Summary
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFFF8F9FA),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = "Sipariş İçeriği:", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = NavyPrimary))
                            items.forEach { item ->
                                Text(text = "• ${item.serviceName}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                                if (item.dimensionsText.isNotBlank()) {
                                    Text(text = "Ölçü: ${item.dimensionsText}", style = MaterialTheme.typography.labelSmall)
                                }
                                if (item.configurationsJson.isNotBlank() && item.configurationsJson != "{}") {
                                    Text(text = "Seçenekler: ${item.configurationsJson}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            if (order.customerNotes.isNotBlank()) {
                                Text(text = "Müşteri Notu: ${order.customerNotes}", style = MaterialTheme.typography.labelSmall.copy(color = LogoOrange))
                            }
                        }
                    }

                    HorizontalDivider()

                    // Editable Field 1: Order Status
                    Text("1. Sipariş Durumu Seçiniz:", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = NavyPrimary))
                    OrderStatus.TRACKING_STEPS.forEach { status ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.newStatusSelection.value = status }
                        ) {
                            RadioButton(
                                selected = newStatusSelection == status,
                                onClick = { viewModel.newStatusSelection.value = status },
                                colors = RadioButtonDefaults.colors(selectedColor = LogoOrange)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = status.label, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    HorizontalDivider()

                    // Editable Field 2: Payment Status
                    Text("2. Ödeme Durumu Seçiniz:", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = NavyPrimary))
                    val paymentOptions = listOf("Teklif Aşaması", "Ödeme Bekliyor", "Ödendi")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        paymentOptions.forEach { pOption ->
                            FilterChip(
                                selected = editingPaymentStatus == pOption,
                                onClick = { viewModel.editingPaymentStatus.value = pOption },
                                label = { Text(pOption, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = LogoOrange,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    // Editable Field 3: Estimated Delivery Date
                    OutlinedTextField(
                        value = editingDeliveryDate,
                        onValueChange = { viewModel.editingDeliveryDate.value = it },
                        label = { Text("Tahmini Teslim Tarihi") },
                        placeholder = { Text("18 Ağustos 2026") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    // Editable Field 4: Admin Notes
                    OutlinedTextField(
                        value = editingAdminNotes,
                        onValueChange = { viewModel.editingAdminNotes.value = it },
                        label = { Text("Yönetici Açıklaması / Süreç Notu") },
                        placeholder = { Text("Tasarım onaylandı, CNC imalat aşamasında...") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateOrderAdminDetails()
                        showManagementModal = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = Color.White)
                ) {
                    Text("GÜNCELLE VE MÜŞTERİYE GÖNDER", fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showManagementModal = false }) {
                    Text("Kapat", color = NavyPrimary)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Search TextField
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.searchQuery.value = it },
            label = { Text("Sipariş No, Müşteri Adı veya Telefon Ara") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = NavyPrimary) },
            trailingIcon = {
                if (searchQuery.isNotBlank()) {
                    IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Temizle")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = NavyPrimary,
                unfocusedBorderColor = CardBorder
            ),
            singleLine = true
        )

        // Filter Chips Bar
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                FilterChip(
                    selected = selectedStatusFilter == null,
                    onClick = { viewModel.selectedStatusFilter.value = null },
                    label = { Text("Tümü (${allOrders.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NavyPrimary,
                        selectedLabelColor = Color.White
                    )
                )
            }

            items(OrderStatus.TRACKING_STEPS) { status ->
                val count = allOrders.count { it.status == status }
                FilterChip(
                    selected = selectedStatusFilter == status,
                    onClick = { viewModel.selectedStatusFilter.value = if (selectedStatusFilter == status) null else status },
                    label = { Text("${status.label} ($count)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = LogoOrange,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        // Orders List
        if (filteredOrders.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Arama kriterlerinize uygun sipariş bulunamadı.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondaryLight)
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredOrders) { order ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = order.orderCode, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = NavyPrimary))
                                    Text(
                                        text = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr")).format(Date(order.createdAt)),
                                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondaryLight)
                                    )
                                }
                                OrderStatusBadge(status = order.status)
                            }

                            HorizontalDivider(color = CardBorder.copy(alpha = 0.5f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(text = "Müşteri: ${order.customerName}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                    Text(text = "Tel: ${order.customerPhone}", style = MaterialTheme.typography.bodySmall)
                                    if (order.companyName.isNotBlank()) {
                                        Text(text = "Firma: ${order.companyName}", style = MaterialTheme.typography.labelSmall)
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(text = "Teslimat: ${order.getFormattedDeliveryDate()}", style = MaterialTheme.typography.labelSmall.copy(color = NavyPrimary, fontWeight = FontWeight.Bold))
                                    Text(
                                        text = if (order.totalPrice > 0) "₺%,.2f".format(order.totalPrice) else "Teklif",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = LogoOrange)
                                    )
                                    Surface(
                                        color = if (order.paymentStatus == "Ödendi") Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = order.getFormattedPaymentStatus(),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (order.paymentStatus == "Ödendi") Color(0xFF2E7D32) else Color(0xFFE65100),
                                                fontWeight = FontWeight.Bold
                                            ),
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onTrackOrderClick(order.orderCode) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, NavyPrimary)
                                ) {
                                    Text("Takip Detayı", style = MaterialTheme.typography.labelSmall.copy(color = NavyPrimary))
                                }

                                Button(
                                    onClick = {
                                        viewModel.selectOrderForStatusEdit(order.id)
                                        showManagementModal = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = Color.White),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Siparişi Yönet", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color.White))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Tab 2: Admin Customers List
@Composable
fun AdminCustomersTab(profiles: List<Profile>) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(profiles) { profile ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = profile.fullName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = NavyPrimary))
                        Surface(
                            color = if (profile.role == UserRole.ADMIN) NavyPrimary else Color(0xFFF0F4F8),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (profile.role == UserRole.ADMIN) "YÖNETİCİ" else "MÜŞTERİ",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (profile.role == UserRole.ADMIN) Color.White else NavyPrimary,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (profile.companyName.isNotBlank()) {
                        Text(text = "Firma: ${profile.companyName}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                    }
                    Text(text = "Tel: ${profile.phone}", style = MaterialTheme.typography.bodyMedium)
                    if (profile.email.isNotBlank()) {
                        Text(text = "E-Posta: ${profile.email}", style = MaterialTheme.typography.bodySmall)
                    }
                    if (profile.address.isNotBlank()) {
                        Text(text = "Adres: ${profile.address}", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondaryLight))
                    }
                }
            }
        }
    }
}

// Tab 3: Admin Add Categories / Services & Dynamic Fields
@Composable
fun AdminServicesTab(
    viewModel: AdminViewModel,
    categories: List<ServiceCategory>,
    services: List<ServiceItem>
) {
    var categoryNameInput by remember { mutableStateOf("") }
    var categoryDescInput by remember { mutableStateOf("") }

    var selectedCatIdForService by remember { mutableStateOf(categories.firstOrNull()?.id ?: "") }
    var serviceNameInput by remember { mutableStateOf("") }
    var serviceDescInput by remember { mutableStateOf("") }

    var selectedServiceForField by remember { mutableStateOf(services.firstOrNull()?.id ?: "") }
    var fieldLabelInput by remember { mutableStateOf("") }
    var fieldTypeSelection by remember { mutableStateOf(FieldType.SELECT) }
    var fieldUnitInput by remember { mutableStateOf("") }
    var fieldOptionsInput by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section: Add New Category
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Yeni Hizmet Kategorisi Ekle", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = NavyPrimary))
                OutlinedTextField(
                    value = categoryNameInput,
                    onValueChange = { categoryNameInput = it },
                    label = { Text("Kategori Adı") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
                OutlinedTextField(
                    value = categoryDescInput,
                    onValueChange = { categoryDescInput = it },
                    label = { Text("Açıklama") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
                Button(
                    onClick = {
                        viewModel.addCategory(categoryNameInput, categoryDescInput)
                        categoryNameInput = ""
                        categoryDescInput = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Kategoriyi Kaydet", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        // Section: Add New Service / Product
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Kategoriye Yeni Hizmet / Ürün Ekle", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = NavyPrimary))

                Text("Ait Olduğu Kategori:", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, color = NavyPrimary))
                categories.forEach { cat ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedCatIdForService = cat.id }
                    ) {
                        RadioButton(selected = selectedCatIdForService == cat.id, onClick = { selectedCatIdForService = cat.id }, colors = RadioButtonDefaults.colors(selectedColor = LogoOrange))
                        Text(cat.name)
                    }
                }

                OutlinedTextField(
                    value = serviceNameInput,
                    onValueChange = { serviceNameInput = it },
                    label = { Text("Ürün / Hizmet Adı") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
                OutlinedTextField(
                    value = serviceDescInput,
                    onValueChange = { serviceDescInput = it },
                    label = { Text("Açıklama") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                Button(
                    onClick = {
                        viewModel.addService(selectedCatIdForService, serviceNameInput, serviceDescInput)
                        serviceNameInput = ""
                        serviceDescInput = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Hizmeti Kaydet", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        // Section: Add Dynamic Form Field
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Hizmet İçin Dinamik Form Alanı Ekle", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = NavyPrimary))

                Text("Hizmet Seçiniz:", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, color = NavyPrimary))
                services.take(5).forEach { srv ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedServiceForField = srv.id }
                    ) {
                        RadioButton(selected = selectedServiceForField == srv.id, onClick = { selectedServiceForField = srv.id }, colors = RadioButtonDefaults.colors(selectedColor = LogoOrange))
                        Text(srv.name)
                    }
                }

                OutlinedTextField(value = fieldLabelInput, onValueChange = { fieldLabelInput = it }, label = { Text("Alan Etiketi (Örn: Kağıt Türü, Selefon)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))
                OutlinedTextField(value = fieldUnitInput, onValueChange = { fieldUnitInput = it }, label = { Text("Birim (cm, mm, adet)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))
                OutlinedTextField(value = fieldOptionsInput, onValueChange = { fieldOptionsInput = it }, label = { Text("Seçenekler (Virgülle ayırın: Mat, Parlak, Tual)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))

                Button(
                    onClick = {
                        viewModel.addServiceField(selectedServiceForField, fieldLabelInput, fieldTypeSelection, fieldUnitInput, fieldOptionsInput)
                        fieldLabelInput = ""
                        fieldUnitInput = ""
                        fieldOptionsInput = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Dinamik Form Alanını Ekle", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

// Tab 4: Supabase Config Tab
@Composable
fun AdminSupabaseTab(viewModel: AdminViewModel) {
    val urlInput by viewModel.supabaseUrlInput.collectAsState()
    val keyInput by viewModel.supabaseKeyInput.collectAsState()
    val msg by viewModel.supabaseSaveMessage.collectAsState()

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Supabase Veritabanı Entegrasyonu",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = NavyPrimary)
                )

                Text(
                    text = "Uygulama arka planda hem lokal Room veritabanını kullanır hem de Supabase REST API ile senkronize çalışır.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryLight
                )

                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { viewModel.supabaseUrlInput.value = it },
                    label = { Text("Supabase URL") },
                    placeholder = { Text("https://xxx.supabase.co") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = keyInput,
                    onValueChange = { viewModel.supabaseKeyInput.value = it },
                    label = { Text("Supabase Anon API Key") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                if (msg.isNotBlank()) {
                    Text(text = msg, color = Color(0xFF2E7D32), style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                }

                Button(
                    onClick = { viewModel.saveSupabaseSettings() },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Supabase Bağlantısını Kaydet", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

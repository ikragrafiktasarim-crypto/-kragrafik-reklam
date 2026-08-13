package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.FullOrder
import com.example.data.model.OrderStatus
import com.example.ui.components.IkraTopAppBar
import com.example.ui.components.OrderStatusBadge
import com.example.ui.theme.*
import com.example.ui.viewmodel.OrderTrackingState
import com.example.ui.viewmodel.OrderTrackingViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderTrackingScreen(
    viewModel: OrderTrackingViewModel,
    initialOrderCode: String = "",
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val searchCode by viewModel.searchCode.collectAsState()
    val trackingState by viewModel.trackingState.collectAsState()

    val scrollState = rememberScrollState()

    LaunchedEffect(initialOrderCode) {
        if (initialOrderCode.isNotBlank()) {
            viewModel.searchCode.value = initialOrderCode
            viewModel.searchOrder(initialOrderCode)
        }
    }

    Scaffold(
        topBar = {
            IkraTopAppBar(
                title = "Sipariş Takibi",
                showBackButton = true,
                onBackClick = onBackClick
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Search Order Code Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavyPrimary)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Sipariş Kodu İle Sorgulama",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchCode,
                            onValueChange = { viewModel.searchCode.value = it.uppercase() },
                            placeholder = { Text("Örn: IKR-2026-0001", color = Color.White.copy(alpha = 0.5f)) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = LogoOrange,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                            )
                        )

                        Button(
                            onClick = { viewModel.searchOrder() },
                            colors = ButtonDefaults.buttonColors(containerColor = LogoOrange, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(54.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Search, contentDescription = "Sorgula", tint = Color.White)
                        }
                    }

                    // Sample Code Quick Tag
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Örnek Kod:",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.7f))
                        )
                        SuggestionChip(
                            onClick = {
                                viewModel.searchCode.value = "IKR-2026-0001"
                                viewModel.searchOrder("IKR-2026-0001")
                            },
                            label = { Text("IKR-2026-0001 (Demo)", style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontWeight = FontWeight.Bold)) },
                            colors = SuggestionChipDefaults.suggestionChipColors(containerColor = LogoOrange)
                        )
                    }
                }
            }

            // Tracking Results State Render
            when (trackingState) {
                is OrderTrackingState.Idle -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Lütfen sipariş kodunuzu girip sorgulayınız.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                is OrderTrackingState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = NavyPrimary)
                    }
                }

                is OrderTrackingState.NotFound -> {
                    val code = (trackingState as OrderTrackingState.NotFound).searchedCode
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(imageVector = Icons.Default.ErrorOutline, contentDescription = null, tint = Color.Red, modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "'$code' Kodlu Sipariş Bulunamadı",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.Red)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Lütfen sipariş kodunuzu kontrol edip tekrar deneyiniz.",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                is OrderTrackingState.Error -> {
                    val msg = (trackingState as OrderTrackingState.Error).message
                    Text(
                        text = msg,
                        color = Color.Red,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                is OrderTrackingState.Found -> {
                    val fullOrder = (trackingState as OrderTrackingState.Found).fullOrder
                    OrderTrackingDetailsCard(fullOrder = fullOrder)
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

// Order Details & Timeline Visualizer
@Composable
fun OrderTrackingDetailsCard(fullOrder: FullOrder) {
    val context = LocalContext.current
    val order = fullOrder.order
    val item = fullOrder.items.firstOrNull()
    val files = fullOrder.files
    val history = fullOrder.history

    val formattedCreatedDate = remember(order.createdAt) {
        SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("tr")).format(Date(order.createdAt))
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Status & Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = order.orderCode,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black, color = NavyPrimary)
                        )
                        Text(
                            text = "Sipariş Tarihi: $formattedCreatedDate",
                            style = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }

                    OrderStatusBadge(status = order.status)
                }

                HorizontalDivider()

                // Key Info Grid: Customer, Phone, Estimated Delivery, Price & Payment
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Müşteri Bilgisi:", style = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                            Text(text = order.customerName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                            if (order.companyName.isNotBlank()) {
                                Text(text = order.companyName, style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "İletişim Telefonu:", style = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                            Text(text = order.customerPhone, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                        }
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFFF8F9FA),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Tahmini Teslim Tarihi",
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondaryLight)
                                )
                                Text(
                                    text = order.getFormattedDeliveryDate(),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = NavyPrimary)
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Toplam Tutar / Ödeme Statusü",
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondaryLight)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (order.totalPrice > 0) "₺%,.2f".format(order.totalPrice) else "Teklif Aşaması",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = LogoOrange)
                                    )
                                    Surface(
                                        color = if (order.paymentStatus == "Ödendi") Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = order.getFormattedPaymentStatus(),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (order.paymentStatus == "Ödendi") Color(0xFF2E7D32) else Color(0xFFE65100),
                                                fontWeight = FontWeight.Bold
                                            ),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Ordered Product Details
        if (item != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Sipariş Edilen Hizmet ve Seçenekler",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = NavyPrimary)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = item.serviceName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text(text = "${item.quantity} Adet", style = MaterialTheme.typography.titleSmall.copy(color = LogoOrange, fontWeight = FontWeight.Bold))
                    }

                    if (item.dimensionsText.isNotBlank()) {
                        Text(text = "Ölçüler: ${item.dimensionsText}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                    }

                    if (item.configurationsJson.isNotBlank() && item.configurationsJson != "{}") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = NavyPrimary.copy(alpha = 0.04f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = "Seçilen Özellikler:", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = NavyPrimary))
                                val cleanConfig = item.configurationsJson
                                    .removePrefix("{").removeSuffix("}")
                                    .replace("\"", "").replace(",", "\n")
                                Text(text = cleanConfig, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    if (order.customerNotes.isNotBlank()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color(0xFFFFF8E1),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Müşteri Notu: ${order.customerNotes}",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFE65100), fontWeight = FontWeight.Medium),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Attached Files List
        if (files.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "Yüklenen Tasarım Dosyaları", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = NavyPrimary))
                    files.forEach { file ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.AttachFile, contentDescription = null, tint = NavyPrimary)
                            Text(text = file.fileName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                            Text(text = "(${file.fileSizeText})", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                        }
                    }
                }
            }
        }

        // Timeline Progress Stepper (Exact 6 Steps)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Müşteri Sipariş İlerleme Takibi",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = NavyPrimary)
                )

                val allSteps = OrderStatus.TRACKING_STEPS
                val currentStepIndex = order.status.stepIndex

                allSteps.forEachIndexed { index, stepStatus ->
                    val isCompleted = stepStatus.stepIndex < currentStepIndex || (order.status == OrderStatus.DELIVERED && stepStatus == OrderStatus.DELIVERED)
                    val isCurrent = stepStatus.stepIndex == currentStepIndex && !(order.status == OrderStatus.DELIVERED && stepStatus != OrderStatus.DELIVERED)

                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Timeline Node & Line
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isCurrent -> LogoOrange
                                            isCompleted -> StatusGreen
                                            else -> Color(0xFFE0E0E0)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isCompleted) {
                                    Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                } else {
                                    Text(text = "${index + 1}", style = MaterialTheme.typography.labelMedium.copy(color = if (isCurrent) Color.White else Color.Gray, fontWeight = FontWeight.Bold))
                                }
                            }

                            if (index < allSteps.size - 1) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(36.dp)
                                        .background(if (isCompleted) StatusGreen else Color(0xFFE0E0E0))
                                )
                            }
                        }

                        // Step Title & History Note
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(top = 2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${index + 1}. ${stepStatus.label}",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = if (isCurrent) FontWeight.Black else if (isCompleted) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isCurrent) NavyPrimary else if (isCompleted) Color.Black else Color.Gray
                                    )
                                )

                                if (isCurrent) {
                                    Surface(
                                        color = LogoOrange,
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(
                                            text = "Mevcut Durum",
                                            style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontWeight = FontWeight.Bold),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            // Show history notes if available for this status
                            val histEntry = history.find { it.status == stepStatus }
                            if (histEntry != null && histEntry.note.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = histEntry.note,
                                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                )
                            }
                        }
                    }
                }
            }
        }

        // WhatsApp Query Button
        Button(
            onClick = {
                try {
                    val msg = "Merhaba İKRA GRAFİK REKLAM, ${order.orderCode} kodlu siparişim hakkında sormak istediğim bir konu var."
                    val url = "https://api.whatsapp.com/send?phone=905448680502&text=${Uri.encode(msg)}"
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    context.startActivity(intent)
                } catch (e: Exception) {
                    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:05448680502"))
                    context.startActivity(dialIntent)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(imageVector = Icons.Default.Chat, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Bu Sipariş Hakkında WhatsApp'tan Yaz", style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold))
        }
    }
}

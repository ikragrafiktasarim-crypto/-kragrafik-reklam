package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.FullOrder
import com.example.ui.components.IkraTopAppBar
import com.example.ui.components.OrderStatusBadge
import com.example.ui.theme.*
import com.example.ui.viewmodel.AccountViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(
    viewModel: AccountViewModel,
    onOrderClick: (String) -> Unit,
    onAdminLoginClick: () -> Unit
) {
    val profile by viewModel.currentProfile.collectAsState()
    val userFullOrders by viewModel.userFullOrders.collectAsState()
    val profileSavedMessage by viewModel.profileSavedMessage.collectAsState()
    val authErrorMessage by viewModel.authErrorMessage.collectAsState()
    val selectedAuthTab by viewModel.selectedAuthTab.collectAsState()

    val fullName by viewModel.fullName.collectAsState()
    val phone by viewModel.phone.collectAsState()
    val email by viewModel.email.collectAsState()
    val password by viewModel.password.collectAsState()
    val companyName by viewModel.companyName.collectAsState()
    val address by viewModel.address.collectAsState()

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            IkraTopAppBar(
                title = if (profile != null) "Müşteri Hesabı & Siparişlerim" else "Kullanıcı Girişi / Kayıt",
                actions = {
                    IconButton(onClick = onAdminLoginClick) {
                        Icon(imageVector = Icons.Default.AdminPanelSettings, contentDescription = "Admin Paneli", tint = LogoOrange)
                    }
                }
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
            if (profile == null) {
                // AUTH SCREEN (LOGIN / SIGN UP)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = NavyPrimary)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(LogoOrange),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "İKRA GRAFİK REKLAM",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                                )
                                Text(
                                    text = "Müşteri Portalı & Sipariş Takibi",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.8f))
                                )
                            }
                        }
                    }
                }

                // TAB SELECTION (Giriş Yap / Kayıt Ol)
                TabRow(
                    selectedTabIndex = selectedAuthTab,
                    containerColor = Color.White,
                    contentColor = NavyPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    Tab(
                        selected = selectedAuthTab == 0,
                        onClick = {
                            viewModel.selectedAuthTab.value = 0
                            viewModel.clearSavedMessage()
                        },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text("Giriş Yap", fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                    Tab(
                        selected = selectedAuthTab == 1,
                        onClick = {
                            viewModel.selectedAuthTab.value = 1
                            viewModel.clearSavedMessage()
                        },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(imageVector = Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text("Kayıt Ol", fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                }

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
                        if (selectedAuthTab == 0) {
                            // LOGIN FORM
                            Text(
                                text = "Hesabınıza Giriş Yapın",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = NavyPrimary)
                            )

                            OutlinedTextField(
                                value = email,
                                onValueChange = { viewModel.email.value = it },
                                label = { Text("E-Posta Adresi") },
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

                            OutlinedTextField(
                                value = password,
                                onValueChange = { viewModel.password.value = it },
                                label = { Text("Şifre") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                visualTransformation = PasswordVisualTransformation(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedBorderColor = NavyPrimary,
                                    unfocusedBorderColor = CardBorder
                                ),
                                singleLine = true
                            )

                            if (authErrorMessage.isNotBlank()) {
                                Surface(
                                    color = Color(0xFFFFEBEE),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = authErrorMessage,
                                        color = Color(0xFFD32F2F),
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            Button(
                                onClick = { viewModel.signInWithSupabase() },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Login, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Giriş Yap", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, color = Color.White))
                            }
                        } else {
                            // SIGN UP FORM
                            Text(
                                text = "Yeni Müşteri Hesabı Oluşturun",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = NavyPrimary)
                            )

                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { viewModel.fullName.value = it },
                                label = { Text("Ad Soyad *") },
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

                            OutlinedTextField(
                                value = phone,
                                onValueChange = { viewModel.phone.value = it },
                                label = { Text("İletişim Telefonu") },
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

                            OutlinedTextField(
                                value = email,
                                onValueChange = { viewModel.email.value = it },
                                label = { Text("E-Posta Adresi *") },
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

                            OutlinedTextField(
                                value = password,
                                onValueChange = { viewModel.password.value = it },
                                label = { Text("Şifre *") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                visualTransformation = PasswordVisualTransformation(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedBorderColor = NavyPrimary,
                                    unfocusedBorderColor = CardBorder
                                ),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = companyName,
                                onValueChange = { viewModel.companyName.value = it },
                                label = { Text("Firma / Unvan (Opsiyonel)") },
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

                            OutlinedTextField(
                                value = address,
                                onValueChange = { viewModel.address.value = it },
                                label = { Text("Teslimat Adresi (Opsiyonel)") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedBorderColor = NavyPrimary,
                                    unfocusedBorderColor = CardBorder
                                )
                            )

                            if (authErrorMessage.isNotBlank()) {
                                Surface(
                                    color = Color(0xFFFFEBEE),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = authErrorMessage,
                                        color = Color(0xFFD32F2F),
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            Button(
                                onClick = { viewModel.signUpWithSupabase() },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = LogoOrange, contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(imageVector = Icons.Default.PersonAdd, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Kayıt Ol ve Hesabımı Oluştur", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, color = Color.White))
                            }
                        }
                    }
                }
            } else {
                // AUTHENTICATED USER DASHBOARD
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = NavyPrimary)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(LogoOrange),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile?.fullName ?: "Müşteri Profilim",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                            )
                            if (!profile?.companyName.isNullOrBlank()) {
                                Text(text = profile!!.companyName, style = MaterialTheme.typography.bodySmall.copy(color = LogoOrange))
                            }
                            Text(
                                text = profile?.email ?: profile?.phone ?: "",
                                style = MaterialTheme.typography.labelMedium.copy(color = Color.White.copy(alpha = 0.8f))
                            )
                        }
                    }
                }

                // CUSTOMER PROFILE FORM CARD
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
                            text = "Profil Bilgilerini Güncelle",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = NavyPrimary)
                        )

                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { viewModel.fullName.value = it },
                            label = { Text("Ad Soyad") },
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

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { viewModel.phone.value = it },
                            label = { Text("Telefon Numarası") },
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

                        OutlinedTextField(
                            value = email,
                            onValueChange = { viewModel.email.value = it },
                            label = { Text("E-Posta Adresi") },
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

                        OutlinedTextField(
                            value = companyName,
                            onValueChange = { viewModel.companyName.value = it },
                            label = { Text("Firma / Unvan") },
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

                        OutlinedTextField(
                            value = address,
                            onValueChange = { viewModel.address.value = it },
                            label = { Text("Teslimat Adresi") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = NavyPrimary,
                                unfocusedBorderColor = CardBorder
                            )
                        )

                        if (profileSavedMessage.isNotBlank()) {
                            Text(
                                text = profileSavedMessage,
                                color = Color(0xFF2E7D32),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        Button(
                            onClick = { viewModel.saveProfileInfo() },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, LogoOrange.copy(alpha = 0.5f))
                        ) {
                            Text("Bilgileri Kaydet", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, color = Color.White))
                        }
                    }
                }

                // CUSTOMER ORDERS HISTORY CARD
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Sipariş Geçmişim (${userFullOrders.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    if (userFullOrders.isEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Henüz verilmiş bir siparişiniz bulunmamaktadır.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondaryLight
                                )
                            }
                        }
                    } else {
                        userFullOrders.forEach { fullOrder ->
                            CustomerOrderItemCard(fullOrder = fullOrder, onClick = { onOrderClick(fullOrder.order.orderCode) })
                        }
                    }
                }

                // LOGOUT BUTTON
                OutlinedButton(
                    onClick = { viewModel.signOut() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD32F2F)),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFD32F2F)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Logout, contentDescription = null, tint = Color(0xFFD32F2F))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Çıkış Yap", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F)))
                }
            }

            // Admin Panel Entry Link
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAdminLoginClick() },
                color = Color.White,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.AdminPanelSettings, contentDescription = null, tint = LogoOrange)
                        Text(
                            text = "Yönetici / Admin Paneline Giriş Yap",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = NavyPrimary)
                        )
                    }

                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = NavyPrimary)
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

// Customer Order Item Card
@Composable
fun CustomerOrderItemCard(
    fullOrder: FullOrder,
    onClick: () -> Unit
) {
    val order = fullOrder.order
    val items = fullOrder.items

    val formattedCreatedDate = remember(order.createdAt) {
        java.text.SimpleDateFormat("dd.MM.yyyy HH:mm", java.util.Locale("tr")).format(java.util.Date(order.createdAt))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Order Header: Code & Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = order.orderCode,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = NavyPrimary)
                    )
                    Text(
                        text = "Sipariş Tarihi: $formattedCreatedDate",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondaryLight)
                    )
                }

                OrderStatusBadge(status = order.status)
            }

            HorizontalDivider(color = CardBorder.copy(alpha = 0.4f))

            // Items & Selected Options
            items.forEach { item ->
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.serviceName,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = NavyPrimary)
                        )
                        Text(
                            text = "${item.quantity} Adet",
                            style = MaterialTheme.typography.labelMedium.copy(color = LogoOrange, fontWeight = FontWeight.Bold)
                        )
                    }

                    if (item.dimensionsText.isNotBlank()) {
                        Text(
                            text = "Ölçüler: ${item.dimensionsText}",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondaryLight)
                        )
                    }

                    // Render ALL selected options from configurationsJson
                    if (item.configurationsJson.isNotBlank() && item.configurationsJson != "{}") {
                        val optionsList = remember(item.configurationsJson) {
                            try {
                                val clean = item.configurationsJson
                                    .removePrefix("{").removeSuffix("}")
                                    .replace("\"", "")
                                clean.split(",").mapNotNull { pair ->
                                    val parts = pair.split(":")
                                    if (parts.size >= 2 && parts[0].trim().isNotBlank()) {
                                        parts[0].trim() to parts.subList(1, parts.size).joinToString(":").trim()
                                    } else if (pair.trim().isNotBlank()) {
                                        "" to pair.trim()
                                    } else null
                                }
                            } catch (e: Exception) {
                                emptyList()
                            }
                        }

                        if (optionsList.isNotEmpty()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = NavyPrimary.copy(alpha = 0.04f),
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Seçilen Özellikler:",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = NavyPrimary)
                                    )
                                    optionsList.forEach { (key, value) ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(LogoOrange)
                                            )
                                            if (key.isNotBlank()) {
                                                Text(
                                                    text = "$key: ",
                                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = NavyPrimary)
                                                )
                                            }
                                            Text(
                                                text = value,
                                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondaryLight)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Price, Estimated Delivery & Payment Status Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFF8F9FA),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Tahmini Teslimat",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondaryLight)
                        )
                        Text(
                            text = order.getFormattedDeliveryDate(),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = NavyPrimary)
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Tutar / Ödeme",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondaryLight)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (order.totalPrice > 0) "₺%,.2f".format(order.totalPrice) else "Teklif Aşaması",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = LogoOrange)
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

            if (order.customerNotes.isNotBlank()) {
                Text(
                    text = "Müşteri Notu: ${order.customerNotes}",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondaryLight),
                    maxLines = 2
                )
            }

            HorizontalDivider(color = CardBorder.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Detaylı İlerleme & Takip İçin Tıklayın",
                    style = MaterialTheme.typography.labelSmall.copy(color = LogoOrange, fontWeight = FontWeight.Bold)
                )

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = NavyPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.FieldType
import com.example.data.model.OrderFile
import com.example.data.model.ServiceField
import com.example.data.model.ServiceItem
import com.example.ui.components.IkraTopAppBar
import com.example.ui.theme.*
import com.example.ui.viewmodel.OrderSubmissionState
import com.example.ui.viewmodel.ServiceFormViewModel
import org.json.JSONArray

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceFormScreen(
    viewModel: ServiceFormViewModel,
    onBackClick: () -> Unit,
    onOrderSuccess: (String) -> Unit
) {
    val context = LocalContext.current
    val selectedService by viewModel.selectedService.collectAsState()
    val categoryName by viewModel.categoryName.collectAsState()
    val serviceFields by viewModel.serviceFields.collectAsState()
    val formValues by viewModel.formValues.collectAsState()
    val uploadedFiles by viewModel.uploadedFiles.collectAsState()
    val submissionState by viewModel.submissionState.collectAsState()

    val customerName by viewModel.customerName.collectAsState()
    val customerPhone by viewModel.customerPhone.collectAsState()
    val customerEmail by viewModel.customerEmail.collectAsState()
    val companyName by viewModel.companyName.collectAsState()
    val address by viewModel.address.collectAsState()
    val customerNotes by viewModel.customerNotes.collectAsState()
    val quantity by viewModel.quantity.collectAsState()
    val widthCm by viewModel.widthCm.collectAsState()
    val heightCm by viewModel.heightCm.collectAsState()

    val scrollState = rememberScrollState()

    // File Picker Launcher
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val fileName = "tasarim_baski_${System.currentTimeMillis().toString().takeLast(4)}.pdf"
            viewModel.addUploadedFile(fileName, it, "pdf", "3.2 MB")
        }
    }

    // Handle Submission State Transitions
    LaunchedEffect(submissionState) {
        if (submissionState is OrderSubmissionState.Success) {
            val createdOrder = (submissionState as OrderSubmissionState.Success).order
            viewModel.resetSubmissionState()
            onOrderSuccess(createdOrder.orderCode)
        }
    }

    Scaffold(
        topBar = {
            IkraTopAppBar(
                title = selectedService?.name ?: "Sipariş Oluştur",
                showBackButton = true,
                onBackClick = onBackClick
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (selectedService == null) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Selected Product Banner
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = NavyPrimary)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            if (categoryName.isNotBlank()) {
                                Text(
                                    text = categoryName.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = LogoOrange,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                            Text(
                                text = selectedService!!.name,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = selectedService!!.description,
                                style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.85f))
                            )
                        }
                    }

                    // Section 1: Dimensions & Quantity (En / Boy / Adet)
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
                                text = "1. Ölçü & Adet Bilgileri",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                            )

                            // Show Width & Height Inputs for Signboard / Banner / Outdoor
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = widthCm,
                                    onValueChange = { viewModel.widthCm.value = it },
                                    label = { Text("En (Genişlik)") },
                                    suffix = { Text("cm") },
                                    modifier = Modifier.weight(1f),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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
                                    value = heightCm,
                                    onValueChange = { viewModel.heightCm.value = it },
                                    label = { Text("Boy (Yükseklik)") },
                                    suffix = { Text("cm") },
                                    modifier = Modifier.weight(1f),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        focusedBorderColor = NavyPrimary,
                                        unfocusedBorderColor = CardBorder
                                    ),
                                    singleLine = true
                                )
                            }

                            OutlinedTextField(
                                value = quantity,
                                onValueChange = { viewModel.quantity.value = it },
                                label = { Text("Sipariş Adedi / Miktarı") },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedBorderColor = NavyPrimary,
                                    unfocusedBorderColor = CardBorder
                                ),
                                singleLine = true
                            )
                        }
                    }

                    // Section 2: Dynamic Form Fields (Configured per Service)
                    if (serviceFields.isNotEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = "2. Ürün & Baskı Seçenekleri",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = NavyPrimary
                                    )
                                )

                                serviceFields.forEach { field ->
                                    DynamicFormFieldItem(
                                        field = field,
                                        selectedValue = formValues[field.label] ?: "",
                                        onValueChange = { newValue ->
                                            viewModel.updateFormField(field.label, newValue)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Section 3: File Attachment / Design File Upload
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
                                text = "3. Tasarım & Baskı Dosyası Yükleme",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                            )

                            Text(
                                text = "Logo, çizim veya baskı dosyanızı ekleyin (PDF, PNG, JPG, AI, CDR desteklenir)",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondaryLight
                            )

                            // Add File Button
                            OutlinedButton(
                                onClick = {
                                    filePickerLauncher.launch("*/*")
                                },
                                modifier = Modifier.fillMaxWidth(),
                                border = androidx.compose.foundation.BorderStroke(1.dp, NavyPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(imageVector = Icons.Default.CloudUpload, contentDescription = null, tint = NavyPrimary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Cihazdan Dosya Seç / Yükle", style = MaterialTheme.typography.labelLarge.copy(color = NavyPrimary, fontWeight = FontWeight.Bold))
                            }

                            // Quick sample design file button
                            TextButton(
                                onClick = {
                                    val sampleName = "ikra_baski_tasarim_${(1..99).random()}.pdf"
                                    viewModel.addUploadedFile(sampleName, null, "pdf", "4.5 MB")
                                },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Icon(imageVector = Icons.Default.AttachFile, contentDescription = null, tint = LogoOrange, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Örnek Tasarım Dosyası Ekle (Simülasyon)", style = MaterialTheme.typography.labelMedium.copy(color = LogoOrange))
                            }

                            // Uploaded Files List
                            if (uploadedFiles.isNotEmpty()) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    uploadedFiles.forEach { file ->
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            color = OffWhiteBackground,
                                            shape = RoundedCornerShape(10.dp),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(imageVector = Icons.Default.InsertDriveFile, contentDescription = null, tint = NavyPrimary)
                                                    Column {
                                                        Text(text = file.fileName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = NavyPrimary))
                                                        Text(text = file.fileSizeText, style = MaterialTheme.typography.labelSmall.copy(color = TextSecondaryLight))
                                                    }
                                                }

                                                IconButton(onClick = { viewModel.removeUploadedFile(file) }) {
                                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Sil", tint = StatusRed)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Section 4: Customer Details & Contact Info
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
                                text = "4. Müşteri & İletişim Bilgileri",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                            )

                            OutlinedTextField(
                                value = customerName,
                                onValueChange = { viewModel.customerName.value = it },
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
                                value = customerPhone,
                                onValueChange = { viewModel.customerPhone.value = it },
                                label = { Text("Telefon Numarası *") },
                                placeholder = { Text("05XX XXX XX XX") },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedBorderColor = NavyPrimary,
                                    unfocusedBorderColor = CardBorder
                                ),
                                singleLine = true
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = companyName,
                                    onValueChange = { viewModel.companyName.value = it },
                                    label = { Text("Firma Adı (Opsiyonel)") },
                                    modifier = Modifier.weight(1f),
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
                                    value = customerEmail,
                                    onValueChange = { viewModel.customerEmail.value = it },
                                    label = { Text("E-Posta") },
                                    modifier = Modifier.weight(1f),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        focusedBorderColor = NavyPrimary,
                                        unfocusedBorderColor = CardBorder
                                    ),
                                    singleLine = true
                                )
                            }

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

                            OutlinedTextField(
                                value = customerNotes,
                                onValueChange = { viewModel.customerNotes.value = it },
                                label = { Text("Özel Notlar / Açıklama") },
                                placeholder = { Text("Baskı rengi, montaj yeri veya özel talepleriniz...") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 3,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedBorderColor = NavyPrimary,
                                    unfocusedBorderColor = CardBorder
                                )
                            )
                        }
                    }

                    // Error Feedback Banner
                    if (submissionState is OrderSubmissionState.Error) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color(0xFFFFEBEE),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red)
                        ) {
                            Text(
                                text = (submissionState as OrderSubmissionState.Error).message,
                                color = Color.Red,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // Submit Button: Navy background, White text
                    Button(
                        onClick = { viewModel.submitOrder() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NavyPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        enabled = submissionState !is OrderSubmissionState.Submitting,
                        border = androidx.compose.foundation.BorderStroke(1.dp, LogoOrange.copy(alpha = 0.5f))
                    ) {
                        if (submissionState is OrderSubmissionState.Submitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Send, contentDescription = null, tint = LogoOrange)
                                Text(
                                    text = "Siparişi Gönder & Teklif Al",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }
}

// Dynamic Form Field Render Item
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DynamicFormFieldItem(
    field: ServiceField,
    selectedValue: String,
    onValueChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    // Parse options list
    val options = remember(field.optionsJson) {
        try {
            val jsonArray = JSONArray(field.optionsJson)
            val list = mutableListOf<String>()
            for (i in 0 until jsonArray.length()) {
                list.add(jsonArray.getString(i))
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = field.label + if (field.isRequired) " *" else "",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
        )

        when (field.fieldType) {
            FieldType.SELECT -> {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = if (selectedValue.isNotBlank()) selectedValue else "Seçiniz...",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = NavyPrimary,
                            unfocusedBorderColor = CardBorder
                        )
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        options.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    onValueChange(option)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
            FieldType.NUMBER -> {
                OutlinedTextField(
                    value = selectedValue,
                    onValueChange = onValueChange,
                    placeholder = { Text(field.helpText.ifBlank { "Değer giriniz" }) },
                    suffix = { if (field.unit.isNotBlank()) Text(field.unit) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = NavyPrimary,
                        unfocusedBorderColor = CardBorder
                    ),
                    singleLine = true
                )
            }
            else -> {
                OutlinedTextField(
                    value = selectedValue,
                    onValueChange = onValueChange,
                    placeholder = { Text(field.helpText.ifBlank { "Açıklama giriniz" }) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = NavyPrimary,
                        unfocusedBorderColor = CardBorder
                    )
                )
            }
        }
    }
}

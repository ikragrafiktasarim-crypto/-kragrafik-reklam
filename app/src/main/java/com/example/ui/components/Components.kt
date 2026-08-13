package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.OrderStatus
import com.example.ui.theme.*

// Top Application Bar
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IkraTopAppBar(
    title: String = "İKRA GRAFİK REKLAM",
    showBackButton: Boolean = false,
    onBackClick: () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 0.5.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Açıkhava Reklam & Matbaa Hizmetleri",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = LogoOrange,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        },
        navigationIcon = {
            if (showBackButton) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = Color.White
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .padding(start = 12.dp, end = 8.dp)
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(LogoOrange)
                        .padding(2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(NavyPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "İKRA",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = LogoOrange,
                                fontSize = 10.sp
                            )
                        )
                    }
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = NavyPrimary
        )
    )
}

// WhatsApp Direct Contact Floating Action Button
@Composable
fun WhatsAppFAB(
    phone: String = "05448680502",
    message: String = "Merhaba İKRA GRAFİK REKLAM, teklif almak istiyorum."
) {
    val context = LocalContext.current
    FloatingActionButton(
        onClick = {
            try {
                val url = "https://api.whatsapp.com/send?phone=90${phone.replace(" ", "").removePrefix("0")}&text=${Uri.encode(message)}"
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                context.startActivity(intent)
            } catch (e: Exception) {
                val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                context.startActivity(dialIntent)
            }
        },
        containerColor = WhatsAppGreen,
        contentColor = Color.White,
        shape = RoundedCornerShape(16.dp),
        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Chat,
                contentDescription = "WhatsApp Destek",
                tint = Color.White
            )
            Text(
                text = "WhatsApp Destek",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
        }
    }
}

// Status Badge Component
@Composable
fun OrderStatusBadge(status: OrderStatus, modifier: Modifier = Modifier) {
    val (bgColor, textColor) = when (status) {
        OrderStatus.RECEIVED -> Color(0xFFE3F2FD) to StatusBlue
        OrderStatus.QUOTING -> Color(0xFFFFF8E1) to StatusAmber
        OrderStatus.PENDING_APPROVAL -> Color(0xFFFFF3E0) to Color(0xFFE65100)
        OrderStatus.DESIGNING -> Color(0xFFF3E5F5) to StatusPurple
        OrderStatus.PRINTING -> Color(0xFFE0F7FA) to Color(0xFF00838F)
        OrderStatus.IN_PRODUCTION -> Color(0xFFE8EAF6) to Color(0xFF283593)
        OrderStatus.READY -> Color(0xFFE8F5E9) to StatusGreen
        OrderStatus.DELIVERED -> Color(0xFFDCEDC8) to Color(0xFF33691E)
        OrderStatus.CANCELLED -> Color(0xFFFFEBEE) to StatusRed
    }

    Surface(
        modifier = modifier,
        color = bgColor,
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, textColor.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(textColor)
            )
            Text(
                text = status.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = textColor,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

// Icon mapper for categories
fun getCategoryIcon(iconName: String): ImageVector {
    return when (iconName) {
        "ic_outdoor" -> Icons.Default.Campaign
        "ic_signboard" -> Icons.Default.Storefront
        "ic_window" -> Icons.Default.AspectRatio
        "ic_banner" -> Icons.Default.ViewCarousel
        "ic_card" -> Icons.Default.Badge
        "ic_flyer" -> Icons.Default.Description
        "ic_poster" -> Icons.Default.Image
        "ic_catalog" -> Icons.Default.MenuBook
        "ic_invoice" -> Icons.Default.ReceiptLong
        "ic_notebook" -> Icons.Default.Book
        "ic_promo" -> Icons.Default.CardGiftcard
        "ic_print" -> Icons.Default.Print
        else -> Icons.Default.Work
    }
}

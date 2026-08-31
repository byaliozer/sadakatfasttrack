package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.AirportShuttle
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.LocalActivity
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.FastTrackPass
import com.example.data.model.LedgerType
import com.example.data.model.LoyaltyLedger
import com.example.data.model.ServiceType
import com.example.ui.theme.*
import com.example.ui.theme.PlazaCyanAccent
import com.example.ui.theme.PlazaCyanContainer
import com.example.ui.theme.PlazaGoldAccent
import com.example.ui.theme.PlazaGoldContainer
import com.example.ui.theme.PlazaNavyPrimary
import com.example.ui.theme.PlazaNavySecondary
import com.example.ui.viewmodel.PlazaViewModel

@Composable
fun DashboardScreen(
    viewModel: PlazaViewModel,
    onNavigateToFastTrackPasses: () -> Unit,
    onNavigateToStore: () -> Unit,
    onNavigateToLedger: () -> Unit,
    onNavigateToScanner: () -> Unit
) {
    val uiState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val member = uiState.member

    AnimatedVisibility(
        visible = true,
        enter = fadeIn(animationSpec = tween(300)) + slideInVertically(initialOffsetY = { 40 })
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            // Header Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(BoldPurpleCard),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = member?.name?.split(" ")?.mapNotNull { it.firstOrNull()?.toString() }?.joinToString("")?.take(2) ?: "MK",
                                fontWeight = FontWeight.Bold,
                                color = BoldPurpleDarkText,
                                fontSize = 16.sp
                            )
                        }

                        Column {
                            Text(
                                text = "Merhaba,",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BoldTextMuted
                            )
                            Text(
                                text = member?.name ?: "Murat Kaya",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = BoldTextDark
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { onNavigateToScanner() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🔔", fontSize = 18.sp)
                    }
                }
            }

            // Loyalty Status Card (Bold Lavender Theme)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("plaza_puan_card"),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = BoldPurpleCard)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "LOYALTY STATUS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp
                                ),
                                color = BoldPurpleDarkText.copy(alpha = 0.8f)
                            )
                            Surface(
                                color = BoldPurpleBadge,
                                shape = RoundedCornerShape(100.dp)
                            ) {
                                Text(
                                    text = member?.tierLevel?.uppercase() ?: "PLATINUM",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                    color = BoldPurpleDarkText,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = String.format("%,d", uiState.totalPoints),
                            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Black),
                            color = BoldPurpleDarkText
                        )

                        Text(
                            text = "Kullanılabilir Puan (~₺${String.format("%.2f", uiState.equivalentValueTl)} TL)",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = BoldPurpleDarkText
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "550 puan sonraki ödüle",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BoldPurpleDarkText.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = "%75",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = BoldPurpleDarkText
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(BoldPurpleDarkText.copy(alpha = 0.15f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.75f)
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(BoldPurpleDarkText)
                                )
                            }
                        }
                    }
                }
            }

            // FastTrack Access Card (Bold Soft Blue Theme)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fast_track_access_card")
                        .clickable { onNavigateToFastTrackPasses() },
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = BoldBlueCard)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "FASTTRACK ACCESS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp
                                ),
                                color = BoldBlueDarkText.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = String.format("%02d", uiState.activePassCount),
                                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Black),
                                    color = BoldBlueDarkText
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Geçiş Hakkı",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = BoldBlueDarkText,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(BoldBlueDarkText),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("⚡", fontSize = 26.sp)
                        }
                    }
                }
            }

            // Quick Action Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onNavigateToLedger,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = BoldTextDark),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BoldBorderColor),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag("view_ledger_btn")
                    ) {
                        Text("💳 Kartım / Detay", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onNavigateToScanner,
                        colors = ButtonDefaults.buttonColors(containerColor = BoldPurplePrimary, contentColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag("quick_scanner_card")
                    ) {
                        Text("📷 QR Okut", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Active Passes Highlight Horizontal Carousel
            if (uiState.activePassesList.isNotEmpty()) {
                item {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Aktif Fast Track Haklarınız",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Tümünü Gör",
                                style = MaterialTheme.typography.labelLarge,
                                color = PlazaCyanAccent,
                                modifier = Modifier.clickable { onNavigateToFastTrackPasses() }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(uiState.activePassesList) { pass ->
                                ActivePassMiniCard(
                                    pass = pass,
                                    onClick = onNavigateToFastTrackPasses
                                )
                            }
                        }
                    }
                }
            }

            // Recent Loyalty Ledger Transactions
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Son Puan Hareketleri",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Tümü",
                            style = MaterialTheme.typography.labelLarge,
                            color = PlazaCyanAccent,
                            modifier = Modifier.clickable { onNavigateToLedger() }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (uiState.recentTransactions.isEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Text(
                                text = "Henüz puan hareketiniz bulunmuyor.",
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.recentTransactions.forEach { item ->
                                LedgerItemRow(item = item)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(color)
                    .padding(10.dp)
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        }
    }
}

@Composable
fun ActivePassMiniCard(
    pass: FastTrackPass,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(260.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PlazaNavySecondary)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = pass.id,
                    style = MaterialTheme.typography.labelMedium,
                    color = PlazaGoldAccent,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = PlazaCyanAccent.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "AKTİF",
                        style = MaterialTheme.typography.labelSmall,
                        color = PlazaCyanAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Fast Track Havalimanı Geçişi",
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = pass.airportCode,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kalan Hak: ${pass.remainingUses}/${pass.totalUses}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PlazaGoldAccent,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun LedgerItemRow(item: LoyaltyLedger) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val icon = when (item.serviceType) {
                    ServiceType.FLIGHT -> Icons.Default.FlightTakeoff
                    ServiceType.HOTEL -> Icons.Default.Hotel
                    ServiceType.CAR_RENTAL -> Icons.Default.AirportShuttle
                    ServiceType.FAST_TRACK_PURCHASE -> Icons.Default.LocalActivity
                    else -> Icons.Default.AddCard
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(8.dp)
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = PlazaNavyPrimary, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = item.description, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                    Text(
                        text = "${item.referenceCode} • ${if (item.status.name == "PENDING") "Beklemede ⏳" else "Onaylandı ✅"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            val isEarn = item.type == LedgerType.EARN
            Text(
                text = "${if (isEarn) "+" else ""}${item.pointsAmount} Puan",
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                color = if (isEarn) PlazaGoldAccent else Color.Red
            )
        }
    }
}

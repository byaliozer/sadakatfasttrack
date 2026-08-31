package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirportShuttle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.LocalActivity
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.data.model.PassType
import com.example.ui.theme.*
import com.example.ui.theme.PlazaCyanAccent
import com.example.ui.theme.PlazaGoldAccent
import com.example.ui.theme.PlazaNavyPrimary
import com.example.ui.theme.PlazaNavySecondary
import com.example.ui.viewmodel.PlazaViewModel

@Composable
fun FastTrackStoreScreen(
    viewModel: PlazaViewModel,
    onNavigateToPasses: () -> Unit
) {
    val memberState by viewModel.memberState.collectAsStateWithLifecycle()
    val pointsBalance = memberState?.pointsBalance ?: 0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }

        item {
            Column {
                Text(
                    text = "Fast Track Mağazası 🛍️",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Biriken Plaza Puanlarınızı anında havalimanı hızlı geçiş hakkına dönüştürün",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )
            }
        }

        // Current Balance Header
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = BoldPurpleCard)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(BoldPurpleBadge)
                                .padding(10.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = BoldPurpleDarkText)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Mevcut Plaza Puanınız", style = MaterialTheme.typography.labelSmall, color = BoldPurpleDarkText.copy(0.7f))
                            Text("$pointsBalance Puan", style = MaterialTheme.typography.titleLarge, color = BoldPurpleDarkText, fontWeight = FontWeight.Black)
                        }
                    }

                    Surface(
                        color = BoldPurpleBadge,
                        shape = RoundedCornerShape(100.dp)
                    ) {
                        Text(
                            text = "~₺${String.format("%.0f", (pointsBalance / 100.0) * 5.0)} Değerinde",
                            style = MaterialTheme.typography.labelMedium,
                            color = BoldPurpleDarkText,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Package Option 1: Single Pass
        item {
            StorePackageCard(
                title = "Tek Kullanımlık Fast Track Pass",
                subtitle = "İstanbul & Sabiha Gökçen Havalimanı VIP Turnikeleri",
                usesText = "1 Geçiş Hakkı",
                pointsCost = 1500,
                tlCostEquivalent = "₺75 Değerinde",
                isPopular = false,
                canAfford = pointsBalance >= 1500,
                onBuy = {
                    viewModel.buyFastTrackWithPoints(
                        passType = PassType.SINGLE_USE,
                        pointsCost = 1500,
                        totalUses = 1,
                        title = "Tek Kullanımlık Fast Track Pass"
                    )
                    onNavigateToPasses()
                }
            )
        }

        // Package Option 2: 5'li VIP Paket (Most Popular)
        item {
            StorePackageCard(
                title = "5'li VIP Fast Track Paketi",
                subtitle = "Sık seyahat eden çalışanlar ve yöneticiler için avantajlı paket",
                usesText = "5 Geçiş Hakkı (%20 Tasarruf)",
                pointsCost = 6000,
                tlCostEquivalent = "₺300 Değerinde",
                isPopular = true,
                canAfford = pointsBalance >= 6000,
                onBuy = {
                    viewModel.buyFastTrackWithPoints(
                        passType = PassType.MULTI_USE,
                        pointsCost = 6000,
                        totalUses = 5,
                        title = "5'li VIP Fast Track Paketi"
                    )
                    onNavigateToPasses()
                }
            )
        }

        // Package Option 3: Yıllık Sınırsız VIP Pass
        item {
            StorePackageCard(
                title = "1 Yıl Sınırsız VIP Fast Track Pass",
                subtitle = "Tüm Türkiye havalimanlarında 1 yıl boyunca sınırsız VIP hızlı geçiş",
                usesText = "Sınırsız Kullanım",
                pointsCost = 25000,
                tlCostEquivalent = "₺1,250 Değerinde",
                isPopular = false,
                canAfford = pointsBalance >= 25000,
                onBuy = {
                    viewModel.buyFastTrackWithPoints(
                        passType = PassType.ANNUAL_UNLIMITED,
                        pointsCost = 25000,
                        totalUses = 999,
                        title = "1 Yıl Sınırsız VIP Fast Track Pass"
                    )
                    onNavigateToPasses()
                }
            )
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
fun StorePackageCard(
    title: String,
    subtitle: String,
    usesText: String,
    pointsCost: Int,
    tlCostEquivalent: String,
    isPopular: Boolean,
    canAfford: Boolean,
    onBuy: () -> Unit
) {
    val cardBg = if (isPopular) BoldPurpleCard else Color.White
    val textColor = if (isPopular) BoldPurpleDarkText else BoldTextDark

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("buy_package_${pointsCost}"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = cardBg
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isPopular) BoldPurpleBadge else BoldBorderColor
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            if (isPopular) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Surface(
                        color = BoldPurpleBadge,
                        shape = RoundedCornerShape(100.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = BoldPurpleDarkText, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("EN ÇOK TERCİH EDİLEN", style = MaterialTheme.typography.labelSmall, color = BoldPurpleDarkText, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = textColor
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = textColor.copy(0.7f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = BoldPurplePrimary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = usesText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "$pointsCost Puan",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                        color = if (isPopular) BoldPurpleDarkText else BoldPurplePrimary
                    )
                    Text(
                        text = tlCostEquivalent,
                        style = MaterialTheme.typography.bodySmall,
                        color = textColor.copy(0.6f)
                    )
                }

                Button(
                    onClick = onBuy,
                    enabled = canAfford,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BoldPurplePrimary,
                        contentColor = Color.White,
                        disabledContainerColor = Color.Gray.copy(0.2f),
                        disabledContentColor = Color.Gray
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = if (canAfford) "Dönüştür & Al" else "Yetersiz Puan",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

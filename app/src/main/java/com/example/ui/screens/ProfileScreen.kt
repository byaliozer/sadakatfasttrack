package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.*
import com.example.ui.theme.PlazaCyanAccent
import com.example.ui.theme.PlazaGoldAccent
import com.example.ui.theme.PlazaNavyPrimary
import com.example.ui.theme.PlazaNavySecondary
import com.example.ui.viewmodel.PlazaViewModel

@Composable
fun ProfileScreen(
    viewModel: PlazaViewModel
) {
    val member by viewModel.memberState.collectAsStateWithLifecycle()
    var corporateApprovalMode by remember { mutableStateOf(member?.isCorporateApproved ?: true) }
    var kvkkConsent by remember { mutableStateOf(member?.kvkkAccepted ?: true) }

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
                    text = "Profil & Ayarlar ⚙️",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Kurumsal sadakat üyeliğiniz ve yasal tercihleriniz",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )
            }
        }

        // Profile Badge Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = BoldPurpleCard)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(BoldPurpleBadge),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = member?.name?.split(" ")?.mapNotNull { it.firstOrNull()?.toString() }?.joinToString("")?.take(2) ?: "MK",
                            fontWeight = FontWeight.Black,
                            color = BoldPurpleDarkText,
                            fontSize = 24.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = member?.name ?: "Murat Kaya",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                        color = BoldPurpleDarkText
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Surface(
                        color = BoldPurpleBadge,
                        shape = RoundedCornerShape(100.dp)
                    ) {
                        Text(
                            text = member?.tierLevel?.uppercase() ?: "PLATINUM MEMBER",
                            style = MaterialTheme.typography.labelMedium,
                            color = BoldPurpleDarkText,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ProfileDetailRow(icon = Icons.Default.Email, label = "E-Posta (Üye Anahtarı)", value = member?.email ?: "murat.kaya@plazaturizm.com")
                        ProfileDetailRow(icon = Icons.Default.Phone, label = "Telefon", value = member?.phone ?: "+90 532 555 0199")
                        ProfileDetailRow(icon = Icons.Default.Business, label = "Firma / Kurum", value = member?.companyName ?: "Plaza Teknoloji A.Ş.")
                    }
                }
            }
        }

        // Legal & Corporate Compliance Controls
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, BoldBorderColor)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Kurumsal Etik & KVKK Tercihleri",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = BoldTextDark
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Firma Onaylı / Opt-In Modu", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = BoldTextDark)
                            Text(
                                "Kurum politikasına uygun olarak bireysel puan birikimi ve kullanımı firma yöneticisine bildirilir.",
                                style = MaterialTheme.typography.bodySmall,
                                color = BoldTextMuted
                            )
                        }
                        Switch(
                            checked = corporateApprovalMode,
                            onCheckedChange = { corporateApprovalMode = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = BoldPurplePrimary),
                            modifier = Modifier.testTag("corporate_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("KVKK Açık Rıza ve İzinler", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = BoldTextDark)
                            Text(
                                "Kişisel verilerinizin sadakat programı ve Fast Track QR kart üretiminde işlenmesine açık rıza veriyorum.",
                                style = MaterialTheme.typography.bodySmall,
                                color = BoldTextMuted
                            )
                        }
                        Switch(
                            checked = kvkkConsent,
                            onCheckedChange = { kvkkConsent = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = BoldPurplePrimary),
                            modifier = Modifier.testTag("kvkk_switch")
                        )
                    }
                }
            }
        }

        // Deployment & App Store Publishing Info Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = BoldBlueCard)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = BoldBlueDarkText)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "YAYINLAMA VE MAĞAZA REHBERİ",
                            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.sp),
                            color = BoldBlueDarkText,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "• Google Play Store: Bu projenin AAB (Android App Bundle) veya APK çıktısını alarak doğrudan Play Store'a yükleyebilirsiniz.\n" +
                                "• Apple App Store (iOS): Proje kaynak kodlarını Compose Multiplatform veya Swift/SwiftUI arayüzüne çevirerek App Store'da yayınlayabilirsiniz.\n" +
                                "• Web Yayınlama: API entegrasyonu ile web portalınıza veya PWA uygulamasına bağlayabilirsiniz.",
                        style = MaterialTheme.typography.bodySmall,
                        color = BoldBlueDarkText.copy(0.85f),
                        lineHeight = 18.sp
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
fun ProfileDetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = BoldPurplePrimary, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = BoldPurpleDarkText.copy(0.6f))
            Text(text = value, style = MaterialTheme.typography.bodyMedium, color = BoldPurpleDarkText, fontWeight = FontWeight.SemiBold)
        }
    }
}

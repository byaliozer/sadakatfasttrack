package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirplaneTicket
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.FastTrackPass
import com.example.data.model.PassStatus
import com.example.ui.theme.*
import com.example.ui.theme.PlazaCyanAccent
import com.example.ui.theme.PlazaGoldAccent
import com.example.ui.theme.PlazaNavyPrimary
import com.example.ui.theme.PlazaNavySecondary
import com.example.ui.viewmodel.PlazaViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FastTrackPassesScreen(
    viewModel: PlazaViewModel,
    onNavigateToStore: () -> Unit
) {
    val passes by viewModel.allPasses.collectAsStateWithLifecycle()
    var selectedPassForQr by remember { mutableStateOf<FastTrackPass?>(null) }
    val sheetState = rememberModalBottomSheetState()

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
                    text = "Fast Track Cüzdanınız 🎫",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Havalimanı VIP geçiş turnikelerinde QR kodunuzu okutun",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )
            }
        }

        if (passes.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = BoldPurpleCard)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.AirplaneTicket,
                            contentDescription = null,
                            tint = BoldPurpleDarkText,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Henüz Aktif Fast Track Pass Bulunmuyor",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = BoldPurpleDarkText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Biriktirdiğiniz Plaza Puanlar ile anında ücretsiz hızlı geçiş hakkı satın alabilirsiniz.",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = BoldPurpleDarkText.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onNavigateToStore,
                            colors = ButtonDefaults.buttonColors(containerColor = BoldPurplePrimary, contentColor = Color.White),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Puanla Fast Track Al", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            items(passes) { pass ->
                FastTrackWalletCard(
                    pass = pass,
                    onShowQr = { selectedPassForQr = pass }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }

    // Modal Bottom Sheet for Live QR Display
    selectedPassForQr?.let { pass ->
        ModalBottomSheet(
            onDismissRequest = { selectedPassForQr = null },
            sheetState = sheetState,
            containerColor = PlazaNavyPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "PLAZAFLOW DIGITAL PASS",
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.5.sp),
                    color = PlazaGoldAccent,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Havalimanı Turnikesine Okutunuz",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Custom QR Code View Canvas
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    SimulatedQrCanvas(
                        tokenStr = pass.qrToken,
                        modifier = Modifier.size(200.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Pass ID: ${pass.id}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = PlazaGoldAccent,
                    fontFamily = FontFamily.Monospace
                )

                Text(
                    text = "JWT/HMAC İmzalı Dijital Güvenlik Kodu",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.6f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    color = PlazaNavySecondary,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Kalan Hak", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(0.6f))
                            Text("${pass.remainingUses}/${pass.totalUses}", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Havalimanı", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(0.6f))
                            Text(pass.airportCode, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = { selectedPassForQr = null },
                    colors = ButtonDefaults.buttonColors(containerColor = PlazaGoldAccent, contentColor = Color.Black),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Kapat", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun FastTrackWalletCard(
    pass: FastTrackPass,
    onShowQr: () -> Unit
) {
    val isExpired = pass.status == PassStatus.EXPIRED || pass.remainingUses <= 0
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale("tr"))
    val expiryDate = sdf.format(Date(pass.validUntil))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pass_card_${pass.id}"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isExpired) Color(0xFFE2E8F0) else BoldBlueCard
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AirplaneTicket,
                        contentDescription = null,
                        tint = if (isExpired) Color.Gray else BoldBlueDarkText,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "PLAZA FAST TRACK PASS",
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.sp),
                        color = if (isExpired) Color.Gray else BoldBlueDarkText,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    color = if (isExpired) Color.Red.copy(0.15f) else BoldBlueBadge,
                    shape = RoundedCornerShape(100.dp)
                ) {
                    Text(
                        text = if (isExpired) "PASİF / DOLDU" else "GEÇERLİ",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isExpired) Color.Red else BoldBlueDarkText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Pass ID and Location
            Text(
                text = pass.id,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black
                ),
                color = BoldBlueDarkText
            )

            Text(
                text = "Geçerli Lokasyon: ${pass.airportCode}",
                style = MaterialTheme.typography.bodyMedium,
                color = BoldBlueDarkText.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Details Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "KALAN HAK", style = MaterialTheme.typography.labelSmall, color = BoldBlueDarkText.copy(alpha = 0.6f))
                    Text(
                        text = "${pass.remainingUses} / ${pass.totalUses} Geçiş",
                        style = MaterialTheme.typography.titleMedium,
                        color = BoldBlueDarkText,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "SON KULLANMA", style = MaterialTheme.typography.labelSmall, color = BoldBlueDarkText.copy(alpha = 0.6f))
                    Text(
                        text = expiryDate,
                        style = MaterialTheme.typography.titleMedium,
                        color = BoldBlueDarkText,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onShowQr,
                    enabled = !isExpired,
                    colors = ButtonDefaults.buttonColors(containerColor = BoldBlueDarkText, contentColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f).testTag("show_qr_btn_${pass.id}")
                ) {
                    Icon(imageVector = Icons.Default.QrCode, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("QR Göster", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SimulatedQrCanvas(
    tokenStr: String,
    modifier: Modifier = Modifier
) {
    // Generates a decorative deterministic QR pattern matrix on Compose Canvas
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val matrixSize = 13
        val cellSize = width / matrixSize

        // Background white
        drawRect(color = Color.White, size = Size(width, height))

        val hash = tokenStr.hashCode()

        for (r in 0 until matrixSize) {
            for (c in 0 until matrixSize) {
                // Top-left finder pattern
                if ((r in 0..3 && c in 0..3) ||
                    // Top-right finder pattern
                    (r in 0..3 && c in (matrixSize - 4) until matrixSize) ||
                    // Bottom-left finder pattern
                    (r in (matrixSize - 4) until matrixSize && c in 0..3)
                ) {
                    val isBorder = (r == 0 || r == 3 || c == 0 || c == 3) ||
                            (r == 0 || r == 3 || c == matrixSize - 4 || c == matrixSize - 1) ||
                            (r == matrixSize - 4 || r == matrixSize - 1 || c == 0 || c == 3)
                    val isCenter = (r in 1..2 && c in 1..2) ||
                            (r in 1..2 && c in (matrixSize - 3)..(matrixSize - 2)) ||
                            (r in (matrixSize - 3)..(matrixSize - 2) && c in 1..2)

                    if (isBorder || isCenter) {
                        drawRoundRect(
                            color = Color(0xFF0F172A),
                            topLeft = Offset(c * cellSize, r * cellSize),
                            size = Size(cellSize - 1f, cellSize - 1f),
                            cornerRadius = CornerRadius(2f, 2f)
                        )
                    }
                } else {
                    val bit = ((r * 13 + c + hash) % 3) == 0
                    if (bit) {
                        drawRoundRect(
                            color = Color(0xFF0F172A),
                            topLeft = Offset(c * cellSize, r * cellSize),
                            size = Size(cellSize - 1.5f, cellSize - 1.5f),
                            cornerRadius = CornerRadius(2f, 2f)
                        )
                    }
                }
            }
        }
    }
}

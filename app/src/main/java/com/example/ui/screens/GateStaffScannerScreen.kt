package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.GateScanLog
import com.example.data.model.GateValidationResult
import com.example.ui.theme.*
import com.example.ui.theme.PlazaCyanAccent
import com.example.ui.theme.PlazaGoldAccent
import com.example.ui.theme.PlazaNavyPrimary
import com.example.ui.theme.PlazaNavySecondary
import com.example.ui.viewmodel.PlazaViewModel
import com.example.ui.viewmodel.UiEvent

@Composable
fun GateStaffScannerScreen(
    viewModel: PlazaViewModel
) {
    val activePasses by viewModel.activePasses.collectAsStateWithLifecycle()
    val scanLogs by viewModel.gateScanLogs.collectAsStateWithLifecycle()
    var inputQrToken by remember { mutableStateOf("") }
    var lastResultLog by remember { mutableStateOf<GateScanLog?>(null) }

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            if (event is UiEvent.ScanSuccess) {
                lastResultLog = event.scanLog
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }

        item {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Security, contentDescription = null, tint = PlazaCyanAccent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Görevli Doğrulama Modu 🛂",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
                Text(
                    text = "Havalimanı VIP Turnike Okutma ve HMAC/JWT İmzalı Doğrulama",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )
            }
        }

        // Camera Scanner Viewfinder Simulation
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("camera_scanner_viewfinder"),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = BoldPurpleCard)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(180.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .border(2.dp, BoldPurplePrimary, RoundedCornerShape(20.dp))
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "Camera Scanner",
                                tint = BoldPurplePrimary,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Kamera Hazır",
                                style = MaterialTheme.typography.labelSmall,
                                color = BoldTextMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Turnikeden Geçen Yolcunun QR Kodunu Tarayın",
                        style = MaterialTheme.typography.bodySmall,
                        color = BoldPurpleDarkText.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = inputQrToken,
                        onValueChange = { inputQrToken = it },
                        label = { Text("QR Token veya Pass ID Giriniz") },
                        placeholder = { Text("Örn: FT-2026-1001") },
                        modifier = Modifier.fillMaxWidth().testTag("scan_input_field"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            viewModel.scanGatePass(inputQrToken)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BoldPurplePrimary, contentColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().testTag("execute_scan_btn")
                    ) {
                        Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("QR ONAYLA & TURNİKE AÇ", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Quick Scanner Simulation Shortcuts
        if (activePasses.isNotEmpty()) {
            item {
                Column {
                    Text(
                        text = "⚡ Hızlı Simülasyon Test Butonları",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        activePasses.take(2).forEach { pass ->
                            Button(
                                onClick = {
                                    inputQrToken = pass.id
                                    viewModel.scanGatePass(pass.id)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PlazaGoldAccent, contentColor = Color.Black),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).testTag("sim_scan_btn_${pass.id}")
                            ) {
                                Text("Pass Okut (${pass.id})", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Button(
                            onClick = {
                                viewModel.scanGatePass("FAKED_EXPIRED_TOKEN_99")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red, contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("sim_scan_invalid")
                        ) {
                            Text("Sahte QR Okut", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Live Validation Result Modal/Banner
        lastResultLog?.let { log ->
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when (log.validationResult) {
                            GateValidationResult.VALID -> Color(0xFF065F46)
                            GateValidationResult.ALREADY_USED -> Color(0xFF9A3412)
                            GateValidationResult.EXPIRED, GateValidationResult.INVALID -> Color(0xFF991B1B)
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val icon = when (log.validationResult) {
                            GateValidationResult.VALID -> Icons.Default.CheckCircle
                            GateValidationResult.ALREADY_USED -> Icons.Default.Warning
                            GateValidationResult.EXPIRED, GateValidationResult.INVALID -> Icons.Default.Cancel
                        }

                        Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = log.resultMessage,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "Pass ID: ${log.passId} • ${log.airportCode}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(0.8f)
                        )
                    }
                }
            }
        }

        // Gate Log Audit Trail
        item {
            Column {
                Text(
                    text = "Kapı Okutma Logları (Denetim İzi)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (scanLogs.isEmpty()) {
                    Text("Henüz kapı okutma kaydı yok.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        scanLogs.forEach { log ->
                            GateLogRow(log = log)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
fun GateLogRow(log: GateScanLog) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = when (log.validationResult) {
                        GateValidationResult.VALID -> Color(0xFF10B981).copy(0.2f)
                        GateValidationResult.ALREADY_USED -> PlazaGoldAccent.copy(0.2f)
                        else -> Color.Red.copy(0.2f)
                    },
                    shape = CircleShape
                ) {
                    Box(modifier = Modifier.padding(8.dp)) {
                        Icon(
                            imageVector = when (log.validationResult) {
                                GateValidationResult.VALID -> Icons.Default.CheckCircle
                                GateValidationResult.ALREADY_USED -> Icons.Default.Warning
                                else -> Icons.Default.Error
                            },
                            contentDescription = null,
                            tint = when (log.validationResult) {
                                GateValidationResult.VALID -> Color(0xFF10B981)
                                GateValidationResult.ALREADY_USED -> PlazaGoldAccent
                                else -> Color.Red
                            },
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(text = "Pass: ${log.passId}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(text = log.resultMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(0.7f))
                }
            }
        }
    }
}

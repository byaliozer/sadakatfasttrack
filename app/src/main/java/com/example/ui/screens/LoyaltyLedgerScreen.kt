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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AirportShuttle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.LedgerStatus
import com.example.data.model.LedgerType
import com.example.data.model.LoyaltyLedger
import com.example.data.model.ServiceType
import com.example.ui.theme.*
import com.example.ui.theme.PlazaCyanAccent
import com.example.ui.theme.PlazaGoldAccent
import com.example.ui.theme.PlazaNavyPrimary
import com.example.ui.theme.PlazaNavySecondary
import com.example.ui.viewmodel.PlazaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoyaltyLedgerScreen(
    viewModel: PlazaViewModel
) {
    val ledgerList by viewModel.allLedgerEntries.collectAsStateWithLifecycle()
    val member by viewModel.memberState.collectAsStateWithLifecycle()

    var showPnrForm by remember { mutableStateOf(false) }
    var inputPnr by remember { mutableStateOf("") }
    var inputAmountTl by remember { mutableStateOf("") }
    var inputDescription by remember { mutableStateOf("") }
    var selectedServiceType by remember { mutableStateOf(ServiceType.FLIGHT) }
    var expandedDropdown by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Sadakat Defteri 📓",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Kazanılan ve harcanan tüm Plaza Puan detayları",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                }

                Button(
                    onClick = { showPnrForm = !showPnrForm },
                    colors = ButtonDefaults.buttonColors(containerColor = BoldPurplePrimary, contentColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("add_pnr_btn")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PNR İşle", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        // Earn Rules Info Box
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = BoldPurpleCard)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "💡 PUAN KAZANIM ORANLARI",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                        color = BoldPurpleDarkText,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        EarningRuleItem("✈️ Uçak Bileti", "Her 100 TL = 1 Puan (x1)")
                        EarningRuleItem("🏨 Otel", "Her 100 TL = 1.5 Puan (x1.5)")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        EarningRuleItem("🚗 Araç Kiralama", "Her 100 TL = 1.2 Puan (x1.2)")
                        EarningRuleItem("🔥 Kampanya", "2x Kat Puan")
                    }
                }
            }
        }

        // Add Unmatched PNR / Ticket Request Form
        if (showPnrForm) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PlazaGoldAccent)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "PNR / Rezervasyon Puan Talebi",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )

                        // Dropdown for service type
                        ExposedDropdownMenuBox(
                            expanded = expandedDropdown,
                            onExpandedChange = { expandedDropdown = !expandedDropdown }
                        ) {
                            OutlinedTextField(
                                value = when (selectedServiceType) {
                                    ServiceType.FLIGHT -> "Uçak Bileti (x1 Puan)"
                                    ServiceType.HOTEL -> "Otel Konaklama (x1.5 Puan)"
                                    ServiceType.CAR_RENTAL -> "Araç Kiralama (x1.2 Puan)"
                                    else -> "Diğer Hizmet"
                                },
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Hizmet Türü") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropdown) },
                                modifier = Modifier.fillMaxWidth().menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = expandedDropdown,
                                onDismissRequest = { expandedDropdown = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Uçak Bileti (100 TL = 1 Puan)") },
                                    onClick = {
                                        selectedServiceType = ServiceType.FLIGHT
                                        expandedDropdown = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Otel Konaklama (100 TL = 1.5 Puan)") },
                                    onClick = {
                                        selectedServiceType = ServiceType.HOTEL
                                        expandedDropdown = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Araç Kiralama (100 TL = 1.2 Puan)") },
                                    onClick = {
                                        selectedServiceType = ServiceType.CAR_RENTAL
                                        expandedDropdown = false
                                    }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = inputPnr,
                            onValueChange = { inputPnr = it },
                            label = { Text("PNR / Bilet / Rezervasyon Kodu") },
                            placeholder = { Text("Örn: PNR-TK9821 veya HTL-55410") },
                            modifier = Modifier.fillMaxWidth().testTag("input_pnr_code")
                        )

                        OutlinedTextField(
                            value = inputAmountTl,
                            onValueChange = { inputAmountTl = it },
                            label = { Text("İşlem Tutarı (TL)") },
                            placeholder = { Text("Örn: 15000") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth().testTag("input_amount_tl")
                        )

                        OutlinedTextField(
                            value = inputDescription,
                            onValueChange = { inputDescription = it },
                            label = { Text("Açıklama / Yolcu Adı") },
                            placeholder = { Text("Örn: Ali Özer - IST-LHR Uçuşu") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                onClick = {
                                    val amount = inputAmountTl.toDoubleOrNull() ?: 0.0
                                    viewModel.addPendingPNRRequest(
                                        pnrCode = inputPnr,
                                        serviceType = selectedServiceType,
                                        amountTl = amount,
                                        description = if (inputDescription.isBlank()) "PNR Puan Talebi" else inputDescription
                                    )
                                    showPnrForm = false
                                    inputPnr = ""
                                    inputAmountTl = ""
                                    inputDescription = ""
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PlazaGoldAccent, contentColor = Color.Black),
                                modifier = Modifier.testTag("submit_pnr_request")
                            ) {
                                Text("Puan Talebi Gönder ⏳", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Ledger History Items
        items(ledgerList) { item ->
            FullLedgerCard(item = item)
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
fun EarningRuleItem(title: String, desc: String) {
    Column {
        Text(text = title, style = MaterialTheme.typography.bodySmall, color = BoldPurpleDarkText, fontWeight = FontWeight.Bold)
        Text(text = desc, style = MaterialTheme.typography.labelSmall, color = BoldPurpleDarkText.copy(0.7f))
    }
}

@Composable
fun FullLedgerCard(item: LoyaltyLedger) {
    val isEarn = item.type == LedgerType.EARN
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, BoldBorderColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val icon = when (item.serviceType) {
                        ServiceType.FLIGHT -> Icons.Default.FlightTakeoff
                        ServiceType.HOTEL -> Icons.Default.Hotel
                        ServiceType.CAR_RENTAL -> Icons.Default.AirportShuttle
                        ServiceType.FAST_TRACK_PURCHASE -> Icons.Default.ConfirmationNumber
                        else -> Icons.Default.Receipt
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isEarn) BoldPurpleBadge else Color.Red.copy(0.1f))
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isEarn) BoldPurplePrimary else Color.Red,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = item.description, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = BoldTextDark)
                        Text(
                            text = "Ref: ${item.referenceCode}",
                            style = MaterialTheme.typography.bodySmall,
                            color = BoldTextMuted
                        )
                    }
                }

                Text(
                    text = "${if (isEarn) "+" else ""}${item.pointsAmount} Puan",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (isEarn) BoldPurplePrimary else Color.Red
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (item.transactionAmountTl > 0) "Harcanan: ₺${String.format("%.2f", item.transactionAmountTl)}" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = BoldTextMuted
                )

                Surface(
                    color = when (item.status) {
                        LedgerStatus.CONFIRMED -> Color(0xFF10B981).copy(0.15f)
                        LedgerStatus.PENDING -> BoldPurpleBadge
                        LedgerStatus.REJECTED -> Color.Red.copy(0.15f)
                    },
                    shape = RoundedCornerShape(100.dp)
                ) {
                    Text(
                        text = when (item.status) {
                            LedgerStatus.CONFIRMED -> "Onaylandı ✅"
                            LedgerStatus.PENDING -> "Eşleşme Bekliyor ⏳"
                            LedgerStatus.REJECTED -> "Reddedildi ❌"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = when (item.status) {
                            LedgerStatus.CONFIRMED -> Color(0xFF047857)
                            LedgerStatus.PENDING -> BoldPurpleDarkText
                            LedgerStatus.REJECTED -> Color.Red
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

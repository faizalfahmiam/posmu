package com.example.posmu.ui.payment

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.posmu.core.util.CurrencyUtil
import com.example.posmu.ui.cashier.CashierViewModel
import com.example.posmu.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    viewModel: CashierViewModel,
    onBackClick: () -> Unit,
    onPaymentSuccess: () -> Unit
) {
    val totalAmount by viewModel.total.collectAsState()
    val cashReceived by viewModel.cashReceived.collectAsState()
    val changeDue by viewModel.changeDue.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pembayaran", fontWeight = FontWeight.Bold, color = PrimaryDark) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PrimaryDark)
                    }
                },
                actions = {
                    IconButton(onClick = { /* Help */ }) {
                        Icon(painterResource(id = android.R.drawable.ic_menu_help), contentDescription = "Help", tint = PrimaryDark)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Total Pembayaran", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            Text(
                text = CurrencyUtil.formatRupiah(totalAmount),
                style = Typography.displayLarge,
                color = BodyText
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Payment Methods
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PaymentMethodItem(Modifier.weight(1.fr), "Tunai", painterResource(id = android.R.drawable.ic_menu_agenda), true)
                PaymentMethodItem(Modifier.weight(1.fr), "QRIS", painterResource(id = android.R.drawable.ic_menu_camera), false)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PaymentMethodItem(Modifier.weight(1.fr), "Transfer", painterResource(id = android.R.drawable.ic_menu_directions), false)
                PaymentMethodItem(Modifier.weight(1.fr), "Hutang", painterResource(id = android.R.drawable.ic_menu_edit), false)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Change Due Box
            Surface(
                color = Primary.copy(alpha = 0.05f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Kembalian", style = MaterialTheme.typography.bodySmall, color = Primary)
                    Text(
                        text = CurrencyUtil.formatRupiah(changeDue),
                        style = Typography.displayLarge,
                        color = Primary
                    )
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Quick Cash Buttons
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickCashButton(Modifier.weight(1f), "Uang Pas") { viewModel.onCashReceivedChanged(totalAmount) }
                QuickCashButton(Modifier.weight(1f), "50k") { viewModel.onCashReceivedChanged(50000.0) }
                QuickCashButton(Modifier.weight(1f), "100k") { viewModel.onCashReceivedChanged(100000.0) }
                QuickCashButton(Modifier.weight(1f), "150k") { viewModel.onCashReceivedChanged(150000.0) }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Amount Input Field
            OutlinedTextField(
                value = if (cashReceived == 0.0) "" else cashReceived.toInt().toString(),
                onValueChange = { 
                    val amount = it.toDoubleOrNull() ?: 0.0
                    viewModel.onCashReceivedChanged(amount)
                },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Text("Rp", fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp)) },
                textStyle = LocalTextStyle.current.copy(
                    textAlign = TextAlign.End,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                ),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Primary,
                    unfocusedBorderColor = Color.LightGray
                )
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Numeric Pad Placeholder (Could be more complex, but let's keep it simple for now)
            NumericPad(onNumberClick = { /* TODO */ }, onDelete = { /* TODO */ })
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = onPaymentSuccess,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SecondaryCTA),
                shape = RoundedCornerShape(12.dp),
                enabled = cashReceived >= totalAmount
            ) {
                Text("Selesaikan Transaksi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(painterResource(id = android.R.drawable.ic_menu_send), contentDescription = null)
            }
        }
    }
}

@Composable
fun PaymentMethodItem(
    modifier: Modifier = Modifier,
    label: String,
    icon: androidx.compose.ui.graphics.painter.Painter,
    isSelected: Boolean
) {
    Surface(
        modifier = modifier
            .height(80.dp)
            .clickable { },
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) Color.White else Color(0xFFF1F4F9),
        border = if (isSelected) border(2.dp, Primary) else null
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(painter = icon, contentDescription = label, tint = if (isSelected) Primary else Color.Gray)
            Text(label, style = MaterialTheme.typography.bodyMedium, color = if (isSelected) Primary else Color.Gray)
        }
    }
}

private fun border(width: androidx.compose.ui.unit.Dp, color: Color) = androidx.compose.foundation.BorderStroke(width, color)

@Composable
fun QuickCashButton(modifier: Modifier = Modifier, label: String, onClick: () -> Unit) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFFE3E8F0)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun NumericPad(onNumberClick: (String) -> Unit, onDelete: () -> Unit) {
    // Simplified numeric pad for UI representation
    val numbers = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("C", "0", "OK")
    )
    
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        numbers.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { char ->
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .clickable { },
                        shape = RoundedCornerShape(8.dp),
                        color = when(char) {
                            "C" -> Color(0xFFFFEBEE)
                            "OK" -> Primary
                            else -> Color(0xFFF1F4F9)
                        }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = char,
                                style = MaterialTheme.typography.titleLarge,
                                color = when(char) {
                                    "C" -> Danger
                                    "OK" -> Color.White
                                    else -> BodyText
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// Extension to use float weight
val Int.fr get() = this.toFloat()

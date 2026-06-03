package com.example.posmu.ui.payment

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
fun SuccessScreen(
    viewModel: CashierViewModel,
    onNewTransaction: () -> Unit
) {
    val totalAmount by viewModel.total.collectAsState()
    val subtotal by viewModel.subtotal.collectAsState()
    val tax by viewModel.tax.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PosMu", color = PrimaryDark, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNewTransaction) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = PrimaryDark)
                    }
                },
                actions = {
                    IconButton(onClick = { /* More actions */ }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More", tint = PrimaryDark)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Success Icon
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Success.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = Success,
                    modifier = Modifier.size(48.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text("Transaksi Berhasil", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(
                text = CurrencyUtil.formatRupiah(totalAmount),
                style = Typography.displayLarge,
                color = Primary
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Receipt Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "PosMu Cafe",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Jl. Sudirman No. 123, Jakarta",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Divider(color = Color.LightGray, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("12 Okt 2023, 14:32", style = MaterialTheme.typography.bodySmall)
                        Text("#TRX-992810", style = MaterialTheme.typography.bodySmall)
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Items
                    cartItems.forEach { item ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(item.product.name, fontWeight = FontWeight.SemiBold)
                                Text("${item.quantity} x ${CurrencyUtil.formatRupiah(item.product.price)}", style = MaterialTheme.typography.bodySmall)
                            }
                            Text(CurrencyUtil.formatRupiah(item.subtotal), fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    
                    Divider(color = Color.LightGray, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))
                    
                    // Totals
                    TotalRow("Subtotal", CurrencyUtil.formatRupiah(subtotal))
                    TotalRow("Pajak (11%)", CurrencyUtil.formatRupiah(tax))
                    TotalRow("Total", CurrencyUtil.formatRupiah(totalAmount), isBold = true)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Action Buttons
            Button(
                onClick = { /* Print */ },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(painterResource(id = android.R.drawable.stat_sys_data_bluetooth), contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cetak Struk")
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Button(
                onClick = { /* WA */ },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE8F5E9)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(painterResource(id = android.R.drawable.ic_menu_send), contentDescription = null, tint = Success)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Kirim via WhatsApp", color = Success)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            OutlinedButton(
                onClick = onNewTransaction,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Primary)
            ) {
                Icon(painterResource(id = android.R.drawable.ic_input_add), contentDescription = null, tint = Primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Transaksi Baru", color = Primary)
            }
        }
    }
}

@Composable
fun TotalRow(label: String, value: String, isBold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal)
        Text(value, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
fun Divider(color: Color, thickness: androidx.compose.ui.unit.Dp, modifier: Modifier = Modifier) {
    androidx.compose.material3.HorizontalDivider(modifier = modifier, color = color, thickness = thickness)
}

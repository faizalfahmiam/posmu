package com.example.posmu.ui.inventory

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.posmu.data.local.entity.ProductEntity
import com.example.posmu.ui.cashier.CashierViewModel
import com.example.posmu.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    viewModel: CashierViewModel,
    onAddProductClick: () -> Unit
) {
    val products by viewModel.products.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(Color.White)) {
                TopAppBar(
                    title = { Text("PosMu", color = Primary, fontWeight = FontWeight.Bold) },
                    actions = {
                        IconButton(onClick = { /* Scan */ }) {
                            Icon(painterResource(id = android.R.drawable.ic_menu_camera), contentDescription = null, tint = Primary)
                        }
                    }
                )
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.onSearchQueryChanged(it) },
                    placeholder = { Text("Cari nama produk atau SKU...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Color(0xFFF1F4F9), focusedContainerColor = Color(0xFFF1F4F9), unfocusedBorderColor = Color.Transparent)
                )
                
                TabRow(
                    selectedTabIndex = 0,
                    containerColor = Color.White,
                    contentColor = Primary,
                    indicator = { TabRowDefaults.SecondaryIndicator(color = Primary) },
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Tab(selected = true, onClick = { }, text = { Text("Inventori Aktif") })
                    Tab(selected = false, onClick = { }, text = { Text("Stock Opname") })
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddProductClick, containerColor = SecondaryCTA, contentColor = Color.White) {
                Icon(Icons.Default.Add, contentDescription = "Add Product")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Daftar Stok (${products.size} Item)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(products) { product ->
                InventoryItem(product)
            }
        }
    }
}

@Composable
fun InventoryItem(product: ProductEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = null,
                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(id = android.R.drawable.ic_menu_report_image)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, fontWeight = FontWeight.Bold)
                Text("SKU: ${product.sku}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                
                Spacer(modifier = Modifier.height(4.dp))
                
                val (label, color) = when {
                    product.isOutOfStock -> "HABIS" to Danger
                    product.isLowStock -> "MENIPIS" to Warning
                    else -> "CUKUP" to Success
                }
                
                Surface(
                    color = color.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = label,
                        color = color,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = product.stock.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (product.isLowStock) Warning else BodyText
                )
                Text("UNIT", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
        }
    }
}

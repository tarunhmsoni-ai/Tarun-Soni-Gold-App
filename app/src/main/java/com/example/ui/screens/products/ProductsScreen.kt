package com.example.ui.screens.products

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.ProductEntity
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ProductsScreen(
    products: List<ProductEntity>,
    onBuyNowClick: (ProductEntity) -> Unit
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedProductForModal by remember { mutableStateOf<ProductEntity?>(null) }

    val categories = listOf("All", "Gold Bars", "Gold Coins", "Silver Bars", "Silver Coins")

    val filteredProducts = remember(products, selectedCategory, searchQuery) {
        products.filter { p ->
            (selectedCategory == "All" || p.category.equals(selectedCategory, ignoreCase = true)) &&
                    (searchQuery.isBlank() || p.name.contains(searchQuery, ignoreCase = true) || p.purity.contains(searchQuery))
        }
    }

    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply { maximumFractionDigits = 0 }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp)
            .testTag("products_screen")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(
                text = "BULLION CATALOGUE",
                color = GoldPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                letterSpacing = 0.5.sp
            )

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search bars, coins, purity...", color = TextMuted) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = GoldPrimary) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderSilver, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("product_search_input")
            )

            // Category Filter Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val isSelected = selectedCategory == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary,
                            selectedLabelColor = TextDark,
                            containerColor = DarkSurfaceVariant,
                            labelColor = TextWhite
                        )
                    )
                }
            }

            // Products Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredProducts, key = { it.id }) { product ->
                    val isGold = product.metal.equals("Gold", ignoreCase = true)
                    GlassCard(
                        borderColor = if (isGold) BorderGold else BorderSilver,
                        onClick = { selectedProductForModal = product }
                    ) {
                        // Product Metal Icon Header
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isGold) GoldContainer else SilverContainer)
                                .align(Alignment.CenterHorizontally),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (product.category.contains("Coin")) Icons.Default.MonetizationOn else Icons.Default.Layers,
                                contentDescription = product.name,
                                tint = if (isGold) GoldPrimary else SilverSecondary,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = product.name,
                            color = TextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 2,
                            lineHeight = 17.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "${product.purity} Purity • ${product.weight}${product.weightUnit}",
                            color = TextMuted,
                            fontSize = 11.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = format.format(product.estimatedPrice),
                            color = GoldPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = { onBuyNowClick(product) },
                            colors = ButtonDefaults.buttonColors(containerColor = UpGreen, contentColor = TextDark),
                            contentPadding = PaddingValues(vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().height(34.dp)
                        ) {
                            Text("Buy Request", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Product Details Modal Dialog
        selectedProductForModal?.let { prod ->
            AlertDialog(
                onDismissRequest = { selectedProductForModal = null },
                containerColor = DarkSurface,
                title = {
                    Text(prod.name, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Category: ${prod.category}", color = GoldPrimary, fontSize = 13.sp)
                        Text("Purity: ${prod.purity} Fine ${prod.metal}", color = TextWhite, fontSize = 13.sp)
                        Text("Weight: ${prod.weight} ${prod.weightUnit}", color = TextWhite, fontSize = 13.sp)
                        Text("Estimated Value: ${format.format(prod.estimatedPrice)}", color = UpGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Stock Status: ${prod.availability}", color = TextMuted, fontSize = 13.sp)
                        Divider(color = BorderSilver, modifier = Modifier.padding(vertical = 4.dp))
                        Text(prod.description, color = TextMuted, fontSize = 12.sp, lineHeight = 17.sp)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val p = prod
                            selectedProductForModal = null
                            onBuyNowClick(p)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = UpGreen, contentColor = TextDark)
                    ) {
                        Text("Proceed to Buy")
                    }
                },
                dismissButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/919876543210?text=Inquiry%20for%20${prod.name}"))
                            context.startActivity(intent)
                        }) {
                            Text("WhatsApp", color = UpGreen)
                        }
                        TextButton(onClick = { selectedProductForModal = null }) {
                            Text("Close", color = TextMuted)
                        }
                    }
                }
            )
        }
    }
}

package com.example.mealo.features.checkout

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.platform.LocalContext
import androidx.activity.ComponentActivity
import androidx.compose.material3.HorizontalDivider
import com.example.mealo.features.cart.CartViewModel
import com.example.mealo.features.cart.CartItem
import com.example.mealo.network.model.Dish

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    onNavigateToHome: () -> Unit,
    @SuppressLint("ContextCastToActivity") cartViewModel: CartViewModel = hiltViewModel(
        viewModelStoreOwner = (LocalContext.current as? ComponentActivity) ?: 
            throw IllegalStateException("No Activity available")
    )
) {
    val cartItems by cartViewModel.cartItemsList.collectAsState()
    val totalPrice by cartViewModel.totalPrice.collectAsState()
    val totalItems by cartViewModel.totalItems.collectAsState()
    var showOrderDialog by remember { mutableStateOf(false) }

    val cartItemsMap by cartViewModel.cartItems.collectAsState()

    if (showOrderDialog) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Order Placed") },
            text = { Text("Order successfully placed") },
            confirmButton = {
                Button(
                    onClick = {
                        cartViewModel.clearCart()
                        showOrderDialog = false
                        onNavigateToHome()
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = "Order Summary",
                        fontWeight = FontWeight.Medium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { onNavigateToHome() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        val itemsToDisplay = cartItems.ifEmpty {
            cartItemsMap.values.toList()
        }

        if (itemsToDisplay.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Your cart is empty",
                        fontSize = 18.sp,
                        color = Color.Gray
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(paddingValues)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .padding(16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = Color(0xFF2E7D32),
                                    shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                                )
                                .padding(vertical = 12.dp, horizontal = 16.dp)
                        ) {
                            Text(
                                text = "${cartItems.size} Dishes - $totalItems Items",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(0.dp)
                        ) {
                            items(itemsToDisplay) { cartItem ->
                                OrderItemCard(
                                    cartItem = cartItem,
                                    onQuantityChange = { delta ->
                                        if (delta > 0) {
                                            cartViewModel.addItem(cartItem.dish, 1)
                                        } else {
                                            cartViewModel.removeItem(cartItem.dish.id, 1)
                                        }
                                    }
                                )
                                
                                if (cartItem != itemsToDisplay.last()) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        thickness = 1.dp,
                                        color = Color.Gray.copy(alpha = 0.3f)
                                    )
                                }
                            }
                            
                            item {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    thickness = 1.dp,
                                    color = Color.Gray.copy(alpha = 0.3f)
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Total Amount",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.Black
                                    )
                                    Text(
                                        text = "INR ${String.format("%.2f", totalPrice)}",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF4CAF50)
                                    )
                                }
                            }
                        }
                    }
                }
                
                Button(
                    onClick = {
                        if (cartItems.isNotEmpty()) {
                            showOrderDialog = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    enabled = cartItems.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2E7D32)
                    ),
                    shape = RoundedCornerShape(60.dp)
                ) {
                    Text(
                        text = "Place Order",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun OrderItemCard(
    cartItem: com.example.mealo.features.cart.CartItem,
    onQuantityChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(if (cartItem.dish.isVeg) Color.Green else Color.Red)
                    .padding(top = 10.dp)
            )
            
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = cartItem.dish.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
                
                Text(
                    text = "INR ${cartItem.dish.price}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
                
                Text(
                    text = "${cartItem.dish.calories} calories",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
            }
        }
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            QuantitySelector(
                quantity = cartItem.quantity,
                onQuantityChange = { delta ->
                    if (delta > 0) {
                        onQuantityChange(1)
                    } else if (delta < 0 && cartItem.quantity > 0) {
                        onQuantityChange(-1)
                    }
                },
                modifier = Modifier.width(80.dp)
            )
            
            Text(
                text = "INR ${cartItem.dish.price}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
        }
    }
}

@Composable
fun QuantitySelector(
    quantity: Int,
    onQuantityChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(32.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF2E7D32))
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(enabled = quantity > 0) { 
                        if (quantity > 0) onQuantityChange(-1) 
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "-",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Text(
                text = quantity.toString(),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { onQuantityChange(1) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Order Summary Preview")
@Composable
fun CheckoutScreenPreview() {
    val sampleDish1 = Dish(
        id = 101,
        name = "Gobi Manchurian Dry",
        price = "20.00",
        currency = "INR",
        calories = 112,
        description = "Crispy cauliflower florets tossed in spicy manchurian sauce",
        addons = emptyList(),
        imageUrl = "",
        customizationsAvailable = false,
        isVeg = true
    )
    
    val sampleDish2 = Dish(
        id = 201,
        name = "Spicy Chicken 65",
        price = "45.00",
        currency = "INR",
        calories = 250,
        description = "Spicy deep-fried chicken pieces",
        addons = emptyList(),
        imageUrl = "",
        customizationsAvailable = false,
        isVeg = false
    )
    
    val cartItem1 = CartItem(sampleDish1, 1)
    val cartItem2 = CartItem(sampleDish2, 1)
    val sampleItems = listOf(cartItem1, cartItem2)
    val totalPrice = 65.00
    val totalItems = 2
    
    MaterialTheme {
        Column(
            modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column {
                        Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = Color(0xFF2E7D32),
                                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                            )
                            .padding(vertical = 12.dp, horizontal = 16.dp)
                    ) {
                        Text(
                            text = "${sampleItems.size} Dishes - $totalItems Items",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                            )
                        }
                        
                        LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        items(sampleItems) { cartItem ->
                            OrderItemCard(
                                cartItem = cartItem,
                                onQuantityChange = { }
                            )
                            
                            if (cartItem != sampleItems.last()) {
                                Divider(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    thickness = 1.dp,
                                    color = Color.Gray.copy(alpha = 0.3f)
                                )
                            }
                        }
                        
                        item {
                            Divider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                thickness = 1.dp,
                                color = Color.Gray.copy(alpha = 0.3f)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Total Amount",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Black
                                )
                                Text(
                                    text = "INR ${String.format("%.2f", totalPrice)}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF4CAF50)
                                )
                            }
                        }
                    }
                }
            }
            
            Button(
                onClick = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2E7D32)
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Place Order",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Order Item Card Preview")
@Composable
fun OrderItemCardPreview() {
    val sampleDish = Dish(
        id = 101,
        name = "Gobi Manchurian Dry",
        price = "20.00",
        currency = "INR",
        calories = 112,
        description = "Crispy cauliflower florets tossed in spicy manchurian sauce",
        addons = emptyList(),
        imageUrl = "",
        customizationsAvailable = false,
        isVeg = true
    )
    
    val cartItem = CartItem(sampleDish, 1)
    
    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            OrderItemCard(
                cartItem = cartItem,
                onQuantityChange = { }
            )
        }
    }
}


package com.example.mealo.features.menu

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import kotlinx.coroutines.launch
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.platform.LocalContext
import androidx.activity.ComponentActivity
import coil.compose.AsyncImage
import com.example.mealo.features.cart.CartViewModel
import com.example.mealo.network.model.Dish
import com.example.mealo.network.model.Addon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
    onNavigateToAuth: () -> Unit,
    onNavigateToCheckout: () -> Unit,
    viewModel: MenuViewModel = hiltViewModel(),
    @SuppressLint("ContextCastToActivity") cartViewModel: CartViewModel = hiltViewModel(
        viewModelStoreOwner = (LocalContext.current as? ComponentActivity) ?: 
            throw IllegalStateException("No Activity available")
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedCategoryIndex by viewModel.selectedCategoryIndex.collectAsState()
    val cartItemsCount by cartViewModel.totalItems.collectAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            SideNavigationDrawer(
                drawerState = drawerState,
                onLogout = onNavigateToAuth
            )
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { },
                    navigationIcon = {
                        IconButton(onClick = { 
                            scope.launch {
                                drawerState.open()
                            }
                        }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                actions = {
                    IconButton(onClick = { 
                        if (cartItemsCount > 0) {
                            onNavigateToCheckout()
                        }
                    }) {
                        Box {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
                            if (cartItemsCount > 0) {
                                Badge(
                                    modifier = Modifier.align(Alignment.TopEnd)
                                ) {
                                    Text(cartItemsCount.toString())
                                }
                            }
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        when (uiState) {
            is MenuUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is MenuUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = (uiState as MenuUiState.Error).message,
                            color = MaterialTheme.colorScheme.error
                        )
                        Button(onClick = { viewModel.loadMenu() }) {
                            Text("Retry")
                        }
                    }
                }
            }
            is MenuUiState.Success -> {
                val categories = (uiState as MenuUiState.Success).categories
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(color = Color.White)
                ) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        itemsIndexed(categories) { index, category ->
                            CategoryTab(
                                categoryName = category.name,
                                isSelected = index == selectedCategoryIndex,
                                onClick = { viewModel.selectCategory(index) }
                            )
                        }
                    }
                    
                    val selectedCategory = categories.getOrNull(selectedCategoryIndex)
                    selectedCategory?.let { category ->
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            items(category.dishes) { dish ->
                                DishItem(
                                    dish = dish,
                                    cartViewModel = cartViewModel
                                )
                            }
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
fun CategoryTab(
    categoryName: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        TextButton(
            onClick = onClick,
            colors = ButtonDefaults.textButtonColors(
                contentColor = if (isSelected) Color(0xFFE53935) else Color.Gray
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = categoryName,
                fontSize = 16.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) Color(0xFFE53935) else Color.Gray
            )
        }
        
        if (isSelected) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(Color(0xFFE53935))
            )
        }
    }
}

@Composable
fun DishItem(
    dish: Dish,
    cartViewModel: CartViewModel
) {
    val quantity by cartViewModel.cartItems.collectAsState()
    val itemQuantity = quantity[dish.id]?.quantity ?: 0

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (dish.isVeg) Color.Green else Color.Red)
                    )
                    Text(
                        text = dish.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "INR ${dish.price}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black
                    )
                    Text(
                        text = "${dish.calories} calories",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black
                    )
                }

                Text(
                    text = dish.description,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(start = 18.dp, top = 2.dp)
                )

                QuantitySelector(
                    quantity = itemQuantity,
                    onQuantityChange = { delta ->
                        if (delta > 0) {
                            cartViewModel.addItem(dish, 1)
                        } else if (delta < 0 && itemQuantity > 0) {
                            cartViewModel.removeItem(dish.id, 1)
                        }
                    },
                    modifier = Modifier.padding(start = 18.dp, top = 6.dp)
                )

                if (dish.addons.isNotEmpty() || dish.customizationsAvailable) {
                    Text(
                        text = "Customizations Available",
                        fontSize = 14.sp,
                        color = Color(0xFFE53935),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(start = 18.dp, top = 4.dp)
                    )
                }
            }

            AsyncImage(
                model = dish.imageUrl,
                contentDescription = dish.name,
                modifier = Modifier
                    .size(80.dp),
                contentScale = ContentScale.Crop
            )
        }
        
        Divider(
            modifier = Modifier.padding(vertical = 8.dp),
            thickness = 1.dp,
            color = Color.Gray.copy(alpha = 0.3f)
        )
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
            .height(40.dp)
            .clip(RoundedCornerShape(20.dp))
            .width(120.dp)
            .background(Color(0xFF4CAF50))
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
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Text(
                text = quantity.toString(),
                fontSize = 16.sp,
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
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

private class PreviewCartViewModel(private val items: Map<Int, com.example.mealo.features.cart.CartItem>) : CartViewModel() {
    private val _cartItems = MutableStateFlow(items)
    override val cartItems: StateFlow<Map<Int, com.example.mealo.features.cart.CartItem>> = _cartItems.asStateFlow()
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true, name = "Dish Item - Non-Veg with Customizations")
@Composable
fun DishItemPreview() {
    val sampleDish = Dish(
        id = 101,
        name = "Spinach Salad",
        price = "7.95",
        currency = "INR",
        calories = 15,
        description = "Fresh spinach, mushrooms, and hard-boiled egg served with warm bacon vinaigrette",
        addons = listOf(
            Addon(id = 1, name = "Extra Dressing", price = "1.00")
        ),
        imageUrl = "https://plus.unsplash.com/premium_photo-1701699258166-b14d782a4188?q=80&w=2940&auto=format&fit=crop&ixlib=rb-4.0.3&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D",
        customizationsAvailable = true,
        isVeg = false
    )

    val previewCartViewModel = PreviewCartViewModel(
        mapOf(101 to com.example.mealo.features.cart.CartItem(sampleDish, 2))
    )

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            DishItem(
                dish = sampleDish,
                cartViewModel = previewCartViewModel
            )
        }
    }
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true, name = "Dish Item - Veg without Customizations")
@Composable
fun DishItemPreviewVeg() {
    val sampleDish = Dish(
        id = 104,
        name = "Tomato Basil Soup",
        price = "5.95",
        currency = "INR",
        calories = 90,
        description = "Creamy tomato soup with fresh basil",
        addons = emptyList(),
        imageUrl = "https://images.unsplash.com/photo-1620418025834-f4379baf1de9?q=80&w=3087&auto=format&fit=crop&ixlib=rb-4.0.3&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D",
        customizationsAvailable = false,
        isVeg = true
    )

    val previewCartViewModel = PreviewCartViewModel(emptyMap())

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            DishItem(
                dish = sampleDish,
                cartViewModel = previewCartViewModel
            )
        }
    }
}


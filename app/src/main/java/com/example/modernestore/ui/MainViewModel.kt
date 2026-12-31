package com.example.modernestore.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.modernestore.data.CartItem
import com.example.modernestore.data.Product

class MainViewModel : ViewModel() {

    private val _products = MutableLiveData<List<Product>>(
        listOf(
            Product(
                id = 1,
                name = "ساعة ذكية عصرية",
                price = 299.99,
                category = "إلكترونيات",
                description = "ساعة ذكية بتصميم عصري أنيق، مقاومة للماء مع تتبع كامل للنشاط الرياضي ومعدل نبضات القلب.",
                imageUrl = "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=500"
            ),
            Product(
                id = 2,
                name = "سماعات لاسلكية فاخرة",
                price = 199.50,
                category = "إلكترونيات",
                description = "سماعات رأس لاسلكية بخاصية إلغاء الضوضاء النشطة، صوت نقي وعميق وبطارية تدوم طويلاً.",
                imageUrl = "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=500"
            ),
            Product(
                id = 3,
                name = "حذاء رياضي مريح",
                price = 120.00,
                category = "أزياء",
                description = "حذاء رياضي مصمم خصيصاً للراحة اليومية والتمارين المكثفة، خفيف الوزن وعالي التهوية.",
                imageUrl = "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=500"
            ),
            Product(
                id = 4,
                name = "حقيبة ظهر جلدية",
                price = 250.00,
                category = "إكسسوارات",
                description = "حقيبة ظهر مصنوعة من الجلد الطبيعي الفاخر، مناسبة للعمل والرحلات اليومية مع جيوب متعددة.",
                imageUrl = "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=500"
            ),
            Product(
                id = 5,
                name = "نظارات شمسية كلاسيكية",
                price = 85.00,
                category = "إكسسوارات",
                description = "نظارات شمسية عصرية بإطار متين وعدسات تحمي تماماً من الأشعة فوق البنفسجية.",
                imageUrl = "https://images.unsplash.com/photo-1572635196237-14b3f281503f?w=500"
            ),
            Product(
                id = 6,
                name = "كاميرا احترافية رقمية",
                price = 1299.00,
                category = "إلكترونيات",
                description = "كاميرا عالية الدقة لالتقاط أجمل اللحظات بدقة وضوح فائقة وميزات تصوير متقدمة.",
                imageUrl = "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=500"
            )
        )
    )
    val products: LiveData<List<Product>> get() = _products

    private val _categories = MutableLiveData<List<String>>(
        listOf("الكل", "إلكترونيات", "أزياء", "إكسسوارات")
    )
    val categories: LiveData<List<String>> get() = _categories

    private val _selectedCategory = MutableLiveData<String>("الكل")
    val selectedCategory: LiveData<String> get() = _selectedCategory

    private val _cartItems = MutableLiveData<MutableList<CartItem>>(mutableListOf())
    val cartItems: LiveData<MutableList<CartItem>> get() = _cartItems

    private val _searchQuery = MutableLiveData<String>("")
    val searchQuery: LiveData<String> get() = _searchQuery

    private val _selectedProduct = MutableLiveData<Product?>()
    val selectedProduct: LiveData<Product?> get() = _selectedProduct

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectProduct(product: Product?) {
        _selectedProduct.value = product
    }

    fun addToCart(product: Product) {
        val currentList = _cartItems.value ?: mutableListOf()
        val existingItem = currentList.find { it.product.id == product.id }
        if (existingItem != null) {
            existingItem.quantity++
        } else {
            currentList.add(CartItem(product, 1))
        }
        _cartItems.value = currentList
    }

    fun removeFromCart(product: Product) {
        val currentList = _cartItems.value ?: mutableListOf()
        currentList.removeAll { it.product.id == product.id }
        _cartItems.value = currentList
    }

    fun updateQuantity(product: Product, quantity: Int) {
        val currentList = _cartItems.value ?: mutableListOf()
        val item = currentList.find { it.product.id == product.id }
        if (item != null) {
            if (quantity > 0) {
                item.quantity = quantity
            } else {
                currentList.remove(item)
            }
            _cartItems.value = currentList
        }
    }

    fun clearCart() {
        _cartItems.value = mutableListOf()
    }

    fun getCartTotalPrice(): Double {
        return _cartItems.value?.sumOf { it.totalPrice } ?: 0.0
    }
}
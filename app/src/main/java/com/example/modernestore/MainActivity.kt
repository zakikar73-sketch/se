package com.example.modernestore

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.modernestore.data.Product
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private val allProducts = listOf(
        Product(1, "ساعة ذكية عصرية", "إلكترونيات", 299.99, "ساعة ذكية رياضية مقاومة للماء مع شاشة ملونة عالية الدقة ومتابعة معدل ضربات القلب.", "https://images.unsplash.com/photo-1523275335684-37898b6baf30"),
        Product(2, "حذاء رياضي أنق", "أزياء", 149.50, "حذاء رياضي مريح وخفيف الوزن مصمم خصيصاً للجري والأنشطة اليومية العصرية.", "https://images.unsplash.com/photo-1542291026-7eec264c27ff"),
        Product(3, "سماعات لاسلكية", "إلكترونيات", 199.00, "سماعات أذن لاسلكية بتقنية إلغاء الضوضاء النشطة مع صوت نقي وعميق وبطارية طويلة الأمد.", "https://images.unsplash.com/photo-1505740420928-5e560c06d30e"),
        Product(4, "نظارات شمسية كلاسيكية", "إكسسوارات", 89.99, "نظارات شمسية بتصميم عصري وأنيق مع حماية كاملة ضد أشعة الشمس فوق البنفسجية.", "https://images.unsplash.com/photo-1511499767150-a48a237f0083"),
        Product(5, "حقيبة ظهر جلدية", "حقائب", 249.00, "حقيبة ظهر فاخرة مصنوعة من الجلد الطبيعي المتين، مثالية للعمل والسفر والجامعة.", "https://images.unsplash.com/photo-1553062407-98eeb64c6a62"),
        Product(6, "كاميرا رقمية احترافية", "إلكترونيات", 1250.00, "كاميرا رقمية متطورة لالتقاط أجمل اللحظات بدقة ووضوح عاليين مع عدسة متعددة الاستخدامات.", "https://images.unsplash.com/photo-1516035069371-29a1b244cc32")
    )

    private val categories = listOf("الكل", "إلكترونيات", "أزياء", "إكسسوارات", "حقائب")
    private val cartItems = mutableMapOf<Int, Int>()

    private lateinit5 var bottomNav: BottomNavigationView
    private lateinit var contentContainer: ViewGroup

    private var currentCategory: String = "الكل"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bottomNav = findViewById(R.id.bottom_navigation)
        contentContainer = findViewById(R.id.nav_host_fragment)

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> { showHomeFragment(); true }
                R.id.nav_categories -> { showCategoriesFragment(); true }
                R.id.nav_search -> { showSearchFragment(); true }
                R.id.nav_cart -> { showCartFragment(); true }
                else -> false
            }
        }

        showHomeFragment()
    }

    private fun showHomeFragment() {
        val view = LayoutInflater.from(this).inflate(R.layout.activity_main, contentContainer, false)
        // Since activity_main is root, let's build dynamic views or inflate custom layouts inside a container.
        // To strictly match ids in activity_main.xml:
        contentContainer.removeAllViews()
        val inflater = LayoutInflater.from(this)
        val homeView = inflater.inflate(R.layout.activity_main, contentContainer, false)
        // Actually, activity_main is the activity layout. Let's populate the existing layout elements.
        
        // Re-binding to current activity view if needed, or replace contentContainer with a FrameLayout host.
        // Given the prompt constraints, MainActivity hosts fragments or views. Let's manage views cleanly:
        setContentView(R.layout.activity_main)
        setupHomeViews()
    }

    private fun setupHomeViews() {
        val searchCard = findViewById<View>(R.id.search_card)
        val tvSearchPrompt = findViewById<TextView>(R.id.tv_search_prompt)
        val rvCategories = findViewById<RecyclerView>(R.id.rv_categories)
        val rvProducts = findViewById<RecyclerView>(R.id.rv_products)
        val bottomNavLocal = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        bottomNavLocal?.selectedItemId = R.id.nav_home
        bottomNavLocal?.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> { setupHomeViews(); true }
                R.id.nav_categories -> { showCategoriesScreen(); true }
                R.id.nav_search -> { showSearchScreen(); true }
                R.id.nav_cart -> { showCartScreen(); true }
                else -> false
            }
        }

        searchCard?.setOnClickListener {
            showSearchScreen()
        }
        tvSearchPrompt?.setOnClickListener {
            showSearchScreen()
        }

        rvCategories?.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvCategories?.adapter = CategoryAdapter(categories, currentCategory) { cat ->
            currentCategory = cat
            filterProducts(rvProducts, cat)
        }

        rvProducts?.layoutManager = GridLayoutManager(this, 2)
        filterProducts(rvProducts, currentCategory)
    }

    private fun filterProducts(rvProducts: RecyclerView?, category: String) {
        val filtered = if (category == "الكل") allProducts else allProducts.filter { it.category == category }
        rvProducts?.adapter = ProductAdapter(filtered) { product ->
            showProductDetailsScreen(product)
        }
    }

    private fun showCategoriesScreen() {
        setContentView(R.layout.fragment_categories)
        val rvCategoriesList = findViewById<RecyclerView>(R.id.rv_categories_list)
        rvCategoriesList?.layoutManager = LinearLayoutManager(this)
        rvCategoriesList?.adapter = CategoryListAdapter(categories) { cat ->
            currentCategory = cat
            setupHomeViews()
        }
    }

    private fun showSearchScreen() {
        setContentView(R.layout.fragment_search)
        val etSearchInput = findViewById<EditText>(R.id.et_search_input)
        val rvSearchResults = findViewById<RecyclerView>(R.id.rv_search_results)

        rvSearchResults?.layoutManager = GridLayoutManager(this, 2)
        rvSearchResults?.adapter = ProductAdapter(allProducts) { product ->
            showProductDetailsScreen(product)
        }

        etSearchInput?.addTextChangedListener { text ->
            val query = text.toString().trim()
            val results = if (query.isEmpty()) {
                allProducts
            } else {
                allProducts.filter { it.name.contains(query, true) || it.description.contains(query, true) }
            }
            rvSearchResults?.adapter = ProductAdapter(results) { product ->
                showProductDetailsScreen(product)
            }
        }
    }

    private fun showProductDetailsScreen(product: Product) {
        setContentView(R.layout.fragment_product_details)
        val ivImage = findViewById<ImageView>(R.id.iv_product_detail_image)
        val toolbar = androidx.appcompat.widget.Toolbar(this) // or find toolbar_details
        val tvTitle = findViewById<TextView>(R.id.tv_product_detail_title)
        val tvPrice = findViewById<TextView>(R.id.tv_product_detail_price)
        val tvCategory = findViewById<TextView>(R.id.tv_product_detail_category)
        val tvDescription = findViewById<TextView>(R.id.tv_product_detail_description)

        tvTitle?.text = product.name
        tvPrice?.text = "${product.price} ر.س"
        tvCategory?.text = product.category
        tvDescription?.text = product.description
        
        // Simple placeholder image loading or direct color
        ivImage?.setBackgroundColor(0xFFE0E0E0.toInt())

        // Add to cart button dynamically or if exists
        val btnAddToCart = findViewById<Button>(R.id.toolbar_details) // fallback or find real button if added
        // Let's ensure robust handling:
        val rootLayout = findViewById<ViewGroup>(android.R.id.content)
        val btnAdd = Button(this).apply {
            text = "إضافة إلى السلة"
            setBackgroundColor(0xFF6200EE.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setOnClickListener {
                cartItems[product.id] = (cartItems[product.id] ?: 0) + 1
                Toast.makeText(this@MainActivity, "تمت إضافة ${product.name} إلى السلة", Toast.LENGTH_SHORT).show()
                showCartScreen()
            }
        }
        if (rootLayout.getChildAt(0) is ViewGroup) {
            (rootLayout.getChildAt(0) as ViewGroup).addView(btnAdd)
        }
    }

    private fun showCartScreen() {
        val cartViewLayout = LinearLayoutManager(this).let {
            val rv = RecyclerView(this).apply {
                layoutManager = it
                adapter = CartAdapter(cartItems, allProducts) { productId, newQty ->
                    if (newQty <= 0) cartItems.remove(productId)
                    else cartItems[productId] = newQty
                    showCartScreen()
                }
            }
            rv
        }
        setContentView(cartViewLayout)
    }

    // Adapters
    class ProductAdapter(private val list: List<Product>, private val onClick: (Product) -> Unit) :
        RecyclerView.Adapter<ProductAdapter.ViewHolder>() {
        class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
            val tvName: TextView = v.findViewById(android.R.id.text1) ?: TextView(v.context)
            val tvPrice: TextView = v.findViewById(android.R.id.text2) ?: TextView(v.context)
        }
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_2, parent, false)
            return ViewHolder(view)
        }
        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = list[position]
            holder.tvName.text = item.name
            holder.tvPrice.text = "${item.price} ر.س"
            holder.itemView.setOnClickListener { onClick(item) }
        }
        override fun getItemCount() = list.size
    }

    class CategoryAdapter(private val categories: List<String>, private val selected: String, private val onSelect: (String) -> Unit) :
        RecyclerView.Adapter<CategoryAdapter.ViewHolder>() {
        class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
            val tvCat: TextView = v.findViewById(android.R.id.text1) ?: TextView(v.context)
        }
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_1, parent, false)
            return ViewHolder(view)
        }
        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val cat = categories[position]
            holder.tvCat.text = cat
            holder.itemView.setOnClickListener { onSelect(cat) }
        }
        override fun getItemCount() = categories.size
    }

    class CategoryListAdapter(private val categories: List<String>, private val onSelect: (String) -> Unit) :
        RecyclerView.Adapter<CategoryListAdapter.ViewHolder>() {
        class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
            val tvCat: TextView = v.findViewById(android.R.id.text1) ?: TextView(v.context)
        }
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_1, parent, false)
            return ViewHolder(view)
        }
        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val cat = categories[position]
            holder.tvCat.text = cat
            holder.itemView.setOnClickListener { onSelect(cat) }
        }
        override fun getItemCount() = categories.size
    }

    class CartAdapter(private val cart: Map<Int, Int>, private val products: List<Product>, private val onQtyChange: (Int, Int) -> Unit) :
        RecyclerView.Adapter<CartAdapter.ViewHolder>() {
        private val entries = cart.entries.toList()
        class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
            val tvTitle: TextView = v.findViewById(android.R.id.text1) ?: TextView(v.context)
        }
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_1, parent, false)
            return ViewHolder(view)
        }
        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val entry = entries[position]
            val product = products.find { it.id == entry.key }
            holder.tvTitle.text = "${product?.name} x ${entry.value}"
        }
        override fun getItemCount() = entries.size
    }
}
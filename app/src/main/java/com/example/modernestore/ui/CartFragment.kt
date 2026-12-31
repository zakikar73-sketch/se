package com.example.modernestore.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.modernestore.R
import com.example.modernestore.data.CartItem

class CartFragment : Fragment() {

    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var rvCartItems: RecyclerView
    private lateinit var tvTotalPrice: TextView
    private lateinit var btnCheckout: Button
    private lateinit var tvEmptyCart: TextView
    private lateinit var cartAdapter: CartAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_cart, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvCartItems = view.findViewById(R.id.rv_cart_items)
        tvTotalPrice = view.findViewById(R.id.tv_total_price)
        btnCheckout = view.findViewById(R.id.btn_checkout)
        tvEmptyCart = view.findViewById(R.id.tv_empty_cart)

        cartAdapter = CartAdapter(
            onIncreaseClick = { cartItem ->
                viewModel.increaseQuantity(cartItem)
            },
            onDecreaseClick = { cartItem ->
                viewModel.decreaseQuantity(cartItem)
            },
            onRemoveClick = { cartItem ->
                viewModel.removeFromCart(cartItem)
            }
        )

        rvCartItems.layoutManager = LinearLayoutManager(requireContext())
        rvCartItems.adapter = cartAdapter

        viewModel.cartItems.observe(viewLifecycleOwner) { items ->
            cartAdapter.submitList(items)
            if (items.isEmpty()) {
                tvEmptyCart.visibility = View.VISIBLE
                rvCartItems.visibility = View.GONE
                btnCheckout.isEnabled = false
            } else {
                tvEmptyCart.visibility = View.GONE
                rvCartItems.visibility = View.VISIBLE
                btnCheckout.isEnabled = true
            }
        }

        viewModel.totalPrice.observe(viewLifecycleOwner) { total ->
            tvTotalPrice.text = String.format("$%.2f", total)
        }

        btnCheckout.setOnClickListener {
            if (viewModel.cartItems.value.isNullOrEmpty()) {
                Toast.makeText(requireContext(), "السلة فارغة", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "تم إتمام الطلب بنجاح! شكرًا لتسوقك.", Toast.LENGTH_LONG).show()
                viewModel.clearCart()
            }
        }
    }

    class CartAdapter(
        private val onIncreaseClick: (CartItem) -> Unit,
        private val onDecreaseClick: (CartItem) -> Unit,
        private val onRemoveClick: (CartItem) -> Unit
    ) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

        private var items: List<CartItem> = emptyList()

        fun submitList(newItems: List<CartItem>) {
            items = newItems
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_cart, parent, false)
            return CartViewHolder(view)
        }

        override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
            val cartItem = items[position]
            holder.tvTitle.text = cartItem.product.title
            holder.tvPrice.text = String.format("$%.2f", cartItem.product.price * cartItem.quantity)
            holder.tvQuantity.text = cartItem.quantity.toString()

            holder.btnPlus.setOnClickListener { onIncreaseClick(cartItem) }
            holder.btnMinus.setOnClickListener { onDecreaseClick(cartItem) }
            holder.btnRemove.setOnClickListener { onRemoveClick(cartItem) }
        }

        override fun getItemCount(): Int = items.size

        class ViewHolder(v: View) : RecyclerView.ViewHolder(v)

        class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val tvTitle: TextView = itemView.findViewById(R.id.tv_cart_item_title)
            val tvPrice: TextView = itemView.findViewById(R.id.tv_cart_item_price)
            val tvQuantity: TextView = itemView.findViewById(R.id.tv_cart_item_quantity)
            val btnPlus: View = itemView.findViewById(R.id.btn_cart_plus)
            val btnMinus: View = itemView.findViewById(R.id.btn_cart_minus)
            val btnRemove: View = itemView.findViewById(R.id.btn_cart_remove)
        }
    }
}
package com.example.aplikasibuaatarumahmakan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.RelativeLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.navigation.NavigationView
import com.google.android.material.textfield.TextInputLayout
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    // UI Components Header & Toolbar
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView
    private lateinit var mainContentView: LinearLayout
    private lateinit var btnOpenDrawer: ImageButton
    private lateinit var btnCartHeader: RelativeLayout
    private lateinit var btnInboxHeader: RelativeLayout
    private lateinit var tvCategoryTitle: TextView
    private lateinit var tvUserPhoneHeader: TextView
    private lateinit var tvCartBadge: TextView
    private lateinit var tvInboxBadge: TextView
    private lateinit var tvDrawerUserPhone: TextView

    // Content Views
    private lateinit var rvMenuList: RecyclerView
    private lateinit var layoutCartContainer: LinearLayout
    private lateinit var layoutEmptyCart: LinearLayout
    private lateinit var rvCartList: RecyclerView
    private lateinit var layoutCartFooter: MaterialCardView
    private lateinit var tvTotalItems: TextView
    private lateinit var tvTotalPrice: TextView
    private lateinit var btnCheckout: MaterialButton

    // Adapters & Data
    private lateinit var menuAdapter: MenuAdapter
    private lateinit var cartAdapter: CartAdapter
    private val allMenuItems = HardcodedData.getSampleMenuItems()
    private val cartList = mutableListOf<CartItem>()
    private val voucherList = HardcodedVouchers.getInitialVouchers()

    private var currentCategory: String = "makanan"
    private var userPhoneNumber: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Handle edge-to-edge window insets padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.drawerLayout)) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            mainContentView.setPadding(0, systemBars.top, 0, systemBars.bottom)
            insets
        }

        initViews()
        setupDrawerAnimation()
        setupRecyclerViews()
        setupNavigationDrawer()
        setupClickListeners()

        // Default view: Makanan
        showCategory("makanan", "Makanan")

        // Prompt Login Dialog if not logged in
        if (userPhoneNumber == null) {
            showLoginDialog(isCancelable = false)
        }
    }

    private fun initViews() {
        drawerLayout = findViewById(R.id.drawerLayout)
        navigationView = findViewById(R.id.navigationView)
        mainContentView = findViewById(R.id.mainContentView)
        btnOpenDrawer = findViewById(R.id.btnOpenDrawer)
        btnCartHeader = findViewById(R.id.btnCartHeader)
        btnInboxHeader = findViewById(R.id.btnInboxHeader)
        tvCategoryTitle = findViewById(R.id.tvCategoryTitle)
        tvUserPhoneHeader = findViewById(R.id.tvUserPhoneHeader)
        tvCartBadge = findViewById(R.id.tvCartBadge)
        tvInboxBadge = findViewById(R.id.tvInboxBadge)

        val headerView = navigationView.getHeaderView(0)
        tvDrawerUserPhone = headerView.findViewById(R.id.tvDrawerUserPhone)

        rvMenuList = findViewById(R.id.rvMenuList)
        layoutCartContainer = findViewById(R.id.layoutCartContainer)
        layoutEmptyCart = findViewById(R.id.layoutEmptyCart)
        rvCartList = findViewById(R.id.rvCartList)
        layoutCartFooter = findViewById(R.id.layoutCartFooter)
        tvTotalItems = findViewById(R.id.tvTotalItems)
        tvTotalPrice = findViewById(R.id.tvTotalPrice)
        btnCheckout = findViewById(R.id.btnCheckout)

        updateUserStatusUI()
    }

    private fun updateUserStatusUI() {
        if (userPhoneNumber != null) {
            tvUserPhoneHeader.text = "📱 $userPhoneNumber"
            tvDrawerUserPhone.text = "📱 HP: $userPhoneNumber"
        } else {
            tvUserPhoneHeader.text = "Belum Login"
            tvDrawerUserPhone.text = "Silakan Login untuk Memesan"
        }
    }

    /**
     * Set up sliding curtain effect animation on mainContentView when drawer opens/closes
     */
    private fun setupDrawerAnimation() {
        drawerLayout.addDrawerListener(object : DrawerLayout.DrawerListener {
            override fun onDrawerSlide(drawerView: View, slideOffset: Float) {
                val slideX = drawerView.width * slideOffset
                mainContentView.translationX = slideX

                val scaleFactor = 1f - (slideOffset * 0.06f)
                mainContentView.scaleX = scaleFactor
                mainContentView.scaleY = scaleFactor
                mainContentView.pivotX = 0f
                mainContentView.pivotY = mainContentView.height / 2f
            }

            override fun onDrawerOpened(drawerView: View) {}
            override fun onDrawerClosed(drawerView: View) {
                mainContentView.scaleX = 1f
                mainContentView.scaleY = 1f
                mainContentView.translationX = 0f
            }
            override fun onDrawerStateChanged(newState: Int) {}
        })
    }

    private fun setupRecyclerViews() {
        menuAdapter = MenuAdapter(emptyList()) { menuItem ->
            addToCart(menuItem)
        }
        rvMenuList.layoutManager = LinearLayoutManager(this)
        rvMenuList.adapter = menuAdapter

        cartAdapter = CartAdapter(
            cartList = cartList,
            onIncreaseClick = { cartItem ->
                cartItem.quantity++
                updateCartUI()
            },
            onDecreaseClick = { cartItem ->
                if (cartItem.quantity > 1) {
                    cartItem.quantity--
                } else {
                    cartList.remove(cartItem)
                }
                updateCartUI()
            },
            onDeleteClick = { cartItem ->
                cartList.remove(cartItem)
                updateCartUI()
                Toast.makeText(this, "${cartItem.menuItem.name} dihapus dari keranjang", Toast.LENGTH_SHORT).show()
            }
        )
        rvCartList.layoutManager = LinearLayoutManager(this)
        rvCartList.adapter = cartAdapter
    }

    private fun setupNavigationDrawer() {
        navigationView.setNavigationItemSelectedListener { menuItem ->
            drawerLayout.closeDrawer(GravityCompat.START)

            mainContentView.animate()
                .alpha(0.3f)
                .setDuration(150)
                .withEndAction {
                    when (menuItem.itemId) {
                        R.id.nav_makanan -> showCategory("makanan", "Makanan")
                        R.id.nav_minuman -> showCategory("minuman", "Minuman")
                        R.id.nav_manisan -> showCategory("manisan", "Manisan & Penutup")
                        R.id.nav_spesial -> showCategory("spesial", "Menu Spesial Hari Ini")
                        R.id.nav_diskon -> showCategory("diskon", "Diskon Hari Ini")
                        R.id.nav_keranjang -> showCartView()
                    }
                    mainContentView.animate().alpha(1.0f).setDuration(200).start()
                }
                .start()

            true
        }
    }

    private fun setupClickListeners() {
        btnOpenDrawer.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        btnCartHeader.setOnClickListener {
            showCartView()
            navigationView.setCheckedItem(R.id.nav_keranjang)
        }

        btnInboxHeader.setOnClickListener {
            showInboxDialog()
        }

        btnCheckout.setOnClickListener {
            if (userPhoneNumber == null) {
                showLoginDialog(isCancelable = true)
            } else {
                processCheckout()
            }
        }
    }

    // =========================================================================
    // MODUL 1: LOGIN NOMOR TELEPON
    // =========================================================================
    private fun showLoginDialog(isCancelable: Boolean = true) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_login, null)
        val etPhone = dialogView.findViewById<EditText>(R.id.etPhone)
        val tvPhoneError = dialogView.findViewById<TextView>(R.id.tvPhoneError)
        val btnLoginSubmit = dialogView.findViewById<MaterialButton>(R.id.btnLoginSubmit)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(isCancelable)
            .create()

        btnLoginSubmit.setOnClickListener {
            val phoneInput = etPhone.text.toString().trim()
            if (phoneInput.isEmpty()) {
                tvPhoneError.text = "Nomor telepon tidak boleh kosong!"
                tvPhoneError.visibility = View.VISIBLE
            } else if (phoneInput.length < 10) {
                tvPhoneError.text = "Nomor telepon minimal 10 digit!"
                tvPhoneError.visibility = View.VISIBLE
            } else {
                tvPhoneError.visibility = View.GONE
                userPhoneNumber = phoneInput
                updateUserStatusUI()
                Toast.makeText(this, "Login Berhasil! Selamat datang, $userPhoneNumber", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    // =========================================================================
    // MODUL 2: INBOX NOTIFIKASI & VOUCHER SAYA
    // =========================================================================
    private fun showInboxDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_inbox, null)
        val rvVoucherInbox = dialogView.findViewById<RecyclerView>(R.id.rvVoucherInbox)
        val btnCloseInbox = dialogView.findViewById<MaterialButton>(R.id.btnCloseInbox)

        val voucherAdapter = VoucherAdapter(voucherList)
        rvVoucherInbox.layoutManager = LinearLayoutManager(this)
        rvVoucherInbox.adapter = voucherAdapter

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        btnCloseInbox.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    // =========================================================================
    // MODUL 3 & 4: FORMULIR PEMBAYARAN DINAMIS & AUTOMATIC VOUCHER REWARD
    // =========================================================================
    private fun processCheckout() {
        if (cartList.isEmpty()) return

        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_payment, null)

        val spnBranch = dialogView.findViewById<Spinner>(R.id.spnBranch)
        val rgOrderType = dialogView.findViewById<RadioGroup>(R.id.rgOrderType)
        val rbDineIn = dialogView.findViewById<RadioButton>(R.id.rbDineIn)
        val tilTableNumber = dialogView.findViewById<TextInputLayout>(R.id.tilTableNumber)
        val etTableNumber = dialogView.findViewById<EditText>(R.id.etTableNumber)
        val tilAddress = dialogView.findViewById<TextInputLayout>(R.id.tilAddress)
        val etAddress = dialogView.findViewById<EditText>(R.id.etAddress)
        val spnVouchers = dialogView.findViewById<Spinner>(R.id.spnVouchers)

        val tvPaySubtotal = dialogView.findViewById<TextView>(R.id.tvPaySubtotal)
        val tvPayDiscount = dialogView.findViewById<TextView>(R.id.tvPayDiscount)
        val tvPayFinalTotal = dialogView.findViewById<TextView>(R.id.tvPayFinalTotal)
        val btnConfirmPayment = dialogView.findViewById<MaterialButton>(R.id.btnConfirmPayment)

        // 1. Populate Branches Spinner
        val branches = listOf(
            "Warung Fast Food - Cabang Sudirman",
            "Warung Fast Food - Cabang Malioboro",
            "Warung Fast Food - Cabang Setiabudi"
        )
        val branchAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, branches)
        spnBranch.adapter = branchAdapter

        // 2. Dynamic Input Toggle (Dine-In vs Delivery)
        rgOrderType.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rbDineIn) {
                tilTableNumber.visibility = View.VISIBLE
                tilAddress.visibility = View.GONE
            } else if (checkedId == R.id.rbDelivery) {
                tilTableNumber.visibility = View.GONE
                tilAddress.visibility = View.VISIBLE
            }
        }

        // 3. Populate Vouchers Spinner
        val availableVouchers = voucherList.filter { !it.isUsed }
        val voucherOptions = mutableListOf<String>("Tanpa Voucher")
        availableVouchers.forEach { v ->
            voucherOptions.add("${v.title} (-${v.getFormattedDiscount()})")
        }
        val voucherSpinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, voucherOptions)
        spnVouchers.adapter = voucherSpinnerAdapter

        // Calculations
        val subtotal = cartList.sumOf { it.subtotal }
        var selectedVoucher: Voucher? = null
        var currentDiscount = 0.0

        fun updatePaymentTotals() {
            val finalTotal = (subtotal - currentDiscount).coerceAtLeast(0.0)
            tvPaySubtotal.text = formatRupiah(subtotal)
            tvPayDiscount.text = "- ${formatRupiah(currentDiscount)}"
            tvPayFinalTotal.text = formatRupiah(finalTotal)
        }

        updatePaymentTotals()

        spnVouchers.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position > 0 && position - 1 < availableVouchers.size) {
                    selectedVoucher = availableVouchers[position - 1]
                    currentDiscount = selectedVoucher?.discountAmount ?: 0.0
                } else {
                    selectedVoucher = null
                    currentDiscount = 0.0
                }
                updatePaymentTotals()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        btnConfirmPayment.setOnClickListener {
            val selectedBranch = spnBranch.selectedItem.toString()
            val isDineIn = rbDineIn.isChecked

            val orderLocationDetail: String

            if (isDineIn) {
                val tableNum = etTableNumber.text.toString().trim()
                if (tableNum.isEmpty()) {
                    etTableNumber.error = "Masukkan nomor meja/kursi!"
                    return@setOnClickListener
                }
                orderLocationDetail = "Makan di Tempat ($tableNum)"
            } else {
                val address = etAddress.text.toString().trim()
                if (address.isEmpty()) {
                    etAddress.error = "Masukkan alamat rumah lengkap!"
                    return@setOnClickListener
                }
                orderLocationDetail = "Dibawa ke Rumah ($address)"
            }

            // Mark applied voucher as used
            selectedVoucher?.isUsed = true

            val totalItems = cartList.sumOf { it.quantity }
            val finalPaidAmount = (subtotal - currentDiscount).coerceAtLeast(0.0)

            // Reward Voucher Rules: Automatic new voucher if buying >= 2 items
            var earnedReward = false
            if (totalItems >= 2) {
                earnedReward = true
                val newVoucherId = voucherList.size + 1
                val rewardVoucher = Voucher(
                    id = newVoucherId,
                    title = "Voucher Reward Belanja Rp 10.000",
                    discountAmount = 10000.0,
                    isUsed = false
                )
                voucherList.add(0, rewardVoucher) // Add to top of Inbox
            }

            // Clear Cart
            cartList.clear()
            updateCartUI()
            dialog.dismiss()

            // Success Summary Dialog
            val summaryMsg = StringBuilder()
            summaryMsg.append("Status Pesanan: BERHASIL DIBUAT!\n\n")
            summaryMsg.append("Pemesan : $userPhoneNumber\n")
            summaryMsg.append("Outlet : $selectedBranch\n")
            summaryMsg.append("Tipe : $orderLocationDetail\n")
            summaryMsg.append("Total Item : $totalItems item\n")
            summaryMsg.append("Total Pembayaran : ${formatRupiah(finalPaidAmount)}\n")

            if (earnedReward) {
                summaryMsg.append("\n🎉 SELAMAT! Anda mendapatkan Voucher Reward Rp 10.000 karena membeli minimal 2 item! (Cek di Inbox)")
            }

            AlertDialog.Builder(this)
                .setTitle("Pembayaran Sukses")
                .setMessage(summaryMsg.toString())
                .setPositiveButton("Selesai") { d, _ ->
                    d.dismiss()
                    showCategory("makanan", "Makanan")
                }
                .create()
                .show()
        }

        dialog.show()
    }

    private fun showCategory(categoryKey: String, title: String) {
        currentCategory = categoryKey
        tvCategoryTitle.text = title

        rvMenuList.visibility = View.VISIBLE
        layoutCartContainer.visibility = View.GONE

        val filteredList = allMenuItems.filter { it.category == categoryKey }
        menuAdapter.updateData(filteredList)

        val checkId = when (categoryKey) {
            "makanan" -> R.id.nav_makanan
            "minuman" -> R.id.nav_minuman
            "manisan" -> R.id.nav_manisan
            "spesial" -> R.id.nav_spesial
            "diskon" -> R.id.nav_diskon
            else -> R.id.nav_makanan
        }
        navigationView.setCheckedItem(checkId)
    }

    private fun showCartView() {
        tvCategoryTitle.text = "Keranjang Belanja"

        rvMenuList.visibility = View.GONE
        layoutCartContainer.visibility = View.VISIBLE

        updateCartUI()
    }

    private fun addToCart(item: MenuItem) {
        val existingItem = cartList.find { it.menuItem.id == item.id }
        if (existingItem != null) {
            existingItem.quantity++
        } else {
            cartList.add(CartItem(menuItem = item, quantity = 1))
        }

        Toast.makeText(this, "${item.name} (+1) ditambahkan ke keranjang", Toast.LENGTH_SHORT).show()
        updateCartBadge()
    }

    private fun updateCartUI() {
        cartAdapter.updateData(cartList)
        updateCartBadge()

        if (cartList.isEmpty()) {
            layoutEmptyCart.visibility = View.VISIBLE
            rvCartList.visibility = View.GONE
            layoutCartFooter.visibility = View.GONE
        } else {
            layoutEmptyCart.visibility = View.GONE
            rvCartList.visibility = View.VISIBLE
            layoutCartFooter.visibility = View.VISIBLE

            val totalItems = cartList.sumOf { it.quantity }
            val totalPrice = cartList.sumOf { it.subtotal }

            tvTotalItems.text = "Total $totalItems item:"
            tvTotalPrice.text = formatRupiah(totalPrice)
        }
    }

    private fun updateCartBadge() {
        val totalCount = cartList.sumOf { it.quantity }
        if (totalCount > 0) {
            tvCartBadge.visibility = View.VISIBLE
            tvCartBadge.text = totalCount.toString()
        } else {
            tvCartBadge.visibility = View.GONE
        }
    }

    private fun formatRupiah(amount: Double): String {
        val localeID = Locale.Builder().setLanguage("id").setRegion("ID").build()
        val format = NumberFormat.getCurrencyInstance(localeID)
        format.maximumFractionDigits = 0
        return format.format(amount)
    }
}
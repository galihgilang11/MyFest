package com.example.myfest

import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class CheckoutActivity : AppCompatActivity() {

    private var selectedPayment = "transfer"

    private lateinit var concertName: String
    private lateinit var concertTour: String
    private lateinit var concertDate: String
    private lateinit var concertVenue: String
    private lateinit var ticketTier: String
    private var ticketPrice: Int = 0
    private var ticketQty: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

        concertName  = intent.getStringExtra("CONCERT_NAME") ?: ""
        concertTour  = intent.getStringExtra("CONCERT_TOUR") ?: ""
        concertDate  = intent.getStringExtra("CONCERT_DATE") ?: ""
        concertVenue = intent.getStringExtra("CONCERT_VENUE") ?: ""
        ticketTier   = intent.getStringExtra("TICKET_TIER") ?: ""
        ticketPrice  = intent.getIntExtra("TICKET_PRICE", 0)
        ticketQty    = intent.getIntExtra("TICKET_QTY", 1)

        setupHeader()
        setupOrderSummary()
        setupPaymentMethods()
        setupButtons()
    }

    private fun setupHeader() {
        findViewById<TextView>(R.id.btnBack).setOnClickListener { finish() }
    }

    private fun setupOrderSummary() {
        val serviceFee = (ticketPrice * ticketQty * 0.05).toInt()
        val total      = (ticketPrice * ticketQty) + serviceFee

        findViewById<TextView>(R.id.tvCoEvent).text    = concertName
        findViewById<TextView>(R.id.tvCoSub).text      = concertTour
        findViewById<TextView>(R.id.tvCoTier).text     = "$ticketTier × $ticketQty tiket"
        findViewById<TextView>(R.id.tvCoTierPrice).text = formatRupiah(ticketPrice * ticketQty)
        findViewById<TextView>(R.id.tvCoFee).text      = formatRupiah(serviceFee)
        findViewById<TextView>(R.id.tvCoTotal).text    = formatRupiah(total)
    }

    private fun setupPaymentMethods() {
        val methods = listOf(
            Triple(R.id.payTransfer, "transfer", "🏦  Transfer Bank\nBCA, Mandiri, BNI"),
            Triple(R.id.payEwallet, "ewallet", "📱  E-Wallet\nGoPay, OVO, Dana"),
            Triple(R.id.payCard,    "card",     "💳  Kartu Kredit\nVisa, Mastercard"),
            Triple(R.id.payMini,    "minimart", "🏪  Minimarket\nIndomaret, Alfamart")
        )

        methods.forEach { (id, method, _) ->
            findViewById<LinearLayout>(id).setOnClickListener {
                selectedPayment = method
                updatePaymentStyles(methods.map { it.first }, id)
            }
        }

        updatePaymentStyles(methods.map { it.first }, R.id.payTransfer)
    }

    private fun updatePaymentStyles(allIds: List<Int>, selectedId: Int) {
        allIds.forEach { id ->
            val view = findViewById<LinearLayout>(id)
            view.background = GradientDrawable().apply {
                shape        = GradientDrawable.RECTANGLE
                cornerRadius = dpToPx(12).toFloat()
                if (id == selectedId) {
                    setColor(0xFFFAF5EC.toInt())
                    setStroke(dpToPx(2), 0xFF9A7B4F.toInt())
                } else {
                    setColor(0xFFEAE3D8.toInt())
                    setStroke(0, 0x00000000)
                }
            }
        }
    }

    private fun setupButtons() {
        findViewById<Button>(R.id.btnKonfirmasi).setOnClickListener {
            val name  = findViewById<EditText>(R.id.etName).text.toString().trim()
            val email = findViewById<EditText>(R.id.etEmail).text.toString().trim()
            val phone = findViewById<EditText>(R.id.etPhone).text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "Lengkapi semua data pemesan", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val serviceFee = (ticketPrice * ticketQty * 0.05).toInt()
            val total      = (ticketPrice * ticketQty) + serviceFee

            startActivity(Intent(this, PaymentActivity::class.java).apply {
                putExtra("CONCERT_NAME", concertName)
                putExtra("TICKET_TIER", ticketTier)
                putExtra("TICKET_QTY", ticketQty)
                putExtra("TOTAL", total)
                putExtra("PEMESAN_NAME", name)
                putExtra("PAYMENT_METHOD", selectedPayment)
            })
        }
    }

    private fun formatRupiah(amount: Int): String {
        var result = amount.toString()
        var i = result.length - 3
        while (i > 0) { result = result.substring(0, i) + "." + result.substring(i); i -= 3 }
        return "Rp $result"
    }

    private fun dpToPx(dp: Int): Int =
        (dp * resources.displayMetrics.density + 0.5f).toInt()
}
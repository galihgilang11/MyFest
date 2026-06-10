package com.example.myfest

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class SuccessActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_success)

        val concertName   = intent.getStringExtra("CONCERT_NAME") ?: ""
        val ticketTier    = intent.getStringExtra("TICKET_TIER") ?: ""
        val ticketQty     = intent.getIntExtra("TICKET_QTY", 1)
        val total         = intent.getIntExtra("TOTAL", 0)
        val pemesanName   = intent.getStringExtra("PEMESAN_NAME") ?: ""
        val paymentMethod = intent.getStringExtra("PAYMENT_METHOD") ?: ""
        val bookingCode   = "SRT-${(100000..999999).random()}-${(10000..99999).random()}"


        TicketStore.saveTicket(this, Ticket(
            concertName   = concertName,
            ticketTier    = ticketTier,
            ticketQty     = ticketQty,
            total         = total,
            pemesanName   = pemesanName,
            paymentMethod = paymentMethod,
            bookingCode   = bookingCode
        ))



        findViewById<TextView>(R.id.tvSuccessConcert).text = concertName
        findViewById<TextView>(R.id.tvBookingCode).text    = bookingCode
        findViewById<TextView>(R.id.tvSuccessName).text    = pemesanName
        findViewById<TextView>(R.id.tvSuccessTier).text    = ticketTier
        findViewById<TextView>(R.id.tvSuccessQty).text     = "$ticketQty tiket"
        findViewById<TextView>(R.id.tvSuccessTotal).text   = formatRupiah(total)
        findViewById<TextView>(R.id.tvSuccessMethod).text  = paymentMethod

        findViewById<Button>(R.id.btnBackToHome).setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            })
            finish()
        }
    }

    private fun formatRupiah(amount: Int): String {
        var result = amount.toString()
        var i = result.length - 3
        while (i > 0) { result = result.substring(0, i) + "." + result.substring(i); i -= 3 }
        return "Rp $result"
    }
}
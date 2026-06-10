package com.example.myfest

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MyTicketsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_tickets)

        findViewById<TextView>(R.id.btnBack).setOnClickListener { finish() }

        val container = findViewById<LinearLayout>(R.id.containerTickets)
        val tickets   = TicketStore.getTickets(this)

        if (tickets.isEmpty()) {
            container.addView(TextView(this).apply {
                text      = "Belum ada tiket.\nYuk pesan konser!"
                textSize  = 14f
                gravity   = android.view.Gravity.CENTER
                setPadding(0, 80, 0, 0)
                setTextColor(0xFF7A6A58.toInt())
            })
            return
        }

        tickets.forEach { ticket ->
            val card = layoutInflater.inflate(R.layout.item_my_ticket, container, false)

            card.findViewById<TextView>(R.id.tvTicketConcert).text  = ticket.concertName
            card.findViewById<TextView>(R.id.tvTicketCode).text     = ticket.bookingCode
            card.findViewById<TextView>(R.id.tvTicketName).text     = ticket.pemesanName
            card.findViewById<TextView>(R.id.tvTicketTier).text     = ticket.ticketTier
            card.findViewById<TextView>(R.id.tvTicketQty).text      = "${ticket.ticketQty} tiket"
            card.findViewById<TextView>(R.id.tvTicketTotal).text    = formatRupiah(ticket.total)
            card.findViewById<TextView>(R.id.tvTicketMethod).text   = ticket.paymentMethod

            container.addView(card)
        }
    }

    private fun formatRupiah(amount: Int): String {
        var result = amount.toString()
        var i = result.length - 3
        while (i > 0) { result = result.substring(0, i) + "." + result.substring(i); i -= 3 }
        return "Rp $result"
    }
}
package com.example.myfest

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Ticket(
    val concertName: String,
    val ticketTier: String,
    val ticketQty: Int,
    val total: Int,
    val pemesanName: String,
    val paymentMethod: String,
    val bookingCode: String
)

object TicketStore {
    private const val PREF_NAME = "tiketku_prefs"
    private const val KEY_TICKETS = "tickets"

    fun saveTicket(context: Context, ticket: Ticket) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val existing = getTickets(context)
        val arr = JSONArray()
        existing.forEach { arr.put(ticketToJson(it)) }
        arr.put(ticketToJson(ticket))
        prefs.edit().putString(KEY_TICKETS, arr.toString()).apply()
    }

    fun getTickets(context: Context): List<Ticket> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_TICKETS, "[]") ?: "[]"
        val arr = JSONArray(json)
        val list = mutableListOf<Ticket>()
        for (i in 0 until arr.length()) {
            list.add(jsonToTicket(arr.getJSONObject(i)))
        }
        return list.reversed()
    }

    private fun ticketToJson(ticket: Ticket): JSONObject {
        return JSONObject().apply {
            put("concertName",   ticket.concertName)
            put("ticketTier",    ticket.ticketTier)
            put("ticketQty",     ticket.ticketQty)
            put("total",         ticket.total)
            put("pemesanName",   ticket.pemesanName)
            put("paymentMethod", ticket.paymentMethod)
            put("bookingCode",   ticket.bookingCode)
        }
    }

    private fun jsonToTicket(obj: JSONObject): Ticket {
        return Ticket(
            concertName   = obj.getString("concertName"),
            ticketTier    = obj.getString("ticketTier"),
            ticketQty     = obj.getInt("ticketQty"),
            total         = obj.getInt("total"),
            pemesanName   = obj.getString("pemesanName"),
            paymentMethod = obj.getString("paymentMethod"),
            bookingCode   = obj.getString("bookingCode")
        )
    }
}
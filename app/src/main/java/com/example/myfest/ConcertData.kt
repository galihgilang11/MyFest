package com.example.myfest

data class TicketCategory(
    val tier: String,
    val price: Int,
    val availableSeats: Int
)

data class Konser(
    val nama: String,
    val tour: String,
    val genre: String,
    val tanggal: String,
    val venue: String,
    val jam: String,
    val harga: String,
    val emoji: String,
    val status: String = "on_sale", // "on_sale" atau "coming_soon"
    val categories: List<TicketCategory> = emptyList()
)

object ConcertData {
    val list = listOf(
        Konser("Coldplay", "Music of the Spheres World Tour", "Pop", "15 Jun 2026", "GBK, Jakarta", "19:00 WIB", "Rp950.000", "🎵", "on_sale",
            listOf(TicketCategory("VIP", 3500000, 120), TicketCategory("Gold", 1800000, 650), TicketCategory("Silver", 950000, 1680))),
        Konser("BLACKPINK", "Born Pink World Tour", "K-Pop", "20 Jul 2026", "ICE BSD, Tangerang", "18:00 WIB", "Rp800.000", "🎤", "on_sale",
            listOf(TicketCategory("VVIP", 4500000, 80), TicketCategory("VIP", 2500000, 300), TicketCategory("Festival", 800000, 2820))),
        Konser("Dewa 19", "Pesta Rakyat", "Rock", "05 Agu 2026", "Gelora Bung Tomo, Surabaya", "20:00 WIB", "Rp350.000", "🎸", "on_sale",
            listOf(TicketCategory("VIP", 1200000, 200), TicketCategory("Tribun", 550000, 2000), TicketCategory("Festival", 350000, 2800))),
        Konser("Raisa", "Serenade Live in Concert", "Pop", "12 Agu 2026", "Balai Sarbini, Jakarta", "19:30 WIB", "Rp450.000", "🎹", "on_sale",
            listOf(TicketCategory("Platinum", 1500000, 100), TicketCategory("Gold", 850000, 300), TicketCategory("Silver", 450000, 400))),
        Konser("Reality Club", "Intimate Sessions", "Indie", "30 Agu 2026", "Rooftop Senayan, Jakarta", "20:00 WIB", "Rp250.000", "🎶", "on_sale",
            listOf(TicketCategory("Early Bird", 250000, 100), TicketCategory("Regular", 350000, 250))),
        Konser("Tompi", "Jazz & Wine Night", "Jazz", "07 Sep 2026", "Hotel Mulia, Jakarta", "19:00 WIB", "Rp600.000", "🎺", "on_sale",
            listOf(TicketCategory("Table A", 2000000, 60), TicketCategory("Table B", 1200000, 120), TicketCategory("Standing", 600000, 420))),

        // Coming Soon
        Konser("Billie Eilish", "Hit Me Hard and Soft Tour", "Pop", "15 Des 2026", "GBK, Jakarta", "19:00 WIB", "TBA", "🎧", "coming_soon"),
        Konser("Bruno Mars", "Late Night Feelings Tour", "Pop", "20 Jan 2027", "Gelora Bung Tomo, Surabaya", "20:00 WIB", "TBA", "🎹", "coming_soon"),
        Konser("NewJeans", "Bunnies World Tour", "K-Pop", "14 Feb 2027", "ICE BSD, Jakarta", "18:00 WIB", "TBA", "🐰", "coming_soon")
    )

    val onSale get()     = list.filter { it.status == "on_sale" }
    val comingSoon get() = list.filter { it.status == "coming_soon" }
}
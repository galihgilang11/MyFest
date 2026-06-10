package com.example.myfest

import android.os.Bundle
import android.os.CountDownTimer
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PaymentActivity : AppCompatActivity() {

    private lateinit var concertName: String
    private lateinit var ticketTier: String
    private lateinit var paymentMethod: String
    private lateinit var pemesanName: String
    private var ticketQty: Int = 1
    private var total: Int = 0

    private var countDownTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment)

        concertName   = intent.getStringExtra("CONCERT_NAME") ?: ""
        ticketTier    = intent.getStringExtra("TICKET_TIER") ?: ""
        ticketQty     = intent.getIntExtra("TICKET_QTY", 1)
        total         = intent.getIntExtra("TOTAL", 0)
        pemesanName   = intent.getStringExtra("PEMESAN_NAME") ?: ""
        paymentMethod = intent.getStringExtra("PAYMENT_METHOD") ?: "transfer"

        setupHeader()
        setupMethodContent()
        startTimer()
        setupContent()
    }

    private fun setupHeader() {
        findViewById<TextView>(R.id.btnBack).setOnClickListener { finish() }
    }

    private fun setupMethodContent() {
        val tvMethodDetail = findViewById<TextView>(R.id.tvMethodDetail)
        val totalStr = formatRupiah(total)

        tvMethodDetail.text = when (paymentMethod) {
            "transfer" ->
                "🏦 Transfer ke Rekening BCA\n\n" +
                        "No. Rekening: 1234567890\n" +
                        "A/N: PT Sorotan Tiket Indonesia\n\n" +
                        "Langkah-langkah:\n" +
                        "1. Buka BCA Mobile atau m-Banking\n" +
                        "2. Pilih Transfer → ke Rekening BCA\n" +
                        "3. Masukkan no. rek 1234567890\n" +
                        "4. Masukkan nominal $totalStr (harus tepat)\n" +
                        "5. Konfirmasi dan simpan bukti transfer\n" +
                        "6. Klik tombol Saya Sudah Bayar"

            "ewallet" ->
                "📱 Pembayaran GoPay\n\n" +
                        "Transfer GoPay ke nomor:\n" +
                        "0812-3456-7890\n\n" +
                        "Atau scan QRIS di bawah ini:\n" +
                        "▦▦▦▦▦▦▦▦\n\n" +
                        "Langkah-langkah:\n" +
                        "1. Buka aplikasi Gojek → GoPay\n" +
                        "2. Pilih Transfer atau Scan QRIS\n" +
                        "3. Masukkan nominal $totalStr\n" +
                        "4. Konfirmasi pembayaran\n" +
                        "5. Klik tombol Saya Sudah Bayar"

            "card" ->
                "💳 Kartu Kredit / Debit\n\n" +
                        "Visa, Mastercard, JCB\n\n" +
                        "Total tagihan: $totalStr\n\n" +
                        "Langkah-langkah:\n" +
                        "1. Siapkan kartu kredit/debit kamu\n" +
                        "2. Masukkan nomor kartu (16 digit)\n" +
                        "3. Masukkan tanggal expired (MM/YY)\n" +
                        "4. Masukkan CVV (3 digit di belakang kartu)\n" +
                        "5. Klik tombol Saya Sudah Bayar"

            "minimart" ->
                "🏪 Bayar di Minimarket\n\n" +
                        "Indomaret & Alfamart seluruh Indonesia\n\n" +
                        "Kode Pembayaran:\n" +
                        "INDOM-${(100000..999999).random()}\n\n" +
                        "Langkah-langkah:\n" +
                        "1. Kunjungi kasir Indomaret atau Alfamart\n" +
                        "2. Informasikan ingin bayar tagihan Sorotan\n" +
                        "3. Berikan kode pembayaran di atas ke kasir\n" +
                        "4. Bayar nominal $totalStr\n" +
                        "5. Simpan struk sebagai bukti pembayaran"

            else -> "—"
        }
    }

    private fun getMethodTitle(): String = when (paymentMethod) {
        "transfer" -> "Transfer Bank (BCA)"
        "ewallet"  -> "GoPay"
        "card"     -> "Kartu Kredit"
        "minimart" -> "Minimarket"
        else       -> "Pembayaran"
    }

    private fun startTimer() {
        val tvTimer = findViewById<TextView>(R.id.tvTimer)
        countDownTimer = object : CountDownTimer(15 * 60 * 1000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = millisUntilFinished / 60000
                val seconds = (millisUntilFinished % 60000) / 1000
                tvTimer.text = "$minutes:${String.format("%02d", seconds)}"
            }
            override fun onFinish() {
                tvTimer.text = "0:00"
                Toast.makeText(this@PaymentActivity, "Waktu pembayaran habis", Toast.LENGTH_LONG).show()
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }

    private fun formatRupiah(amount: Int): String {
        var result = amount.toString()
        var i = result.length - 3
        while (i > 0) { result = result.substring(0, i) + "." + result.substring(i); i -= 3 }
        return "Rp $result"
    }
    private fun setupContent() {
        findViewById<TextView>(R.id.tvPaymentTitle).text  = getMethodTitle()
        findViewById<TextView>(R.id.tvPaymentAmount).text = formatRupiah(total)
        findViewById<TextView>(R.id.tvConcertName).text   = concertName
        findViewById<TextView>(R.id.tvTierQty).text       = "$ticketTier × $ticketQty tiket"
        findViewById<TextView>(R.id.tvPemesanName).text   = pemesanName

        findViewById<Button>(R.id.btnSudahBayar).setOnClickListener {
            countDownTimer?.cancel()

            val database = FirebaseDatabase.getInstance("https://tiketku-fd169-default-rtdb.asia-southeast1.firebasedatabase.app")
            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"
            val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

            val pesanan = mapOf(
                "concertName"     to concertName,
                "ticketTier"      to ticketTier,
                "ticketQty"       to ticketQty,
                "total"           to total,
                "pemesanName"     to pemesanName,
                "paymentMethod"   to getMethodTitle(),
                "timestamp"       to timestamp
            )

            database.getReference("pesanan").child(uid).push().setValue(pesanan)
                .addOnSuccessListener {
                    startActivity(
                        android.content.Intent(this, SuccessActivity::class.java).apply {
                            putExtra("CONCERT_NAME", concertName)
                            putExtra("TICKET_TIER", ticketTier)
                            putExtra("TICKET_QTY", ticketQty)
                            putExtra("TOTAL", total)
                            putExtra("PEMESAN_NAME", pemesanName)
                            putExtra("PAYMENT_METHOD", getMethodTitle())
                        }
                    )
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Gagal menyimpan pesanan: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }


    }
}
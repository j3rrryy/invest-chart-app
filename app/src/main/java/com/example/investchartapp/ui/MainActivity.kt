package com.example.investchartapp.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.investchartapp.R
import com.example.investchartapp.auth.LoginActivity
import com.example.investchartapp.chart.IchimokuChartRenderer
import com.example.investchartapp.network.InvestApiBuilder
import com.example.investchartapp.repository.CandleRepository
import com.github.mikephil.charting.charts.CombinedChart
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import ru.tinkoff.piapi.contract.v1.CandleInterval

class MainActivity : AppCompatActivity(), CandleRepository.Callback {

    private lateinit var repo: CandleRepository
    private lateinit var chart: CombinedChart

    private val tickers = listOf("SBER", "IBM", "APPLE")
    private val figiMap = mapOf(
        "SBER" to "BBG004730N88",
        "IBM" to "BBG000BLNNH6",
        "APPLE" to "BBG000B9XRY4"
    )

    private val intervals = listOf("1H", "4H", "1D", "1M")
    private val intMap = mapOf(
        "1H" to CandleInterval.CANDLE_INTERVAL_HOUR,
        "4H" to CandleInterval.CANDLE_INTERVAL_4_HOUR,
        "1D" to CandleInterval.CANDLE_INTERVAL_DAY,
        "1M" to CandleInterval.CANDLE_INTERVAL_MONTH
    )

    private lateinit var spFigi: Spinner
    private lateinit var spInt: Spinner
    private lateinit var tvResult: TextView

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val api = InvestApiBuilder.fromConfig().build()
        FirebaseApp.initializeApp(this)
        val db = FirebaseDatabase.getInstance()
        val auth = FirebaseAuth.getInstance()
        repo = CandleRepository(api, db, auth)

        auth.currentUser ?: run {
            startActivity(Intent(this, LoginActivity::class.java)); finish(); return
        }

        findViewById<Button>(R.id.sign_out).setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java)); finish()
        }

        chart = findViewById(R.id.chart)
        tvResult = findViewById(R.id.result)

        setupSpinners()

        findViewById<Button>(R.id.get).setOnClickListener {
            performRequest()
        }

        db.reference.child("users").child(auth.currentUser!!.uid)
            .child("lastRequest").get().addOnSuccessListener { snapshot ->
                val figi =
                    snapshot.child("figi").getValue(String::class.java)
                        ?: return@addOnSuccessListener
                val intervalStr =
                    snapshot.child("interval").getValue(String::class.java)
                        ?: return@addOnSuccessListener

                val interval = CandleInterval.valueOf(intervalStr)
                repo.load(figi, interval, false, this)
                selectSpinnerValues(figi, interval)
            }
    }

    private fun setupSpinners() {
        spFigi = findViewById<Spinner>(R.id.figi_spinner).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item, tickers
            )
        }
        spInt = findViewById<Spinner>(R.id.interval_spinner).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item, intervals
            )
        }
    }

    @SuppressLint("SetTextI18n")
    private fun performRequest() {
        val ticker = spFigi.selectedItem.toString()
        val figi = figiMap[ticker]!!
        val intName = spInt.selectedItem.toString()
        val interval = intMap[intName]!!

        tvResult.text = "Loading $intName for $ticker ..."
        repo.load(figi, interval, true, this)
    }

    private fun selectSpinnerValues(figi: String, interval: CandleInterval) {
        val selectedTicker = figiMap.entries.find { it.value == figi }?.key
        val tickerPosition = tickers.indexOf(selectedTicker)
        if (tickerPosition >= 0) {
            spFigi.setSelection(tickerPosition)
        }

        val selectedInterval = intMap.entries.find { it.value == interval }?.key
        val intervalPosition = intervals.indexOf(selectedInterval)
        if (intervalPosition >= 0) {
            spInt.setSelection(intervalPosition)
        }
    }

    @SuppressLint("SetTextI18n")
    override fun onReady(list: List<com.example.investchartapp.model.Candle>) {
        IchimokuChartRenderer.render(chart, list)
        tvResult.text = "Loaded successfully ✅"
    }
}

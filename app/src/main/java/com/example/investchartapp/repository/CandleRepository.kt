package com.example.investchartapp.repository

import android.util.Log
import com.example.investchartapp.model.Candle
import com.example.investchartapp.model.Request
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.GenericTypeIndicator
import ru.tinkoff.piapi.contract.v1.CandleInterval
import ru.tinkoff.piapi.core.InvestApi
import java.time.Instant

class CandleRepository(
    private val api: InvestApi,
    private val db: FirebaseDatabase,
    private val auth: FirebaseAuth
) {
    interface Callback {
        fun onReady(list: List<Candle>)
    }

    fun load(figi: String, interval: CandleInterval, save: Boolean = true, cb: Callback) {
        val ref = db.reference.child(figi).child(interval.toString())

        ref.get().addOnSuccessListener { snap ->
            val cache = snap.value as? Map<*, *>
            val now = Instant.now().epochSecond
            val ttlSeconds = 60 * 60
            val ts = (cache?.get("timestamp") as? Number)?.toLong() ?: 0L
            val typeIndicator = object : GenericTypeIndicator<List<Candle>>() {}
            val cachedList = snap.child("data").getValue(typeIndicator)

            if (cachedList != null && (now - ts) <= ttlSeconds) {
                cb.onReady(cachedList)
            } else {
                val fresh = getFromApi(figi, interval)
                ref.setValue(mapOf("timestamp" to now, "data" to fresh))
                cb.onReady(fresh)
            }
        }

        if (save) {
            val uRef = db.reference.child("users").child(auth.currentUser!!.uid)
            val now = Instant.now()
            uRef.child("lastRequest").setValue(Request(figi, interval))
            uRef.child("history").child(now.toEpochMilli().toString())
                .setValue(Request(figi, interval))
        }
    }

    private fun getFromApi(figi: String, interval: CandleInterval): List<Candle> {
        val list = api.marketDataService.getCandlesSync(
            figi, Instant.now().minusSeconds(60 * 60 * 24 * 30), Instant.now(), interval
        ).map { Candle(it) }

        Log.d("CandleRepository", "api returned ${list.size} candles for $figi")
        return list
    }
}

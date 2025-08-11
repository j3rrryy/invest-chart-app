package com.example.investchartapp.indicator

import com.example.investchartapp.model.Candle
import com.github.mikephil.charting.data.Entry
import kotlin.math.max

object IchimokuCalculator {

    data class Result(
        val tenkan: List<Double>,
        val kijun: List<Double>,
        val senkouA: List<Double>,
        val senkouB: List<Double>,
        val chikou: List<Double>,
        val buy: List<Entry>,
        val sell: List<Entry>
    )

    fun calculate(candles: List<Candle>): Result {
        val tenkan = line(candles, 9)
        val kijun = line(candles, 26)

        val senkouA = (tenkan zip kijun).map { (t, k) -> (t + k) / 2 }.shiftFwd(26)
        val senkouB = line(candles, 52).shiftFwd(26)
        val chikou = candles.map { it.close }.shiftBack(26)

        val (buy, sell) = signals(tenkan, kijun, candles)
        return Result(tenkan, kijun, senkouA, senkouB, chikou, buy, sell)
    }

    private fun line(c: List<Candle>, p: Int): List<Double> =
        c.indices.map { i ->
            val start = max(0, i - p + 1)
            val slice = c.subList(start, i + 1)
            (slice.maxOf { it.high } + slice.minOf { it.low }) / 2.0
        }

    private fun signals(
        tenkan: List<Double>,
        kijun: List<Double>,
        candles: List<Candle>
    ): Pair<List<Entry>, List<Entry>> {
        val buy = mutableListOf<Entry>()
        val sell = mutableListOf<Entry>()

        for (i in 1 until tenkan.size) {
            val up = tenkan[i] > kijun[i] && tenkan[i - 1] <= kijun[i - 1]
            val down = tenkan[i] < kijun[i] && tenkan[i - 1] >= kijun[i - 1]
            if (up) buy.add(Entry(i.toFloat(), candles[i].low.toFloat()))
            if (down) sell.add(Entry(i.toFloat(), candles[i].high.toFloat()))
        }
        return buy to sell
    }

    private fun <T> List<T>.shiftFwd(n: Int): List<T> =
        if (size <= n) emptyList() else dropLast(n) + List(n) { last() }

    private fun <T> List<T>.shiftBack(n: Int): List<T> =
        List(n) { first() } + dropLast(n)
}

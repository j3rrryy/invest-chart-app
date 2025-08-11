package com.example.investchartapp.chart

import android.graphics.Color
import android.graphics.Paint
import com.example.investchartapp.indicator.IchimokuCalculator
import com.example.investchartapp.model.Candle
import com.github.mikephil.charting.charts.CombinedChart
import com.github.mikephil.charting.data.CandleData
import com.github.mikephil.charting.data.CandleDataSet
import com.github.mikephil.charting.data.CandleEntry
import com.github.mikephil.charting.data.CombinedData
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.data.ScatterData
import com.github.mikephil.charting.data.ScatterDataSet
import com.github.mikephil.charting.formatter.IFillFormatter
import com.github.mikephil.charting.renderer.scatter.CircleShapeRenderer

object IchimokuChartRenderer {

    fun render(chart: CombinedChart, candles: List<Candle>) {
        val data = IchimokuCalculator.calculate(candles)
        chart.initDefault()

        val candleSet = CandleDataSet(
            candles.mapIndexed { i, c ->
                CandleEntry(
                    i.toFloat(),
                    c.high.toFloat(), c.low.toFloat(),
                    c.open.toFloat(), c.close.toFloat()
                )
            }, "Candles"
        ).apply {
            setColors(Color.BLACK, Color.GRAY, Color.BLACK, Color.GRAY)
            shadowColor = Color.DKGRAY
            shadowWidth = 0.8f
            decreasingColor = Color.RED
            increasingColor = Color.rgb(122, 242, 84)
            decreasingPaintStyle = Paint.Style.FILL
            increasingPaintStyle = Paint.Style.FILL
            neutralColor = Color.BLUE
        }

        fun line(vals: List<Double>, lbl: String, col: Int) = LineDataSet(
            vals.mapIndexedNotNull { i, v ->
                if (v.isNaN()) null else Entry(i.toFloat(), v.toFloat())
            }, lbl
        ).apply {
            setColor(col); lineWidth = 1.5f
            setDrawCircles(false); setDrawValues(false)
        }

        val lsTenkan = line(data.tenkan, "Tenkan-sen", Color.RED)
        val lsKijun = line(data.kijun, "Kijun-sen", Color.BLUE)
        val lsSA = line(data.senkouA, "Senkou A", Color.YELLOW)
        val lsSB = line(data.senkouB, "Senkou B", Color.MAGENTA)
        val lsChikou = line(data.chikou, "Chikou", Color.GREEN)

        val kumo = LineDataSet(
            data.senkouA.zip(data.senkouB).mapIndexed { i, (a, b) ->
                Entry(i.toFloat(), a.toFloat(), b.toFloat())
            }, "Kumo"
        ).apply {
            setDrawCircles(false); setDrawValues(false); setDrawFilled(true)
            fillColor = Color.argb(50, 0, 100, 80)
            mode = LineDataSet.Mode.LINEAR
            lineWidth = 0f
            fillFormatter = IFillFormatter { ds, _ -> ds.getEntryForIndex(ds.entryCount - 1).y }
        }

        fun scatter(es: List<Entry>, lbl: String, col: Int) = ScatterDataSet(es, lbl).apply {
            setColors(col); scatterShapeSize = 12f; shapeRenderer = CircleShapeRenderer()
        }

        chart.data = CombinedData().apply {
            setData(CandleData(candleSet))
            setData(LineData(lsTenkan, lsKijun, lsSA, lsSB, lsChikou, kumo))
            setData(
                ScatterData(
                    scatter(data.buy, "Buy", Color.GREEN),
                    scatter(data.sell, "Sell", Color.RED)
                )
            )
        }
        chart.invalidate()
    }
}

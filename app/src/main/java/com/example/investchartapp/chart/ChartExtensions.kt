package com.example.investchartapp.chart

import com.github.mikephil.charting.charts.CombinedChart
import com.github.mikephil.charting.components.XAxis

fun CombinedChart.initDefault() {
    description.isEnabled = false
    setTouchEnabled(true)
    isDragEnabled = true
    setScaleEnabled(true)
    setPinchZoom(true)

    xAxis.apply {
        position = XAxis.XAxisPosition.BOTTOM
        granularity = 1f
        labelCount = 6
    }
    axisRight.isEnabled = false
    legend.isEnabled = true
}

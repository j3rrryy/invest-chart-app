package com.example.investchartapp.model

import ru.tinkoff.piapi.contract.v1.HistoricCandle
import ru.tinkoff.piapi.core.utils.MapperUtils.quotationToBigDecimal

data class Candle(
    val open: Double = 0.0,
    val close: Double = 0.0,
    val low: Double = 0.0,
    val high: Double = 0.0,
    val volume: Long = 0L,
    val time: Long = 0L
) {
    constructor(hc: HistoricCandle) : this(
        quotationToBigDecimal(hc.open).toDouble(),
        quotationToBigDecimal(hc.close).toDouble(),
        quotationToBigDecimal(hc.low).toDouble(),
        quotationToBigDecimal(hc.high).toDouble(),
        hc.volume,
        hc.time.seconds
    )
}

package com.example.investchartapp.model

import ru.tinkoff.piapi.contract.v1.CandleInterval

data class Request(
    val figi: String = "",
    val interval: CandleInterval = CandleInterval.CANDLE_INTERVAL_DAY
)

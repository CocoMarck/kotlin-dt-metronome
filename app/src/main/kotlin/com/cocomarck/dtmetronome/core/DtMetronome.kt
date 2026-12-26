package com.cocomarck.dtmetronome.core


data class MetronomeSignals(
    val countDt: Double,
    val beat: Int,
    val changedBeat: Boolean,
    val resetBar: Boolean,

    // Tipo de pulso
    val isFirstBeat: Boolean,
    val isLastBeat: Boolean,
    val isAnotherBeat: Boolean,

    // Primer detección de cambio de pulso
    val firstStepOfBeat: Boolean,

    // Para prediccion
    val nearEndOfBar: Boolean,
    val stepBeforeTheBar: Boolean,
)

class DtMetronome() {
    // Metronomo Sin limite, ese lo asigna otra cosa. Constantes probablemente.
    // Como no valida, si se ponen datos feos, sucede crash feo (y esta muy bien).
    // Se cuentan los beats desde `1`.

    // Valores establecidos
    var bpm: Int = 120
    var beats: Int = 4

    // Privados beats
    private var currentBeat: Int = 1

    // Privadas DT
    private var countDtBeat: Double = 0.0

    // Propiedades
    val beatInterval: Double
        get() = 60.0 / bpm.toDouble()

    val beatsInterval: Double
        get() = beatInterval * beats.toDouble()

    // Helpers config
    fun secondsToBars(seconds: Double): Double {
        return seconds / beatsInterval }

    fun barsToSeconds(bars: Double): Double {
        return bars*beatsInterval }

    // Reset cosas
    fun _resetBeatCount() {
        currentBeat = 1
        countDtBeat = 0.0
    }
    fun resetCounts() {
        _resetBeatCount()
    }

    // Para el loop
    fun updateCurrentBeat(dt: Double): MetronomeSignals {
        // Cambiar beat
        var changeBeat: Boolean = countDtBeat >= beatInterval
        if (changeBeat) {
            countDtBeat = 0.0
            currentBeat += 1
        }

        var firstStep: Boolean = countDtBeat == 0.0

        // Delta time analizado
        var realCountDtBeat: Double = countDtBeat

        // Compas
        var resetBar: Boolean = currentBeat == beats+1
        if (resetBar) { _resetBeatCount() }

        // En que tempo va
        var isFirst: Boolean = false
        var isLast: Boolean = false
        var isAnother: Boolean = false
        if (firstStep) {
            isFirst = currentBeat == 1
            isLast = currentBeat == beats
            isAnother = isFirst == true || isLast == true }

        // Un paso antes de la barra
        var stepBeforeTheBar: Boolean = false
        var nearEndOfBar: Boolean = false
        if (isLast){
            stepBeforeTheBar = (realCountDtBeat >= beatInterval-dt)
            // Un 95% antes de que acabe la barra
            nearEndOfBar = (realCountDtBeat >= beatInterval*0.95) }

        // Sumar dt
        countDtBeat += dt

        // Retornar data class de signals.
        return MetronomeSignals(
            countDt=countDtBeat, beat=currentBeat, changedBeat=changeBeat, resetBar=resetBar,
            isFirstBeat=isFirst, isLastBeat=isLast, isAnotherBeat=isAnother,
            firstStepOfBeat=firstStep, nearEndOfBar=nearEndOfBar,
            stepBeforeTheBar=stepBeforeTheBar )
    }

    fun debug(signals: MetronomeSignals) {
        // Creo que es mejor hacer una clase tipo `MetronomeDebug` usando logger y eso.
        var beatType: String = "First beat"
        if (signals.isLastBeat) {
            beatType = "Fast beat" }
        if (signals.isAnotherBeat) {
            beatType = "Another beat" }
        if (signals.firstStepOfBeat) {
            println("$beatType: ${signals.beat}/${beats}") }
        if (signals.resetBar) {
            println("Reset bar | Seconds ${beatsInterval}") }

        var predictibleType: String = "Step before the bar"
        if (signals.nearEndOfBar){
            predictibleType = "Near end of bar" }
        if (signals.nearEndOfBar || signals.stepBeforeTheBar) {
            println("$predictibleType | Count d ${signals.countDt}") }
    }

    fun update(dt: Double): MetronomeSignals {
        val signals: MetronomeSignals = updateCurrentBeat(dt)
        debug(signals)
        return signals
    }

}
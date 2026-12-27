package com.cocomarck.dtmetronome

import android.app.Activity
import android.os.Bundle
import android.widget.TextView
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.EditText
import android.widget.ImageView
import android.graphics.drawable.shapes.Shape
import android.text.TextWatcher
import android.text.Editable
import android.media.ToneGenerator
import android.media.AudioManager


// core
import com.cocomarck.dtmetronome.core.DtMetronome
import com.cocomarck.dtmetronome.core.DtLoop
import com.cocomarck.dtmetronome.core.MetronomeSignals
import java.io.LineNumberReader


// Constantes para evitar crash, o funcionamiento raro.
const val BEATS_MIN: Int = 2
const val BEATS_MAX: Int = 16
const val BPM_MIN: Int = 30
const val BPM_MAX: Int = 500
const val FPS_MIN: Int = 30
const val FPS_MAX: Int = 100

class MainActivity: Activity() {

    private lateinit var toneGen: ToneGenerator

    // core
    private lateinit var dtMetronome: DtMetronome
    private lateinit var dtLoop: DtLoop

    // cache
    private var beatsButtons: MutableList<ImageButton> = mutableListOf()

    // Propiedades
    private val editBeats: EditText get() = findViewById<EditText>(R.id.editBeats)
    private val editBpm: EditText get() = findViewById<EditText>(R.id.editBpm)
    private val editFps: EditText get() = findViewById<EditText>(R.id.editFps)
    private val beatsHorizontalLayout: LinearLayout
        get() = findViewById<LinearLayout>(R.id.beatsHorizontalLayout)

    // Funciones
    private fun buildBeatsButtons() {
        val margin = (8 * resources.displayMetrics.density).toInt() // 8dp
        for (i: Int in 1..dtMetronome.beats){
            val button = ImageButton(this)
            button.apply{
                setImageResource( R.drawable.button_off )
                background = null
                scaleType = ImageView.ScaleType.FIT_CENTER
                adjustViewBounds = true
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.MATCH_PARENT, 1f).apply{
                    setMargins(margin,margin,margin,margin)}
            }
            beatsButtons.add( button ) }
    }
    private fun removeBeatsButtons(){
        // Dependencias:
        // Que esten contenidos los items en el layout.
        // Que este agregado el recurso en onCreate
        for (i: ImageButton in beatsButtons){
            beatsHorizontalLayout.removeView(i) }
    }
    private fun updateBeatsButtons(){
        for (i: ImageButton in beatsButtons){
            beatsHorizontalLayout.addView(i) }
    }

    fun update(dt: Double) {
        if (!dtLoop.loop) { return } // Si no hay loop, mejor no hacer nada.

        // Dependencias: `beatButtons` existentes.
        val signals: MetronomeSignals = dtMetronome.update(dt)

        // Cambiar color (Esto podria ser una func).
        if (signals.firstStepOfBeat && (beatsButtons.size == dtMetronome.beats)) {
            for (i: Int in 1..beatsButtons.size) {
                // Necesario que los resource de botones sean del mismo size xy.
                val button: ImageButton = beatsButtons[i-1]
                if (i == signals.beat) {
                    button.setImageResource(R.drawable.button_on) }
                else {
                    button.setImageResource(R.drawable.button_off) } }
        }
        // Sonido
        if (signals.firstStepOfBeat) {
            var soundId: Int = ToneGenerator.TONE_DTMF_1
            if (signals.isFirstBeat) { soundId = ToneGenerator.TONE_DTMF_D }
            toneGen.startTone(soundId, 50)
        }
    }

    fun setFps(fps: Int) {
        val newFps = fps.coerceIn(FPS_MIN, FPS_MAX)
        if (newFps != dtLoop.fps) {
            dtLoop.fps = newFps // Asumo que jala no e hecho debug.
            dtMetronome.resetCounts() }
    }
    fun setBpm(bpm: Int) {
        val newBpm = bpm.coerceIn(BPM_MIN, BPM_MAX)
        if (newBpm != dtMetronome.bpm) {
            dtMetronome.bpm = newBpm
            dtMetronome.resetCounts() }
    }
    fun setBeats(beats: Int) {
        val newBeats = beats.coerceIn(BEATS_MIN, BEATS_MAX)
        if (newBeats != dtMetronome.beats) {
            dtMetronome.beats = newBeats
            dtMetronome.resetCounts()
            // V Esto podria ser un metodo.
            removeBeatsButtons()
            beatsButtons.clear()
            buildBeatsButtons()
            updateBeatsButtons()}
    }

    private fun initCore() {
        // Metronome work Esto se podria asignar segun una `.conf/json/db`
        dtMetronome = DtMetronome().apply {
            bpm=120
            beats=4
        }
        dtLoop = DtLoop(
            initFps = FPS_MAX, onUpdate = { dt -> runOnUiThread { update(dt) } }
        )

        // Audio work
        toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 100)

        // Inicializar loop en otro hilo
        Thread { dtLoop.run() }.start()
    }
    private fun initUi() {
        // Visual beats
        buildBeatsButtons()
        updateBeatsButtons()

        // Widget init values
        editBeats.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val value = s?.toString()?.toIntOrNull()
                if (value != null) { setBeats(value) }
            }
        })
        editBeats.setOnFocusChangeListener( {_, hasFocus ->
            if (!hasFocus) { editBeats.setText(dtMetronome.beats.toString()) }
        })

        editBpm.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val value = s?.toString()?.toIntOrNull()
                if (value != null) { setBpm(value) }
            }
        })
        editBpm.setOnFocusChangeListener( {_, hasFocus ->
            if (!hasFocus) { editBpm.setText(dtMetronome.bpm.toString()) }
        })
        editFps.addTextChangedListener(object: TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val value = s?.toString()?.toIntOrNull()
                if (value != null) { setFps(value) }
            }
        })
        editFps.setOnFocusChangeListener( {_, hasFocus ->
            if (!hasFocus) { editFps.setText(dtLoop.fps.toString()) }
        })
    }
    private fun syncUiWithModel() {
        editBeats.setText(dtMetronome.beats.toString())
        editFps.setText(dtLoop.fps.toString())
        editBpm.setText(dtMetronome.bpm.toString())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        initCore() // Dependencia de todo lo demas.
        initUi()
        syncUiWithModel()
    }

    override fun onDestroy() {
        dtLoop.loop = false // Necesario para que no se duplique.
        toneGen.release()
        super.onDestroy()
    }
}
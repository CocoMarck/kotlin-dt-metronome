package com.cocomarck.dtmetronome

import android.app.Activity
import android.os.Bundle
import android.widget.TextView
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.EditText
import android.graphics.drawable.shapes.Shape
import android.text.TextWatcher
import android.text.Editable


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

    private var dtMetronome: DtMetronome = DtMetronome()
    private lateinit var dtLoop: DtLoop
    private var beatsButtons: MutableList<ImageButton> = mutableListOf()
    private lateinit var textView: TextView

    // Propiedades
    private val editBeats: EditText get() = findViewById<EditText>(R.id.editBeats)
    private val editBpm: EditText get() = findViewById<EditText>(R.id.editBpm)
    private val editFps: EditText get() = findViewById<EditText>(R.id.editFps)
    private val beatsHorizontalLayout: LinearLayout
        get() = findViewById<LinearLayout>(R.id.beatsHorizontalLayout)

    // Funciones
    private fun buildBeatsButtons() {
        for (i: Int in 1..dtMetronome.beats){
            val button = ImageButton(this)
            button.setBackgroundResource( (R.drawable.button_off) )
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
        // Dependencias: `beatButtons` existentes.
        val signals: MetronomeSignals = dtMetronome.update(dt)

        // Cambiar color
        if (signals.firstStepOfBeat && (beatsButtons.size == dtMetronome.beats)) {
            for (i: Int in 1..beatsButtons.size) {
                val button: ImageButton = beatsButtons[i-1]
                if (i == signals.beat) {
                    button.setBackgroundResource(R.drawable.button_on) }
                else {
                    button.setBackgroundResource(R.drawable.button_off) } }

        }

        runOnUiThread {
            textView.text = (
                "Beat: ${signals.beat} | Beats: ${dtMetronome.beats}\n" +
                "CountDt: ${signals.countDt}")
        }
    }

    private fun setFps(fps: Int) {
        val newFps = fps.coerceIn(FPS_MIN, FPS_MAX)
        if (newFps != dtLoop.fps) {
            dtLoop.fps = newFps
            dtMetronome.resetCounts() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        textView = TextView(this).apply {
            text = "Delta Time Metronome"
            textSize = 24f
        }
        //findViewById<LinearLayout>(R.id.beatsHorizontalLayout).addView(textView)

        dtMetronome.apply {
            bpm=120
            beats=4
        }
        dtLoop = DtLoop(
            initFps = FPS_MAX,
            onUpdate = { dt ->
                this.update(dt) }
        )
        Thread { dtLoop.run() }.start()

        // Visual beats
        buildBeatsButtons()
        updateBeatsButtons()

        // Widget init values
        editBeats.setText(dtMetronome.beats.toString())
        editBeats.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val value = s?.toString()?.toIntOrNull()
                if (value != null) {
                    val newBeats = value.coerceIn(BEATS_MIN, BEATS_MAX)
                    if (newBeats != dtMetronome.beats) {
                        dtMetronome.beats = newBeats
                        // V Esto podria ser un metodo.
                        dtMetronome.resetCounts()
                        removeBeatsButtons()
                        beatsButtons.clear()
                        buildBeatsButtons()
                        updateBeatsButtons() }
                    }
                }
        })
        editBeats.setOnFocusChangeListener( {_, hasFocus ->
            if (!hasFocus) { editBeats.setText(dtMetronome.beats.toString()) }
        })
        editBpm.setText(dtMetronome.bpm.toString())
        editBpm.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val value = s?.toString()?.toIntOrNull()
                if (value != null) {
                    val newBpm = value.coerceIn(BPM_MIN, BPM_MAX)
                    if (newBpm != dtMetronome.bpm) {
                        dtMetronome.bpm = newBpm
                        dtMetronome.resetCounts() }
                    }
                }
        })
        editBpm.setOnFocusChangeListener( {_, hasFocus ->
            if (!hasFocus) { editBpm.setText(dtMetronome.bpm.toString()) }
        })
        editFps.setText(dtLoop.fps.toString())
        editFps.addTextChangedListener(object: TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val value = s?.toString()?.toIntOrNull()
                if (value != null) { setFps(value.toInt()) }
                }
        })
        editFps.setOnFocusChangeListener( {_, hasFocus ->
            if (!hasFocus) { editFps.setText(dtLoop.fps.toString()) }
        })
    }
}
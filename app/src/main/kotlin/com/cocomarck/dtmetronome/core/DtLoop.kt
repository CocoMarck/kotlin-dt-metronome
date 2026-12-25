package com.cocomarck.dtmetronome.core

import java.util.concurrent.locks.LockSupport

class DtLoop(
    initFps: Int = 30,
    private val onUpdate: (Double) -> Unit = {}) {

    // Atributos
    private var _frameDuration: Long = 0L
    private var lastTime: Long = 0L
    public var loop: Boolean = true

    // Propiedades
    public var fps: Int = 1
        // Para establecer el frame duration
        set(value) {
            field = value
            _frameDuration = (1_000_000_000L / value) }
        get() = field
    public val frameDuration: Long get() = _frameDuration

    // Constructor
    init {
        fps = initFps }

    // Funciones
    fun run() {
        lastTime = System.nanoTime()
        while (loop) {
            val frameStart: Long = System.nanoTime()
            val dt: Double = (frameStart -lastTime) / 1_000_000_000.0
            lastTime = frameStart

            onUpdate(dt)

            val remaining = _frameDuration - (System.nanoTime() -frameStart)
            if (remaining > 0) {
                LockSupport.parkNanos(remaining)  }
        }
    }
}
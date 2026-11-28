package com.bench.chessvision

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream
import java.io.OutputStream

class StockfishWrapper(private val context: Context) {

    private var process: Process? = null
    private var stdin: OutputStream? = null
    private var stdout: InputStream? = null

    private val binaryName = "stockfish"

    fun start() {
        val binaryFile = File(context.filesDir, binaryName)
        if (!binaryFile.exists()) {
            context.assets.open(binaryName).use { input ->
                binaryFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            binaryFile.setExecutable(true)
        }
        process = Runtime.getRuntime().exec(binaryFile.absolutePath)
        stdin = process!!.outputStream
        stdout = process!!.inputStream
        send("uci")
        waitFor("uciok")
        send("isready")
        waitFor("readyok")
    }

    fun stop() {
        send("quit")
        process?.destroy()
        process = null
    }

    suspend fun getBestMove(fen: String, depthMs: Int = 1500): String = withContext(Dispatchers.IO) {
        send("position fen $fen")
        send("go movetime $depthMs")
        var bestMove = ""
        val reader = stdout!!.bufferedReader()
        while (true) {
            val line = reader.readLine() ?: break
            if (line.startsWith("bestmove")) {
                bestMove = line.split(" ")[1]
                break
            }
        }
        bestMove
    }

    private fun send(cmd: String) {
        stdin?.write("$cmd\n".toByteArray())
        stdin?.flush()
    }

    private fun waitFor(token: String) {
        val reader = stdout!!.bufferedReader()
        while (true) {
            val line = reader.readLine() ?: break
            if (line.contains(token)) break
        }
    }
}

package com.program.pawntoking.domain.ai

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.*

class StockfishEngine(private val context: Context) {
    private var process: Process? = null
    private var reader: BufferedReader? = null
    private var writer: BufferedWriter? = null

    private val enginePath: String by lazy {
        // Putanja do "biblioteke" koju smo podmetnuli Androidu
        "${context.applicationInfo.nativeLibraryDir}/libstockfish.so"
    }

    fun start() {
        if (isProcessAlive()) return
        
        try {
            val file = File(enginePath)
            if (!file.exists()) {
                Log.e("Stockfish", "Nema fajla na: $enginePath")
                return
            }

            val pb = ProcessBuilder(enginePath)
            pb.redirectErrorStream(true)
            
            process = pb.start()
            reader = BufferedReader(InputStreamReader(process?.inputStream))
            writer = BufferedWriter(OutputStreamWriter(process?.outputStream))
            
            sendCommand("uci")
            waitForResponse("uciok", 2000)
            Log.d("Stockfish", "Engine started successfully")
        } catch (e: Exception) {
            Log.e("Stockfish", "Start failed: ${e.message}")
        }
    }

    private fun showToast(msg: String) {
        val handler = android.os.Handler(android.os.Looper.getMainLooper())
        handler.post {
            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_LONG).show()
        }
    }

    private fun isProcessAlive(): Boolean {
        return try {
            process?.exitValue()
            false
        } catch (e: IllegalThreadStateException) {
            true
        } catch (e: Exception) {
            false
        }
    }

    fun stop() {
        sendCommand("quit")
        process?.destroy()
        process = null
        reader = null
        writer = null
    }

    fun sendCommand(command: String) {
        try {
            Log.d("Stockfish", "Sending command: $command")
            writer?.write("$command\n")
            writer?.flush()
        } catch (e: Exception) {
            Log.e("Stockfish", "Error sending command: $command", e)
        }
    }

    suspend fun getBestMove(fen: String, depth: Int = 10): String? = withContext(Dispatchers.IO) {
        start() // Osiguraj da je pokrenut
        
        if (process == null) {
            Log.e("Stockfish", "Process is null, cannot get move")
            return@withContext null
        }

        sendCommand("isready")
        if (!waitForResponse("readyok", 3000)) {
            Log.e("Stockfish", "readyok timeout")
            return@withContext null
        }

        sendCommand("position fen $fen")
        sendCommand("go depth $depth")

        var bestMove: String? = null
        try {
            val startTime = System.currentTimeMillis()
            while (System.currentTimeMillis() - startTime < 10000) { // Max 10 sekundi čekanja na potez
                val line = reader?.readLine() ?: break
                Log.d("Stockfish", "Output: $line")
                if (line.startsWith("bestmove")) {
                    bestMove = line.split(" ")[1]
                    break
                }
            }
        } catch (e: Exception) {
            Log.e("Stockfish", "Error reading bestmove", e)
        }
        bestMove
    }

    private fun waitForResponse(expected: String, timeoutMs: Long): Boolean {
        val startTime = System.currentTimeMillis()
        Log.d("Stockfish", "Waiting for response: $expected (timeout: $timeoutMs ms)")
        while (System.currentTimeMillis() - startTime < timeoutMs) {
            try {
                if (reader?.ready() == true) {
                    val line = reader?.readLine() ?: break
                    Log.d("Stockfish", "Output (wait): $line")
                    if (line.contains(expected)) return true
                }
            } catch (e: Exception) {
                Log.e("Stockfish", "Error during waitForResponse", e)
                break
            }
            Thread.sleep(100)
        }
        return false
    }
}

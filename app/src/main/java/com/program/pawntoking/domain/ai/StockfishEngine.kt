package com.program.pawntoking.domain.ai

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.*

data class Evaluation(
    val type: String, // "cp" for centipawns, "mate" for mate in N
    val value: Int
)

class StockfishEngine(private val context: Context) {
    private var process: Process? = null
    private var reader: BufferedReader? = null
    private var writer: BufferedWriter? = null

    private val enginePath: String by lazy {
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
        start()
        
        if (process == null) return@withContext null

        sendCommand("isready")
        if (!waitForResponse("readyok", 3000)) return@withContext null

        sendCommand("position fen $fen")
        sendCommand("go depth $depth")

        var bestMove: String? = null
        try {
            val startTime = System.currentTimeMillis()
            while (System.currentTimeMillis() - startTime < 10000) {
                val line = reader?.readLine() ?: break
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

    suspend fun getEvaluation(fen: String, depth: Int = 12): Evaluation? = withContext(Dispatchers.IO) {
        start()
        if (process == null) return@withContext null

        sendCommand("isready")
        if (!waitForResponse("readyok", 3000)) return@withContext null

        sendCommand("position fen $fen")
        sendCommand("go depth $depth")

        var lastEval: Evaluation? = null
        try {
            val startTime = System.currentTimeMillis()
            while (System.currentTimeMillis() - startTime < 10000) {
                val line = reader?.readLine() ?: break
                if (line.contains("info depth") && line.contains("score")) {
                    val parts = line.split(" ")
                    val scoreIdx = parts.indexOf("score")
                    if (scoreIdx != -1) {
                        val type = parts[scoreIdx + 1] // "cp" or "mate"
                        val value = parts[scoreIdx + 2].toIntOrNull() ?: 0
                        lastEval = Evaluation(type, value)
                    }
                }
                if (line.startsWith("bestmove")) break
            }
        } catch (e: Exception) {
            Log.e("Stockfish", "Error reading evaluation", e)
        }
        lastEval
    }

    private fun waitForResponse(expected: String, timeoutMs: Long): Boolean {
        val startTime = System.currentTimeMillis()
        while (System.currentTimeMillis() - startTime < timeoutMs) {
            try {
                if (reader?.ready() == true) {
                    val line = reader?.readLine() ?: break
                    if (line.contains(expected)) return true
                }
            } catch (e: Exception) {
                break
            }
            Thread.sleep(100)
        }
        return false
    }
}

package com.program.pawntoking.domain.ai

import android.content.Context
import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.io.FileOutputStream

data class Evaluation(
    val type: String, // "cp" for centipawns, "mate" for mate in N
    val value: Int
)

class StockfishEngine(private val context: Context) {
    private val outputChannel = Channel<String>(Channel.UNLIMITED)
    private var isStarted = false
    private var outputJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val mutex = Mutex()

    init {
        try {
            System.loadLibrary("stockfishjni")
        } catch (e: Exception) {
            Log.e("StockfishEngine", "Failed to load stockfishjni", e)
        }
    }

    private external fun startEngine()
    external fun sendCommand(cmd: String)
    private external fun readOutput(): String

    fun start() {
        if (isStarted) return
        isStarted = true
        
        try {
            startEngine()
            
            outputJob = scope.launch {
                while (isActive) {
                    val output = readOutput()
                    if (output.isNotBlank()) {
                        outputChannel.send(output)
                    } else {
                        delay(10)
                    }
                }
            }

            scope.launch {
                sendCommand("uci")
                
                val nnue1 = copyNNUEFile("nn-1c0000000000.nnue")
                val nnue2 = copyNNUEFile("nn-37f18f62d772.nnue")
                
                sendCommand("setoption name EvalFile value $nnue1")
                sendCommand("setoption name EvalFileSmall value $nnue2")
                sendCommand("isready")
                Log.d("StockfishEngine", "Engine start commands sent")
            }
        } catch (e: Exception) {
            Log.e("StockfishEngine", "Error starting engine", e)
            isStarted = false
        }
    }

    fun stop() {
        if (isStarted) {
            sendCommand("quit")
            outputJob?.cancel()
            isStarted = false
        }
    }

    suspend fun getBestMove(fen: String, depth: Int = 10): String? = mutex.withLock {
        withContext(Dispatchers.IO) {
            start()
            
            sendCommand("isready")
            waitForResponse("readyok")

            // Drain channel
            while (!outputChannel.isEmpty) {
                outputChannel.tryReceive()
            }

            sendCommand("position fen $fen")
            sendCommand("go depth $depth")

            var bestMove: String? = null
            try {
                withTimeout(15000) {
                    while (isActive) {
                        val line = outputChannel.receive()
                        if (line.startsWith("bestmove")) {
                            bestMove = line.split(" ").getOrNull(1)
                            break
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("StockfishEngine", "getBestMove failed", e)
            }
            bestMove
        }
    }

    suspend fun getEvaluation(fen: String, depth: Int = 12): Evaluation? = mutex.withLock {
        withContext(Dispatchers.IO) {
            start()

            sendCommand("isready")
            waitForResponse("readyok")

            // Drain channel
            while (!outputChannel.isEmpty) {
                outputChannel.tryReceive()
            }

            sendCommand("position fen $fen")
            sendCommand("go depth $depth")

            var lastEval: Evaluation? = null
            try {
                withTimeout(15000) {
                    while (isActive) {
                        val line = outputChannel.receive()
                        if (line.contains("info depth") && line.contains("score")) {
                            val parts = line.split(" ")
                            val scoreIdx = parts.indexOf("score")
                            if (scoreIdx != -1) {
                                val type = parts.getOrNull(scoreIdx + 1) ?: "cp"
                                val value = parts.getOrNull(scoreIdx + 2)?.toIntOrNull() ?: 0
                                lastEval = Evaluation(type, value)
                            }
                        }
                        if (line.startsWith("bestmove")) {
                            break
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("StockfishEngine", "getEvaluation failed", e)
            }
            lastEval
        }
    }

    private suspend fun waitForResponse(expected: String, timeout: Long = 5000) {
        try {
            withTimeout(timeout) {
                while (isActive) {
                    val line = outputChannel.receive()
                    if (line.contains(expected)) break
                }
            }
        } catch (e: Exception) {
            Log.w("StockfishEngine", "Timeout waiting for $expected")
        }
    }

    private fun copyNNUEFile(fileName: String): String {
        val outFile = File(context.filesDir, fileName)
        if (!outFile.exists()) {
            try {
                context.assets.open(fileName).use { input ->
                    FileOutputStream(outFile).use { output ->
                        input.copyTo(output)
                    }
                }
            } catch (e: Exception) {
                Log.e("StockfishEngine", "Failed to copy NNUE file: $fileName", e)
            }
        }
        return outFile.absolutePath
    }
}

cmake_minimum_required(VERSION 3.22.1)

project("stockfish")

add_library(stockfishjni SHARED
        # Stockfish files:
        bridge.cpp
        stockfish/engine.cpp
        stockfish/timeman.cpp
        stockfish/evaluate.cpp
        stockfish/position.cpp
        stockfish/uci.cpp
        stockfish/movepick.cpp
        stockfish/benchmark.cpp
        stockfish/ucioption.cpp
        stockfish/search.cpp
        stockfish/thread.cpp
        stockfish/score.cpp
        stockfish/memory.cpp
        stockfish/syzygy/tbprobe.cpp
        stockfish/nnue/network.cpp
        stockfish/nnue/nnue_misc.cpp
        stockfish/nnue/features/half_ka_v2_hm.cpp
        stockfish/bitboard.cpp
        stockfish/tt.cpp
        stockfish/movegen.cpp
        stockfish/misc.cpp
        stockfish/tune.cpp
)

target_include_directories(stockfishjni PRIVATE
        stockfish
        ${CMAKE_CURRENT_SOURCE_DIR}
        ${CMAKE_CURRENT_SOURCE_DIR}/stockfish
)

target_compile_definitions(stockfishjni PRIVATE 
    __ANDROID__ 
    ANDROID 
    NNUE_EMBEDDING_OFF
    # Stockfish 17 might need some specific flags for optimization
)

# 16 KB page size support for Android 15+
target_link_options(stockfishjni PRIVATE "-Wl,-z,max-page-size=16384")

# Optimization flags
target_compile_options(stockfishjni PRIVATE -O3 -fno-exceptions -frtti)

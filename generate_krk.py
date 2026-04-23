import chess
import chess.engine
import random
import json
import os

def generate_krk_positions(count=30):
    # Putanja do Stockfish-a prema zahtevu
    engine_path = r"D:\stockfish\stockfish-windows-x86-64-avx2\stockfish\stockfish-windows-x86-64-avx2.exe"
    
    if not os.path.exists(engine_path):
        # Fallback za okolinu gde Stockfish možda nije na toj tačnoj putanji
        # Ali pošto je specifičan zahtev, držimo se njega
        print(f"Engine not found at {engine_path}")
        return []

    try:
        engine = chess.engine.SimpleEngine.popen_uci(engine_path)
    except Exception as e:
        print(f"Error opening engine: {e}")
        return []

    positions = set()
    
    while len(positions) < count:
        board = chess.Board(None)
        
        # Nasumično postavljanje: Beli Kralj, Beli Top, Crni Kralj
        squares = random.sample(range(64), 3)
        board.set_piece_at(squares[0], chess.Piece(chess.KING, chess.WHITE))
        board.set_piece_at(squares[1], chess.Piece(chess.ROOK, chess.WHITE))
        board.set_piece_at(squares[2], chess.Piece(chess.KING, chess.BLACK))
        
        board.turn = chess.WHITE
        
        # Provera legalnosti pozicije
        if board.is_valid():
            # Ne želimo pozicije koje su već gotove
            if board.is_game_over():
                continue
                
            try:
                # Analiza na dubini 15
                info = engine.analyse(board, chess.engine.Limit(depth=15))
                score = info.get("score")
                if score:
                    white_score = score.white()
                    # Provera da li je mat za belog i da li je broj poteza > 3
                    if white_score.is_mate():
                        mate_dist = white_score.mate()
                        if mate_dist is not None and mate_dist > 3:
                            fen = board.fen()
                            if fen not in positions:
                                positions.add(fen)
                                print(f"Generisano {len(positions)}/30: {fen} (Mat u {mate_dist})")
            except Exception as e:
                continue
                    
    engine.quit()
    return list(positions)

if __name__ == "__main__":
    print("Započinjem generisanje KRK pozicija...")
    results = generate_krk_positions(30)
    
    if results:
        output_path = r"C:\Users\Admin\AndroidStudioProjects\PawnToKing\app\src\main\assets\krk_practice_positions.json"
        
        # Osiguraj da direktorijum postoji
        os.makedirs(os.path.dirname(output_path), exist_ok=True)
        
        with open(output_path, "w", encoding="utf-8") as f:
            json.dump(results, f, indent=4)
        
        print(f"Uspešno sačuvano 30 pozicija u {output_path}")
    else:
        print("Generisanje nije uspelo ili Stockfish nije pronađen.")

import chess
import chess.engine
import random
import json
import os

def generate_kqk_positions(count=20):
    engine_path = r"D:\stockfish\stockfish-windows-x86-64-avx2\stockfish\stockfish-windows-x86-64-avx2.exe"
    
    if not os.path.exists(engine_path):
        print(f"Engine not found at {engine_path}")
        return []

    try:
        engine = chess.engine.SimpleEngine.popen_uci(engine_path)
    except Exception as e:
        print(f"Error opening engine: {e}")
        return []

    positions = []
    seen_fens = set()
    
    print(f"Započinjem generisanje {count} KQK pozicija (Mat u 4+)...")
    
    while len(positions) < count:
        board = chess.Board(None)
        squares = random.sample(range(64), 3)
        board.set_piece_at(squares[0], chess.Piece(chess.KING, chess.WHITE))
        board.set_piece_at(squares[1], chess.Piece(chess.QUEEN, chess.WHITE))
        board.set_piece_at(squares[2], chess.Piece(chess.KING, chess.BLACK))
        
        board.turn = chess.WHITE
        
        if board.is_valid() and not board.is_check():
            if board.is_attacked_by(chess.BLACK, squares[1]):
                continue

            try:
                info = engine.analyse(board, chess.engine.Limit(depth=12))
                score = info.get("score")
                if score:
                    white_score = score.white()
                    if white_score.is_mate():
                        mate_dist = white_score.mate()
                        if mate_dist is not None and 4 <= mate_dist <= 12:
                            fen = board.fen()
                            if fen not in seen_fens:
                                seen_fens.add(fen)
                                positions.append({
                                    "fen": fen,
                                    "mate_in": mate_dist
                                })
                                print(f"Generisano {len(positions)}/{count}: {fen} (Mat u {mate_dist})")
            except Exception as e:
                continue
                    
    engine.quit()
    return list(positions)

if __name__ == "__main__":
    results = generate_kqk_positions(20)
    if results:
        output_path = r"app/src/main/assets/kqk_practice_positions.json"
        os.makedirs(os.path.dirname(output_path), exist_ok=True)
        with open(output_path, "w", encoding="utf-8") as f:
            json.dump(results, f, indent=4)
        print(f"\nUspešno sačuvano {len(results)} pozicija u {output_path}")
    else:
        print("Generisanje nije uspelo.")

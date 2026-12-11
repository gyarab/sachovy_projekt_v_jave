package Chess;

import Chess.Move.MoveFactory;
import Chess.Pieces.piece.Piece;
import java.io.*;

/**
 * Napojení externího motoru Stockfish přes UCI protokol.
 * Implementuje MoveStrategy, takže ji lze použít přímo místo MiniMax.
 */
public final class StockfishStrategy implements MoveStrategy {

    private final String enginePath;
    private final int thinkTimeMs;
    private final int skillLevel; // 0 (začátečník) až 20 (velmistr)

    public StockfishStrategy(String enginePath, int thinkTimeMs, int skillLevel) {
        this.enginePath = enginePath;
        this.thinkTimeMs = thinkTimeMs;
        this.skillLevel = Math.max(0, Math.min(20, skillLevel));
    }

    @Override
    public Move execute(Chessboard board, int searchDepth) {
        Process process = null;
        try {
            ProcessBuilder pb = new ProcessBuilder(enginePath);
            process = pb.start();

            try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()));
                 BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {

                // Inicializace UCI protokolu a nastavení síly hry
                sendCommand(writer, "uci");
                waitForToken(reader, "uciok");

                sendCommand(writer, "setoption name Skill Level value " + skillLevel);
                sendCommand(writer, "isready");
                waitForToken(reader, "readyok");

                // Odeslání aktuální pozice ve formátu FEN
                String fen = boardToFEN(board);
                sendCommand(writer, "position fen " + fen);
                sendCommand(writer, "go movetime " + thinkTimeMs);

                // Čtení odpovědi (např. "bestmove e7e5 ponder g1f3")
                String line;
                String bestMoveUci = null;
                while ((line = reader.readLine()) != null) {
                    if (line.startsWith("bestmove")) {
                        String[] parts = line.split("\\s+");
                        if (parts.length >= 2) {
                            bestMoveUci = parts[1];
                        }
                        break;
                    }
                }

                sendCommand(writer, "quit");

                if (bestMoveUci == null || bestMoveUci.equals("(none)")) {
                    return MoveFactory.getNullMove();
                }

                return findMatchingLegalMove(board, bestMoveUci);
            }
        } catch (IOException e) {
            System.err.println("Chyba při komunikaci se Stockfishem (" + enginePath + "): " + e.getMessage());
            return MoveFactory.getNullMove();
        } finally {
            if (process != null) {
                process.destroy();
            }
        }
    }

    private void sendCommand(BufferedWriter writer, String cmd) throws IOException {
        writer.write(cmd + "\n");
        writer.flush();
    }

    private void waitForToken(BufferedReader reader, String token) throws IOException {
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.contains(token)) {
                break;
            }
        }
    }

    /**
     * Převede UCI zápis tahu (např. "e7e5" nebo "e7e8q") na objekt Move z tvé desky.
     */
    private Move findMatchingLegalMove(Chessboard board, String uciMove) {
        int fromCol = uciMove.charAt(0) - 'a';
        int fromRow = 8 - Character.getNumericValue(uciMove.charAt(1));
        int toCol = uciMove.charAt(2) - 'a';
        int toRow = 8 - Character.getNumericValue(uciMove.charAt(3));

        int fromCoord = fromRow * 8 + fromCol;
        int toCoord = toRow * 8 + toCol;

        for (Move move : board.currentPlayer().getLegalMoves()) {
            if (move.getCurrentCoordinate() == fromCoord && move.getDestinationCoordinate() == toCoord) {
                return move;
            }
        }
        return MoveFactory.getNullMove();
    }

    /**
     * Převede instanci Chessboard na standardní FEN zápis.
     */
    public static String boardToFEN(Chessboard board) {
        StringBuilder fen = new StringBuilder();

        for (int row = 0; row < 8; row++) {
            int emptySquares = 0;
            for (int col = 0; col < 8; col++) {
                Piece p = board.getPiece(row * 8 + col);
                if (p == null) {
                    emptySquares++;
                } else {
                    if (emptySquares > 0) {
                        fen.append(emptySquares);
                        emptySquares = 0;
                    }
                    char symbol = switch (p.getPieceType()) {
                        case PAWN -> 'p';
                        case KNIGHT -> 'n';
                        case BISHOP -> 'b';
                        case ROOK -> 'r';
                        case QUEEN -> 'q';
                        case KING -> 'k';
                    };
                    fen.append(p.getPieceAllegiance().isWhite() ? Character.toUpperCase(symbol) : symbol);
                }
            }
            if (emptySquares > 0) {
                fen.append(emptySquares);
            }
            if (row < 7) {
                fen.append('/');
            }
        }

        // Kdo je na tahu
        fen.append(board.currentPlayer().getAlliance().isWhite() ? " w " : " b ");

        // Práva rošády
        StringBuilder castling = new StringBuilder();
        if (board.whitePlayer().isKingSideCastleCapable()) castling.append('K');
        if (board.whitePlayer().isQueenSideCastleCapable()) castling.append('Q');
        if (board.blackPlayer().isKingSideCastleCapable()) castling.append('k');
        if (board.blackPlayer().isQueenSideCastleCapable()) castling.append('q');
        fen.append(castling.length() > 0 ? castling : "-");

        // En passant, půltahy a číslo tahu
        fen.append(" - 0 1");
        return fen.toString();
    }

    @Override
    public long getNumBoardsEvaluated() {
        return 1;
    }
}
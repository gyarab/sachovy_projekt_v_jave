/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Chess;

import Chess.Pieces.piece.King;
import java.util.Collection;
import java.util.Collections;

public abstract class Player {

    protected final Chessboard board;
    protected final King playerKing;
    protected final Collection<Move> legalMoves;
    protected boolean isInCheck = false;

    Player(final Chessboard board,
            final King playerKing,
            final Collection<Move> playerLegals,
            final Collection<Move> opponentLegals) {
        this.board = board;
        this.playerKing = playerKing;
        if (playerKing != null) {
            this.isInCheck = !BoardUtils.calculateAttacksOnTile(this.playerKing.getPiecePosition(), opponentLegals).isEmpty();
        }
        playerLegals.addAll(calculateKingCastles(playerLegals, opponentLegals));
        this.legalMoves = Collections.unmodifiableCollection(playerLegals);
        System.out.println("Legální tahy pro hráče jsou tyto:" + legalMoves);
    }

    public Chessboard getBoard() {
        return this.board;
    }

    public boolean isInCheck() {
        return this.isInCheck;
    }

    public boolean isInCheckMate() {
        return this.isInCheck && this.isTrapped();
    }

    public boolean isInStaleMate() {
        return !this.isInCheck && this.isTrapped();
    }

    public boolean isCastled() {

        if (playerKing == null) {
            return false;
        }

        return this.playerKing.isCastled();

    }

    public boolean isKingSideCastleCapable() {
        return this.playerKing.isKingSideCastleCapable();
    }

    public boolean isQueenSideCastleCapable() {
        return this.playerKing.isQueenSideCastleCapable();
    }

    public King getPlayerKing() {

        if (playerKing != null) {

            return this.playerKing;
        }
        return null;
    }

    private boolean isTrapped() {
        for (final Move move : this.legalMoves) {
            if (makeMove(move).getMoveStatus().isDone()) {
                return false;
            }
        }
        return true;
    }

    public Collection<Move> getLegalMoves() {
        return this.legalMoves;
    }

    public MoveTransition makeMove(final Move move) {
        if (!this.legalMoves.contains(move)) {
            return new MoveTransition(this.board, this.board, move, MoveStatus.ILLEGAL_MOVE);
        } else {
            final Chessboard transitionedBoard = move.execute();
            return transitionedBoard.currentPlayer().getOpponent().isInCheck()
                    ? new MoveTransition(this.board, this.board, move, MoveStatus.LEAVES_PLAYER_IN_CHECK)
                    : new MoveTransition(this.board, transitionedBoard, move, MoveStatus.DONE);
        }

    }

    public MoveTransition unMakeMove(final Move move) {
        return new MoveTransition(this.board, move.undo(), move, MoveStatus.DONE);
    }

    public abstract int[] getActivePieces();

    public abstract Alliance getAlliance();

    public abstract Player getOpponent();

    protected abstract Collection<Move> calculateKingCastles(Collection<Move> playerLegals,
            Collection<Move> opponentLegals);

    public boolean hasCastlingRights() {
        if (playerKing != null) {

            return !this.isInCheck && !this.playerKing.isCastled()
                    && (this.playerKing.isKingSideCastleCapable() || this.playerKing.isQueenSideCastleCapable());
        }
        return false;

    }
}

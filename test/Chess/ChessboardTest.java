/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package Chess;

import Chess.Pieces.piece.Pawn;
import Chess.Pieces.piece.Piece;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Collection;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author mecova
 */
public class ChessboardTest {
    
    public ChessboardTest() {
    }
    
    @BeforeAll
    public static void setUpClass() {
    }
    
    @AfterAll
    public static void tearDownClass() {
    }
    
    @BeforeEach
    public void setUp() {
    }
    
    @AfterEach
    public void tearDown() {
    }

    /**
     * Test of getSideToMove method, of class Chessboard.
     */
    @Test
    public void testGetSideToMove() {
        System.out.println("getSideToMove");
        Chessboard instance = null;
        int expResult = 0;
        int result = instance.getSideToMove();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getWhitePieceCoordinates method, of class Chessboard.
     */
    @Test
    public void testGetWhitePieceCoordinates() {
        System.out.println("getWhitePieceCoordinates");
        Chessboard instance = null;
        int[] expResult = null;
        int[] result = instance.getWhitePieceCoordinates();
        assertArrayEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getBlackPieceCoordinates method, of class Chessboard.
     */
    @Test
    public void testGetBlackPieceCoordinates() {
        System.out.println("getBlackPieceCoordinates");
        Chessboard instance = null;
        int[] expResult = null;
        int[] result = instance.getBlackPieceCoordinates();
        assertArrayEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of whitePlayer method, of class Chessboard.
     */
    @Test
    public void testWhitePlayer() {
        System.out.println("whitePlayer");
        Chessboard instance = null;
        WhitePlayer expResult = null;
        WhitePlayer result = instance.whitePlayer();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of blackPlayer method, of class Chessboard.
     */
    @Test
    public void testBlackPlayer() {
        System.out.println("blackPlayer");
        Chessboard instance = null;
        BlackPlayer expResult = null;
        BlackPlayer result = instance.blackPlayer();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of currentPlayer method, of class Chessboard.
     */
    @Test
    public void testCurrentPlayer() {
        System.out.println("currentPlayer");
        Chessboard instance = null;
        Player expResult = null;
        Player result = instance.currentPlayer();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getBoardPieces method, of class Chessboard.
     */
    @Test
    public void testGetBoardPieces() {
        System.out.println("getBoardPieces");
        Chessboard instance = null;
        Piece[] expResult = null;
        Piece[] result = instance.getBoardPieces();
        assertArrayEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getPiece method, of class Chessboard.
     */
    @Test
    public void testGetPiece_int() {
        System.out.println("getPiece");
        int coordinate = 0;
        Chessboard instance = null;
        Piece expResult = null;
        Piece result = instance.getPiece(coordinate);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getBoardCopy method, of class Chessboard.
     */
    @Test
    public void testGetBoardCopy() {
        System.out.println("getBoardCopy");
        Chessboard instance = null;
        Piece[] expResult = null;
        Piece[] result = instance.getBoardCopy();
        assertArrayEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of createStandardBoard method, of class Chessboard.
     */
    @Test
    public void testCreateStandardBoard() {
        System.out.println("createStandardBoard");
        Chessboard expResult = null;
        Chessboard result = Chessboard.createStandardBoard();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getEnPassantPawn method, of class Chessboard.
     */
    @Test
    public void testGetEnPassantPawn() {
        System.out.println("getEnPassantPawn");
        Chessboard instance = null;
        Pawn expResult = null;
        Pawn result = instance.getEnPassantPawn();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of switchSide method, of class Chessboard.
     */
    @Test
    public void testSwitchSide() {
        System.out.println("switchSide");
        Chessboard instance = null;
        instance.switchSide();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getAllPieces method, of class Chessboard.
     */
    @Test
    public void testGetAllPieces() {
        System.out.println("getAllPieces");
        Chessboard instance = null;
        Collection<Piece> expResult = null;
        Collection<Piece> result = instance.getAllPieces();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getPiece method, of class Chessboard.
     */
    @Test
    public void testGetPiece_int_int() {
        System.out.println("getPiece");
        int col = 0;
        int row = 0;
        Chessboard instance = null;
        Piece expResult = null;
        Piece result = instance.getPiece(col, row);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getPieceAllegiance method, of class Chessboard.
     */
    @Test
    public void testGetPieceAllegiance() {
        System.out.println("getPieceAllegiance");
        Chessboard instance = null;
        Alliance expResult = null;
        Alliance result = instance.getPieceAllegiance();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setPieces method, of class Chessboard.
     */
    @Test
    public void testSetPieces() {
        System.out.println("setPieces");
        ArrayList<Piece> newPieces = null;
        Chessboard instance = null;
        instance.setPieces(newPieces);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getEvaluation method, of class Chessboard.
     */
    @Test
    public void testGetEvaluation() {
        System.out.println("getEvaluation");
        Chessboard instance = null;
        int expResult = 0;
        int result = instance.getEvaluation();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isEmpty method, of class Chessboard.
     */
    @Test
    public void testIsEmpty() {
        System.out.println("isEmpty");
        int col = 0;
        int row = 0;
        Chessboard instance = null;
        boolean expResult = false;
        boolean result = instance.isEmpty(col, row);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isEnemy method, of class Chessboard.
     */
    @Test
    public void testIsEnemy() {
        System.out.println("isEnemy");
        int col = 0;
        int row = 0;
        boolean isWhite = false;
        Chessboard instance = null;
        boolean expResult = false;
        boolean result = instance.isEnemy(col, row, isWhite);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isKingInCheck method, of class Chessboard.
     */
    @Test
    public void testIsKingInCheck() {
        System.out.println("isKingInCheck");
        int color = 0;
        Chessboard instance = null;
        boolean expResult = false;
        boolean result = instance.isKingInCheck(color);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of initializeEvaluation method, of class Chessboard.
     */
    @Test
    public void testInitializeEvaluation() {
        System.out.println("initializeEvaluation");
        Chessboard instance = null;
        instance.initializeEvaluation();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of createStandardBoardImpl method, of class Chessboard.
     */
    @Test
    public void testCreateStandardBoardImpl() {
        System.out.println("createStandardBoardImpl");
        Chessboard expResult = null;
        Chessboard result = Chessboard.createStandardBoardImpl();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getAllLegalMoves method, of class Chessboard.
     */
    @Test
    public void testGetAllLegalMoves() {
        System.out.println("getAllLegalMoves");
        Chessboard instance = null;
        Collection<Move> expResult = null;
        Collection<Move> result = instance.getAllLegalMoves();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of draw method, of class Chessboard.
     */
    @Test
    public void testDraw() {
        System.out.println("draw");
        Graphics2D g2 = null;
        Chessboard instance = null;
        instance.draw(g2);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}

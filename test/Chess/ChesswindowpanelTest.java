/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package Chess;

import Chess.Pieces.piece.Piece;
import java.awt.Graphics;
import java.util.ArrayList;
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
public class ChesswindowpanelTest {
    
    public ChesswindowpanelTest() {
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
     * Test of getBoard method, of class Chesswindowpanel.
     */
    @Test
    public void testGetBoard() {
        System.out.println("getBoard");
        Chesswindowpanel instance = new Chesswindowpanel();
        Chessboard expResult = null;
        Chessboard result = instance.getBoard();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getSelectedPiece method, of class Chesswindowpanel.
     */
    @Test
    public void testGetSelectedPiece() {
        System.out.println("getSelectedPiece");
        Chesswindowpanel instance = new Chesswindowpanel();
        Piece expResult = null;
        Piece result = instance.getSelectedPiece();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getPieces method, of class Chesswindowpanel.
     */
    @Test
    public void testGetPieces() {
        System.out.println("getPieces");
        Chesswindowpanel instance = new Chesswindowpanel();
        ArrayList<Piece> expResult = null;
        ArrayList<Piece> result = instance.getPieces();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getSimPieces method, of class Chesswindowpanel.
     */
    @Test
    public void testGetSimPieces() {
        System.out.println("getSimPieces");
        Chesswindowpanel instance = new Chesswindowpanel();
        ArrayList<Piece> expResult = null;
        ArrayList<Piece> result = instance.getSimPieces();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getCurrentColor method, of class Chesswindowpanel.
     */
    @Test
    public void testGetCurrentColor() {
        System.out.println("getCurrentColor");
        Chesswindowpanel instance = new Chesswindowpanel();
        int expResult = 0;
        int result = instance.getCurrentColor();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isPromotion method, of class Chesswindowpanel.
     */
    @Test
    public void testIsPromotion() {
        System.out.println("isPromotion");
        Chesswindowpanel instance = new Chesswindowpanel();
        boolean expResult = false;
        boolean result = instance.isPromotion();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getCheckingPiece method, of class Chesswindowpanel.
     */
    @Test
    public void testGetCheckingPiece() {
        System.out.println("getCheckingPiece");
        Chesswindowpanel instance = new Chesswindowpanel();
        Piece expResult = null;
        Piece result = instance.getCheckingPiece();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isGameOver method, of class Chesswindowpanel.
     */
    @Test
    public void testIsGameOver() {
        System.out.println("isGameOver");
        Chesswindowpanel instance = new Chesswindowpanel();
        boolean expResult = false;
        boolean result = instance.isGameOver();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isStalemate method, of class Chesswindowpanel.
     */
    @Test
    public void testIsStalemate() {
        System.out.println("isStalemate");
        Chesswindowpanel instance = new Chesswindowpanel();
        boolean expResult = false;
        boolean result = instance.isStalemate();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isDraw method, of class Chesswindowpanel.
     */
    @Test
    public void testIsDraw() {
        System.out.println("isDraw");
        Chesswindowpanel instance = new Chesswindowpanel();
        boolean expResult = false;
        boolean result = instance.isDraw();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of performAIMove method, of class Chesswindowpanel.
     */
    @Test
    public void testPerformAIMove() {
        System.out.println("performAIMove");
        Chesswindowpanel instance = new Chesswindowpanel();
        instance.performAIMove();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of onAITurnButtonPressed method, of class Chesswindowpanel.
     */
    @Test
    public void testOnAITurnButtonPressed() {
        System.out.println("onAITurnButtonPressed");
        Chesswindowpanel instance = new Chesswindowpanel();
        instance.onAITurnButtonPressed();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of launchGame method, of class Chesswindowpanel.
     */
    @Test
    public void testLaunchGame() {
        System.out.println("launchGame");
        Chesswindowpanel instance = new Chesswindowpanel();
        instance.launchGame();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setWhiteCastleK method, of class Chesswindowpanel.
     */
    @Test
    public void testSetWhiteCastleK() {
        System.out.println("setWhiteCastleK");
        boolean value = false;
        Chesswindowpanel instance = new Chesswindowpanel();
        instance.setWhiteCastleK(value);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setWhiteCastleQ method, of class Chesswindowpanel.
     */
    @Test
    public void testSetWhiteCastleQ() {
        System.out.println("setWhiteCastleQ");
        boolean value = false;
        Chesswindowpanel instance = new Chesswindowpanel();
        instance.setWhiteCastleQ(value);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setBlackCastleK method, of class Chesswindowpanel.
     */
    @Test
    public void testSetBlackCastleK() {
        System.out.println("setBlackCastleK");
        boolean value = false;
        Chesswindowpanel instance = new Chesswindowpanel();
        instance.setBlackCastleK(value);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setBlackCastleQ method, of class Chesswindowpanel.
     */
    @Test
    public void testSetBlackCastleQ() {
        System.out.println("setBlackCastleQ");
        boolean value = false;
        Chesswindowpanel instance = new Chesswindowpanel();
        instance.setBlackCastleQ(value);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of testIllegalmove method, of class Chesswindowpanel.
     */
    @Test
    public void testTestIllegalmove() {
        System.out.println("testIllegalmove");
        Chesswindowpanel instance = new Chesswindowpanel();
        instance.testIllegalmove();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of testPromoting method, of class Chesswindowpanel.
     */
    @Test
    public void testTestPromoting() {
        System.out.println("testPromoting");
        Chesswindowpanel instance = new Chesswindowpanel();
        instance.testPromoting();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of copyPieces method, of class Chesswindowpanel.
     */
    @Test
    public void testCopyPieces() {
        System.out.println("copyPieces");
        ArrayList<Piece> src = null;
        ArrayList<Piece> dst = null;
        Chesswindowpanel instance = new Chesswindowpanel();
        instance.copyPieces(src, dst);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setUpInitialPosition method, of class Chesswindowpanel.
     */
    @Test
    public void testSetUpInitialPosition() {
        System.out.println("setUpInitialPosition");
        Chesswindowpanel instance = new Chesswindowpanel();
        instance.setUpInitialPosition();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of run method, of class Chesswindowpanel.
     */
    @Test
    public void testRun() {
        System.out.println("run");
        Chesswindowpanel instance = new Chesswindowpanel();
        instance.run();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of opponentCanCaptureKing method, of class Chesswindowpanel.
     */
    @Test
    public void testOpponentCanCaptureKing() {
        System.out.println("opponentCanCaptureKing");
        Chesswindowpanel instance = new Chesswindowpanel();
        boolean expResult = false;
        boolean result = instance.opponentCanCaptureKing();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isKingInCheck method, of class Chesswindowpanel.
     */
    @Test
    public void testIsKingInCheck() {
        System.out.println("isKingInCheck");
        Chesswindowpanel instance = new Chesswindowpanel();
        boolean expResult = false;
        boolean result = instance.isKingInCheck();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of makeComputerMove method, of class Chesswindowpanel.
     */
    @Test
    public void testMakeComputerMove() {
        System.out.println("makeComputerMove");
        Chesswindowpanel instance = new Chesswindowpanel();
        instance.performAIMove();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of evaluateMove method, of class Chesswindowpanel.
     */
    @Test
    public void testEvaluateMove() {
        System.out.println("evaluateMove");
        Piece p = null;
        int targetCol = 0;
        int targetRow = 0;
        Chesswindowpanel instance = new Chesswindowpanel();
        int expResult = 0;
        int result = instance.evaluateMove(p, targetCol, targetRow);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of paintComponent method, of class Chesswindowpanel.
     */
    @Test
    public void testPaintComponent() {
        System.out.println("paintComponent");
        Graphics g = null;
        Chesswindowpanel instance = new Chesswindowpanel();
        instance.paintComponent(g);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }    
}
                                                                                                                                                                
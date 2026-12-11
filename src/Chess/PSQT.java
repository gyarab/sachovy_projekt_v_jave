            /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Chess;

import Chess.Pieces.piece.Types;

/**
 * Piece-Square Tables (PSQT) pro hodnocení pozic šachových figur.
 * Metoda getPieceTableValue vrací hodnotu z tabulky pro bílou nebo černou figuru.
 * Černé figury používají invertovanou tabulku (řádek 0 = 8. řada).
 * 
 * @author mecova
 */
public class PSQT {
    
    public static void main(String[] args) {
        PSQT table = new PSQT();
        System.out.println("Pawn at b4 = " + table.getPieceTableValue(Types.PAWN, 1, 4, true));
    }

    // Example Knight Table: High values in the center, low on edges
    public static final int[][] KNIGHT_TABLE = {
       {-50,-40,-30,-30,-30,-30,-40,-50},
       {-40,-20,  0,  0,  0,  0,-20,-40},
       {-30,  0, 10, 15, 15, 10,  0,-30},
       {-30,  5, 15, 20, 20, 15,  5,-30},
       {-30,  0, 15, 20, 20, 15,  0,-30},
       {-30,  5, 10, 15, 15, 10,  5,-30},
       {-40,-20,  0,  5,  5,  0,-20,-40},
       {-50,-40,-30,-30,-30,-30,-40,-50}
    };
    
    // Example Bishop Table: High values in the center, low on edges
    public static final int[][] BISHOP_TABLE = {
       {-20,-10,-10,-10,-10,-10,-10,-20},
       {-10,  0,  0,  0,  0,  0,  0,-10},
       {-10,  0,  5, 10, 10,  5,  0,-10},
       {-10,  5,  5, 10, 10,  5,  5,-10},
       {-10,  0, 10, 10, 10, 10,  0,-10},
       {-10, 10, 10, 10, 10, 10, 10,-10},
       {-10,  5,  0,  0,  0,  0,  5,-10},
       {-20,-10,-10,-10,-10,-10,-10,-20}
 
   }; 

    // Example Rook Table: High values in free columns, low in corner fields 
    public static final int[][] ROOK_TABLE = {
        { 0,  0,  0,  0,  0,  0,  0,  0},
        { 5, 10, 10, 10, 10, 10, 10,  5},
        {-5,  0,  0,  0,  0,  0,  0, -5},
        {-5,  0,  0,  0,  0,  0,  0, -5},
        {-5,  0,  0,  0,  0,  0,  0, -5},
        {-5,  0,  0,  0,  0,  0,  0, -5},
        {-5,  0,  0,  0,  0,  0,  0, -5},
        { 0,  0,  0,  5,  5,  0,  0,  0}
    };
    
    // Example Rook Table: High values on castle squares, low in the center
    public static final int[][] KING_TABLE = {
        {-30,-40,-40,-50,-50,-40,-40,-30},
        {-30,-40,-40,-50,-50,-40,-40,-30},
        {-30,-40,-40,-50,-50,-40,-40,-30},
        {-30,-40,-40,-50,-50,-40,-40,-30},
        {-20,-30,-30,-40,-40,-30,-30,-20},
        {-10,-20,-20,-20,-20,-20,-20,-10},
        { 20, 20,  0,  0,  0,  0, 20, 20},
        { 20, 30, 10,  0,  0, 10, 30, 20}
    }; 
    
    
    // Example Queen Table: High values in the center and surroundings, low in the corner fields
    public static final int[][] QUEEN_TABLE = {
        {-20,-10,-10, -5, -5,-10,-10,-20},
        {-10,  0,  0,  0,  0,  0,  0,-10},
        {-10,  0,  5,  5,  5,  5,  0,-10},
        { -5,  0,  5,  5,  5,  5,  0, -5},
        {  0,  0,  5,  5,  5,  5,  0, -5},
        {-10,  5,  5,  5,  5,  5,  0,-10},
        {-10,  0,  5,  0,  0,  0,  0,-10},
        {-20,-10,-10, -5, -5,-10,-10,-20}
    }; 

       
   // Example Pawn Table: High values in the center and surroundings, low in the center on 2nd rank
    public static final int[][] PAWN_TABLE = {
        {0,  0,  0,  0,  0,  0,  0,  0},
        {5,  5,  5,  5,  5,  5,  5,  5},
        {10, 10, 20, 30, 30, 20, 10, 10},
        {5,  5, 10, 25, 25, 10,  5,  5},
        {0,  0,  0, 20, 20,  0,  0,  0},
        {5, -5,-10,  0,  0,-10, -5,  5},
        {5, 10, 10,-20,-20, 10, 10,  5},
        {0,  0,  0,  0,  0,  0,  0,  0}
    }; 
    
    /**
     * Vrací hodnotu PSQT pro danou figuru.
     * @param type typ figury
     * @param row řádek (0=1. řada pro bílého, 7=1. řada pro černého)
     * @param col sloupec (0=a, 7=h)
     * @param isWhite true pokud je figura bílá, false pokud černá
     * @return hodnota PSQT
     */
     
    public int getPieceTableValue(Types type, int col, int row, boolean isWhite) {
    
    if (!isWhite) {
        row = 7 - row; // otočení pro černé
    }
    
    switch(type){
        case PAWN: return PAWN_TABLE[row][col]; 
        case KNIGHT: return KNIGHT_TABLE[row][col];
        case BISHOP: return BISHOP_TABLE[row][col];
        case ROOK: return ROOK_TABLE[row][col];
        case QUEEN: return QUEEN_TABLE[row][col];
        case KING: return KING_TABLE[row][col];
        default: return 0;
    }
}
      
}




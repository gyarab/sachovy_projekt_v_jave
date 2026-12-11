package Chess;

import Chess.Move.MoveFactory;
import Chess.Pieces.piece.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.util.*;
import java.util.List;
import javax.sound.sampled.*;
import javax.swing.*;

public final class Chesswindowpanel extends JPanel implements Runnable {

    // Rozšířené okno pro panel s notací tahů
    public static final int screenWidth = 1320;
    public static final int screenHeight = 810;
    final int FPS = 60;

    KeyHandler keyH = new KeyHandler();
    Thread gameThread;
    Chessboard board = Chessboard.createStandardBoard();
    Mouse mouse = new Mouse();
    Move bestMove;
    MoveStrategy ai = new StockfishStrategy("stockfish", 400, 1);

    // Pieces
    public static ArrayList<Piece> pieces = new ArrayList<>();
    public static ArrayList<Piece> simPieces = new ArrayList<>();
    public static ArrayList<Piece> boardPieces = new ArrayList<>();
    public static ArrayList<Piece> simBoardPieces = new ArrayList<>();
    
    // --- Šachové hodiny (časovač) ---
    private static final long VYCHOZI_CAS_MS = 5 * 60 * 1000L; // 5 minut (změň dle potřeby)
    private static final long INKREMENT_MS = 3 * 1000L;        // +3 sekundy za každý tah (Fischer)
    private long casBilyMs = VYCHOZI_CAS_MS;
    private long casCernyMs = VYCHOZI_CAS_MS;
    private long posledniTickCas = System.nanoTime();
    private boolean casovacAktivni = false;

    // --- Legální tahy pro tečky (počítá se bezpečně jen při uchopení figurky) ---
    private final List<int[]> legalniTahy = new ArrayList<>();
    private Piece posledniZkontrolovanaFigura = null;

    // --- Historie tahů v notaci ---
    private final List<String> notaceTahu = new ArrayList<>();
    private JTextArea textNotace;
    private JScrollPane scrollNotace;
    private int vychoziCol = -1, vychoziRow = -1;

    // --- Move replay ---
    private record Snimek(Image image, int col, int row, Types type, int color) {}
    private final List<List<Snimek>> historiePozic = new ArrayList<>();
    private int zobrazenyTah = 0;
    private volatile boolean prohlizim = false;
    private JButton btnPrvni, btnZpet, btnVpred, btnPosledni;

    ArrayList<Piece> promotedP = new ArrayList<>();
    Piece activeP;
    Piece checkingP;
    public static Piece castlingP;

    // Color
    public static final int WHITE = 0;
    public static final int BLACK = 1;
    int currentColor = WHITE;

    // BOOLEANS
    boolean canMove;
    boolean validSquare;
    boolean promotion;
    boolean gameover;
    boolean stalemate;
    boolean draw;
    boolean isVsComputer = false;

    // --- Ovládání kliknutím i tažením ---
    private boolean predchoziStiskMysi = false;
    private boolean tahamMysi = false;

    private boolean whiteCastleK, whiteCastleQ, blackCastleK, blackCastleQ;
    int computerColor = BLACK;
    private final Map<String, Integer> positionHistory = new HashMap<>();

    public Chesswindowpanel() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(new Color(40, 40, 40));
        this.setDoubleBuffered(true);
        this.addKeyListener(keyH);
        this.setFocusable(true);
        addMouseMotionListener(mouse);
        addMouseListener(mouse);
        setLayout(null);

        // Tlačítka pro krokování historie
        btnPrvni = vytvorTlacitko("«", 840, () -> prejdiNaTah(0));
        btnZpet = vytvorTlacitko("‹", 892, () -> prejdiNaTah(zobrazenyTah - 1));
        btnVpred = vytvorTlacitko("›", 944, () -> prejdiNaTah(zobrazenyTah + 1));
        btnPosledni = vytvorTlacitko("»", 996, () -> prejdiNaTah(historiePozic.size() - 1));

        klavesa("LEFT", () -> prejdiNaTah(zobrazenyTah - 1));
        klavesa("RIGHT", () -> prejdiNaTah(zobrazenyTah + 1));
        klavesa("HOME", () -> prejdiNaTah(0));
        klavesa("END", () -> prejdiNaTah(historiePozic.size() - 1));

        initNotacePanel();
        setUpInitialPosition();
        copyPieces(pieces, simPieces);
        initButtons();
        initKeyBindings(this);
        zaznamenejPozici(true);

        this.board = Chessboard.createStandardBoard();
        this.currentColor = WHITE;
    }

    private void initNotacePanel() {
        JLabel nadpisNotace = new JLabel("Notation");
        nadpisNotace.setBounds(1080, 25, 200, 30);
        nadpisNotace.setForeground(Color.WHITE);
        nadpisNotace.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        add(nadpisNotace);

        textNotace = new JTextArea();
        textNotace.setEditable(false);
        textNotace.setFocusable(false);
        textNotace.setBackground(new Color(55, 55, 55));
        textNotace.setForeground(new Color(235, 235, 235));
        textNotace.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
        textNotace.setMargin(new Insets(10, 10, 10, 10));

        scrollNotace = new JScrollPane(textNotace);
        scrollNotace.setBounds(1080, 65, 210, 695);
        scrollNotace.setBorder(BorderFactory.createLineBorder(new Color(175, 115, 70), 2));
        add(scrollNotace);
    }

    // =========================================================================
    // BEZPEČNÝ VÝPOČET LEGÁLNÍCH TAHŮ PRO TEČKY (bez poškození hittingP/castlingP)
    // =========================================================================
    private void spocitejLegalniTahy(Piece figura) {
        legalniTahy.clear();
        if (figura == null) {
            return;
        }

        int zalohaCol = figura.col;
        int zalohaRow = figura.row;
        int zalohaX = figura.x;
        int zalohaY = figura.y;
        Piece zalohaHitting = figura.hittingP;
        Piece zalohaCastling = castlingP;

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                if (c == zalohaCol && r == zalohaRow) {
                    continue;
                }

                // Obnovíme čistý stav před každým testovaným políčkem
                copyPieces(pieces, simPieces);
                figura.col = zalohaCol;
                figura.row = zalohaRow;
                figura.hittingP = null;
                castlingP = null;

                if (figura.canMove(c, r)) {
                    boolean brani = (figura.hittingP != null);
                    if (brani) {
                        simPieces.remove(figura.hittingP);
                    }

                    // Dočasně přesuneme figurku na testované pole pro kontrolu šachu
                    figura.col = c;
                    figura.row = r;

                    // U rošády dočasně posuneme i věž, aby kontrola šachu odpovídala realitě
                    int vezZalohaCol = -1;
                    if (castlingP != null) {
                        vezZalohaCol = castlingP.col;
                        castlingP.col = (castlingP.col == 0) ? 3 : 5;
                    }

                    boolean legalni = !isIlegalmove(figura) && !opponentCanCaptureKing();

                    // Vrátíme věž zpět
                    if (castlingP != null && vezZalohaCol != -1) {
                        castlingP.col = vezZalohaCol;
                    }

                    if (legalni) {
                        // Uložíme [col, row, 1 = braní / 0 = prázdné pole]
                        legalniTahy.add(new int[]{c, r, brani ? 1 : 0});
                    }
                }
            }
        }

        // Kompletní obnova původního stavu figurky i globálních proměnných
        copyPieces(pieces, simPieces);
        figura.col = zalohaCol;
        figura.row = zalohaRow;
        figura.x = zalohaX;
        figura.y = zalohaY;
        figura.hittingP = zalohaHitting;
        castlingP = zalohaCastling;
    }

    // =========================================================================
    // FORMÁTOVÁNÍ ALGEBRAICKÉ NOTACE (např. e2–e4, Jf3, exd5, O-O, Dd8#)
    // =========================================================================
    private String poleNaText(int col, int row) {
        char sloupec = (char) ('a' + col);
        int radek = 8 - row;
        return "" + sloupec + radek;
    }

    private String znakFigury(Types type) {
        return switch (type) {
            case KING ->
                "K";
            case QUEEN ->
                "D";
            case ROOK ->
                "V";
            case BISHOP ->
                "S";
            case KNIGHT ->
                "J";
            case PAWN ->
                "";
        };
    }

    private void pridejZaznamTahu(Piece figura, int zCol, int zRow, int naCol, int naRow,
            boolean brani, boolean rosadaMala, boolean rosadaVelka,
            Types promenaTyp, boolean sach, boolean mat) {
        String zapis;
        if (rosadaMala) {
            zapis = "O-O";
        } else if (rosadaVelka) {
            zapis = "O-O-O";
        } else {
            String oddelovac = brani ? "x" : "–";
            zapis = znakFigury(figura.type) + poleNaText(zCol, zRow) + oddelovac + poleNaText(naCol, naRow);
            if (promenaTyp != null) {
                zapis += "=" + znakFigury(promenaTyp);
            }
        }

        if (mat) {
            zapis += "#";
        } else if (sach) {
            zapis += "+";
        }

        notaceTahu.add(zapis);
        aktualizujTextNotace();
    }

    private void aktualizujTextNotace() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < notaceTahu.size(); i += 2) {
            int cisloTahu = (i / 2) + 1;
            String bilyTah = notaceTahu.get(i);
            String cernyTah = (i + 1 < notaceTahu.size()) ? notaceTahu.get(i + 1) : "";
            sb.append(String.format("%-3s %-9s %s%n", cisloTahu + ".", bilyTah, cernyTah));
        }
        SwingUtilities.invokeLater(() -> {
            textNotace.setText(sb.toString());
            textNotace.setCaretPosition(textNotace.getDocument().getLength());
        });
    }

    // =========================================================================
    // HERNÍ SMYČKA A LOGIKA
    // =========================================================================
    public void launchGame() {
        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void run() {
        double drawInterval = 1000000000.0 / FPS;
        double nextDrawTime = System.nanoTime() + drawInterval;

        while (gameThread != null) {
            update();
            repaint();

            try {
                double remainingTime = (nextDrawTime - System.nanoTime()) / 1000000.0;
                if (remainingTime < 0) {
                    remainingTime = 0;
                    nextDrawTime = System.nanoTime();
                }
                Thread.sleep((long) remainingTime);
                nextDrawTime += drawInterval;
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void update() {
        if (prohlizim) {
            return;
        }
        
        // Aktualizace šachových hodin
        long ted = System.nanoTime();
        long uplynuloMs = (ted - posledniTickCas) / 1_000_000L;
        posledniTickCas = ted;

        if (casovacAktivni && !gameover && !stalemate && !draw && !promotion) {
            if (currentColor == WHITE) {
                casBilyMs -= uplynuloMs;
                if (casBilyMs <= 0) {
                    casBilyMs = 0;
                    gameover = true;
                    currentColor = BLACK; // Černý vyhrál na čas
                    JOptionPane.showMessageDialog(this, "White ran out of time! Black wins.", "Time Out", JOptionPane.INFORMATION_MESSAGE);
                }
            } else {
                casCernyMs -= uplynuloMs;
                if (casCernyMs <= 0) {
                    casCernyMs = 0;
                    gameover = true;
                    currentColor = WHITE; // Bílý vyhrál na čas
                    JOptionPane.showMessageDialog(this, "Black ran out of time! White wins.", "Time Out", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        }

        boolean praveStisknuto = mouse.pressed && !predchoziStiskMysi;
        boolean praveUvolneno = !mouse.pressed && predchoziStiskMysi;
        predchoziStiskMysi = mouse.pressed;

        if (promotion) {
            if (praveStisknuto) {
                promoting();
            }
            return;
        }

        if (gameover || stalemate || draw) {
            return;
        }

        int mysCol = mouse.x / Chessboard.SQUARE_SIZE;
        int mysRow = mouse.y / Chessboard.SQUARE_SIZE;

        // 1. OKAMŽIK STISKU TLAČÍTKA MYŠI
        if (praveStisknuto) {
            // Hledáme, zda hráč klikl na svou vlastní figurku
            Piece kliknutaVlastniFigura = null;
            for (Piece piece : simPieces) {
                if (piece.color == currentColor && piece.col == mysCol && piece.row == mysRow) {
                    kliknutaVlastniFigura = piece;
                    break;
                }
            }

            if (kliknutaVlastniFigura != null) {
                // Vybrali jsme novou figurku (nebo znovu klikli na již vybranou)
                if (activeP != null && activeP != kliknutaVlastniFigura) {
                    activeP.resetPosition();
                    copyPieces(pieces, simPieces);
                }
                activeP = kliknutaVlastniFigura;
                vychoziCol = activeP.col;
                vychoziRow = activeP.row;
                tahamMysi = false;

                if (posledniZkontrolovanaFigura != activeP) {
                    spocitejLegalniTahy(activeP);
                    posledniZkontrolovanaFigura = activeP;
                }
            } else if (activeP != null) {
                // Už máme vybranou figurku a klikli jsme na cílové (nebo prázdné/soupeřovo) pole
                simulate();
                if (validSquare) {
                    provedPotvrzenyTah();
                } else {
                    // Kliknutí na neplatné pole zruší výběr i tečky
                    zrusVyberFigury();
                }
            }
        }

        // 2. DRŽENÍ TLAČÍTKA MYŠI (klasické přetahování figurky)
        if (mouse.pressed && activeP != null) {
            // Začneme figurku posouvat za kurzorem, až když se myš pohne na jiné pole
            // nebo se výrazněji vychýlí ze středu
            if (mysCol != vychoziCol || mysRow != vychoziRow) {
                tahamMysi = true;
            }
            if (tahamMysi) {
                simulate();
            }
        }

        // 3. OKAMŽIK UVOLNĚNÍ TLAČÍTKA MYŠI
        if (praveUvolneno && activeP != null) {
            if (tahamMysi) {
                // Hráč figurku přetáhl na jiné pole a pustil myš
                if (validSquare) {
                    provedPotvrzenyTah();
                } else {
                    zrusVyberFigury();
                }
                tahamMysi = false;
            } else {
                // Hráč jen klikl a pustil myš na stejném poli -> figurka zůstane vybraná i s tečkami!
                copyPieces(pieces, simPieces);
                activeP.resetPosition();
                canMove = false;
                validSquare = false;
            }
        }
    }

    private void zrusVyberFigury() {
        if (activeP != null) {
            copyPieces(pieces, simPieces);
            activeP.resetPosition();
            activeP = null;
        }
        legalniTahy.clear();
        posledniZkontrolovanaFigura = null;
        canMove = false;
        validSquare = false;
        tahamMysi = false;
    }

    private void provedPotvrzenyTah() {
        boolean byloBrani = (activeP.hittingP != null);
        boolean rosadaMala = (castlingP != null && castlingP.pceCol == 7);
        boolean rosadaVelka = (castlingP != null && castlingP.pceCol == 0);
        int cilCol = activeP.col;
        int cilRow = activeP.row;

        copyPieces(simPieces, pieces);
        activeP.updatePosition();
        if (castlingP != null) {
            castlingP.updatePosition();
        }

        legalniTahy.clear();
        posledniZkontrolovanaFigura = null;
        tahamMysi = false;

        if (canBePromoted()) {
            if (!isVsComputer || currentColor != computerColor) {
                promotion = true;
                return;
            }
        }

        dokonciTah(activeP, vychoziCol, vychoziRow, cilCol, cilRow,
                byloBrani, rosadaMala, rosadaVelka, null);
    }

    private void dokonciTah(Piece tahnouciFigura, int zCol, int zRow, int naCol, int naRow,
            boolean byloBrani, boolean rosadaMala, boolean rosadaVelka, Types promenaTyp) {
        boolean sach = isKingInCheck();
        boolean mat = sach && Checkmate();
        boolean pat = !sach && Stalemate();

        // Přehrání zvuku
        if (mat || sach) {
            SoundPlayer.playCheck();
        } else if (byloBrani) {
            SoundPlayer.playCapture();
        } else {
            SoundPlayer.playMove();
        }

        // Zápis do notace
        pridejZaznamTahu(tahnouciFigura, zCol, zRow, naCol, naRow,
                byloBrani, rosadaMala, rosadaVelka, promenaTyp, sach, mat);

        if (mat) {
            gameover = true;
            activeP = null;
            zaznamenejPozici(false);
        } else if (pat) {
            stalemate = true;
            activeP = null;
            zaznamenejPozici(false);
        } else {
            changePlayer();
        }
    }

    private void simulate() {
        canMove = false;
        validSquare = false;

        copyPieces(pieces, simPieces);
        if (castlingP != null) {
            castlingP.col = castlingP.pceCol;
            castlingP.x = castlingP.getX(castlingP.col);
            castlingP = null;
        }

        activeP.x = mouse.x - Chessboard.HALF_SQUARE_SIZE;
        activeP.y = mouse.y - Chessboard.HALF_SQUARE_SIZE;
        activeP.col = activeP.getCol();
        activeP.row = activeP.getRow();
        activeP.hittingP = null;

        if (activeP.canMove(activeP.col, activeP.row)) {
            canMove = true;
            if (activeP.hittingP != null) {
                simPieces.remove(activeP.hittingP);
            }
            checkCastling();
            if (!isIlegalmove(activeP) && !opponentCanCaptureKing()) {
                validSquare = true;
            }
        }
    }

    private boolean isIlegalmove(Piece king) {
        if (king.type == Types.KING) {
            for (Piece piece : simPieces) {
                if (piece != king && piece.color != king.color && piece.canMove(king.col, king.row)) {
                    return true;
                }
            }
        }
        return false;
    }

    boolean opponentCanCaptureKing() {
        Piece king = getKing(false);
        if (king != null) {
            for (Piece piece : simPieces) {
                if (piece.color != king.color && piece.canMove(king.col, king.row)) {
                    return true;
                }
            }
        }
        return false;
    }

    // OPRAVA: Kontroluje všechny figurky (odhalí i odkrytý šach a šach rošádou)
    boolean isKingInCheck() {
        Piece king = getKing(true);
        if (king != null) {
            for (Piece p : pieces) {
                if (p.color == currentColor && p.canMove(king.col, king.row)) {
                    checkingP = p;
                    return true;
                }
            }
        }
        checkingP = null;
        return false;
    }

    private Piece getKing(boolean opponent) {
        for (Piece piece : simPieces) {
            if (piece.type == Types.KING) {
                if (opponent && piece.color != currentColor) {
                    return piece;
                }
                if (!opponent && piece.color == currentColor) {
                    return piece;
                }
            }
        }
        return null;
    }

    // OPRAVA: Pat nastane vždy, když soupeř není v šachu a nemá žádný legální tah žádnou figurkou
    private boolean Stalemate() {
        int souperBarva = (currentColor == WHITE) ? BLACK : WHITE;
        List<Piece> kopieSouperovychFigur = new ArrayList<>();
        for (Piece p : pieces) {
            if (p.color == souperBarva) {
                kopieSouperovychFigur.add(p);
            }
        }

        for (Piece p : kopieSouperovychFigur) {
            int zCol = p.col, zRow = p.row;
            for (int r = 0; r < 8; r++) {
                for (int c = 0; c < 8; c++) {
                    if (c == zCol && r == zRow) {
                        continue;
                    }
                    copyPieces(pieces, simPieces);
                    p.col = zCol;
                    p.row = zRow;
                    p.hittingP = null;

                    if (p.canMove(c, r)) {
                        if (p.hittingP != null) {
                            simPieces.remove(p.hittingP);
                        }
                        p.col = c;
                        p.row = r;

                        // Zkontrolujeme, zda po tomto tahu nezůstane soupeřův král v šachu
                        Piece souperKral = getKing(true);
                        boolean kralVOhrozeni = false;
                        if (souperKral != null) {
                            for (Piece utocnik : simPieces) {
                                if (utocnik.color == currentColor && utocnik.canMove(souperKral.col, souperKral.row)) {
                                    kralVOhrozeni = true;
                                    break;
                                }
                            }
                        }

                        p.col = zCol;
                        p.row = zRow;
                        copyPieces(pieces, simPieces);

                        if (!kralVOhrozeni) {
                            return false; // Existuje alespoň jeden legální tah
                        }
                    }
                }
            }
        }
        return true;
    }

    private boolean Checkmate() {
        Piece king = getKing(true);
        if (king == null || checkingP == null) {
            return false;
        }
        if (kingCanMove(king)) {
            return false;
        }

        if (checkingP instanceof Knight) {
            for (Piece piece : simPieces) {
                if (piece.color == king.color && piece.canMove(checkingP.col, checkingP.row)) {
                    return false;
                }
            }
        } else {
            int colDif = Math.abs(checkingP.col - king.col);
            int rowDif = Math.abs(checkingP.row - king.row);

            if (colDif == 0) {
                int step = (checkingP.row < king.row) ? 1 : -1;
                for (int row = checkingP.row; row != king.row; row += step) {
                    if (muzeBlokovatNeboVzit(king, checkingP.col, row)) {
                        return false;
                    }
                }
            } else if (rowDif == 0) {
                int step = (checkingP.col < king.col) ? 1 : -1;
                for (int col = checkingP.col; col != king.col; col += step) {
                    if (muzeBlokovatNeboVzit(king, col, checkingP.row)) {
                        return false;
                    }
                }
            } else if (colDif == rowDif) {
                int stepC = (checkingP.col < king.col) ? 1 : -1;
                int stepR = (checkingP.row < king.row) ? 1 : -1;
                for (int col = checkingP.col, row = checkingP.row; col != king.col; col += stepC, row += stepR) {
                    if (muzeBlokovatNeboVzit(king, col, row)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private boolean muzeBlokovatNeboVzit(Piece king, int targetCol, int targetRow) {
        for (Piece piece : simPieces) {
            if (piece != king && piece.color == king.color && piece.canMove(targetCol, targetRow)) {
                return true;
            }
        }
        return false;
    }

    private boolean kingCanMove(Piece king) {
        int[] dirs = {-1, 0, 1};
        for (int dc : dirs) {
            for (int dr : dirs) {
                if (dc == 0 && dr == 0) {
                    continue;
                }
                if (isValidMove(king, dc, dr)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isValidMove(Piece king, int colPlus, int rowPlus) {
        boolean isValidMove = false;
        king.col += colPlus;
        king.row += rowPlus;
        king.hittingP = null;

        if (king.canMove(king.col, king.row)) {
            if (king.hittingP != null) {
                simPieces.remove(king.hittingP);
            }
            if (!isIlegalmove(king)) {
                isValidMove = true;
            }
        }
        king.resetPosition();
        copyPieces(pieces, simPieces);
        return isValidMove;
    }

    private void checkCastling() {
        if (castlingP != null) {
            if (castlingP.col == 0) {
                castlingP.col += 3;
            } else if (castlingP.col == 7) {
                castlingP.col -= 2;
            }
            castlingP.x = castlingP.getX(castlingP.col);
        }
    }

    private void changePlayer() {
        
        if (!casovacAktivni) {
            casovacAktivni = true;
            posledniTickCas = System.nanoTime();
        } else {
            // Přičteme inkrement hráči, který právě dotáhl
            if (currentColor == WHITE) {
                casBilyMs += INKREMENT_MS;
            } else {
                casCernyMs += INKREMENT_MS;
            }
        }
        
        zaznamenejPozici(false);

        if (currentColor == WHITE) {
            currentColor = BLACK;
            pieces.stream().filter(p -> p.color == BLACK).forEach(p -> p.twoStepped = false);
        } else {
            currentColor = WHITE;
            pieces.stream().filter(p -> p.color == WHITE).forEach(p -> p.twoStepped = false);
        }

        String boardState = getBoardState();
        int count = positionHistory.getOrDefault(boardState, 0) + 1;
        positionHistory.put(boardState, count);

        if (count >= 3 && !stalemate && !gameover) {
            draw = true;
            JOptionPane.showMessageDialog(this,
                    "The same position occurred three times.\nThe game ends in a draw.",
                    "Draw - Threefold Repetition", JOptionPane.INFORMATION_MESSAGE);
            repaint();
            return;
        }

        // Nedostatečný materiál pro mat
        if (!stalemate && !gameover) {
            int kingCount = 0, bishopCount = 0, knightCount = 0, totalPieces = 0;
            for (Piece p : simPieces) {
                totalPieces++;
                if (p.type == Types.KING) {
                    kingCount++;
                } else if (p.type == Types.BISHOP) {
                    bishopCount++;
                } else if (p.type == Types.KNIGHT) {
                    knightCount++;
                }
            }
            boolean insufficient = (totalPieces == 2 && kingCount == 2)
                    || (totalPieces == 3 && kingCount == 2 && (bishopCount == 1 || knightCount == 1))
                    || (totalPieces == 4 && kingCount == 2 && knightCount == 2)
                    || (totalPieces == 4 && kingCount == 2 && knightCount == 1 && bishopCount == 1);

            if (insufficient) {
                draw = true;
                JOptionPane.showMessageDialog(this,
                        "Draw – insufficient material for the checkmate.",
                        "Draw", JOptionPane.INFORMATION_MESSAGE);
                repaint();
            }
        }

        activeP = null;
        if (isVsComputer && currentColor == computerColor && !gameover && !stalemate && !draw) {
            new Thread(() -> {
                try {
                    Thread.sleep(600);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                performAIMove();
            }).start();
        }
    }

    private boolean canBePromoted() {
        if (activeP != null && activeP.type == Types.PAWN) {
            if ((currentColor == WHITE && activeP.row == 0) || (currentColor == BLACK && activeP.row == 7)) {
                promotedP.clear();
                promotedP.add(new Queen(currentColor, 9, 2, true));
                promotedP.add(new Rook(currentColor, 9, 3, true));
                promotedP.add(new Bishop(currentColor, 9, 4, true));
                promotedP.add(new Knight(currentColor, 9, 5, true));
                for (int i = 0; i < promotedP.size(); i++) {
                    Piece p = promotedP.get(i);
                    p.x = 850 + (i % 2) * Chessboard.SQUARE_SIZE;
                    p.y = 70 + (i / 2) * Chessboard.SQUARE_SIZE;
                }
                return true;
            }
        }
        return false;
    }

    private void promoting() {
        if (mouse.pressed) {
            for (Piece piece : promotedP) {
                if (mouse.x >= piece.x && mouse.x < piece.x + Chessboard.SQUARE_SIZE
                        && mouse.y >= piece.y && mouse.y < piece.y + Chessboard.SQUARE_SIZE) {
                    Piece novaFigura = switch (piece.type) {
                        case ROOK ->
                            new Rook(currentColor, activeP.col, activeP.row, true);
                        case QUEEN ->
                            new Queen(currentColor, activeP.col, activeP.row, true);
                        case BISHOP ->
                            new Bishop(currentColor, activeP.col, activeP.row, true);
                        case KNIGHT ->
                            new Knight(currentColor, activeP.col, activeP.row, true);
                        default ->
                            null;
                    };
                    if (novaFigura != null && activeP != null) {
                        int cilCol = activeP.col;
                        int cilRow = activeP.row;
                        boolean byloBrani = (activeP.hittingP != null);
                        Piece puvodniPesec = activeP;

                        simPieces.remove(activeP);
                        simPieces.add(novaFigura);
                        copyPieces(simPieces, pieces);

                        promotion = false;
                        dokonciTah(puvodniPesec, vychoziCol, vychoziRow, cilCol, cilRow,
                                byloBrani, false, false, novaFigura.type);
                        break;
                    }
                }
            }
        }
    }

    // =========================================================================
    // AI TAH + ZÁPIS NOTACE A ZVUKU PRO AI
    // =========================================================================
    public void performAIMove() {
        if (gameover || stalemate || draw) {
            return;
        }

        board = buildBoardFromGUI();
        Move bestMove = this.ai.execute(board, 3);
        System.out.println("AI zvolila tah: " + bestMove);

        if (bestMove == null || bestMove == MoveFactory.getNullMove()) {
            System.err.println("CHYBA: AI nevrátila žádný tah (zkontroluj cestu ke Stockfishu)!");
            return;
        }

        Piece movedPiece = bestMove.getMovedPiece();
        int zCol = movedPiece.getPiecePosition() % 8;
        int zRow = movedPiece.getPiecePosition() / 8;
        int naCol = bestMove.getDestinationCoordinate() % 8;
        int naRow = bestMove.getDestinationCoordinate() / 8;
        boolean byloBrani = bestMove.isAttack();

        MoveTransition transition = board.currentPlayer().makeMove(bestMove);
        if (transition.getMoveStatus().isDone()) {
            board = transition.getToBoard();
            syncGUIWithEngineBoard();

            boolean sach = isKingInCheck();
            boolean mat = sach && Checkmate();
            boolean pat = !sach && Stalemate();

            if (mat || sach) {
                SoundPlayer.playCheck();
            } else if (byloBrani) {
                SoundPlayer.playCapture();
            } else {
                SoundPlayer.playMove();
            }

            pridejZaznamTahu(movedPiece, zCol, zRow, naCol, naRow,
                    byloBrani, false, false, null, sach, mat);

            if (mat) {
                gameover = true;
                zaznamenejPozici(false);
            } else if (pat) {
                stalemate = true;
                zaznamenejPozici(false);
            } else {
                changePlayer();
            }
            repaint();
        }
    }

    public void syncGUIWithEngineBoard() {
        pieces.clear();
        simPieces.clear();
        for (Piece p : board.getAllPieces()) {
            if (p != null) {
                int c = p.getPiecePosition() % 8;
                int r = p.getPiecePosition() / 8;
                int guiColor = p.getPieceAllegiance().isWhite() ? WHITE : BLACK;
                Piece guiPiece = switch (p.getPieceType()) {
                    case PAWN ->
                        new Pawn(guiColor, c, r, false);
                    case ROOK ->
                        new Rook(guiColor, c, r, false);
                    case KNIGHT ->
                        new Knight(guiColor, c, r, false);
                    case BISHOP ->
                        new Bishop(guiColor, c, r, false);
                    case QUEEN ->
                        new Queen(guiColor, c, r, false);
                    case KING ->
                        new King(guiColor, c, r, false);
                };
                pieces.add(guiPiece);
            }
        }
        copyPieces(pieces, simPieces);
    }

    public Chessboard buildBoardFromGUI() {
        Chessboard.Builder builder = new Chessboard.Builder();

        for (Piece p : pieces) {
            if (p == null) {
                continue;
            }
            int coord = p.row * 8 + p.col;
            Alliance alliance = (p.color == WHITE) ? Alliance.WHITE : Alliance.BLACK;
            boolean isFirstMove = !p.hasmoved;

            Piece enginePiece = switch (p.type) {
                case PAWN ->
                    new Pawn(alliance, coord, isFirstMove);
                case ROOK ->
                    new Rook(alliance, coord, isFirstMove);
                case KNIGHT ->
                    new Knight(alliance, coord, isFirstMove);
                case BISHOP ->
                    new Bishop(alliance, coord, isFirstMove);
                case QUEEN ->
                    new Queen(alliance, coord, isFirstMove);
                case KING ->
                    new King(alliance, coord, isFirstMove);
            };
            builder.setPiece(enginePiece);
        }

        builder.setMoveMaker(currentColor == WHITE ? Alliance.WHITE : Alliance.BLACK);
        return builder.build();
    }

    // =========================================================================
    // VYKRESLOVÁNÍ (VČETNĚ TEČEK LEGÁLNÍCH TAHŮ)
    // =========================================================================
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        board.draw(g2);

        int indexTahu = prohlizim ? zobrazenyTah : historiePozic.size() - 1;
        g2.setColor(new Color(255, 220, 0, 90));
        for (int pole : zmenenaPole(indexTahu)) {
            g2.fillRect((pole % 8) * Chessboard.SQUARE_SIZE, (pole / 8) * Chessboard.SQUARE_SIZE,
                    Chessboard.SQUARE_SIZE, Chessboard.SQUARE_SIZE);
        }

        if (prohlizim) {
            for (Snimek s : historiePozic.get(zobrazenyTah)) {
                g2.drawImage(s.image(), s.col() * Chessboard.SQUARE_SIZE, s.row() * Chessboard.SQUARE_SIZE,
                        Chessboard.SQUARE_SIZE, Chessboard.SQUARE_SIZE, null);
            }
            g2.setFont(new Font(Font.SERIF, Font.PLAIN, 32));
            g2.setColor(Color.white);
            g2.drawString("Pozice " + zobrazenyTah + " / " + (historiePozic.size() - 1), 840, 60);
            return;
        }

        if (checkingP != null && checkingP.color != currentColor) {
            for (Piece p : pieces) {
                if (p.type == Types.KING && p.color == currentColor) {
                    int s = Chessboard.SQUARE_SIZE;
                    float cx = p.col * s + s / 2f, cy = p.row * s + s / 2f;
                    g2.setPaint(new RadialGradientPaint(cx, cy, s * 0.6f, new float[]{0f, 1f},
                            new Color[]{new Color(255, 0, 0, 220), new Color(255, 0, 0, 0)}));
                    g2.fillRect(p.col * s, p.row * s, s, s);
                }
            }
        }

        // Vykreslení figurek
        for (Piece p : simPieces) {
            if (p != activeP) {
                p.draw(g2);
            }
        }

        // Zvýraznění pole pod vybranou figurkou (užitečné při ovládání kliknutím)
        if (activeP != null) {
            g2.setColor(new Color(255, 255, 100, 110));
            g2.fillRect(vychoziCol * Chessboard.SQUARE_SIZE, vychoziRow * Chessboard.SQUARE_SIZE,
                    Chessboard.SQUARE_SIZE, Chessboard.SQUARE_SIZE);
        }

        // Vykreslení teček legálních tahů
        if (activeP != null && !legalniTahy.isEmpty()) {
            int s = Chessboard.SQUARE_SIZE;
            for (int[] tah : legalniTahy) {
                int c = tah[0];
                int r = tah[1];
                boolean jeBrani = (tah[2] == 1);

                if (jeBrani) {
                    // Kroužek kolem soupeřovy figurky
                    g2.setColor(new Color(220, 40, 40, 170));
                    g2.setStroke(new BasicStroke(6f));
                    g2.drawOval(c * s + 8, r * s + 8, s - 16, s - 16);
                } else {
                    // Plná tečka uprostřed prázdného pole
                    g2.setColor(new Color(40, 40, 40, 120));
                    int prumer = 28;
                    g2.fillOval(c * s + (s - prumer) / 2, r * s + (s - prumer) / 2, prumer, prumer);
                }
            }
        }

        if (activeP != null) {
            if (canMove) {
                if (isIlegalmove(activeP) || opponentCanCaptureKing()) {
                    g2.setColor(Color.red);
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f));
                    g2.fillRect(activeP.col * Chessboard.SQUARE_SIZE, activeP.row * Chessboard.SQUARE_SIZE,
                            Chessboard.SQUARE_SIZE, Chessboard.SQUARE_SIZE);
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
                } else {
                    g2.setColor(Color.white);
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
                    g2.fillRect(activeP.col * Chessboard.SQUARE_SIZE, activeP.row * Chessboard.SQUARE_SIZE,
                            Chessboard.SQUARE_SIZE, Chessboard.SQUARE_SIZE);
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
                }
            }
            activeP.draw(g2);
        }

        // Stavový text
        g2.setFont(new Font(Font.SERIF, Font.PLAIN, 36));
        g2.setColor(Color.white);

        if (promotion) {
            g2.drawString("Promote to:", 840, 50);
            for (Piece p : promotedP) {
                g2.drawImage(p.image, p.x, p.y, Chessboard.SQUARE_SIZE, Chessboard.SQUARE_SIZE, null);
            }
        } else {
            g2.drawString(currentColor == WHITE ? "White's move" : "Black's move", 840, 60);
            nakresliCasovac(g2);
            if (checkingP != null && checkingP.color != currentColor) {
                g2.setColor(Color.red);
                g2.drawString("The King", 840, 120);
                g2.drawString("is in check!", 840, 165);
            }
        }

        if (gameover) {
            nakresliVysledek(g2, currentColor == WHITE ? "White wins" : "Black wins");
        } else if (stalemate) {
            nakresliVysledek(g2, "Stalemate");
        } else if (draw) {
            nakresliVysledek(g2, "Draw");
        }
    }

    // =========================================================================
    // TLAČÍTKA, RESTART A POMOCNÉ METODY
    // =========================================================================
    private void initButtons() {
        createButton();
        createButton2();
        createButton3();
        createButton4();
        createButton5();
    }

    private void createButton() {
        JButton remizButton = new JButton("Offer a draw");
        remizButton.setBounds(845, 650, 200, 50);
        remizButton.setFont(new Font(Font.SERIF, Font.BOLD, 20));
        nastylujTlacitko(remizButton);
        remizButton.addActionListener(e -> {
            if (!gameover && !stalemate && !draw) {
                int option = JOptionPane.showConfirmDialog(this, "Opponent offers a draw. Accept?", "Offer a draw", JOptionPane.YES_NO_OPTION);
                if (option == JOptionPane.YES_OPTION) {
                    draw = true;
                    repaint();
                }
            }
        });
        this.add(remizButton);
    }

    private void createButton2() {
        JButton giveupButton = new JButton("Give up");
        giveupButton.setBounds(845, 710, 200, 50);
        giveupButton.setFont(new Font(Font.SERIF, Font.BOLD, 20));
        nastylujTlacitko(giveupButton);
        giveupButton.addActionListener(e -> {
            if (!gameover && !stalemate && !draw) {
                int option = JOptionPane.showConfirmDialog(this, "Are you sure you want to give up?", "Give up", JOptionPane.YES_NO_OPTION);
                if (option == JOptionPane.YES_OPTION) {
                    gameover = true;
                    String winner = (currentColor == WHITE) ? "Black wins by resignation" : "White wins by resignation";
                    currentColor = (currentColor == WHITE) ? BLACK : WHITE;
                    JOptionPane.showMessageDialog(this, winner, "Game Over", JOptionPane.INFORMATION_MESSAGE);
                    repaint();
                }
            }
        });
        this.add(giveupButton);
    }

    private void createButton3() {
        JButton newGameButton = new JButton("New game");
        newGameButton.setBounds(845, 540, 200, 50);
        newGameButton.setFont(new Font(Font.SERIF, Font.BOLD, 20));
        nastylujTlacitko(newGameButton);
        newGameButton.addActionListener(e -> {
            int option = JOptionPane.showConfirmDialog(this, "Do you really want to start a new game?", "New game", JOptionPane.YES_NO_OPTION);
            if (option == JOptionPane.YES_OPTION) {
                this.isVsComputer = false;
                restartGame(true);
            }
        });
        this.add(newGameButton);
    }

    private void createButton4() {
        JButton compButton = new JButton("Play vs PC");
        compButton.setBounds(845, 420, 200, 50);
        compButton.setFont(new Font(Font.SERIF, Font.BOLD, 20));
        nastylujTlacitko(compButton);
        compButton.addActionListener(e -> {
            this.isVsComputer = true;
            this.computerColor = BLACK;
            restartGame(false);
            JOptionPane.showMessageDialog(this, "You play White against computer.");
        });
        this.add(compButton);
    }

    private void createButton5() {
        JButton setUpButton = new JButton("Set position");
        setUpButton.setBounds(845, 480, 200, 50);
        setUpButton.setFont(new Font(Font.SERIF, Font.BOLD, 18));
        nastylujTlacitko(setUpButton);
        setUpButton.addActionListener(e -> {
            ChessPositionSetter setter = new ChessPositionSetter(this);
            setter.setVisible(true);
        });
        this.add(setUpButton);
    }

        private void restartGame(boolean zobrazitHlaseni) {
        pieces.clear();
        simPieces.clear();
        promotedP.clear();
        legalniTahy.clear();
        notaceTahu.clear();
        aktualizujTextNotace();

        activeP = null;
        posledniZkontrolovanaFigura = null;
        checkingP = null;
        castlingP = null;
        gameover = false;
        stalemate = false;
        draw = false;
        promotion = false;
        tahamMysi = false;
        currentColor = WHITE;
        positionHistory.clear();
        casBilyMs = VYCHOZI_CAS_MS;
        casCernyMs = VYCHOZI_CAS_MS;
        casovacAktivni = false;
        posledniTickCas = System.nanoTime();

        setUpInitialPosition();
        copyPieces(pieces, simPieces);
        zaznamenejPozici(true);
        repaint();

        if (zobrazitHlaseni) {
            JOptionPane.showMessageDialog(this, "Started a new game.", "New game", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public void copyPieces(ArrayList<Piece> src, ArrayList<Piece> dst) {
        dst.clear();
        dst.addAll(src);
    }

    private void addPieceCorrectly(Piece newPiece) {
        pieces.add(newPiece);
    }

    public void setUpInitialPosition() {
        addPieceCorrectly(new Rook(WHITE, 7, 7, false));
        addPieceCorrectly(new Rook(WHITE, 0, 7, false));
        addPieceCorrectly(new Knight(WHITE, 1, 7, false));
        addPieceCorrectly(new Knight(WHITE, 6, 7, false));
        addPieceCorrectly(new Bishop(WHITE, 2, 7, false));
        addPieceCorrectly(new Bishop(WHITE, 5, 7, false));
        addPieceCorrectly(new Queen(WHITE, 3, 7, false));
        addPieceCorrectly(new King(WHITE, 4, 7, false));
        for (int i = 0; i < 8; i++) {
            addPieceCorrectly(new Pawn(WHITE, i, 6, false));
        }

        addPieceCorrectly(new Rook(BLACK, 0, 0, false));
        addPieceCorrectly(new Rook(BLACK, 7, 0, false));
        addPieceCorrectly(new Knight(BLACK, 1, 0, false));
        addPieceCorrectly(new Knight(BLACK, 6, 0, false));
        addPieceCorrectly(new Bishop(BLACK, 2, 0, false));
        addPieceCorrectly(new Bishop(BLACK, 5, 0, false));
        addPieceCorrectly(new Queen(BLACK, 3, 0, false));
        addPieceCorrectly(new King(BLACK, 4, 0, false));
        for (int i = 0; i < 8; i++) {
            addPieceCorrectly(new Pawn(BLACK, i, 1, false));
        }
    }

    private String getBoardState() {
        StringBuilder sb = new StringBuilder();
        for (Piece p : pieces) {
            sb.append(p.type).append("_").append(p.color).append("_").append(p.col).append("_").append(p.row).append(";");
        }
        sb.append("turn_").append(currentColor).append(";");
        for (Piece p : pieces) {
            if (p.type == Types.PAWN && p.twoStepped) {
                sb.append("enpassant:").append(p.col).append("_").append(p.row).append(";");
                break;
            }
        }
        return sb.toString();
    }

    void zaznamenejPozici(boolean novaHra) {
        List<Snimek> snimek = new ArrayList<>();
        for (Piece p : pieces) {
            snimek.add(new Snimek(p.image, p.col, p.row, p.type, p.color));
        }
        SwingUtilities.invokeLater(() -> {
            if (novaHra) {
                historiePozic.clear();
            }
            historiePozic.add(snimek);
            prejdiNaTah(historiePozic.size() - 1);
        });
    }

    private void prejdiNaTah(int index) {
        if (historiePozic.isEmpty()) {
            return;
        }
        zobrazenyTah = Math.max(0, Math.min(index, historiePozic.size() - 1));
        prohlizim = zobrazenyTah < historiePozic.size() - 1;
        aktualizujTlacitka();
        repaint();
    }

    private void aktualizujTlacitka() {
        boolean zacatek = zobrazenyTah == 0;
        boolean konec = zobrazenyTah == historiePozic.size() - 1;
        btnPrvni.setEnabled(!zacatek);
        btnZpet.setEnabled(!zacatek);
        btnVpred.setEnabled(!konec);
        btnPosledni.setEnabled(!konec);
    }

    private JButton vytvorTlacitko(String text, int x, Runnable akce) {
        JButton b = new JButton(text);
        b.setBounds(x, 300, 47, 40);
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setFont(new Font("Dialog", Font.BOLD, 22));
        nastylujTlacitko(b);
        b.addActionListener(e -> akce.run());
        add(b);
        return b;
    }

    private void klavesa(String klavesa, Runnable akce) {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(klavesa), klavesa);
        getActionMap().put(klavesa, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                akce.run();
            }
        });
    }

    private void initKeyBindings(JComponent component) {
        component.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke('s'), "setPosition");
        component.getActionMap().put("setPosition", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ChessPositionSetter(Chesswindowpanel.this).setVisible(true);
            }
        });
    }

    void nastavPozici(List<Piece> nove, int naTahu) {
        pieces.clear();
        pieces.addAll(nove);
        copyPieces(pieces, simPieces);
        legalniTahy.clear();
        notaceTahu.clear();
        aktualizujTextNotace();

        activeP = null;
        posledniZkontrolovanaFigura = null;
        checkingP = null;
        castlingP = null;
        promotion = false;
        gameover = false;
        stalemate = false;
        draw = false;
        tahamMysi = false;
        currentColor = naTahu;
        positionHistory.clear();
        casBilyMs = VYCHOZI_CAS_MS;
        casCernyMs = VYCHOZI_CAS_MS;
        casovacAktivni = false;
        posledniTickCas = System.nanoTime();

        zaznamenejPozici(true);
        repaint();

        if (isVsComputer && currentColor == computerColor) {
            new Thread(this::performAIMove).start();
        }
    }

    private Set<Integer> zmenenaPole(int index) {
        Set<Integer> zmeny = new HashSet<>();
        if (index < 1 || index >= historiePozic.size()) {
            return zmeny;
        }
        Map<Integer, String> pred = new HashMap<>();
        Map<Integer, String> po = new HashMap<>();
        for (Snimek s : historiePozic.get(index - 1)) {
            pred.put(s.row() * 8 + s.col(), s.type() + "_" + s.color());
        }
        for (Snimek s : historiePozic.get(index)) {
            po.put(s.row() * 8 + s.col(), s.type() + "_" + s.color());
        }
        for (int pole = 0; pole < 64; pole++) {
            if (!Objects.equals(pred.get(pole), po.get(pole))) {
                zmeny.add(pole);
            }
        }
        return zmeny;
    }

    private void nakresliVysledek(Graphics2D g2, String text) {
        int deska = 8 * Chessboard.SQUARE_SIZE;
        g2.setColor(new Color(0, 0, 0, 140));
        g2.fillRect(0, 0, deska, deska);
        g2.setFont(new Font(Font.SERIF, Font.BOLD, 80));
        FontMetrics fm = g2.getFontMetrics();
        int x = (deska - fm.stringWidth(text)) / 2;
        int y = (deska - fm.getHeight()) / 2 + fm.getAscent();
        g2.setColor(Color.white);
        g2.drawString(text, x, y);
    }

    private void nastylujTlacitko(JButton b) {
        Color zaklad = new Color(175, 115, 70);
        Color hover = new Color(200, 140, 90);
        b.setBackground(zaklad);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (b.isEnabled()) {
                    b.setBackground(hover);
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                b.setBackground(zaklad);
            }
        });
    }

    // Gettery pro kompatibilitu se zbytkem projektu
    public Chessboard getBoard() {
        return board;
    }

    public Piece getSelectedPiece() {
        return activeP;
    }

    public ArrayList<Piece> getPieces() {
        return pieces;
    }

    public ArrayList<Piece> getSimPieces() {
        return simPieces;
    }

    public int getCurrentColor() {
        return currentColor;
    }

    public boolean isPromotion() {
        return promotion;
    }

    public Piece getCheckingPiece() {
        return checkingP;
    }

    public boolean isGameOver() {
        return gameover;
    }

    public boolean isStalemate() {
        return stalemate;
    }

    public boolean isDraw() {
        return draw;
    }

    public void setWhiteCastleK(boolean v) {
        this.whiteCastleK = v;
    }

    public void setWhiteCastleQ(boolean v) {
        this.whiteCastleQ = v;
    }

    public void setBlackCastleK(boolean v) {
        this.blackCastleK = v;
    }

    public void setBlackCastleQ(boolean v) {
        this.blackCastleQ = v;
    }

    public boolean isWhiteCastleK() {
        return whiteCastleK;
    }

    public boolean isWhiteCastleQ() {
        return whiteCastleQ;
    }

    public boolean isBlackCastleK() {
        return blackCastleK;
    }

    public boolean isBlackCastleQ() {
        return blackCastleQ;
    }

    // =========================================================================
    // ZVUKOVÝ PŘEHRÁVAČ (podporuje vlastní .wav soubory i syntetizovaný zvuk)
    // =========================================================================
    private static class SoundPlayer {

        public static void playMove() {
            playFileOrSynth("sounds/move.wav", 420, 45, 0.45);
        }

        public static void playCapture() {
            playFileOrSynth("sounds/capture.wav", 190, 85, 0.75);
        }

        public static void playCheck() {
            playFileOrSynth("sounds/check.wav", 660, 120, 0.6);
        }

        private static void playFileOrSynth(String path, double freq, int durationMs, double volume) {
            new Thread(() -> {
                File f = new File(path);
                if (f.exists()) {
                    try (AudioInputStream ais = AudioSystem.getAudioInputStream(f)) {
                        Clip clip = AudioSystem.getClip();
                        clip.open(ais);
                        clip.start();
                        return;
                    } catch (Exception ignored) {
                    }
                }
                playSynthTone(freq, durationMs, volume);
            }).start();
        }

        private static void playSynthTone(double freq, int durationMs, double volume) {
            try {
                float sampleRate = 44100f;
                int samples = (int) (sampleRate * durationMs / 1000.0);
                byte[] buffer = new byte[samples];
                for (int i = 0; i < samples; i++) {
                    double t = i / sampleRate;
                    double envelope = Math.exp(-t * 45.0); // Rychlý dozvuk jako dřevěná figurka
                    double wave = Math.sin(2.0 * Math.PI * freq * t)
                            + 0.4 * Math.sin(2.0 * Math.PI * (freq * 1.8) * t);
                    buffer[i] = (byte) (wave * envelope * volume * 100);
                }
                AudioFormat format = new AudioFormat(sampleRate, 8, 1, true, false);
                try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                    line.open(format);
                    line.start();
                    line.write(buffer, 0, buffer.length);
                    line.drain();
                }
            } catch (LineUnavailableException ignored) {
            }
        }
    }
    
    private void nakresliCasovac(Graphics2D g2) {
        int x = 840;
        int sirka = 100;
        int vyska = 55;
        int y = 215;

        // Box pro Bílého
        boolean bilyNaTahu = (currentColor == WHITE && !gameover && !stalemate && !draw);
        g2.setColor(bilyNaTahu ? new Color(235, 235, 235) : new Color(90, 90, 90));
        g2.fillRoundRect(x, y, sirka, vyska, 10, 10);
        g2.setColor(bilyNaTahu ? Color.BLACK : Color.LIGHT_GRAY);
        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 22));
        g2.drawString(formatujCas(casBilyMs), x + 15, y + 36);

        // Box pro Černého
        boolean cernyNaTahu = (currentColor == BLACK && !gameover && !stalemate && !draw);
        g2.setColor(cernyNaTahu ? new Color(235, 235, 235) : new Color(90, 90, 90));
        g2.fillRoundRect(x + 110, y, sirka, vyska, 10, 10);
        g2.setColor(cernyNaTahu ? Color.BLACK : Color.LIGHT_GRAY);
        g2.drawString(formatujCas(casCernyMs), x + 125, y + 36);
    }

    private String formatujCas(long ms) {
        long celkemSekund = Math.max(0, ms / 1000);
        long minuty = celkemSekund / 60;
        long sekundy = celkemSekund % 60;
        return String.format("%02d:%02d", minuty, sekundy);
    }
}

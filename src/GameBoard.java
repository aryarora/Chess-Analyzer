import javax.swing.*;
import java.awt.*;
import java.awt.font.*;
import java.awt.geom.*;
import java.util.*;

//displays a position and draws an arrow for the best move
//run it with a FEN to look at any position:
//  java GameBoard rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1
//(with no FEN it shows the starting position)
public class GameBoard extends JPanel {
    private static final int MARGIN = 22;
    private static final Color LIGHT = new Color(240, 217, 181);
    private static final Color DARK = new Color(181, 136, 99);
    private static final Color ARROW = new Color(30, 150, 80, 190);

    //filled chess symbols in the order king, queen, rook, bishop, knight, pawn
    private static final String GLYPHS = "\u265A\u265B\u265C\u265D\u265E\u265F";
    //a font that has the chess symbols
    private static final Font PIECE_FONT = findPieceFont();

    private final ChessBoard game;
    //{startRow, startCol, endRow, endCol} or null for no arrow
    private final int[] bestMove;

    //bestMove is the move to draw an arrow for (null for none), it only needs
    //its first four numbers so findBestMove's result can be passed straight in
    public GameBoard(ChessBoard position, int[] bestMove) {
        this.game = position;
        this.bestMove = bestMove;
        setPreferredSize(new Dimension(560, 560));
    }

    //finds the best move for the position and opens a window showing both
    //the window title has the move and its score
    public static void show(ChessBoard position) {
        //search first so the window doesn't open half-drawn
        int[] best = position.findBestMove();
        int score = position.getLastBestScore();

        String title;
        if (best == null) {
            title = "No legal moves";
        } else {
            title = "Best move: " + ChessBoard.moveToString(best) +
                "  (score after the move: " + formatScore(score) + ")";
        }
        final String windowTitle = title;

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame(windowTitle);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new GameBoard(position, best));
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    //centipawns to pawns like "+0.35", very large scores mean checkmate
    private static String formatScore(int score) {
        if (Math.abs(score) >= 50000) {
            return score > 0 ? "checkmate for White" : "checkmate for Black";
        }
        return String.format(Locale.US, "%+.2f", score / 100.0);
    }

    public static void main(String[] args) {
        ChessBoard position = new ChessBoard();

        if (args.length > 0) {
            try {
                //joined so the FEN works with or without quotes
                position.loadFEN(String.join(" ", args));
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid FEN: " + e.getMessage());
                System.exit(1);
            }
        }

        show(position);
    }

    //picks a font that has the chess symbols
    private static Font findPieceFont() {
        String[] names = {"Segoe UI Symbol", "Apple Symbols", "DejaVu Sans",
            "Noto Sans Symbols2", "FreeSerif", "Arial Unicode MS"};

        for (String name : names) {
            Font font = new Font(name, Font.PLAIN, 48);
            //asking for a font that isn't installed gives a different family
            if (font.getFamily().equalsIgnoreCase(name) &&
                font.canDisplay('\u265A') && font.canDisplay('\u265F')) {
                return font;
            }
        }

        return new Font(Font.SANS_SERIF, Font.PLAIN, 48);
    }

    //the board is a square that fits in the panel, leaving room for the labels
    private int squareSize() {
        return Math.max((Math.min(getWidth(), getHeight()) - 2 * MARGIN) / 8, 1);
    }

    private int originX() {
        return (getWidth() - squareSize() * 8) / 2;
    }

    private int originY() {
        return (getHeight() - squareSize() * 8) / 2;
    }

    //top-left pixel of a square (row 0 = rank 8 is drawn at the top)
    private int squareX(int col) {
        return originX() + col * squareSize();
    }

    private int squareY(int row) {
        return originY() + row * squareSize();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);

        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,
            RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int sq = squareSize();

        //squares (a8 in the top left is a light square)
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                g.setColor((row + col) % 2 == 0 ? LIGHT : DARK);
                g.fillRect(squareX(col), squareY(row), sq, sq);
            }
        }

        drawLabels(g, sq);

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                char piece = game.getPiece(row, col);
                if (piece != '.') {
                    drawPiece(g, piece, squareX(col), squareY(row), sq);
                }
            }
        }

        if (bestMove != null) {
            drawArrow(g, bestMove, sq);
        }

        g.dispose();
    }

    //file letters under the board and rank numbers beside it
    private void drawLabels(Graphics2D g, int sq) {
        g.setColor(new Color(60, 60, 60));
        g.setFont(getFont().deriveFont(Font.BOLD, 13f));
        FontMetrics fm = g.getFontMetrics();

        for (int i = 0; i < 8; i++) {
            String file = String.valueOf((char) ('a' + i));
            String rank = String.valueOf(8 - i);

            int fileX = originX() + i * sq + (sq - fm.stringWidth(file)) / 2;
            g.drawString(file, fileX, originY() + 8 * sq + 16);

            int rankY = originY() + i * sq + (sq + fm.getAscent()) / 2 - 2;
            g.drawString(rank, originX() - 6 - fm.stringWidth(rank), rankY);
        }
    }

    private void drawPiece(Graphics2D g, char piece, int x, int y, int sq) {
        boolean white = Character.isUpperCase(piece);
        Color fill = white ? Color.WHITE : new Color(30, 30, 30);
        Color edge = white ? new Color(40, 40, 40) : new Color(215, 215, 215);

        //every piece is drawn from the same filled symbol, white ones are
        //just filled white, centered in the square
        char glyph = GLYPHS.charAt("kqrbnp".indexOf(Character.toLowerCase(piece)));
        Font font = PIECE_FONT.deriveFont(sq * 0.82f);
        GlyphVector gv = font.createGlyphVector(g.getFontRenderContext(),
            String.valueOf(glyph));
        Rectangle2D box = gv.getVisualBounds();

        float tx = (float) (x + sq / 2.0 - (box.getX() + box.getWidth() / 2));
        float ty = (float) (y + sq / 2.0 - (box.getY() + box.getHeight() / 2));
        Shape outline = gv.getOutline(tx, ty);

        g.setColor(fill);
        g.fill(outline);
        g.setColor(edge);
        g.setStroke(new BasicStroke(Math.max(1f, sq / 45f)));
        g.draw(outline);
    }

    private void drawArrow(Graphics2D g, int[] move, int sq) {
        double x1 = squareX(move[1]) + sq / 2.0;
        double y1 = squareY(move[0]) + sq / 2.0;
        double x2 = squareX(move[3]) + sq / 2.0;
        double y2 = squareY(move[2]) + sq / 2.0;

        double length = Math.hypot(x2 - x1, y2 - y1);
        if (length == 0) {
            return;
        }
        double ux = (x2 - x1) / length;
        double uy = (y2 - y1) / length;

        double head = sq * 0.38;
        double shaftEndX = x2 - ux * head;
        double shaftEndY = y2 - uy * head;

        g.setColor(ARROW);
        g.setStroke(new BasicStroke(sq * 0.16f, BasicStroke.CAP_ROUND,
            BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(x1, y1, shaftEndX, shaftEndY));

        //triangle head, tip on the center of the target square
        double px = -uy * head * 0.6;
        double py = ux * head * 0.6;
        Path2D triangle = new Path2D.Double();
        triangle.moveTo(x2, y2);
        triangle.lineTo(shaftEndX + px, shaftEndY + py);
        triangle.lineTo(shaftEndX - px, shaftEndY - py);
        triangle.closePath();
        g.fill(triangle);
    }
}
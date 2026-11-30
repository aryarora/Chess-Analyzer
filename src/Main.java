public class Main {
    //java Main will analyze the starting pos
    // java Main <FEN> will analyze the position based off the FEN given (quotes around FEN aren't needed)
    public static void main(String[] args) {
        ChessBoard b = new ChessBoard();
        if (args.length > 0) {
            b.loadFEN(String.join(" ", args));
        }
        int[] move = b.findBestMove();
        System.out.println("Best move: " + ChessBoard.moveToString(move)
            + "  score: " + b.getLastBestScore());
        //opens the window with the board and an arrow for the best move
        GameBoard.show(b);
    }
}

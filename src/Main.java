public class Main {
    public static void main(String[] args) {
        ChessBoard b = new ChessBoard();
        //rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1
        //r1bqkbnr/pppp1ppp/2n5/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 0 1
        //4k3/8/8/3q4/8/8/8/3RK3 w - - 0 1
        //6k1/5ppp/8/8/8/8/8/R3K3 w Q - 0 1
        b.loadFEN("6k1/5ppp/8/8/8/8/8/R3K3 w Q - 0 1");
        int[] move = b.findBestMove();
        System.out.println("Best move: " + ChessBoard.moveToString(move)
            + "  score: " + b.getLastBestScore());

        //opens the window with the board and an arrow for the best move
        GameBoard.show(b);
    }
}
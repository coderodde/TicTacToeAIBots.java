package io.github.coderodde.tictactoe.ai.bots.benchmark;

import io.github.coderodde.tictactoe.ai.bots.AlphaBetaPruningAIBot;
import io.github.coderodde.tictactoe.ai.bots.MinimaxAIBot;
import io.github.coderodde.tictactoe.ai.bots.PlayerType;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.NONE;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.O;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.X;
import io.github.coderodde.tictactoe.ai.bots.TicTacToeAIBot;
import io.github.coderodde.tictactoe.ai.bots.TicTacToeBoard;
import static io.github.coderodde.tictactoe.ai.bots.TicTacToeBoard.N;
import java.util.ArrayList;
import java.util.List;

/**
 *
 */
public final class Benchmark {
    
    public static void main(String[] args) {
        List<TicTacToeBoard> gameHistory = new ArrayList<>(N * N);
        TicTacToeBoard board     = new TicTacToeBoard();
        TicTacToeAIBot alphaBeta = new MinimaxAIBot();
//        TicTacToeAIBot alphaBeta = new AlphaBetaPruningAIBot();
        PlayerType player        = X;
        
        long startTime = System.nanoTime();
        
        while (true) {
            gameHistory.add(board);
            
            if (board.isFull()) {
                break;
            }
            
            board = alphaBeta.search(board, player);
            
            if (board == null) {
                break;
            }
            
            player = invert(player);
        }
        
        long duration = System.nanoTime() - startTime;
        
        for (TicTacToeBoard state : gameHistory) {
            System.out.println(state);
            System.out.println();
        }
        
        System.out.println("Winner: " + winnerText(board.checkVictory()));
        System.out.println("Duration: " + duration + " ns.");
    }
    
    private static PlayerType invert(PlayerType player) {
        return player == X ? O : X;
    }
    
    private static String winnerText(PlayerType type) {
        switch (type) {
            case X:
                return "X won.";
                
            case O:
                return "O woan.";
                
            case NONE:
                return "It's a tie.";
                
            default:
                throw new IllegalArgumentException("Should not throw this.");
        }
    }
}

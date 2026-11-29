package io.github.coderodde.tictactoe.ai.bots.benchmark;

import static io.github.coderodde.tictactoe.ai.bots.Misc.invert;
import io.github.coderodde.tictactoe.ai.bots.PlayerType;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.X;
import io.github.coderodde.tictactoe.ai.bots.TicTacToeBoard;
import static io.github.coderodde.tictactoe.ai.bots.TicTacToeBoard.N;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import io.github.coderodde.tictactoe.ai.bots.AbstractTicTacToeBot;
import io.github.coderodde.tictactoe.ai.bots.AbstractTicTacToeBot.Result;

/**
 * Implements the runnable for the benchmarking a particular AI bot.
 */
final class AIBotBenchmarkRunnable implements Runnable {
    
    private static final int REPEATS = 5;
    
    private Result firstRunResult;
    private final AbstractTicTacToeBot bot;
    private final List<TicTacToeBoard> gameHistory = new ArrayList<>(N * N);
    
    AIBotBenchmarkRunnable(AbstractTicTacToeBot bot) {
        this.bot = bot;
    }

    @Override
    public void run() {
        boolean firstIteration = true;
        
        for (int i = 0; i < REPEATS; ++i) {
            gameHistory.clear();

            TicTacToeBoard board = new TicTacToeBoard();
            PlayerType player    = X;

            while (true) {
                gameHistory.add(board);

                if (board.isFull()) {
                    break;
                }

                Result result = bot.search(board, player);
                board         = result.board();
                
                if (firstIteration) {
                    firstIteration = false;
                    firstRunResult = result;
                }

                if (board == null) {
                    break;
                }

                player = invert(player);
            }
        }
    }
    
    public List<TicTacToeBoard> getHistory() {
        return Collections.unmodifiableList(gameHistory);
    }
    
    public Result getFirstRunResult() {
        return firstRunResult;
    }
}

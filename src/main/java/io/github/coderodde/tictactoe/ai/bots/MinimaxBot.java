package io.github.coderodde.tictactoe.ai.bots;

import static io.github.coderodde.tictactoe.ai.bots.Misc.MOVE_ORDER;
import static io.github.coderodde.tictactoe.ai.bots.Misc.evaluate;
import static io.github.coderodde.tictactoe.ai.bots.Misc.getDepth;
import static io.github.coderodde.tictactoe.ai.bots.Misc.invert;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.NONE;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.O;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.X;

/**
 * Implements the <a href="https://en.wikipedia.org/wiki/Minimax">Minimax</a>
 * game tree search algorithm.
 */
public final class MinimaxBot extends AbstractTicTacToeBot {
    
    /**
     * {@inheritDoc} 
     */
    @Override
    public String getAlgorithmName() {
        return "Minimax";
    }
    
    /**
     * {@inheritDoc} 
     */
    @Override
    public Result search(TicTacToeBoard board, 
                         PlayerType playerType) {
        
        zeroCounters();
        
        if (board.checkVictory() != NONE || board.isFull()) {
            ++numberOfLeaves;
            
             // Cannot advance, signal by returning 'null'.
            return wrapResults(null);
        }
        
        int depth = getDepth(board);
        
        TicTacToeBoard bestMoveState = null;
        
        int bestValue = playerType == X
                ? Integer.MIN_VALUE
                : Integer.MAX_VALUE;
        
        PlayerType opponent = playerType == X ? O : X;
        
        ++numberOfExpansions;
        
        for (int[] cell : MOVE_ORDER) {
            int x = cell[0];
            int y = cell[1];
            
            if (board.get(x, y) != NONE) {
                continue;
            }

            board.set(x, y, playerType);

            int value = minimaxImpl(board, 
                                    depth - 1,
                                    opponent);

            if (bestMoveState == null
                    || (playerType == X && value > bestValue)
                    || (playerType == O && value < bestValue)) {

                bestValue = value;
                bestMoveState = new TicTacToeBoard(board);
            }

            board.set(x, y, NONE);
        }
        
        return wrapResults(bestMoveState);
    }
    
    /**
     * Implements the move in the game tree downwards towards leaves.
     * 
     * @param board      the current board.
     * @param depth      the current depth.
     * @param playerType the type of the player making the move.
     * 
     * @return the best move score.
     */
    private int minimaxImpl(TicTacToeBoard board,
                            int depth,
                            PlayerType playerType) {
        
        PlayerType winner = board.checkVictory();
        
        if (winner != NONE) {
            ++numberOfLeaves;
            return evaluate(depth, winner);
        }
        
        if (depth == 0) {
            ++numberOfLeaves;
            return 0;
        }
        
        boolean hasLegalMove = false;
        
        int bestValue = playerType == X
                ? Integer.MIN_VALUE
                : Integer.MAX_VALUE;
        
        PlayerType opponent = invert(playerType);
        
        ++numberOfExpansions;
        
        for (int[] cell : MOVE_ORDER) {
            int x = cell[0];
            int y = cell[1];

            if (board.get(x, y) != NONE) {
                continue;
            }

            hasLegalMove = true;
            board.set(x, y, playerType);

            int value = minimaxImpl(board, 
                                    depth - 1, 
                                    opponent);
            
            board.set(x, y, NONE);

            bestValue = playerType == X 
                    ? Math.max(bestValue, value)
                    : Math.min(bestValue, value);
            
        }
        
        return hasLegalMove ? bestValue : 0;
    }
}


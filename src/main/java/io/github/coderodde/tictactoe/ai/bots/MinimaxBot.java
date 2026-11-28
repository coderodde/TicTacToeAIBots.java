package io.github.coderodde.tictactoe.ai.bots;

import static io.github.coderodde.tictactoe.ai.bots.Misc.DEPTH;
import static io.github.coderodde.tictactoe.ai.bots.Misc.MOVE_ORDER;
import static io.github.coderodde.tictactoe.ai.bots.Misc.evaluate;
import static io.github.coderodde.tictactoe.ai.bots.Misc.getDepth;
import static io.github.coderodde.tictactoe.ai.bots.Misc.invert;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.NONE;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.O;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.X;

/**
 * Provides the Alpha-beta pruning implementation of the Tic Tac Toe bot.
 */
public final class MinimaxBot implements TicTacToeBot {
    
    @Override
    public String getAlgorithmName() {
        return "Minimax";
    }
    
    @Override
    public TicTacToeBoard search(TicTacToeBoard board, 
                                 PlayerType playerType) {
        
        if (board.checkVictory() != NONE || board.isFull()) {
            return null; // Cannot advance, signal by returning 'null'.
        }
        
        int depth = getDepth(board);
        
        TicTacToeBoard bestMoveState = null;
        
        int bestValue = playerType == X
                ? Integer.MIN_VALUE
                : Integer.MAX_VALUE;
        
        PlayerType opponent = playerType == X ? O : X;
        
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
        
        return bestMoveState;
    }
    
    private int minimaxImpl(TicTacToeBoard board,
                            int depth,
                            PlayerType playerType) {
        
        PlayerType winner = board.checkVictory();
        
        if (winner != NONE) {
            return evaluate(depth, winner);
        }
        
        if (depth == 0) {
            return 0;
        }
        
        boolean hasLegalMove = false;
        
        int bestValue = playerType == X
                ? Integer.MIN_VALUE
                : Integer.MAX_VALUE;
        
        PlayerType opponent = invert(playerType);
        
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


package io.github.coderodde.tictactoe.ai.bots;

import static io.github.coderodde.tictactoe.ai.bots.PlayerType.NONE;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.O;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.X;

/**
 * Provides the Alpha-beta pruning implementation of the Tic Tac Toe bot.
 */
public final class AlphaBetaPruningAIBot implements TicTacToeAIBot {

    private static final int DEPTH = 9;
    
    private static final int[][] MOVE_ORDER = {
        {1, 1},
        {0, 0},
        {2, 0},
        {0, 2},
        {2, 2},
        {1, 0},
        {0, 1},
        {2, 1},
        {1, 2},
    };
    
    public AlphaBetaPruningAIBot() {
        
    }
    
    @Override
    public TicTacToeBoard search(TicTacToeBoard board, 
                                 PlayerType playerType) {
        
        if (board.checkVictory() != NONE) {
            return null;
        }
        
        TicTacToeBoard bestMoveState = null;
        
        int alpha = Integer.MIN_VALUE;
        int beta  = Integer.MAX_VALUE;
        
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

            int value = alphaBetaImpl(board, 
                                      DEPTH - 1,
                                      alpha,
                                      beta,
                                      opponent);

            if (bestMoveState == null
                    || (playerType == X && value > bestValue)
                    || (playerType == O && value < bestValue)) {

                bestValue = value;
                bestMoveState = new TicTacToeBoard(board);
            }

            board.set(x, y, NONE);

            if (playerType == X) {
                alpha = Math.max(alpha, bestValue);
            } else {
                beta = Math.min(beta, bestValue);
            }
        }
        
        return bestMoveState;
    }
    
    private int alphaBetaImpl(TicTacToeBoard board,
                              int depth,
                              int alpha,
                              int beta,
                              PlayerType playerType) {
        
        PlayerType winner = board.checkVictory();
        
        if (winner != NONE) {
            return evaluate(depth, winner);
        }
        
        if (depth == 0) {
            return 0;
        }
        
        boolean hasLegalMove = false;
        
        if (playerType == X) {
            int value = Integer.MIN_VALUE;
            
            for (int[] cell : MOVE_ORDER) {
                int x = cell[0];
                int y = cell[1];
                
                if (board.get(x, y) != NONE) {
                    continue;
                }

                hasLegalMove = true;
                board.set(x, y, X);

                value = Math.max(value,
                                 alphaBetaImpl(board,
                                               depth - 1,
                                               alpha,
                                               beta,
                                               O));

                board.set(x, y, NONE);

                alpha = Math.max(alpha, value);

                if (alpha >= beta) {
                    return value;
                }
            }
            
            return hasLegalMove ? value : 0;
        } else {
            int value = Integer.MAX_VALUE;
            
            for (int[] cell : MOVE_ORDER) {
                int x = cell[0];
                int y = cell[1];
                
                if (board.get(x, y) != NONE) {
                    continue;
                }

                hasLegalMove = true;

                board.set(x, y, O);

                value = Math.min(value,
                                 alphaBetaImpl(board,
                                               depth - 1,
                                               alpha,
                                               beta,
                                               X));

                board.set(x, y, NONE);

                beta = Math.min(beta, value);

                if (alpha >= beta) {
                    return value;
                }
            }
            
            return hasLegalMove ? value : 0;
        }
    }
    
    private int evaluate(int depth, PlayerType playerType) {
        return playerType == X 
                ? depth + 10
                : depth - 10;
    }
}

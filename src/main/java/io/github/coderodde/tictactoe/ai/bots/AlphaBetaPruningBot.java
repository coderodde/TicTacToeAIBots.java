package io.github.coderodde.tictactoe.ai.bots;

import static io.github.coderodde.tictactoe.ai.bots.Misc.MOVE_ORDER;
import static io.github.coderodde.tictactoe.ai.bots.Misc.evaluate;
import static io.github.coderodde.tictactoe.ai.bots.Misc.getDepth;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.NONE;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.O;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.X;

/**
 * Implements the
 * <a href="https://en.wikipedia.org/wiki/Alpha%E2%80%93beta_pruning">Alpha-beta pruning</a>.
 */
public final class AlphaBetaPruningBot extends AbstractTicTacToeBot {
    
    /**
     * {@inheritDoc}
     */
    @Override
    public String getAlgorithmName() {
        return "Alpha-beta pruning";
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Result search(TicTacToeBoard board, PlayerType playerType) {
        
        zeroCounters();
        
        if (board.checkVictory() != NONE || board.isFull()) {
            ++numberOfLeaves;
            
            // Cannot advance, signal by returning 'null'.
            return wrapResults(null); 
        }
        
        int depth = getDepth(board);
        
        TicTacToeBoard bestMoveState = null;
        
        int alpha = Integer.MIN_VALUE;
        int beta  = Integer.MAX_VALUE;
        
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

            int value = alphaBetaImpl(board, 
                                      depth - 1,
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
        
        return wrapResults(bestMoveState);
    }
    
    private int alphaBetaImpl(TicTacToeBoard board,
                              int depth,
                              int alpha,
                              int beta,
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
        
        ++numberOfExpansions;
        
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
}

package io.github.coderodde.tictactoe.ai.bots;

import static io.github.coderodde.tictactoe.ai.bots.Misc.MOVE_ORDER;
import static io.github.coderodde.tictactoe.ai.bots.Misc.getDepth;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.NONE;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.O;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.X;

/**
 *
 */
public final class PVSBot extends AbstractTicTacToeBot {

    private static final int INF = Integer.MAX_VALUE;
    
    @Override
    public String getAlgorithmName() {
        return "Principal Variation Search";
    }

    @Override
    public Result search(TicTacToeBoard board, 
                         PlayerType playerType) {
        
        zeroCounters();
        
        if (board.checkVictory() != NONE || board.isFull()) {
            ++numberOfLeaves;
            // Cannot advance, signal by returning 'null':
            return wrapResults(null);
        }
        
        int depth = getDepth(board);
        
        return wrapResults(pvsRootImpl(board,
                                       depth,
                                       -INF,
                                       +INF,
                                       getColorCode(playerType)));
    }
    
    private TicTacToeBoard pvsRootImpl(TicTacToeBoard root,
                                       int depth,
                                       int alpha,
                                       int beta,
                                       int color) {
        
        int value                    = -INF;
        boolean isFirstState         = true;
        TicTacToeBoard bestMoveState = null;
        PlayerType playerType        = color == +1 ? X : O;
        
        ++numberOfExpansions;
        
        for (int[] cell : MOVE_ORDER) {
            int x = cell[0];
            int y = cell[1];
            
            if (root.get(x, y) != NONE) {
                continue;
            }
            
            root.set(x, y, playerType);
            
            int score;
            
            if (isFirstState) {
                isFirstState = false;
                
                score = -pvsImpl(root, 
                                 depth - 1,
                                 -beta,
                                 -alpha,
                                 -color);
            } else {
                score = -pvsImpl(root,
                                 depth - 1,
                                 -alpha - 1,
                                 -alpha,
                                 -color);
                
                if (alpha < score && score < beta) {
                    score = -pvsImpl(root,
                                     depth - 1,
                                     -beta,
                                     -alpha,
                                     -color);
                }
            }
            
            if (value < score) {
                value = score;
                bestMoveState = new TicTacToeBoard(root);
            }
            
            root.set(x, y, NONE);
            
            alpha = Math.max(alpha, value);
            
            if (alpha >= beta) {
                break;
            }
        }
        
        return bestMoveState;
    }
    
    private int pvsImpl(TicTacToeBoard board,
                        int depth,
                        int alpha,
                        int beta,
                        int color) {
        
        PlayerType winner = board.checkVictory();
        
        if (winner != NONE) {
            ++numberOfLeaves;
            return color * (winner == X ? depth + 1 : -depth - 1);
        }
        
        if (depth == 0) {
            ++numberOfLeaves;
            return 0;
        }
        
        boolean isFirstState  = true;
        PlayerType playerType = color == +1 ? X : O;
        
        ++numberOfExpansions;
        
        for (int[] cell : MOVE_ORDER) {
            int x = cell[0];
            int y = cell[1];
            
            if (board.get(x, y) != NONE) {
                continue;
            }
        
            board.set(x, y, playerType);
            
            int score;
            
            if (isFirstState) {
                isFirstState = false;
                
                score = -pvsImpl(board,
                                 depth - 1,
                                 -beta,
                                 -alpha,
                                 -color);
            } else {
                score = -pvsImpl(board,
                                 depth - 1,
                                 -alpha - 1,
                                 -alpha,
                                 -color);
                
                if (alpha < score && score < beta) {
                    score = -pvsImpl(board,
                                     depth - 1,
                                     -beta,
                                     -alpha,
                                     -color);
                }
            }
            
            board.set(x, y, NONE);
            
            alpha = Math.max(alpha, score);
            
            if (alpha >= beta) {
                break;
            }
        }
        
        return alpha;
    }
    
    private static int getColorCode(PlayerType type) {
        return type == X ? +1 : -1;
    }
}

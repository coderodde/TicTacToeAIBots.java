package io.github.coderodde.tictactoe.ai.bots;

import static io.github.coderodde.tictactoe.ai.bots.Misc.MOVE_ORDER;
import static io.github.coderodde.tictactoe.ai.bots.Misc.getDepth;
import static io.github.coderodde.tictactoe.ai.bots.Misc.invert;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.NONE;

/**
 * 
 */
public final class NegaScoutBot extends AbstractTicTacToeBot {

    private static final int INF = Integer.MAX_VALUE;
    
    @Override
    public String getAlgorithmName() {
        return "NegaScout";
    }

    @Override
    public Result search(TicTacToeBoard board, 
                         PlayerType playerType) {
        
        zeroCounters();
        
        if (board.checkVictory() != NONE || board.isFull()) {
            ++numberOfLeaves;
            
            return wrapResults(null);
        }
        
        int depth = getDepth(board);
        
        return wrapResults(negascoutRootImpl(board,
                                             depth,
                                             -INF,
                                             +INF,
                                             playerType));
    }
    
    private TicTacToeBoard negascoutRootImpl(TicTacToeBoard root,
                                             int depth,
                                             int alpha,
                                             int beta,
                                             PlayerType playerType) {
        TicTacToeBoard bestMoveState = null;
        
        int best = -INF;
        int b    = beta;
        
        PlayerType opponent = invert(playerType);
        
        ++numberOfExpansions;
        
        for (int[] cell : MOVE_ORDER) {
            int x = cell[0];
            int y = cell[1];
            
            if (root.get(x, y) != NONE) {
                continue;
            }
            
            root.set(x, y, playerType);
              
            int t = -negascoutImpl(root,
                                   depth - 1,
                                   -b,
                                   -alpha,
                                   opponent);
            
            if (b != beta && alpha < t && t < beta) {
                t = -negascoutImpl(root,
                                   depth - 1,
                                   -beta,
                                   -t,
                                   opponent);
            }
            
            if (best < t) {
                best = t;
                bestMoveState = new TicTacToeBoard(root);
            }
            
            root.set(x, y, NONE);
            
            alpha = Math.max(alpha, t);
            
            if (alpha >= beta) {
                return bestMoveState;
            }
            
            b = alpha + 1;
        }
        
        return bestMoveState;
    }
    
    private int negascoutImpl(TicTacToeBoard board,
                              int depth,
                              int alpha,
                              int beta,
                              PlayerType playerType) {
        
        PlayerType winner = board.checkVictory();
        
        if (winner != NONE) {
            ++numberOfLeaves;
            return winner == playerType ? depth + 1 : -depth - 1;
        }
        
        if (depth == 0) {
            ++numberOfLeaves;
            return 0;
        }
        
        int best = -INF;
        int b    = beta;
        
        PlayerType opponent = invert(playerType);
        
        ++numberOfExpansions;
        
        for (int[] cell : MOVE_ORDER) {
            int x = cell[0];
            int y = cell[1];
            
            if (board.get(x, y) != NONE) {
                continue;
            }
                
            board.set(x, y, playerType);
            
            int t = -negascoutImpl(board,
                                   depth - 1,
                                   -b,
                                   -alpha,
                                   opponent);
            
            if (b != beta && alpha < t && t < beta) {
                t = -negascoutImpl(board,
                                   depth - 1,
                                   -beta,
                                   -t,
                                   opponent);
            }
            
            board.set(x, y, NONE);
            
            best  = Math.max(best,  t);
            alpha = Math.max(alpha, t);
            
            if (alpha >= beta) {
                return best;
            }
            
            b = alpha + 1;
        }
        
        return best;
    }
}

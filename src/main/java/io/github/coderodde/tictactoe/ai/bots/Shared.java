package io.github.coderodde.tictactoe.ai.bots;

import static io.github.coderodde.tictactoe.ai.bots.Misc.MOVE_ORDER;
import static io.github.coderodde.tictactoe.ai.bots.Misc.invert;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.NONE;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.O;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.X;
import static io.github.coderodde.tictactoe.ai.bots.TicTacToeBoard.N;
import java.util.Map;

/**
 * Contains some code and declaration that are shared among some bots.
 */
final class Shared {
    
    /**
     * The infinity sentinel.
     */
    private static final int INF = Integer.MAX_VALUE;
   
    private Shared() {}
    
    /**
     * Runs Alpha-beta with transposition table.
     * 
     * @param board              the source board.
     * @param depth              the current depth.
     * @param alpha              the alpha score.
     * @param beta               the beta score.
     * @param playerType         the type of the player making a move.
     * @param transpositionTable the transposition table.
     * @param numberOfExpansions the number of expansions.
     * @param numberOfLeaves     the number of leaves.
     * @return 
     */
    static int alphaBetaWithMemory(
            TicTacToeBoard board,
            int            depth,
            int            alpha,
            int            beta,
            PlayerType     playerType,
            Map<Integer, TranspositionTableEntry> transpositionTable,
            int[]          numberOfExpansions,
            int[]          numberOfLeaves) {
        
        int key = computeKey(board, playerType);
        
        TranspositionTableEntry entry = transpositionTable.get(key);
        
        if (entry != null) {
            
            if (entry.lowerBound == entry.upperBound) {
                return entry.lowerBound;
            }
            
            if (entry.lowerBound >= beta) {
                return entry.lowerBound;
            }
            
            if (entry.upperBound <= alpha) {
                return entry.upperBound;
            }
            
            alpha = Math.max(alpha, entry.lowerBound);
            beta  = Math.min(beta,  entry.upperBound);
        }
        
        int originalAlpha = alpha;
        int originalBeta  = beta;
        
        PlayerType winner = board.checkVictory();
        
        if (winner != NONE) {
            ++numberOfLeaves[0];
            
            int value = winner == playerType 
                      ? +depth + 1 
                      : -depth - 1;
            
            storeExactValue(key, value, transpositionTable);
            
            return value;
        }
        
        if (depth == 0) {
            ++numberOfLeaves[0];
            
            storeExactValue(key, 0, transpositionTable);
            return 0;
        }
        
        int bestValue = -INF;
        
        PlayerType opponent = invert(playerType);
        
        ++numberOfExpansions[0];
        
        for (int[] cell : MOVE_ORDER) {
            int x = cell[0];
            int y = cell[1];
            
            if (board.get(x, y) != NONE) {
                continue;
            }
            
            board.set(x, y, playerType);
            
            int score = -alphaBetaWithMemory(board, 
                                             depth - 1,
                                             -beta,
                                             -alpha, 
                                             opponent,
                                             transpositionTable,
                                             numberOfExpansions,
                                             numberOfLeaves);
            board.set(x, y, NONE);
            
            bestValue = Math.max(bestValue, score);
            alpha     = Math.max(bestValue, alpha);
            
            if (alpha >= beta) {
                break;
            }
        }
        
        entry = transpositionTable.computeIfAbsent(
                    key,
                    ignored -> new TranspositionTableEntry()
        );
        
        if (bestValue <= originalAlpha) {
            entry.upperBound = Math.min(entry.upperBound, bestValue);
        } else if (bestValue >= originalBeta) {
            entry.lowerBound = Math.max(entry.lowerBound, bestValue);
        } else {
            entry.lowerBound = bestValue;
            entry.upperBound = bestValue;
        }
        
        return bestValue;
    }
    
    /**
     * Computes an integer key out of an input board.
     * 
     * @param board      the board to convert into an integer key.
     * @param playerType the type of the player.
     * 
     * @return the integer encoding both the board and the player type.
     */
    private static int computeKey(TicTacToeBoard board,
                                  PlayerType playerType) {
        int key = 0;
        
        for (int y = 0; y < N; ++y) {
            for (int x = 0; x < N; ++x) {
                
                PlayerType type = board.get(x, y);
                
                key *= 3;
                
                if (type == X) {
                    ++key;
                } else if (type == O) {
                    key += 2;
                }
            }
        }
        
        return (key << 1) | (playerType == X ? 0 : 1);
    }
    
    /**
     * Stores the key/value pair into the transposition table.
     * 
     * @param key                the key.
     * @param value              the value.
     * @param transpositionTable the transposition table.
     */
    private static void storeExactValue(
            int key,
            int value,
            Map<Integer, TranspositionTableEntry> transpositionTable) {
        
        TranspositionTableEntry entry = 
            transpositionTable.computeIfAbsent(
                    key, 
                    ignored -> new TranspositionTableEntry()
            );
        
        entry.lowerBound = value;
        entry.upperBound = value;
    }
    
    /**
     * Restores the best move.
     * 
     * @param board              the source board.
     * @param depth              the search depth.
     * @param value              the best value.
     * @param playerType         the player type.
     * @param transpositionTable the transposition table.
     * @param numberOfExpansions the number of expansions.
     * @param numberOfLeaves     the number of leaves.
     * 
     * @return the board immediately after the best move was made.
     */
    static TicTacToeBoard findBestMove(
            TicTacToeBoard board,
            int depth,
            int value,
            PlayerType playerType,
            Map<Integer, TranspositionTableEntry> transpositionTable,
            int[] numberOfExpansions,
            int[] numberOfLeaves) {
        
        PlayerType opponent = invert(playerType);
        
        ++numberOfExpansions[0];
        
        for (int[] cell : MOVE_ORDER) {
            int x = cell[0];
            int y = cell[1];
            
            if (board.get(x, y) != NONE) {
                continue;
            }
            
            board.set(x, y, playerType);
            
            int score = -alphaBetaWithMemory(board, 
                                             depth - 1, 
                                             -value, 
                                             -value + 1,
                                             opponent,
                                             transpositionTable,
                                             numberOfExpansions,
                                             numberOfLeaves);
            if (score >= value) {
                TicTacToeBoard result = new TicTacToeBoard(board);
                
                board.set(x, y, NONE);
                
                return result;
            }
            
            board.set(x, y, NONE);
        }
        
        throw new IllegalStateException("No optimal move found.");
    }
    
    static final class TranspositionTableEntry {
        int lowerBound = -INF;
        int upperBound = +INF;
    }
}

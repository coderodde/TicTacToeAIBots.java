package io.github.coderodde.tictactoe.ai.bots;

import static io.github.coderodde.tictactoe.ai.bots.Misc.MOVE_ORDER;
import static io.github.coderodde.tictactoe.ai.bots.Misc.getDepth;
import static io.github.coderodde.tictactoe.ai.bots.Misc.invert;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.NONE;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.O;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.X;
import static io.github.coderodde.tictactoe.ai.bots.TicTacToeBoard.N;
import java.util.HashMap;
import java.util.Map;

/**
 * 
 */
public final class MTDfBot extends AbstractTicTacToeBot {

    private static final int INF           = Integer.MAX_VALUE;
    private static final int INITIAL_GUESS = 0;
    
    private final Map<Integer, TranspositionTableEntry> 
            transpositionTable = new HashMap<>();
    
    @Override
    public Result search(TicTacToeBoard board,
                         PlayerType playerType) {
        
        if (board.checkVictory() != NONE || board.isFull()) {
            ++numberOfLeaves;
            return null;
        }
        
        transpositionTable.clear();
        
        int depth = getDepth(board);
        
        int value = mtdf(board,
                         depth,
                         INITIAL_GUESS,
                         playerType);
        
        return wrapResults(findBestMove(board,
                                        depth,
                                        value,
                                        playerType));
    }
    
    private int mtdf(TicTacToeBoard board,
                     int depth,
                     int firstGuess,
                     PlayerType playerType) {
        
        int g = firstGuess;
        int lowerBound = -INF;
        int upperBound = +INF;
        
        while (lowerBound < upperBound) {
            int beta = g == lowerBound ? g + 1 : g;
            
            g = alphaBetaWithMemory(board,
                                    depth,
                                    beta - 1,
                                    beta,
                                    playerType);
            
            if (g < beta) {
                upperBound = g;
            } else {
                lowerBound = g;
            }
        }
        
        return g;
    }
    
    private int alphaBetaWithMemory(TicTacToeBoard board,
                                    int depth,
                                    int alpha,
                                    int beta,
                                    PlayerType playerType) {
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
            int value = winner == playerType ? depth + 1 : -depth - 1;
            
            storeExactValue(key, value);
            
            return value;
        }
        
        if (depth == 0) {
            storeExactValue(key, 0);
            return 0;
        }
        
        int bestValue = -INF;
        
        PlayerType opponent = invert(playerType);
        
        ++numberOfExpansions;
        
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
                                             opponent);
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
    
    private TicTacToeBoard findBestMove(TicTacToeBoard board,
                                        int depth,
                                        int value,
                                        PlayerType playerType) {
        
        PlayerType opponent = invert(playerType);
    
        ++numberOfExpansions;
        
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
                                             opponent);
            if (score >= value) {
                TicTacToeBoard result = new TicTacToeBoard(board);
                
                board.set(x, y, NONE);
                
                return result;
            }
            
            board.set(x, y, NONE);
        }
        
        throw new IllegalStateException("No optimal move found.");
    }
    
    private void storeExactValue(int key, int value) {
        TranspositionTableEntry entry = 
                transpositionTable.computeIfAbsent(
                        key, 
                        ignored -> new TranspositionTableEntry()
        );
        
        entry.lowerBound = value;
        entry.upperBound = value;
    }
    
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

    @Override
    public String getAlgorithmName() {
        return "MTD(f)";
    }

    private static final class TranspositionTableEntry {
        int lowerBound = -INF;
        int upperBound = +INF;
    }
}

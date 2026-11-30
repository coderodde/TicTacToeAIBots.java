package io.github.coderodde.tictactoe.ai.bots;

import static io.github.coderodde.tictactoe.ai.bots.Misc.getDepth;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.NONE;
import io.github.coderodde.tictactoe.ai.bots.Shared.TranspositionTableEntry;
import static io.github.coderodde.tictactoe.ai.bots.Shared.alphaBetaWithMemory;
import static io.github.coderodde.tictactoe.ai.bots.Shared.findBestMove;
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
        
        zeroCounters();
        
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
                                        playerType,
                                        transpositionTable));
    }
    
    private int mtdf(TicTacToeBoard board,
                     int depth,
                     int firstGuess,
                     PlayerType playerType) {
        
        int g = firstGuess;
        int lowerBound = -INF;
        int upperBound = +INF;
        int[] expansionCounter = new int[1];
        
        while (lowerBound < upperBound) {
            int beta = g == lowerBound ? g + 1 : g;
            
            g = alphaBetaWithMemory(board,
                                    depth,
                                    beta - 1,
                                    beta,
                                    playerType,
                                    transpositionTable,
                                    expansionCounter);
            
            numberOfExpansions += expansionCounter[0];
            
            if (g < beta) {
                upperBound = g;
            } else {
                lowerBound = g;
            }
            
            expansionCounter[0] = 0;
        }
        
        return g;
    }
    
    @Override
    public String getAlgorithmName() {
        return "MTD(f)";
    }
}

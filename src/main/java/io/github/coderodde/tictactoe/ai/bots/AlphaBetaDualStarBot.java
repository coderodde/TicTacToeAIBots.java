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
public final class AlphaBetaDualStarBot extends AbstractTicTacToeBot {

    private static final int INF = Integer.MAX_VALUE;
    
    private final Map<Integer, TranspositionTableEntry> transpositionTable = 
          new HashMap<>();
    
    @Override
    public String getAlgorithmName() {
        return "Alpha-beta Dual*";
    }
    
    @Override
    public Result search(TicTacToeBoard board,
                         PlayerType playerType) {
        zeroCounters();
        
        if (board.checkVictory() != NONE || board.isFull()) {
            ++numberOfLeaves;
            return wrapResults(null);
        }
        
        transpositionTable.clear();
        
        int[] expansionCounter = new int[1];
        int[] leafCounter      = new int[1];
        int depth              = getDepth(board);
        
        int value = alphaBetaDualStar(board,
                                      depth,
                                      playerType,
                                      expansionCounter,
                                      leafCounter);
        
        TicTacToeBoard bestMove = findBestMove(board,
                                               depth,
                                               value,
                                               playerType,
                                               transpositionTable,
                                               expansionCounter,
                                               leafCounter);
    
        numberOfExpansions += expansionCounter[0];
        numberOfLeaves     += leafCounter[0];
        
        return wrapResults(bestMove);
    }

    private int alphaBetaDualStar(TicTacToeBoard board,
                                  int depth,
                                  PlayerType playerType,
                                  int[] expansionCounter,
                                  int[] leafCounter) {
        int g = -INF;
        int gamma;
        
        do {
            gamma = g;
            
            g = alphaBetaWithMemory(board,
                                    depth,
                                    gamma,
                                    gamma + 1,
                                    playerType,
                                    transpositionTable,
                                    expansionCounter,
                                    leafCounter);
        } while (g != gamma);
    
        return g;
    }
}

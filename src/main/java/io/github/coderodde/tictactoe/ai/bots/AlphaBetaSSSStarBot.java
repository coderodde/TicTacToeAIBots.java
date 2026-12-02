package io.github.coderodde.tictactoe.ai.bots;

import static io.github.coderodde.tictactoe.ai.bots.Misc.getDepth;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.NONE;
import io.github.coderodde.tictactoe.ai.bots.Shared.TranspositionTableEntry;
import static io.github.coderodde.tictactoe.ai.bots.Shared.findBestMove;
import java.util.HashMap;
import java.util.Map;

/**
 * Implements the <i>Alpha-beta SSS*</i> game tree search algorithm.
 */
public final class AlphaBetaSSSStarBot extends AbstractTicTacToeBot {
    
    /**
     * The infinity sentinel.
     */
    private static final int INF = Integer.MAX_VALUE;

    /**
     * The transposition table.
     */
    private final Map<Integer, TranspositionTableEntry> transpositionTable = 
          new HashMap<>();
    
    /**
     * {@inheritDoc} 
     */
    @Override
    public String getAlgorithmName() {
        return "AB-SSS*";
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
            return wrapResults(null);
        }
        
        transpositionTable.clear();
        
        int[] expansionCounter = new int[1];
        int[] leafCounter      = new int[1];
        int depth              = getDepth(board);
        
        int value = alphaBetaSSSStar(board,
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
    

    /**
     * The main search driver.
     * 
     * @param board            the starting board.
     * @param depth            the current depth.
     * @param playerType       the type of the player making move.
     * @param expansionCounter the number of expansions so far.
     * @param leafCounter      the number of leaves so far.
     * 
     * @return the best computed value. 
     */
    private int alphaBetaSSSStar(TicTacToeBoard board,
                                 int depth,
                                 PlayerType playerType,
                                 int[] expansionCounter,
                                 int[] leafCounter) {
        int g = INF;
        int gamma;
        
        do {
            gamma = g;
            
            g = Shared.alphaBetaWithMemory(board,
                                           depth,
                                           gamma - 1,
                                           gamma,
                                           playerType,
                                           transpositionTable,
                                           expansionCounter,
                                           leafCounter);
        } while (g != gamma);
        
        return g;
    }
}

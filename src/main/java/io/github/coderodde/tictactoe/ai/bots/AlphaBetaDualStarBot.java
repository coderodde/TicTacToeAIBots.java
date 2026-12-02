package io.github.coderodde.tictactoe.ai.bots;

import static io.github.coderodde.tictactoe.ai.bots.Misc.getDepth;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.NONE;
import io.github.coderodde.tictactoe.ai.bots.Shared.TranspositionTableEntry;
import static io.github.coderodde.tictactoe.ai.bots.Shared.alphaBetaWithMemory;
import static io.github.coderodde.tictactoe.ai.bots.Shared.findBestMove;
import java.util.HashMap;
import java.util.Map;

/**
 * Implements the game tree search algorithm
 * <a href="https://liacs.leidenuniv.nl/~plaata1/papers/csn.pdf?utm_source=chatgpt.com#page=5">AB-DUAL*</a>.
 */
public final class AlphaBetaDualStarBot extends AbstractTicTacToeBot {

    /**
     * Infinity sentinel.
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
        return "Alpha-beta Dual*";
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

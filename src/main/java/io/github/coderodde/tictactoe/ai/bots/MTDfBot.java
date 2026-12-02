package io.github.coderodde.tictactoe.ai.bots;

import static io.github.coderodde.tictactoe.ai.bots.Misc.getDepth;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.NONE;
import io.github.coderodde.tictactoe.ai.bots.Shared.TranspositionTableEntry;
import static io.github.coderodde.tictactoe.ai.bots.Shared.alphaBetaWithMemory;
import static io.github.coderodde.tictactoe.ai.bots.Shared.findBestMove;
import java.util.HashMap;
import java.util.Map;

/**
 * Implements the <a href="https://web.cecs.pdx.edu/~bart/cs510games-summer2002/papers/mtdf.pdf?utm_source=chatgpt.com">MTD(f)</a> 
 * game tree search algorithm.
 */
public final class MTDfBot extends AbstractTicTacToeBot {

    /**
     * The infinity sentinel.
     */
    private static final int INF           = Integer.MAX_VALUE;
    
    /**
     * The initial value guess.
     */
    private static final int INITIAL_GUESS = 0;
    
    /**
     * The transposition table.
     */
    private final Map<Integer, TranspositionTableEntry> 
            transpositionTable = new HashMap<>();
    
    /**
     * {@inheritDoc}
     */
    @Override
    public String getAlgorithmName() {
        return "MTD(f)";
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
        
        int value = mtdf(board,
                         depth,
                         INITIAL_GUESS,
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
     * The main driver of MTD(f).
     * 
     * @param board            the starting board.
     * @param depth            the current depth.
     * @param firstGuess       the initial guess.
     * @param playerType       the type of the player taking turn.
     * @param expansionCounter the counter of expansions.
     * @param leafCounter      the counter of leaves.
     * 
     * @return the best computed value.
     */
    private int mtdf(TicTacToeBoard board,
                     int depth,
                     int firstGuess,
                     PlayerType playerType,
                     int[] expansionCounter,
                     int[] leafCounter) {
        
        int g = firstGuess;
        int lowerBound = -INF;
        int upperBound = +INF;
        
        while (lowerBound < upperBound) {
            int beta = g == lowerBound ? g + 1 : g;
            
            g = alphaBetaWithMemory(board,
                                    depth,
                                    beta - 1,
                                    beta,
                                    playerType,
                                    transpositionTable,
                                    expansionCounter,
                                    leafCounter);
            
            if (g < beta) {
                upperBound = g;
            } else {
                lowerBound = g;
            }
        }
        
        return g;
    }
}

package io.github.coderodde.tictactoe.ai.bots;

import static io.github.coderodde.tictactoe.ai.bots.PlayerType.O;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.X;

/**
 *
 * @author rodio
 */
public final class Misc {
    
    /**
     * The maximum depth of a search tree in Tic Tac Toe.
     */
    public static final int DEPTH = 9;
    
    /**
     * Specifies the cell transition order in order to play optimally.
     */
    public static final int[][] MOVE_ORDER = {
        {1, 1},
        {0, 0},
        {2, 0},
        {0, 2},
        {2, 2},
        {1, 0},
        {0, 1},
        {2, 1},
        {1, 2},
    };
    
    private Misc() {}
    
    public static PlayerType invert(PlayerType type) {
        return type == X ? O : X;
    }
    
    public static int evaluate(int depth, PlayerType playerType) {
        return playerType == X 
                ? depth + 10
                : depth - 10;
    }
}

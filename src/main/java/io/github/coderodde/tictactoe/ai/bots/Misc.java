package io.github.coderodde.tictactoe.ai.bots;

import static io.github.coderodde.tictactoe.ai.bots.PlayerType.NONE;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.O;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.X;
import static io.github.coderodde.tictactoe.ai.bots.TicTacToeBoard.N;

/**
 * Contains some common utilities.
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
    
    /**
     * Inverts the player type.
     * 
     * @param type the source player type.
     * 
     * @return the type of the opponent of {@code type}.
     */
    public static PlayerType invert(PlayerType type) {
        return type == X ? O : X;
    }
    
    /**
     * Evaluates the terminal value at depth {@code depth} with the player 
     * {@code playerType} winning the game.
     * 
     * @param depth      the victory depth.
     * @param playerType the player type.
     * 
     * @return the score of victory.
     */
    public static int evaluate(int depth, PlayerType playerType) {
        return playerType == X 
                ? depth + 10
                : depth - 10;
    }
    
    /**
     * Effectively counts the number of <b>unfilled</b> cells in the input board
     * which is the same number of the maximum solution depth starting from
     * {@code board}.
     * 
     * @param board the board.
     * 
     * @return the maximum depth it takes to fill or win the input board. 
     */
    public static int getDepth(TicTacToeBoard board) {
        int emptyCount = 0;
        
        for (int y = 0; y < N; ++y) {
            for (int x = 0; x < N; ++x) {
                if (board.get(x, y) == NONE) {
                    ++emptyCount;
                }
            }
        }
        
        return emptyCount;
    }
}

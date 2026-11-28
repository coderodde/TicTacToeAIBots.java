package io.github.coderodde.tictactoe.ai.bots;

import static io.github.coderodde.tictactoe.ai.bots.PlayerType.NONE;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.X;
import java.util.Arrays;

/**
 *
 */
public final class TicTacToeBoard {
    
    public static final int N = 3;
    
    private static final int[][][] STREAK_POSITIONS = {
        // Horizontal rows:
        {{0, 0}, {1, 0}, {2, 0}},
        {{0, 1}, {1, 1}, {2, 1}},
        {{0, 2}, {1, 2}, {2, 2}},
        
        // Vertical columns:
        {{0, 0}, {0, 1}, {0, 2}},
        {{1, 0}, {1, 1}, {1, 2}},
        {{2, 0}, {2, 1}, {2, 2}},
        
        // Diagonals:
        {{0, 0}, {1, 1}, {2, 2}},
        {{2, 0}, {1, 1}, {0, 2}},
    };
    
    private final PlayerType[][] grid = new PlayerType[N][N];
    
    public TicTacToeBoard() {
        for (int y = 0; y < N; ++y) {
            for (int x = 0; x < N; ++x) {
                grid[y][x] = NONE;
            }
        }
    }
    
    public TicTacToeBoard(TicTacToeBoard other) {
        for (int y = 0; y < N; ++y) {
            for (int x = 0; x < N; ++x) {
                grid[y][x] = other.grid[y][x];
            }
        }
    }
    
    @Override
    public boolean equals(Object o) {
        return o instanceof TicTacToeBoard other
               && Arrays.deepEquals(grid, other.grid);
    }
    
    public boolean isFull() {
        for (int row = 0; row < N; ++row) {
            for (int column = 0; column < N; ++column) {
                if (get(column, row) == NONE) {
                    return false;
                }
            }
        }
        
        return true;
    }
    
    public PlayerType get(int x, int y) {
        return grid[y][x];
    }
    
    public void set(int x, int y, PlayerType playerType) {
        grid[y][x] = playerType;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        
        for (int col = 0; col < N; ++col) {
            sb.append(mark(col, 0));
        }
        
        for (int row = 1; row < N; ++row) {
            sb.append('\n');
            
            for (int col = 0; col < N; ++col) {
                sb.append(mark(col, row));
            }
        }
        
        return sb.toString();
    }
    
    private char mark(int x, int y) {
        PlayerType type = get(x, y);
        
        if (type == NONE) {
            return '.';
        }
        
        return type == X ? 'X' : 'O';
    }
    
    public PlayerType checkVictory() {
        for (int[][] streakDescriptor : STREAK_POSITIONS) {
            PlayerType playerType = checkVictory(streakDescriptor);
            
            if (playerType != NONE) {
                return playerType;
            }
        }
        
        return NONE;
    }
    
    private PlayerType checkVictory(int[][] streakDescriptor) {
        int[] firstPoint = streakDescriptor[0];
        PlayerType expectedPlayerType = get(firstPoint[0], firstPoint[1]);
        
        for (int i = 1; i < streakDescriptor.length; ++i) {
            int[] point = streakDescriptor[i];
            PlayerType playerType = get(point[0], point[1]);
            
            if (playerType != expectedPlayerType) {
                return NONE;
            }
        }
        
        return expectedPlayerType;
    }
}

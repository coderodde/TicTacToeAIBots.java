package io.github.coderodde.tictactoe.ai.bots;

/**
 * Defines the player types.
 */
public enum PlayerType {
    /**
     * The maximizing X player.
     */
    X,
    /**
     * The minimizing O player.
     */
    O,
    /**
     * Used in the boards to denote free cells.
     */
    NONE;
    
    /**
     * Returns the textual representation of the player.
     * 
     * @return the textual representation of the player.
     */
    @Override
    public String toString() {
        switch (this) {
            case X:
                return "X";
                
            case O:
                return "O";
                
            case NONE:
                return ".";
                
            default:
                throw new EnumConstantNotPresentException(
                    PlayerType.class, 
                    name());
        }
    }
}
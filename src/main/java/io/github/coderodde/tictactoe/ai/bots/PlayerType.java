package io.github.coderodde.tictactoe.ai.bots;

public enum PlayerType {
    X,
    O,
    NONE;
    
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
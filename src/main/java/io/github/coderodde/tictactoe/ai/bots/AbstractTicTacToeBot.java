package io.github.coderodde.tictactoe.ai.bots;

/**
 * Specifies the API for the state movement algorithms.
 */
public abstract class AbstractTicTacToeBot {

    protected int numberOfExpansions;
    protected int numberOfLeaves;
    
    /**
     * Returns the next move starting from {@code board}.
     * 
     * @param board      the search starting state.
     * @param playerType the type of the player making a ply.
     * 
     * @return the result object describing the next move, number of leaves and
     *         the number of game tree node expansions.
     */
    public abstract Result search(TicTacToeBoard board, PlayerType playerType);
    
    /**
     * Returns the human-readable name of this algorithm.
     * 
     * @return the name of this algorithm.
     */
    public abstract String getAlgorithmName();
    
    /**
     * Stores the search related data: the next board, the number of leaves and
     * the number of game tree node expansions in the search process.
     */
    public static final record Result(TicTacToeBoard board, 
                                      int numberOfExpansitions,
                                      int numberOfLeaves) {}
    
    protected void initCounters() {
        numberOfExpansions = 0;
        numberOfLeaves     = 0;
    }
    
    protected Result wrapResults(TicTacToeBoard board) {
        return new Result(board, 
                          numberOfExpansions, 
                          numberOfLeaves);
    }
}

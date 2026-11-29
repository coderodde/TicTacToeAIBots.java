package io.github.coderodde.tictactoe.ai.bots;

/**
 * Specifies the API for the state movement algorithms.
 */
public sealed interface TicTacToeBot permits AlphaBetaPruningBot,
                                             AlphaBetaSSSStarBot,
                                             MinimaxBot,
                                             MTDfBot,
                                             NegaScoutBot,
                                             PVSBot,
                                             SSSStarBot {

    /**
     * Returns the next move starting from {@code board}.
     * 
     * @param board      the search starting state.
     * @param playerType the type of the player making a ply.
     * 
     * @return the next most optimal move. 
     */
    public TicTacToeBoard search(TicTacToeBoard board, PlayerType playerType);
    
    /**
     * Returns the human-readable name of this algorithm.
     * 
     * @return the name of this algorithm.
     */
    public String getAlgorithmName();
}

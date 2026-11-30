package io.github.coderodde.tictactoe.ai.bots;

import static io.github.coderodde.tictactoe.ai.bots.Misc.invert;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.NONE;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.O;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.X;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public final class GamePlayTicTacToeBotTest {
    
    private static final AbstractTicTacToeBot[] BOTS = {
        new MinimaxBot(),
        new AlphaBetaPruningBot(),
        new NegaScoutBot(),
        new PVSBot(),
        new MTDfBot(),
        new SSSStarBot(),
        new AlphaBetaSSSStarBot()
    };
    
    private static final TicTacToeBoard CORRECT_RESULT_BOARD = 
                     new TicTacToeBoard();
    
    static {
        CORRECT_RESULT_BOARD.set(0, 0, O);
        CORRECT_RESULT_BOARD.set(1, 0, O);
        CORRECT_RESULT_BOARD.set(2, 0, X);
        
        CORRECT_RESULT_BOARD.set(0, 1, X);
        CORRECT_RESULT_BOARD.set(1, 1, X);
        CORRECT_RESULT_BOARD.set(2, 1, O);
        
        CORRECT_RESULT_BOARD.set(0, 2, O);
        CORRECT_RESULT_BOARD.set(1, 2, X);
        CORRECT_RESULT_BOARD.set(2, 2, X);
    }
    
    @Test
    public void all() {
        for (AbstractTicTacToeBot bot : BOTS) {
            testBot(bot);
        }
    }
    
    private static void testBot(AbstractTicTacToeBot bot) {
        TicTacToeBoard board  = new TicTacToeBoard();
        PlayerType playerType = X;
        
        do {
            board      = bot.search(board, playerType).board();
            playerType = invert(playerType);
            
        } while (board.checkVictory() != NONE || !board.isFull());
        
        assertEquals(CORRECT_RESULT_BOARD, board);
    }
}

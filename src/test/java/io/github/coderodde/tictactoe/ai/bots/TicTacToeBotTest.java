package io.github.coderodde.tictactoe.ai.bots;

import static io.github.coderodde.tictactoe.ai.bots.PlayerType.NONE;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.O;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.X;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

public class TicTacToeBotTest {
    
    static Stream<AbstractTicTacToeBot> bots() {
        return Stream.of(new AlphaBetaDualStarBot(),
                         new AlphaBetaPruningBot(),
                         new AlphaBetaSSSStarBot(),
                         new MTDfBot(),
                         new MinimaxBot(),
                         new NegaScoutBot(),
                         new PVSBot(),
                         new SSSStarBot());
    }

    @ParameterizedTest
    @MethodSource("bots")
    public void firstMove(AbstractTicTacToeBot bot) {
        TicTacToeBoard board = new TicTacToeBoard();
        
        board = bot.search(board, O).board();
        
        TicTacToeBoard expectedBoard = new TicTacToeBoard();
        
        expectedBoard.set(1, 1, O);
        
        assertEquals(expectedBoard, board);
    }
    
    @ParameterizedTest
    @MethodSource("bots")
    public void lastMove(AbstractTicTacToeBot bot) {
        TicTacToeBoard board = new TicTacToeBoard();
        
        // OXX
        // OO.
        // XOX
        
        board.set(0, 0, O);
        board.set(1, 0, X);
        board.set(2, 0, X);
        
        board.set(0, 1, O);
        board.set(1, 1, O);
        board.set(2, 1, NONE);
        
        board.set(0, 2, X);
        board.set(1, 2, O);
        board.set(2, 2, X);
        
        TicTacToeBoard expectedBoard = new TicTacToeBoard(board);
        
        expectedBoard.set(2, 1, O);
        
        board = bot.search(board, O).board();
        
        assertEquals(expectedBoard, board);
    }
}

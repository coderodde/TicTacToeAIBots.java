package io.github.coderodde.tictactoe.ai.bots.benchmark;

import io.github.coderodde.statistics.run.BenchmarkRunner;
import io.github.coderodde.statistics.run.BenchmarkSummary;
import io.github.coderodde.statistics.run.SignificanceLevel;
import io.github.coderodde.tictactoe.ai.bots.AlphaBetaPruningAIBot;
import io.github.coderodde.tictactoe.ai.bots.MinimaxAIBot;
import io.github.coderodde.tictactoe.ai.bots.TicTacToeAIBot;

/**
 *
 */
public final class Benchmark {
    
    private static final int BENCHMARK_ITERATIONS = 10;
    private static final double SIGNIFICANCE_LEVEL_VALUE = 0.01;
    private static final SignificanceLevel SIGNIFICANCE_LEVEL = 
                     new SignificanceLevel(SIGNIFICANCE_LEVEL_VALUE);
    
    private static final TicTacToeAIBot[] BOTS = {
        new MinimaxAIBot(),
        new AlphaBetaPruningAIBot(),
    };
    
    public static void main(String[] args) {
        BenchmarkRunner[] benchmarkRunners = createBenchmarkRunners();
        Runnable[] benchmarkRunnables      = createBenchmarkRunnables();
        
        for (int botIndex = 0; botIndex < BOTS.length; ++botIndex) {
            benchmarkRunners[botIndex].measure(benchmarkRunnables[botIndex],
                                               BENCHMARK_ITERATIONS);
        }
        
        printSummaries(benchmarkRunners);
    }
    
    private static BenchmarkRunner[] createBenchmarkRunners() {
        BenchmarkRunner[] runners = new BenchmarkRunner[BOTS.length];
        
        for (int i = 0; i < runners.length; ++i) {
            runners[i] = new BenchmarkRunner(SIGNIFICANCE_LEVEL);
        }
        
        return runners;
    }
    
    private static Runnable[] createBenchmarkRunnables() {
        Runnable[] runnables = new Runnable[BOTS.length];
        
        for (int i = 0; i < runnables.length; ++i) {
            runnables[i] = new AIBotBenchmarkRunnable(BOTS[i]);
        }
        
        return runnables;
    }
    
    private static int getLongestAlgorithmName() {
        int longestNameLength = 0;
        
        for (TicTacToeAIBot bot : BOTS) {
            longestNameLength = Math.max(longestNameLength, 
                                         bot.getAlgorithmName().length());
        }
        
        return longestNameLength;
    }

    private static void printSummaries(BenchmarkRunner[] benchmarkRunners) {
        int algorithmNameLength = getLongestAlgorithmName();
        
        String format = "%%%ds: %%s".formatted(algorithmNameLength);
        
        for (int i = 0; i < benchmarkRunners.length; ++i) {
            TicTacToeAIBot bot       = BOTS[i];
            
            BenchmarkSummary summary = 
                benchmarkRunners[i].getBenchmarkSummary();
            
            System.out.println(format.formatted(bot.getAlgorithmName(), summary));
        }
    }
}

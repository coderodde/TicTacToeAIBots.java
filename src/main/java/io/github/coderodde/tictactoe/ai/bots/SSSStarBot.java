package io.github.coderodde.tictactoe.ai.bots;

import static io.github.coderodde.tictactoe.ai.bots.Misc.MOVE_ORDER;
import static io.github.coderodde.tictactoe.ai.bots.Misc.getDepth;
import static io.github.coderodde.tictactoe.ai.bots.Misc.invert;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.NONE;
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Queue;

/**
 * Implements the <a href="https://en.wikipedia.org/wiki/SSS*">SSS*</a> game
 * tree search algorithm.
 */
public final class SSSStarBot extends AbstractTicTacToeBot {
    
    /**
     * The infinity sentinel.
     */
    private static final int INF = Integer.MAX_VALUE;

    /**
     * The node status.
     */
    private enum Status {
        /**
         * Denotes that the node is not finished.
         */
        LIVE,
        
        /**
         * Denotes that the node is ready.
         */
        SOLVED;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public String getAlgorithmName() {
        return "SSS*";
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Result search(TicTacToeBoard board,
                         PlayerType playerType) {
        
        zeroCounters();
        
        if (board.checkVictory() != NONE || board.isFull()) {
            ++numberOfLeaves;
            return wrapResults(null);
        }
        
        Node root = new Node(new TicTacToeBoard(board),
                             null,
                             playerType,
                             true,
                             getDepth(board),
                             0L);
        
        sssStar(root, playerType);
        
        if (root.bestChild == null) {
            throw new IllegalStateException(
                "SSS* did not find an optimal move.");
        }
        
        return wrapResults(root.bestChild.board);
    }
    
    /**
     * The main computation routine.
     * 
     * @param root             the node representing the starting board.
     * @param maximizingPlayer the player type that aims to maximize.
     * @return 
     */
    private int sssStar(Node root,
                        PlayerType maximizingPlayer) {
        
        Queue<Entry> open = new PriorityQueue<>(ENTRY_COMPARATOR);
        
        open.add(new Entry(root, Status.LIVE, INF));
        
        while (!open.isEmpty()) {
            Entry entry = open.remove();
            
            Node node = entry.node;
            int merit = entry.merit;
            
            if (isObsolete(node)) {
                continue;
            }
            
            // Termination condition:
            if (node == root && entry.status == Status.SOLVED) {
                return merit;
            }
            
            if (entry.status == Status.LIVE) {
                PlayerType winner = node.board.checkVictory();
                
                if (winner != NONE || node.depth == 0) {
                    // Rule 4: A LIVE terminal node becomes SOLVED:
                    int value = evaluate(node,
                                         winner,
                                         maximizingPlayer);
                    
                    open.add(new Entry(node,
                                       Status.SOLVED,
                                       Math.min(merit, value)));
                } else if (node.maximizing) {
                    // Rule 6: Expand all children of a LIVE MAX node:
                    ++numberOfExpansions;
                    
                    Node child;
                    
                    while ((child = generateNextChild(node)) != null) {
                        open.add(new Entry(child,
                                           Status.LIVE,
                                           merit));
                    }
                } else {
                    // Rule 5: Expand only the first child of a LIVE MIN node:
                    ++numberOfExpansions;
                    
                    Node child = generateNextChild(node);
                    
                    open.add(new Entry(child,
                                       Status.LIVE,
                                       merit));
                }
            } else {
                // Handle a SOLVED non-root node:
                Node parent = node.parent;
                
                if (parent.maximizing) {
                    // Rule 1: A SOLVED child of a MAX node solves its parent:
                    parent.bestChild = node;
                    parent.closed    = true;
                    
                    open.add(new Entry(parent, 
                                       Status.SOLVED, 
                                       merit));
                } else {
                    // Rule 2: Generate the next sibling lazily:
                    Node nextSibling = generateNextChild(parent);
                    
                    if (nextSibling != null) {
                        open.add(new Entry(nextSibling,
                                           Status.LIVE,
                                           merit));
                    } else {
                        // Rule 3: Solve the MIN parent:
                        open.add(new Entry(parent,
                                           Status.SOLVED,
                                           merit));
                    }
                }
            }
        }
        
        throw new IllegalStateException(
            "OPEN exhausted before solving the root.");
    }
    
    /**
     * Generates the next legal child of the input node.
     * 
     * @param node the parent node.
     * 
     * @return the next child or {@code null} if exhausted.
     */
    private static Node generateNextChild(Node node) {
        while (node.nextMoveIndex < MOVE_ORDER.length) {
            int moveIndex = node.nextMoveIndex++;
            
            int x = MOVE_ORDER[moveIndex][0];
            int y = MOVE_ORDER[moveIndex][1];
            
            if (node.board.get(x, y) != NONE) {
                continue;
            }
        
            TicTacToeBoard childBoard = new TicTacToeBoard(node.board);
            
            childBoard.set(x, y, node.playerType);
            
            long childPath = 
                    node.path |
                    ((long) (moveIndex + 1) << (4 * (node.depth - 1)));
            
            return new Node(childBoard,
                            node,
                            invert(node.playerType),
                            !node.maximizing,
                            node.depth - 1,
                            childPath);
        }
        
        return null;
    }
    
    /**
     * Checks whether a node belongs to a discarded subtree.
     * 
     * @param node the node to check.
     * 
     * @return {@code true} if an ancestor has been closed.
     */
    private static boolean isObsolete(Node node) {
        Node ancestor = node.parent;
        
        while (ancestor != null) {
            if (ancestor.closed) {
                return true;
            }
            
            ancestor = ancestor.parent;
        }
        
        return false;
    }
    
    /**
     * Evaluates a terminal node.
     * 
     * @param node             the terminal node.
     * @param winner           the winning player.
     * @param maximizingPlayer the maximizing player.
     * 
     * @return the terminal evaluation.
     */
    private int evaluate(Node node,
                         PlayerType winner,
                         PlayerType maximizingPlayer) {
        
        ++numberOfLeaves;
        
        if (winner == NONE) {
            return 0;
        }
        
        int value = node.depth + 1;
        
        return winner == maximizingPlayer ? value : -value;
    }
    
    private static final class Node {
        TicTacToeBoard board;
        Node           parent;
        PlayerType     playerType;
        boolean        maximizing;
        int            depth;
        long           path;
        int            nextMoveIndex;
        boolean        closed;
        Node           bestChild;
        
        Node(TicTacToeBoard board,
             Node parent,
             PlayerType playerType,
             boolean  maximizing,
             int depth,
             long path) {
            
            this.board        = board;
            this.parent       = parent;
            this.playerType   = playerType;
            this.maximizing   = maximizing;
            this.depth        = depth;
            this.path         = path;
        }
    }
    
    private static final class Entry {
        Node   node;
        Status status;
        int    merit;
    
        Entry(Node node, Status status, int merit) {
            this.node   = node;
            this.status = status;
            this.merit  = merit;
        }
    }
    
    private static final Comparator<Entry> ENTRY_COMPARATOR = 
        (e1, e2) -> {
            int cmp = Integer.compare(e2.merit, e1.merit);

            if (cmp != 0) {
                return cmp;
            }

            return Long.compare(e1.node.path, e2.node.path);
        };
}

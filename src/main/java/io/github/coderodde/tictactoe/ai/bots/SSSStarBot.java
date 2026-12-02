package io.github.coderodde.tictactoe.ai.bots;

import static io.github.coderodde.tictactoe.ai.bots.Misc.MOVE_ORDER;
import static io.github.coderodde.tictactoe.ai.bots.Misc.getDepth;
import static io.github.coderodde.tictactoe.ai.bots.Misc.invert;
import static io.github.coderodde.tictactoe.ai.bots.PlayerType.NONE;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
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
                             0,
                             0);
        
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
                    generateChildren(node);
                    
                    for (Node child : node.children) {
                        open.add(new Entry(child, Status.LIVE, merit));
                    }
                } else {
                    // Rule 5: Expand only the first child of a LIVE MIN node:
                    generateChildren(node);
                    
                    Node firstChild = node.children.get(0);
                    
                    open.add(new Entry(firstChild,
                                       Status.LIVE,
                                       merit));
                }
            } else {
                // Handle a SOLVED non-root node:
                Node parent = node.parent;
                
                if (parent.maximizing) {
                    // Rule 1: A SOLVED child of a MAX node solves its parent:
                    parent.bestChild = node;
                    purgeDescendants(open, parent);
                    
                    open.add(new Entry(parent, 
                                       Status.SOLVED, 
                                       merit));
                } else {
                    int nextSiblingIndex = node.siblingIndex + 1;
                    
                    if (nextSiblingIndex < parent.children.size()) {
                        // Rule 2: Search the neext sibling:
                        Node nextSibling = 
                            parent.children.get(nextSiblingIndex);
                        
                        open.add(new Entry(nextSibling,
                                           Status.LIVE, 
                                           merit));
                    } else {
                        // Rule 3: All necessary children of this MIN node have
                        // been processed:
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
     * Generates the children of {@code node} if not already generated.
     * @param node 
     */
    private void generateChildren(Node node) {
        if (node.children != null) {
            return;
        }
        
        ++numberOfExpansions;
        
        node.children = new ArrayList<>(node.depth);
        
        PlayerType opponent = invert(node.playerType);
        
        for (int[] cell : MOVE_ORDER) {
            int x = cell[0];
            int y = cell[1];
            
            if (node.board.get(x, y) != NONE) {
                continue;
            }
            
            TicTacToeBoard childBoard = new TicTacToeBoard(node.board);
            
            childBoard.set(x, y, node.playerType);
            
            int siblingIndex = node.children.size();
            
            long childPath = 
                node.path | 
                ((long) (siblingIndex + 1) << (4 * (node.depth - 1)));
            
            Node child = new Node(
                    childBoard,
                    node,
                    opponent,
                    !node.maximizing,
                    node.depth - 1,
                    siblingIndex,
                    childPath
            );
            
            node.children.add(child);
        }
    }
    
    private static void purgeDescendants(Queue<Entry> open,
                                         Node ancestor) {
        
        open.removeIf(entry -> isDescending(entry.node, ancestor));
    }
    
    private static boolean isDescending(Node node,
                                        Node ancestor) {
        if (node.depth >= ancestor.depth) {
            return false;
        }
        
        long mask = -1L << (4 * ancestor.depth);
        
        return (node.path & mask) == ancestor.path;
    }
    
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
        int            siblingIndex;
        long           path;
        List<Node>     children;
        Node           bestChild;
        
        Node(TicTacToeBoard board,
             Node parent,
             PlayerType playerType,
             boolean  maximizing,
             int depth,
             int siblingIndex,
             long path) {
            
            this.board        = board;
            this.parent       = parent;
            this.playerType   = playerType;
            this.maximizing   = maximizing;
            this.depth        = depth;
            this.siblingIndex = siblingIndex;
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
            Comparator.comparingInt((Entry e) -> e.merit)
                      .reversed()
                      .thenComparing(e -> e.node.path);
}

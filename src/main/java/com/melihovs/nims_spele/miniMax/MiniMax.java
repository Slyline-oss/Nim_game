package com.melihovs.nims_spele.miniMax;

import com.melihovs.nims_spele.services.GraphNode;
import com.melihovs.nims_spele.services.Level;
import org.springframework.stereotype.Service;

import java.util.Comparator;

/**
 * Minimax over the game graph.
 *
 *  - Terminal node: the player to move has no move and loses.
 *      MAX (computer) to move -> HUMAN_WINS (-1)
 *      MIN (human)    to move -> COMPUTER_WINS (+1)
 *  - MAX node: maximum of its children's grades.
 *  - MIN node: minimum of its children's grades.
 *
 * The graph is a DAG with shared nodes, so evaluation is memoized:
 * each node is graded once (depth-first, post-order).
 * Recursion depth is at most the number of matches, so it cannot overflow.
 *
 * Stateless: safe to share between users.
 */
@Service
public class MiniMax {

    public void evaluate(GraphNode node) {
        if (node.isEvaluated()) return;

        if (node.isTerminal()) {
            node.setGrade(node.getLevel() == Level.MAX ? GraphNode.HUMAN_WINS : GraphNode.COMPUTER_WINS);
            return;
        }

        boolean maximizing = node.getLevel() == Level.MAX;
        int best = maximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        for (GraphNode child : node.getChildren()) {
            evaluate(child);
            best = maximizing ? Math.max(best, child.getGrade()) : Math.min(best, child.getGrade());
        }
        node.setGrade(best);
    }

    /** The move the computer plays from {@code node}: the child with the highest grade. */
    public GraphNode bestMove(GraphNode node) {
        if (node.isTerminal()) throw new IllegalArgumentException("No moves from terminal node " + node);
        return node.getChildren().stream()
                .max(Comparator.comparingInt(GraphNode::getGrade))
                .orElseThrow();
    }
}

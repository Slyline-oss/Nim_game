package com.melihovs.nims_spele.miniMax;

import com.melihovs.nims_spele.services.GraphBuildService;
import com.melihovs.nims_spele.services.GraphNode;
import com.melihovs.nims_spele.services.Level;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class MiniMaxTest {

    private final GraphBuildService builder = new GraphBuildService();
    private final MiniMax miniMax = new MiniMax();

    /** Sprague-Grundy value of a single pile in Grundy's game (mex over all splits). */
    private static int[] grundyValues(int max) {
        int[] g = new int[max + 1];
        for (int n = 1; n <= max; n++) {
            Set<Integer> reachable = new HashSet<>();
            for (int j = 1; 2 * j < n; j++) reachable.add(g[j] ^ g[n - j]);
            int mex = 0;
            while (reachable.contains(mex)) mex++;
            g[n] = mex;
        }
        return g;
    }

    /** Minimax must agree with theory: the player to move loses iff the XOR of Grundy values is 0. */
    @Test
    void minimaxMatchesSpragueGrundyForEveryReachablePosition() {
        int[] g = grundyValues(14);
        for (int matches = 6; matches <= 14; matches++) {
            for (Level first : Level.values()) {
                GraphNode root = builder.generateGraph(matches, first);
                miniMax.evaluate(root);
                for (GraphNode node : allNodes(root)) {
                    int xor = node.getPiles().stream().mapToInt(p -> g[p]).reduce(0, (a, b) -> a ^ b);
                    boolean moverWins = xor != 0;
                    boolean computerToMove = node.getLevel() == Level.MAX;
                    int expected = moverWins == computerToMove ? GraphNode.COMPUTER_WINS : GraphNode.HUMAN_WINS;
                    assertEquals(expected, node.getGrade(), "Wrong grade for " + node);
                }
            }
        }
    }

    @Test
    void identicalPositionsAreMerged() {
        GraphNode root = builder.generateGraph(14, Level.MIN);
        Set<List<Integer>> seen = new HashSet<>();
        for (GraphNode node : allNodes(root)) {
            assertTrue(seen.add(node.getPiles()), "Duplicate node " + node.getPiles());
        }
    }

    @Test
    void movesSplitIntoTwoUnequalNonEmptyPiles() {
        GraphNode root = builder.generateGraph(7, Level.MIN);
        List<List<Integer>> moves = root.getChildren().stream().map(GraphNode::getPiles).toList();
        assertEquals(List.of(List.of(1, 6), List.of(2, 5), List.of(3, 4)), moves);
    }

    /** Covers the old bug: positions with several winning moves must still yield exactly one, winning, move. */
    @Test
    void computerAlwaysPicksAWinningMoveWhenOneExists() {
        int positionsWithSeveralWins = 0;
        for (int matches = 6; matches <= 14; matches++) {
            GraphNode root = builder.generateGraph(matches, Level.MAX);
            miniMax.evaluate(root);
            for (GraphNode node : allNodes(root)) {
                if (node.getLevel() != Level.MAX || node.isTerminal()) continue;
                long wins = node.getChildren().stream().filter(c -> c.getGrade() == GraphNode.COMPUTER_WINS).count();
                if (wins > 1) positionsWithSeveralWins++;
                if (wins > 0) assertEquals(GraphNode.COMPUTER_WINS, miniMax.bestMove(node).getGrade());
            }
        }
        assertTrue(positionsWithSeveralWins > 0, "Expected some positions with multiple winning moves");
    }

    private static Collection<GraphNode> allNodes(GraphNode root) {
        Set<GraphNode> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        Deque<GraphNode> stack = new ArrayDeque<>(List.of(root));
        while (!stack.isEmpty()) {
            GraphNode node = stack.pop();
            if (visited.add(node)) stack.addAll(node.getChildren());
        }
        return visited;
    }
}

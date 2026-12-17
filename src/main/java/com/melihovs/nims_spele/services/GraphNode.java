package com.melihovs.nims_spele.services;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One game position: a multiset of piles plus the player to move.
 * Piles are stored sorted, so equal positions have equal pile lists.
 */
public class GraphNode {

    /** Grade of a position the computer (MAX) wins with perfect play. */
    public static final int COMPUTER_WINS = 1;
    /** Grade of a position the human (MIN) wins with perfect play. */
    public static final int HUMAN_WINS = -1;

    private final List<Integer> piles;
    private final Level level;
    private final List<GraphNode> children = new ArrayList<>();
    private Integer grade; // null until evaluated by MiniMax

    public GraphNode(List<Integer> piles, Level level) {
        List<Integer> sorted = new ArrayList<>(piles);
        Collections.sort(sorted);
        this.piles = Collections.unmodifiableList(sorted);
        this.level = level;
    }

    void addChild(GraphNode child) {
        children.add(child);
    }

    public List<Integer> getPiles() {
        return piles;
    }

    public List<GraphNode> getChildren() {
        return Collections.unmodifiableList(children);
    }

    public Level getLevel() {
        return level;
    }

    /** A position with no legal moves: the player to move loses. */
    public boolean isTerminal() {
        return children.isEmpty();
    }

    public boolean isEvaluated() {
        return grade != null;
    }

    public int getGrade() {
        if (grade == null) throw new IllegalStateException("Node not evaluated yet: " + this);
        return grade;
    }

    public void setGrade(int grade) {
        this.grade = grade;
    }

    @Override
    public String toString() {
        return "GraphNode{piles=" + piles + ", level=" + level + ", grade=" + grade + "}";
    }
}

package com.melihovs.nims_spele.services;

import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Builds the complete game graph (a DAG) for Grundy's game:
 * a move splits one pile into two non-empty piles of different sizes.
 * Piles of size 1 or 2 cannot be split.
 *
 * Identical positions reached by different move orders are merged into one node.
 * Every move adds exactly one pile, so the player to move is fully determined by
 * the pile list and the sorted pile list is a sufficient key for deduplication.
 *
 * Stateless: safe to share between users.
 */
@Service
public class GraphBuildService {

    public GraphNode generateGraph(int amountOfMatches, Level startingLevel) {
        GraphNode root = new GraphNode(List.of(amountOfMatches), startingLevel);

        Map<List<Integer>, GraphNode> known = new HashMap<>();
        known.put(root.getPiles(), root);

        Deque<GraphNode> queue = new ArrayDeque<>();
        queue.add(root);

        while (!queue.isEmpty()) {
            GraphNode node = queue.poll();
            for (List<Integer> nextPiles : possibleMoves(node.getPiles())) {
                GraphNode child = known.get(nextPiles);
                if (child == null) {
                    child = new GraphNode(nextPiles, node.getLevel().opponent());
                    known.put(child.getPiles(), child);
                    queue.add(child);
                }
                node.addChild(child);
            }
        }
        return root;
    }

    /**
     * All distinct positions reachable in one move, each as a sorted pile list.
     * Splitting pile p into (p - j, j) for 1 <= j < p / 2 (strictly, so the parts differ).
     */
    static Set<List<Integer>> possibleMoves(List<Integer> piles) {
        Set<List<Integer>> result = new LinkedHashSet<>();
        for (int i = 0; i < piles.size(); i++) {
            int pile = piles.get(i);
            if (i > 0 && piles.get(i - 1) == pile) continue; // same-sized pile gives same results
            for (int j = 1; 2 * j < pile; j++) {
                List<Integer> next = new ArrayList<>(piles.size() + 1);
                next.addAll(piles.subList(0, i));
                next.addAll(piles.subList(i + 1, piles.size()));
                next.add(pile - j);
                next.add(j);
                Collections.sort(next);
                result.add(next);
            }
        }
        return result;
    }
}

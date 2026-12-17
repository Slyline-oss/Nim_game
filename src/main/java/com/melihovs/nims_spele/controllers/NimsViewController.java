package com.melihovs.nims_spele.controllers;

import com.melihovs.nims_spele.miniMax.MiniMax;
import com.melihovs.nims_spele.services.GraphBuildService;
import com.melihovs.nims_spele.services.GraphNode;
import com.melihovs.nims_spele.services.Level;
import org.springframework.stereotype.Controller;

/**
 * Stateless facade used by the view. Each call returns a new, fully evaluated
 * game graph, so concurrent users never share game state.
 */
@Controller
public class NimsViewController {

    private final GraphBuildService graphBuilder;
    private final MiniMax miniMax;

    public NimsViewController(GraphBuildService graphBuilder, MiniMax miniMax) {
        this.graphBuilder = graphBuilder;
        this.miniMax = miniMax;
    }

    public GraphNode newGame(int amountOfMatches, Level startingLevel) {
        GraphNode root = graphBuilder.generateGraph(amountOfMatches, startingLevel);
        miniMax.evaluate(root);
        return root;
    }

    public GraphNode computerMove(GraphNode node) {
        return miniMax.bestMove(node);
    }
}

package com.melihovs.nims_spele.views;

import com.melihovs.nims_spele.controllers.NimsViewController;
import com.melihovs.nims_spele.services.GraphNode;
import com.melihovs.nims_spele.services.Level;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.shared.Registration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Game UI. One instance per browser tab, so the game state kept here is per user.
 * Each turn shows a row with one button per possible next position.
 */
@Route(value = "/")
@PageTitle("Nims Spele")
public class NimsView extends VerticalLayout {

    private static final Logger logger = LoggerFactory.getLogger(NimsView.class);

    private static final int MIN_MATCHES = 6;
    private static final int MAX_MATCHES = 30;
    private static final String HUMAN_FIRST = "Sākšu pirmais";
    private static final String HUMAN_SECOND = "Sākšu otrais";

    private final NimsViewController controller;
    private final IntegerField input = new IntegerField();
    private final Button start = new Button("Start");
    private final Button restart = new Button("Restart");
    private final Select<String> selector = new Select<>();

    public NimsView(NimsViewController controller) {
        this.controller = controller;
        setAlignItems(Alignment.CENTER);
        generateLayout();
    }

    private void generateLayout() {
        input.setMin(MIN_MATCHES);
        input.setMax(MAX_MATCHES);
        input.setValue(7);
        input.setStepButtonsVisible(true);
        input.setHelperText("No " + MIN_MATCHES + " līdz " + MAX_MATCHES);

        start.addClickListener(e -> startGame());
        restart.addClickListener(e -> UI.getCurrent().getPage().reload());

        selector.setEmptySelectionAllowed(false);
        selector.setLabel("Izvēlēties, kurš spēlēs pirmais");
        selector.setItems(HUMAN_FIRST, HUMAN_SECOND);
        selector.setValue(HUMAN_FIRST);

        add(new H1("NIMS SPĒLE"),
                new HorizontalLayout(input, start, restart),
                new HorizontalLayout(selector));
    }

    private void startGame() {
        Integer matches = input.getValue();
        if (matches == null || matches < MIN_MATCHES || matches > MAX_MATCHES) {
            Notification.show("Ievadiet skaitli no " + MIN_MATCHES + " līdz " + MAX_MATCHES,
                            3000, Notification.Position.TOP_START)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }
        Level firstPlayer = HUMAN_FIRST.equals(selector.getValue()) ? Level.MIN : Level.MAX;

        GraphNode root = controller.newGame(matches, firstPlayer);
        start.setEnabled(false);
        input.setEnabled(false);
        selector.setEnabled(false);
        logger.info("Game started: {} matches, {} moves first", matches, firstPlayer);

        add(new Button(root.getPiles().toString()));
        showTurn(root);
    }

    /** Renders the choices for {@code position}; plays automatically if it is the computer's turn. */
    private void showTurn(GraphNode position) {
        if (position.isTerminal()) {
            endGame(position);
            return;
        }

        boolean computerTurn = position.getLevel() == Level.MAX;
        add(new Text(computerTurn ? "DATORA GĀJIENS" : "JŪSU GĀJIENS"));

        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(Alignment.CENTER);
        row.setJustifyContentMode(JustifyContentMode.CENTER);
        row.getStyle().set("flex-wrap", "wrap"); // larger games can have many moves per turn
        List<Button> buttons = new ArrayList<>();
        List<Registration> listeners = new ArrayList<>();
        Button computerChoice = null;
        GraphNode computerMove = computerTurn ? controller.computerMove(position) : null;

        for (GraphNode next : position.getChildren()) {
            Button button = new Button(next.getPiles().toString());
            buttons.add(button);
            row.add(button);
            if (next == computerMove) {
                computerChoice = button;
            } else if (!computerTurn) {
                listeners.add(button.addClickListener(e -> choose(next, button, buttons, listeners)));
            }
        }
        add(row);

        if (computerTurn) {
            computerChoice.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
            choose(computerMove, computerChoice, buttons, listeners);
        }
    }

    /** Locks the row (the move is final), highlights the chosen position and continues the game. */
    private void choose(GraphNode next, Button chosen, List<Button> rowButtons, List<Registration> listeners) {
        listeners.forEach(Registration::remove);
        rowButtons.forEach(b -> b.setEnabled(false));
        chosen.setEnabled(true);
        chosen.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        showTurn(next);
    }

    /** The player to move in a terminal position has no move and loses. */
    private void endGame(GraphNode position) {
        boolean humanWon = position.getLevel() == Level.MAX;
        Notification notification = new Notification(
                humanWon ? "Jūs uzvarējāt!" : "Dators uzvarēja!", 5000, Notification.Position.MIDDLE);
        notification.addThemeVariants(humanWon ? NotificationVariant.LUMO_SUCCESS : NotificationVariant.LUMO_ERROR);
        notification.open();
        logger.info("Game over: {} won", humanWon ? "human" : "computer");
    }
}

package blocksworld;

import javax.swing.*;
import java.awt.*;
import java.util.*; // Garde cet import pour Map, HashMap, etc.
import planning.*;
import modelling.*;
import bwmodel.*;
import bwui.*;

/**
 * Classe pour visualiser l'exécution d'un plan dans le problème Blocksworld.
 * Elle permet de voir l'état initial, l'état objectif et l'animation des actions.
 */
public class BlocksworldVisualization {

    /**
     * Affiche l'exécution du plan dans une interface graphique.
     * Trois panneaux sont affichés : initial, animation et objectif.
     *
     * @param initialState État initial du monde Blocksworld.
     * @param goalState État objectif du monde Blocksworld.
     * @param plan Liste d'actions à exécuter.
     * @param variables Variables Blocksworld pour la visualisation.
     * @param title Titre de la fenêtre graphique.
     */
    public static void showPlanExecution(Map<Variable, Object> initialState,
                                         Map<Variable, Object> goalState,
                                         java.util.List<planning.Action> plan, // Spécifier explicitement
                                         BlocksworldVariables variables,
                                         String title) {
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new GridLayout(1, 3));
        JPanel initialPanel = createPanel("Départ", initialState, variables);
        JPanel animationPanel = createPanel("Animation", initialState, variables);
        JPanel goalPanel = createPanel("Objectif", goalState, variables);

        mainPanel.add(initialPanel);
        mainPanel.add(animationPanel);
        mainPanel.add(goalPanel);
        frame.add(mainPanel);

        JButton startButton = new JButton("Démarrer");
        frame.add(startButton, BorderLayout.SOUTH);

        frame.pack();
        frame.setVisible(true);

        startButton.addActionListener(e -> {
            startButton.setEnabled(false);
            new Thread(() -> runPlan(plan, initialState, animationPanel, variables)).start();
        });
    }

    /**
     * Exécute le plan d'actions en mettant à jour l'animation à chaque étape.
     *
     * @param plan Liste d'actions à exécuter.
     * @param currentState État de départ.
     * @param animationPanel Panneau d'animation à mettre à jour.
     * @param variables Variables Blocksworld pour la visualisation.
     */
    private static void runPlan(java.util.List<planning.Action> plan, 
                                Map<Variable, Object> currentState,
                                JPanel animationPanel,
                                BlocksworldVariables variables) {
        Map<Variable, Object> state = new HashMap<>(currentState);

        for (int i = 0; i < plan.size(); i++) {
            planning.Action action = plan.get(i);
            try {
                Thread.sleep(1000); // Pause pour animation
            } catch (InterruptedException ignored) {}

            if (action.isApplicable(state)) {
                state = action.successor(state);
                updatePanel(animationPanel, "Étape " + (i + 1), state, variables);
            }
        }
    }

    /**
     * Crée un panneau pour visualiser un état.
     *
     * @param title Titre du panneau.
     * @param state État à afficher.
     * @param variables Variables Blocksworld pour la visualisation.
     * @return JPanel configuré avec la vue de l'état.
     */
    private static JPanel createPanel(String title,
                                      Map<Variable, Object> state,
                                      BlocksworldVariables variables) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));

        try {
            BWState<Integer> bwState = makeState(state, variables);
            BWIntegerGUI gui = new BWIntegerGUI(variables.getOn().size());
            JComponent view = gui.getComponent(bwState);
            panel.add(view);

            // Références pour mises à jour
            panel.putClientProperty("gui", gui);
            panel.putClientProperty("view", view);

        } catch (Exception e) {
            JLabel label = new JLabel("Erreur affichage");
            panel.add(label);
        }

        return panel;
    }

    /**
     * Met à jour un panneau avec un nouvel état et un nouveau titre.
     *
     * @param panel Panneau à mettre à jour.
     * @param title Nouveau titre.
     * @param state Nouvel état.
     * @param variables Variables Blocksworld.
     */
    private static void updatePanel(JPanel panel,
                                    String title,
                                    Map<Variable, Object> state,
                                    BlocksworldVariables variables) {
        ((javax.swing.border.TitledBorder) panel.getBorder()).setTitle(title);
        try {
            BWState<Integer> bwState = makeState(state, variables);
            BWIntegerGUI gui = (BWIntegerGUI) panel.getClientProperty("gui");
            JComponent oldView = (JComponent) panel.getClientProperty("view");

            if (gui != null && oldView != null) {
                JComponent newView = gui.getComponent(bwState);
                panel.remove(oldView);
                panel.add(newView);
                panel.revalidate();
                panel.repaint();
                panel.putClientProperty("view", newView);
            }
        } catch (Exception ignored) {}
    }

    /**
     * Transforme un état en BWState pour l'affichage.
     *
     * @param state État sous forme de Map<Variable, Object>.
     * @param variables Variables Blocksworld.
     * @return BWState correspondant à l'état.
     */
    private static BWState<Integer> makeState(Map<Variable, Object> state,
                                              BlocksworldVariables variables) {
        int numBlocks = variables.getOn().size();
        BWStateBuilder<Integer> builder = BWStateBuilder.makeBuilder(numBlocks);
        Map<Integer, Variable> onVars = variables.getOn();

        for (int block = 0; block < numBlocks; block++) {
            Variable var = onVars.get(block);
            if (state.containsKey(var)) {
                Object value = state.get(var);
                if (value instanceof Integer) {
                    int below = (Integer) value;
                    if (below >= 0) builder.setOn(block, below);
                }
            }
        }

        return builder.getState();
    }

    /**
     * Affiche une comparaison entre l'état initial et l'état objectif.
     *
     * @param initialState État initial.
     * @param goalState État objectif.
     * @param variables Variables Blocksworld.
     * @param title Titre de la fenêtre.
     */
    public static void showComparison(Map<Variable, Object> initialState,
                                      Map<Variable, Object> goalState,
                                      BlocksworldVariables variables,
                                      String title) {
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));
        mainPanel.add(createPanel("Départ", initialState, variables));
        mainPanel.add(createPanel("But", goalState, variables));

        frame.add(mainPanel);
        frame.pack();
        frame.setVisible(true);
    }

    /**
     * Affiche un état spécifique dans une fenêtre.
     *
     * @param instantiation État à afficher.
     * @param variables Variables Blocksworld.
     * @param title Titre de la fenêtre.
     */
    public static void display(Map<Variable, Object> instantiation,
                               BlocksworldVariables variables,
                               String title) {
        BWState<Integer> bwState = makeState(instantiation, variables);
        BWIntegerGUI gui = new BWIntegerGUI(variables.getOn().size());

        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.add(gui.getComponent(bwState));
        frame.pack();
        frame.setVisible(true);
    }

    /**
     * Version alternative pour afficher un état.
     *
     * @param title Titre de la fenêtre.
     * @param instantiation État à afficher.
     * @param variables Variables Blocksworld.
     */
    public static void displayState(String title,
                                    Map<Variable, Object> instantiation,
                                    BlocksworldVariables variables) {
        display(instantiation, variables, title);
    }

        /**
     * Affiche les solutions de plusieurs solveurs dans une même fenêtre.
     */
    public static void showMultipleSolutions(Map<String, Map<Variable, Object>> solutions,
                                           BlocksworldVariables variables,
                                           String title) {
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        JPanel solutionsPanel = new JPanel(new GridLayout(1, solutions.size()));
        
        for (Map.Entry<String, Map<Variable, Object>> entry : solutions.entrySet()) {
            String solverName = entry.getKey();
            Map<Variable, Object> solution = entry.getValue();
            
            JPanel solverPanel = createSolutionPanel(solverName, solution, variables);
            solutionsPanel.add(solverPanel);
        }

        frame.add(solutionsPanel, BorderLayout.CENTER);
        frame.pack();
        frame.setVisible(true);
    }

    /**
     * Crée un panneau pour afficher une solution.
     */
    private static JPanel createSolutionPanel(String solverName, 
                                            Map<Variable, Object> solution, 
                                            BlocksworldVariables variables) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(solverName));

        if (solution == null) {
            panel.add(new JLabel("Aucune solution", JLabel.CENTER), BorderLayout.CENTER);
            return panel;
        }

        try {
            // Créer la visualisation Blocksworld
            BWState<Integer> bwState = makeState(solution, variables);
            BWIntegerGUI gui = new BWIntegerGUI(variables.getOn().size());
            JComponent view = gui.getComponent(bwState);
            panel.add(view, BorderLayout.CENTER);

        } catch (Exception e) {
            panel.add(new JLabel("Erreur d'affichage", JLabel.CENTER));
        }

        return panel;
    }
}
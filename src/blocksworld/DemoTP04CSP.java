package blocksworld;

import cp.*;
import modelling.*;
import java.util.*;

/**
 * Classe de démonstration pour résoudre des problèmes Blocksworld
 * avec différentes combinaisons de contraintes : croissantes, régulières et les deux.
 */
public class DemoTP04CSP {

    /**
     * Méthode principale pour exécuter les tests avec différentes configurations de contraintes.
     * @param args Arguments de la ligne de commande
     */
    public static void main(String[] args) {
        System.out.println(" COMBINAISONS DE CONTRAINTES");
        System.out.println("=".repeat(50));
        
        // Tests avec différentes combinaisons de contraintes
        testIncreasingConstraints(5, 2);
        testRegularAndIncreasingConstraints(5, 2);
        testRegularConstraintsOnly(5, 2);
    }

    /**
     * Test avec uniquement des contraintes croissantes.
     * @param n Nombre de blocs
     * @param m Nombre de piles
     */
    private static void testIncreasingConstraints(int n, int m) {
        System.out.println("\n🔬 TEST CROISSANT: " + n + " blocs, " + m + " piles");
        System.out.println("-".repeat(40));
        
        Blocksworld world = new Blocksworld(n, m);
        BlocksworldVariables variables = world.getVariables();

        List<Constraint> constraints = new ArrayList<>();
        constraints.addAll(world.getConstraints());
        
        IncreasingConstraints increasing = new IncreasingConstraints(world);
        constraints.addAll(increasing.getConstraints());
        

        System.out.println("Variables: " + variables.getAllVariables().size());
        System.out.println("Contraintes: " + constraints.size());
        
        // Test avec tous les solveurs disponibles
        testWithAllSolvers(variables, constraints, "Croissante");
    }

    /**
     * Test avec des contraintes régulières ET croissantes.
     * @param n Nombre de blocs
     * @param m Nombre de piles
     */
    private static void testRegularAndIncreasingConstraints(int n, int m) {
        System.out.println("\n TEST RÉGULIÈRE + CROISSANTE: " + n + " blocs, " + m + " piles");
        System.out.println("-".repeat(40));
        
        Blocksworld world = new Blocksworld(n, m);
        BlocksworldVariables variables = world.getVariables();
        
        // Création des contraintes régulières et croissantes
        List<Constraint> constraints = new ArrayList<>();
        constraints.addAll(world.getConstraints());
        
        RegularConstraints regular = new RegularConstraints(world);
        IncreasingConstraints increasing = new IncreasingConstraints(world);
        
        // Ajout des contraintes régulières et croissantes
        constraints.addAll(regular.getConstraints());
        constraints.addAll(increasing.getConstraints());
        
        // Affichage des informations sur les variables et les contraintes
        System.out.println("Variables: " + variables.getAllVariables().size());
        System.out.println("Contraintes: " + constraints.size());
        
        // Test avec tous les solveurs disponibles
        testWithAllSolvers(variables, constraints, "Régulière+Croissante");
    }

    /**
     * Test avec uniquement des contraintes régulières.
     * @param n Nombre de blocs
     * @param m Nombre de piles
     */
    private static void testRegularConstraintsOnly(int n, int m) {
        System.out.println("\n TEST RÉGULIÈRE SEULEMENT: " + n + " blocs, " + m + " piles");
        System.out.println("-".repeat(40));
        
        Blocksworld world = new Blocksworld(n, m);
        BlocksworldVariables variables = world.getVariables();
        

        List<Constraint> constraints = new ArrayList<>();
        constraints.addAll(world.getConstraints());
        
        RegularConstraints regular = new RegularConstraints(world);
        constraints.addAll(regular.getConstraints());
        

        System.out.println("Variables: " + variables.getAllVariables().size());
        System.out.println("Contraintes: " + constraints.size());
        

        testWithAllSolvers(variables, constraints, "Régulière seulement");
    }

    /**
     * Test avec tous les solveurs disponibles (BacktrackSolver et MACSolver).
     * @param variables Variables à résoudre
     * @param constraints Contraintes à respecter
     * @param type Type de configuration de contraintes (croissante, régulière, etc.)
     */
    private static void testWithAllSolvers(BlocksworldVariables variables, 
                                           List<Constraint> constraints, 
                                           String type) {
        
        Set<Variable> allVariables = new HashSet<>(variables.getAllVariables());
        Set<Constraint> allConstraints = new HashSet<>(constraints);
           // Création des heuristiques pour HeuristicMACSolver avec les bons paramètres
        VariableHeuristic varHeuristic = new NbConstraintsVariableHeuristic(allConstraints, true);
        ValueHeuristic valHeuristic = new RandomValueHeuristic(new Random());
         Map<String, Map<Variable, Object>> allSolutions = new HashMap<>();
        // Liste des solveurs à tester avec ajout de HeuristicMACSolver
        List<Solver> solvers = Arrays.asList(
            new BacktrackSolver(allVariables, allConstraints),
            new MACSolver(allVariables, allConstraints),
            new HeuristicMACSolver(allVariables, allConstraints, varHeuristic, valHeuristic)
        );
        // Test de chaque solveur
        for (Solver solver : solvers) {
            String solverName = solver.getClass().getSimpleName();
            System.out.println("\n--- Solveur: " + solverName + " - " + type + " ---");
            
            long startTime = System.currentTimeMillis();
            Map<Variable, Object> solution = solver.solve();
            long endTime = System.currentTimeMillis();
            
            long duration = endTime - startTime;
            

            if (solution != null) {
                System.out.println(" SOLUTION TROUVÉE");
                System.out.println("  Temps de calcul: " + duration + " ms");
                displaySolution(solution, variables);
                  allSolutions.put(solverName, solution);
            } else {
                System.out.println(" AUCUNE SOLUTION TROUVÉE");
                System.out.println(" Temps de calcul: " + duration + " ms");
            }
        }
        if (!allSolutions.isEmpty()) {
        BlocksworldVisualization.showMultipleSolutions(allSolutions, variables, 
            "Comparaison des solutions - " + allVariables.size() + " blocs");
    }
    }

    /**
     * Affiche la solution sous forme de piles de blocs et vérifie les propriétés (croissante, régulière).
     * @param solution Solution trouvée par le solveur
     * @param variables Variables du problème Blocksworld
     */
    private static void displaySolution(Map<Variable, Object> solution, BlocksworldVariables variables) {
        Map<Integer, Variable> on = variables.getOn();
        int n = on.size();
        int m = variables.getFree().size();
        
        List<List<Integer>> piles = new ArrayList<>();
        for (int p = 0; p < m; p++) {
            piles.add(new ArrayList<>());
        }
        
        Set<Integer> processedBlocks = new HashSet<>();
        
        // Reconstruction des piles de blocs à partir de la solution
        for (int b = 0; b < n; b++) {
            if (processedBlocks.contains(b)) continue;
            if (solution.containsKey(on.get(b))) {
                Object position = solution.get(on.get(b));
                if (position instanceof Integer && (Integer) position < 0) {
                    int pileIndex = -((Integer) position) - 1;
                    if (pileIndex >= 0 && pileIndex < m) {
                        rebuildPile(b, solution, on, piles.get(pileIndex), processedBlocks);
                    }
                }
            }
        }
        
        // Affichage des piles et vérification des propriétés
        System.out.println("\nConfiguration solution:");
        for (int p = 0; p < piles.size(); p++) {
            List<Integer> pile = piles.get(p);
            if (pile.isEmpty()) {
                System.out.println("  Pile " + p + ": [] (vide)");
            } else {
                System.out.println("  Pile " + p + ": " + pile);
                checkProperties(pile);
            }
        }
    }

    /**
     * Vérifie les propriétés de la pile, telles que croissante ou régulière.
     * @param pile Liste des blocs dans une pile
     */
    private static void checkProperties(List<Integer> pile) {
        if (pile.size() > 1) {
            // Vérification si la pile est croissante
            boolean increasing = true;
            for (int i = 1; i < pile.size(); i++) {
                if (pile.get(i) <= pile.get(i-1)) {
                    increasing = false;
                    break;
                }
            }
            if (increasing) {
                System.out.println("    ✓ Croissante");
            }
            
            // Vérification si la pile est régulière (écart constant)
            boolean regular = true;
            int gap = pile.get(1) - pile.get(0);
            for (int i = 2; i < pile.size(); i++) {
                if (pile.get(i) - pile.get(i-1) != gap) {
                    regular = false;
                    break;
                }
            }
            if (regular) {
                System.out.println("    ✓ Régulière (écart: " + gap + ")");
            }
        }
    }

    /**
     * Reconstruction d'une pile à partir des informations de la solution.
     * @param baseBlock Bloc de base
     * @param solution Solution trouvée par le solveur
     * @param on Cartographie des blocs aux variables
     * @param pile Pile à reconstruire
     * @param processedBlocks Ensemble des blocs déjà traités
     */
    private static void rebuildPile(int baseBlock, Map<Variable, Object> solution,
                                    Map<Integer, Variable> on, List<Integer> pile,
                                    Set<Integer> processedBlocks) {
        int currentBlock = baseBlock;
        
        while (currentBlock != -1) {
            if (processedBlocks.contains(currentBlock)) break;
            
            pile.add(currentBlock);
            processedBlocks.add(currentBlock);
            
            // Chercher le bloc au-dessus du bloc courant
            int nextBlock = -1;
            for (int b = 0; b < on.size(); b++) {
                if (!processedBlocks.contains(b) && solution.containsKey(on.get(b))) {
                    Object position = solution.get(on.get(b));
                    if (position instanceof Integer && position.equals(currentBlock)) {
                        nextBlock = b;
                        break;
                    }
                }
            }
            
            currentBlock = nextBlock;
        }
    }
}
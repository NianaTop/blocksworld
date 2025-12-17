package blocksworld;

import cp.*;
import modelling.*;
import java.util.*;

/**
 * Classe de démonstration pour la résolution de problèmes de configuration régulière
 * dans le cadre du problème Blocksworld en utilisant des CSP (problèmes de satisfaction de contraintes).
 * Cette classe résout le problème de configuration régulière avec plusieurs solveurs.
 */
public class DemoTP03CSP {

    /**
     * Résout le problème de configuration régulière avec un nombre donné de blocs et de piles.
     * @param n Nombre de blocs
     * @param m Nombre de piles
     */
    public static void solveRegularConfiguration(int n, int m) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("=== EXERCICE 9 - " + n + " blocs, " + m + " piles - RÉGULIÈRE ===");
        System.out.println("=".repeat(60));
        
        // Création du monde Blocksworld avec les variables associées
        Blocksworld blocksworld = new Blocksworld(n, m);
        BlocksworldVariables variables = blocksworld.getVariables();
        
        // Création des contraintes pour le problème
        List<Constraint> constraints = new ArrayList<>();
        constraints.addAll(blocksworld.getConstraints());
        RegularConstraints regularConstraint = new RegularConstraints(blocksworld);
        constraints.addAll(regularConstraint.getConstraints());
        
        // Affichage des informations sur les variables et contraintes
        System.out.println("Nombre de variables: " + variables.getAllVariables().size());
        System.out.println("Nombre de contraintes: " + constraints.size());
        
        // Test des solveurs sur ce problème
        testSolvers(new HashSet<>(variables.getAllVariables()), new HashSet<>(constraints), variables);
    }
    
    /**
     * Teste plusieurs solveurs pour résoudre le problème CSP avec les variables et contraintes données.
     * @param variables Ensemble de variables à traiter
     * @param constraints Ensemble de contraintes à respecter
     * @param bwVariables Variables spécifiques au problème Blocksworld
     */
    private static void testSolvers(Set<Variable> variables, Set<Constraint> constraints, 
                                    BlocksworldVariables bwVariables) {
        
        // Création des heuristiques pour HeuristicMACSolver avec les bons paramètres
        VariableHeuristic varHeuristic = new NbConstraintsVariableHeuristic(constraints, true);
        ValueHeuristic valHeuristic = new RandomValueHeuristic(new Random());
         Map<String, Map<Variable, Object>> allSolutions = new HashMap<>();
        // Liste des solveurs à tester avec ajout de HeuristicMACSolver
        List<Solver> solvers = Arrays.asList(
            new BacktrackSolver(variables, constraints),
            new MACSolver(variables, constraints),
            new HeuristicMACSolver(variables, constraints, varHeuristic, valHeuristic)
        );
        
        // Test de chaque solveur
        for (Solver solver : solvers) {
            String solverName = solver.getClass().getSimpleName();
            System.out.println("\n--- Solveur: " + solverName + " ---");
            
            // Mesure du temps de résolution
            long startTime = System.currentTimeMillis();
            Map<Variable, Object> solution = solver.solve();
            long endTime = System.currentTimeMillis();
            
            // Affichage du résultat
            long duration = endTime - startTime;
            
            if (solution != null) {
                System.out.println(" SOLUTION TROUVÉE en " + duration + " ms");
                displaySolution(solution, bwVariables);
                allSolutions.put(solverName, solution);
            } else {
                System.out.println(" AUCUNE SOLUTION en " + duration + " ms");
            }
        }
          if (!allSolutions.isEmpty()) {
        BlocksworldVisualization.showMultipleSolutions(allSolutions, bwVariables, 
            "Comparaison des solutions - " + bwVariables.getOn().size() + " blocs");
    }
    }
    
    /**
     * Affiche la solution trouvée par le solveur en termes de piles de blocs.
     * Vérifie également la régularité des piles.
     * @param solution Solution sous forme de map entre variables et valeurs
     * @param variables Variables spécifiques au problème Blocksworld
     */
    private static void displaySolution(Map<Variable, Object> solution, BlocksworldVariables variables) {
        Map<Integer, Variable> on = variables.getOn();
        int n = on.size();
        int m = variables.getFree().size();
        
        List<List<Integer>> piles = new ArrayList<>();
        for (int p = 0; p < m; p++) {
            piles.add(new ArrayList<>());
        }
        
        Set<Integer> blocsTraites = new HashSet<>();
        
        // Identifier les blocs sur la table et les ajouter aux piles
        for (int b = 0; b < n; b++) {
            if (blocsTraites.contains(b)) continue;
            
            if (solution.containsKey(on.get(b))) {
                Object position = solution.get(on.get(b));
                if (position instanceof Integer && (Integer) position < 0) {
                    int pileIndex = -((Integer) position) - 1;
                    if (pileIndex >= 0 && pileIndex < m) {
                        buildPileFromSolution(b, solution, on, piles.get(pileIndex), blocsTraites);
                    }
                }
            }
        }
        
        // Afficher la configuration des piles
        System.out.println("\nConfiguration solution régulière:");
        for (int p = 0; p < piles.size(); p++) {
            List<Integer> pile = piles.get(p);
            if (pile.isEmpty()) {
                System.out.println("  Pile " + p + ": [] (vide)");
            } else {
                System.out.println("  Pile " + p + ": " + pile);
                if (pile.size() > 1) {
                    checkPileRegularity(pile);
                }
            }
        }
    }
    
    /**
     * Vérifie si une pile de blocs est régulière, c'est-à-dire si la différence entre chaque bloc successif est constante.
     * @param pile Liste des blocs dans une pile
     */
    private static void checkPileRegularity(List<Integer> pile) {
        if (pile.size() < 2) return;
        
        // Calculer les différences entre les blocs successifs
        List<Integer> differences = new ArrayList<>();
        for (int i = 1; i < pile.size(); i++) {
            int diff = pile.get(i) - pile.get(i-1);
            differences.add(diff);
        }
        
        boolean isRegular = true;
        int firstDiff = differences.get(0);
        
        // Vérifier si les différences sont toutes égales
        for (int diff : differences) {
            if (diff != firstDiff) {
                isRegular = false;
                break;
            }
        }
        
        // Affichage de la régularité de la pile
        if (isRegular) {
            System.out.println("    ✓ Pile régulière (écart constant: " + firstDiff + ")");
        } else {
            System.out.println("    ✗ Pile non régulière (écarts: " + differences + ")");
        }
    }
    
    /**
     * Reconstruit une pile de blocs à partir de la solution obtenue en suivant les relations entre les blocs.
     * @param baseBlock Le bloc de base pour la pile
     * @param solution La solution contenant les positions des blocs
     * @param on Variable représentant la position "sur" de chaque bloc
     * @param pile La pile de blocs à construire
     * @param blocsTraites Ensemble des blocs déjà traités
     */
    private static void buildPileFromSolution(int baseBlock, Map<Variable, Object> solution,
                                              Map<Integer, Variable> on, List<Integer> pile,
                                              Set<Integer> blocsTraites) {
        pile.add(baseBlock);
        blocsTraites.add(baseBlock);
        
        // Chercher les blocs au-dessus du bloc de base
        for (int b = 0; b < on.size(); b++) {
            if (solution.containsKey(on.get(b))) {
                Object position = solution.get(on.get(b));
                if (position instanceof Integer && position.equals(baseBlock)) {
                    buildPileFromSolution(b, solution, on, pile, blocsTraites);
                    break;
                }
            }
        }
    }
    
    /**
     * Méthode principale pour démarrer l'exécution des tests de configuration régulière.
     * @param args Arguments de la ligne de commande
     */
    public static void main(String[] args) {
        System.out.println(" EXERCICE 9 - CONFIGURATIONS RÉGULIÈRES");
        System.out.println("Utilisation de la classe RegularConstraints\n");
        
        // Test avec une configuration spécifique
        testConfiguration(6, 2);
        
        System.out.println("\n" + "=".repeat(50));
        System.out.println(" EXERCICE 9 TERMINÉ");
        System.out.println("=".repeat(50));
    }
    
    /**
     * Effectue le test de la configuration régulière pour un nombre de blocs et de piles donnés.
     * @param n Nombre de blocs
     * @param m Nombre de piles
     */
    private static void testConfiguration(int n, int m) {
        System.out.println("\n TEST " + n + " blocs, " + m + " piles");
        System.out.println("-".repeat(30));
        
        // Résoudre la configuration régulière avec ces paramètres
        solveRegularConfiguration(n, m);
    }
}
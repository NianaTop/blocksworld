package blocksworld;

import planning.*;
import modelling.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * Classe de démonstration pour la planification Blocksworld.
 */
public class DemoTP02Planification {

    /**
     * Crée un état à partir d'une configuration de piles.
     * @param piles La configuration des piles de blocs
     * @param variables Les variables du monde Blocksworld
     * @return Un état représenté sous forme de Map
     */
    public static Map<Variable, Object> createStateFromPiles(List<List<Integer>> piles, BlocksworldVariables variables) {
        Map<Variable, Object> state = new HashMap<>();
        Map<Integer, Variable> on = variables.getOn();
        Map<Integer, BooleanVariable> fixed = variables.getFixed();
        Map<Integer, BooleanVariable> free = variables.getFree();
        
        for (int b = 0; b < on.size(); b++) {
            state.put(fixed.get(b), false);
        }
        for (int p = 0; p < free.size(); p++) {
            state.put(free.get(p), true);
        }
        
        for (int p = 0; p < piles.size(); p++) {
            List<Integer> pile = piles.get(p);
            if (!pile.isEmpty()) {
                state.put(free.get(p), false);
                for (int i = 0; i < pile.size(); i++) {
                    int block = pile.get(i);
                    if (i == 0) {
                        state.put(on.get(block), -(p + 1));
                    } else {
                        int blockBelow = pile.get(i - 1);
                        state.put(on.get(block), blockBelow);
                        state.put(fixed.get(blockBelow), true);
                    }
                }
            }
        }
        return state;
    }

    /**
     * Affiche l'état sous forme de piles.
     * @param state L'état à afficher
     * @param variables Les variables du monde Blocksworld
     */
    public static void displayState(Map<Variable, Object> state, BlocksworldVariables variables) {
        Map<Integer, Variable> on = variables.getOn();
        int n = on.size();
        int m = variables.getFree().size();
        
        List<List<Integer>> piles = new ArrayList<>();
        for (int p = 0; p < m; p++) {
            piles.add(new ArrayList<>());
        }
        
        Set<Integer> processed = new HashSet<>();
        for (int b = 0; b < n; b++) {
            if (processed.contains(b)) continue;
            Object pos = state.get(on.get(b));
            if (pos instanceof Integer && (Integer) pos < 0) {
                int pileIndex = -((Integer) pos) - 1;
                if (pileIndex >= 0 && pileIndex < m) {
                    buildPile(b, state, on, piles.get(pileIndex), processed);
                }
            }
        }

        System.out.println("Configuration:");
        for (int p = 0; p < piles.size(); p++) {
            List<Integer> pile = piles.get(p);
            System.out.println("  Pile " + p + ": " + (pile.isEmpty() ? "[]" : pile));
        }
    }

    /**
     * Reconstruit une pile à partir d'un bloc de base.
     * @param block Le bloc de départ
     * @param state L'état courant
     * @param on Les variables de position
     * @param pile La pile à construire
     * @param processed Les blocs déjà traités
     */
    private static void buildPile(int block, Map<Variable, Object> state, 
                                 Map<Integer, Variable> on, List<Integer> pile, Set<Integer> processed) {
        int current = block;
        while (current != -1 && !processed.contains(current)) {
            pile.add(current);
            processed.add(current);
            
            int next = -1;
            for (int b = 0; b < on.size(); b++) {
                if (!processed.contains(b) && state.get(on.get(b)).equals(current)) {
                    next = b;
                    break;
                }
            }
            current = next;
        }
    }

    /**
     * Teste tous les planificateurs disponibles avec timeout.
     * @param initialState L'état initial du monde
     * @param goalState L'état but à atteindre
     * @param variables Les variables du monde Blocksworld
     */
    public static void testAllPlanners(Map<Variable, Object> initialState,
                                      Map<Variable, Object> goalState,
                                      BlocksworldVariables variables) {
        
        int n = variables.getOn().size();
        int m = variables.getFree().size();
        
        BlocksWorldActions actionsGen = new BlocksWorldActions(n, m);
        Set<Action> actions = new HashSet<>(actionsGen.getAllActions());
        
        Map<Variable, Object> partialGoal = new HashMap<>();
        Map<Integer, Variable> on = variables.getOn();
        Map<Variable, Object> fullGoal = createStateFromPiles(extractPiles(goalState, variables), variables);
        for (int b = 0; b < on.size(); b++) {
            partialGoal.put(on.get(b), fullGoal.get(on.get(b)));
        }
        
        Goal goal = new BasicGoal(partialGoal);
        
        System.out.println("\nTEST DES PLANIFICATEURS (timeout: 10s)");
        
        List<List<Action>> plans = new ArrayList<>();
        List<String> names = new ArrayList<>();
        List<Long> times = new ArrayList<>();
        List<Boolean> successes = new ArrayList<>();
        List<Integer> actionCounts = new ArrayList<>();
        int timeout = 10;
        
        // Liste des planificateurs à tester
        List<Planner> planners = new ArrayList<>();
        List<String> plannerNames = new ArrayList<>();
        
        planners.add(new BFSPlanner(initialState, actions, goal));
        plannerNames.add("BFS");
        
        planners.add(new DFSPlanner(initialState, actions, goal));
        plannerNames.add("DFS");
        
        planners.add(new DijkstraPlanner(initialState, actions, goal));
        plannerNames.add("Dijkstra");
        
        try {
            Heuristic misplaced = new HeuristicMisplacedBlocks(goalState);
            planners.add(new AStarPlanner(initialState, actions, goal, misplaced));
            plannerNames.add("A* Misplaced");
        } catch (Exception e) {
            System.out.println("A* Misplaced non disponible");
        }
        
        try {
            Heuristic blocksAbove = new HeuristicBlocksAboveGoal(goalState);
            planners.add(new AStarPlanner(initialState, actions, goal, blocksAbove));
            plannerNames.add("A* BlocksAbove");
        } catch (Exception e) {
            System.out.println("A* BlocksAbove non disponible");
        }
        
        // Boucle pour tester tous les planificateurs
        for (int i = 0; i < planners.size(); i++) {
            Planner planner = planners.get(i);
            String name = plannerNames.get(i);
            
            System.out.println("\n" + name);
            
            ExecutorService executor = Executors.newSingleThreadExecutor();
            Future<List<Action>> future = executor.submit(planner::plan);
            
            try {
                long start = System.currentTimeMillis();
                List<Action> plan = future.get(timeout, TimeUnit.SECONDS);
                long end = System.currentTimeMillis();
                long duration = end - start;
                
                if (plan != null) {
                    System.out.println("Plan trouvé en " + duration + " ms");
                    System.out.println("Actions: " + plan.size());
                    plans.add(plan);
                    names.add(name);
                    times.add(duration);
                    successes.add(true);
                    actionCounts.add(plan.size());
                } else {
                    System.out.println("Aucun plan trouvé en " + duration + " ms");
                    plans.add(null);
                    names.add(name);
                    times.add(duration);
                    successes.add(false);
                    actionCounts.add(Integer.MAX_VALUE);
                }
                
            } catch (TimeoutException e) {
                System.out.println("Timeout après " + timeout + " secondes");
                future.cancel(true);
                plans.add(null);
                names.add(name + " (timeout)");
                times.add(timeout * 1000L);
                successes.add(false);
                actionCounts.add(Integer.MAX_VALUE);
            } catch (Exception e) {
                System.out.println("Erreur: " + e.getMessage());
                plans.add(null);
                names.add(name + " (erreur)");
                times.add(0L);
                successes.add(false);
                actionCounts.add(Integer.MAX_VALUE);
            } finally {
                executor.shutdown();
            }
        }
        
        displayResults(plans, names, times, successes, actionCounts);
        visualizeBestPlan(plans, names, times, successes, actionCounts, initialState, goalState, variables);
    }

    /**
     * Affiche le résumé des résultats des planificateurs.
     * @param plans La liste des plans trouvés
     * @param names Les noms des planificateurs
     * @param times Les temps d'exécution
     * @param successes Les indicateurs de succès
     * @param actionCounts Le nombre d'actions par plan
     */
    private static void displayResults(List<List<Action>> plans, List<String> names, 
                                     List<Long> times, List<Boolean> successes, List<Integer> actionCounts) {
        System.out.println("\nRESUME DES RESULTATS");
        
        for (int i = 0; i < names.size(); i++) {
            String status = successes.get(i) ? "SUCCES" : "ECHEC";
            String details = successes.get(i) ? 
                actionCounts.get(i) + " actions en " + times.get(i) + " ms" :
                "Echec après " + times.get(i) + " ms";
            
            System.out.println(names.get(i) + " : " + status + " " + details);
        }
    }

    /**
     * Visualise le meilleur plan trouvé parmi tous les planificateurs.
     * @param plans La liste des plans trouvés
     * @param names Les noms des planificateurs
     * @param times Les temps d'exécution
     * @param successes Les indicateurs de succès
     * @param actionCounts Le nombre d'actions par plan
     * @param initialState L'état initial
     * @param goalState L'état but
     * @param variables Les variables du monde
     */
    private static void visualizeBestPlan(List<List<Action>> plans, List<String> names, 
                                        List<Long> times, List<Boolean> successes,
                                        List<Integer> actionCounts,
                                        Map<Variable, Object> initialState,
                                        Map<Variable, Object> goalState,
                                        BlocksworldVariables variables) {
        
        List<Action> bestPlan = null;
        String bestName = "";
        long bestTime = Long.MAX_VALUE;
        int bestActionCount = Integer.MAX_VALUE;
        double bestScore = Double.MAX_VALUE;
        
        // Calculer un score combiné pour chaque plan réussi
        for (int i = 0; i < plans.size(); i++) {
            if (successes.get(i) && plans.get(i) != null) {
                int actions = actionCounts.get(i);
                long time = times.get(i);
                
                // Score combiné: priorité au nombre d'actions, puis au temps
                double score = actions * 1000 + time; // Chaque action "coûte" 1000ms
                
                if (score < bestScore || 
                    (score == bestScore && actions < bestActionCount) ||
                    (score == bestScore && actions == bestActionCount && time < bestTime)) {
                    
                    bestPlan = plans.get(i);
                    bestName = names.get(i);
                    bestActionCount = actions;
                    bestTime = time;
                    bestScore = score;
                }
            }
        }
        
        if (bestPlan != null) {
            System.out.println("MEILLEUR PLAN: " + bestName);
            System.out.println("Actions: " + bestActionCount + " | Temps: " + bestTime + " ms");
            System.out.println("Score combiné: " + String.format("%.1f", bestScore));
            
            // Afficher les détails du plan
            System.out.println("\nSÉQUENCE D'ACTIONS:");
            for (int i = 0; i < bestPlan.size(); i++) {
                System.out.println((i + 1) + ". " + bestPlan.get(i));
            }
            
            BlocksworldVisualization.showPlanExecution(
                initialState, goalState, bestPlan, variables, 
                "Meilleur plan - " + bestName + " (" + bestActionCount + " actions, " + bestTime + " ms)"
            );
        } else {
            System.out.println("\nAucun plan réussi trouvé parmi tous les planificateurs");
            
            // Afficher quand même le premier plan disponible (même s'il n'est pas optimal)
            for (int i = 0; i < plans.size(); i++) {
                if (plans.get(i) != null) {
                    System.out.println("Utilisation du plan de " + names.get(i) + " comme solution de repli");
                    BlocksworldVisualization.showPlanExecution(
                        initialState, goalState, plans.get(i), variables, 
                        "Plan disponible - " + names.get(i)
                    );
                    break;
                }
            }
        }
    }

    /**
     * Extrait la configuration des piles à partir d'un état.
     * @param state L'état à analyser
     * @param variables Les variables du monde
     * @return La liste des piles reconstruites
     */
    private static List<List<Integer>> extractPiles(Map<Variable, Object> state, BlocksworldVariables variables) {
        Map<Integer, Variable> on = variables.getOn();
        int n = on.size();
        int m = variables.getFree().size();
        
        List<List<Integer>> piles = new ArrayList<>();
        for (int p = 0; p < m; p++) {
            piles.add(new ArrayList<>());
        }
        
        Set<Integer> processed = new HashSet<>();
        for (int b = 0; b < n; b++) {
            if (processed.contains(b)) continue;
            Object pos = state.get(on.get(b));
            if (pos instanceof Integer && (Integer) pos < 0) {
                int pileIndex = -((Integer) pos) - 1;
                if (pileIndex >= 0 && pileIndex < m) {
                    buildPile(b, state, on, piles.get(pileIndex), processed);
                }
            }
        }
        return piles;
    }

    /**
     * Méthode principale de démonstration.
     * @param args Les arguments de la ligne de commande
     */
    public static void main(String[] args) {
        int n = 6, m = 6;
        
        List<List<Integer>> initialPiles = Arrays.asList(
            Arrays.asList(0, 1, 3),
            Arrays.asList(2),
            Arrays.asList(4),
            Arrays.asList(5),
            new ArrayList<>(),
            new ArrayList<>()
        );
        
        List<List<Integer>> goalPiles = Arrays.asList(
            Arrays.asList(0, 1, 2),
            Arrays.asList(3, 4, 5),
            new ArrayList<>(),
            new ArrayList<>(),
            new ArrayList<>(),
            new ArrayList<>()
        );
        
        BlocksworldVariables variables = new BlocksWorldActions(n, m).getVariables();
        Map<Variable, Object> initialState = createStateFromPiles(initialPiles, variables);
        Map<Variable, Object> goalState = createStateFromPiles(goalPiles, variables);
        
        System.out.println("BLOCKSWORLD");
        System.out.println("Initial:");
        displayState(initialState, variables);
        System.out.println("But:");
        displayState(goalState, variables);
        
        testAllPlanners(initialState, goalState, variables);
        
        try {
            Thread.sleep(30000);
        } catch (InterruptedException e) {}
    }
}
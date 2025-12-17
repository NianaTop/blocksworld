package cp;

import modelling.*;
import java.util.*;

public class Demo {

    public static void main(String[] args) {
        System.out.println("Test de plusieurs solveurs sur le problème de coloriage\n");

    
        Set<Variable> vars = new HashSet<>();
        Variable A = new Variable("A", Set.of("rouge", "vert", "bleu"));
        Variable S = new Variable("S", Set.of("rouge", "vert", "bleu"));
        Variable F = new Variable("F", Set.of("rouge", "vert", "bleu"));
        Variable I = new Variable("I", Set.of("rouge", "vert", "bleu"));
        Variable E = new Variable("E", Set.of("rouge", "vert", "bleu"));
        vars.addAll(Set.of(A, S, F, I, E));

      
        Set<Constraint> cons = new HashSet<>();
        cons.add(new DifferenceConstraint(A, S));
        cons.add(new DifferenceConstraint(A, F));
        cons.add(new DifferenceConstraint(S, F));
        cons.add(new DifferenceConstraint(S, I));
        cons.add(new DifferenceConstraint(F, I));
        cons.add(new DifferenceConstraint(F, E));

       
        runSolver("BacktrackSolver", new BacktrackSolver(vars, cons));
        runSolver("MACSolver", new MACSolver(vars, cons));

      
        VariableHeuristic varHeur1 = new NbConstraintsVariableHeuristic(cons, false); // variable avec le moins de contraintes
        VariableHeuristic varHeur2 = new DomainSizeVariableHeuristic(false); // domaine le plus petit
        ValueHeuristic valHeur = new RandomValueHeuristic(new Random());

        runSolver("HeuristicMACSolver (NbConstraints + Random)",
                new HeuristicMACSolver(vars, cons, varHeur1, valHeur));

        runSolver("HeuristicMACSolver (DomainSize + Random)",
                new HeuristicMACSolver(vars, cons, varHeur2, valHeur));

        System.out.println("\n Tous les solveurs ont été testés.");
    }

    private static void runSolver(String name, Solver solver) {
        System.out.println("--------------------------------------------------");
        System.out.println(name + " en cours d'exécution...");
        long start = System.currentTimeMillis();
        Map<Variable, Object> sol = solver.solve();
        long end = System.currentTimeMillis();

        if (sol == null) {
            System.out.println("Aucune solution trouvée (" + (end - start) + " ms)");
        } else {
            System.out.println("Solution trouvée en " + (end - start) + " ms :");
            for (Map.Entry<Variable, Object> e : sol.entrySet()) {
                System.out.println("   " + e.getKey().getName() + " = " + e.getValue());
            }
        }
        System.out.println();
    }
}
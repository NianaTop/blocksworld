package blocksworld;

import modelling.*;
import java.util.*;

/**
 * Classe principale qui sert de démonstration pour le problème Blocksworld.
 * Elle crée un environnement de blocs et de piles, génère les contraintes associées,
 * et vérifie si les configurations respectent ces contraintes.
 */
public class DemoTP01Representation {

    /**
     * Méthode principale qui crée un monde de blocs, génère les contraintes,
     * et vérifie les violations de ces contraintes dans une configuration donnée.
     *
     * @param args Les arguments de la ligne de commande (non utilisés ici).
     */
    public static void main(String[] args) {

        int numBlocks = 4;  // Nombre de blocs
        int numPiles = 2;   // Nombre de piles
        Blocksworld world = new Blocksworld(numBlocks, numPiles);

        // Création des contraintes (régulières et croissantes)
        RegularConstraints regularConstraints = new RegularConstraints(world);
        IncreasingConstraints increasingConstraints = new IncreasingConstraints(world);

        // Récupération de toutes les contraintes des objets respectifs
        Set<Constraint> allRegularConstraints = regularConstraints.getConstraints();
        Set<Constraint> allIncreasingConstraints = increasingConstraints.getConstraints();
        List<Constraint> otherConstraints = world.getConstraints();

        // Initialisation de la configuration des blocs et des piles
        Map<Variable, Object> configuration = new HashMap<>();
        
        // Positions initiales des blocs
        configuration.put(world.getOn().get(0), -1); // Bloc 0 sur pile 0
        configuration.put(world.getOn().get(1), 0);  // Bloc 1 sur Bloc 0
        configuration.put(world.getOn().get(2), 1);  // Bloc 2 sur Bloc 1
        configuration.put(world.getOn().get(3), -2); // Bloc 3 sur pile 1

        // Initialisation des variables fixed et free
        for (int b = 0; b < numBlocks; b++) {
            configuration.put(world.getVariables().getFixed().get(b), false); // Tous les blocs sont initialement non fixés
        }
        for (int p = 0; p < numPiles; p++) {
            configuration.put(world.getVariables().getFree().get(p), true); // Toutes les piles sont initialement libres
        }

        // Vérification préalable des violations de DifferenceConstraints
        boolean hasDifferenceViolation = false;
        for (Constraint constraint : otherConstraints) {
            if (constraint instanceof DifferenceConstraint && !constraint.isSatisfiedBy(configuration)) {
                hasDifferenceViolation = true;
                System.out.println("Violation détectée : " + constraint.getClass().getSimpleName());
                System.out.print("   Variables : ");
                for (Variable v : constraint.getScope()) {
                    System.out.print(v.getName() + "=" + configuration.get(v) + " ");
                }
                System.out.println("\n");
            }
        }

        // Calcul automatique des variables "fixed"
        for (int b = 0; b < numBlocks; b++) {
            boolean isFixed = false;

            for (Constraint constraint : otherConstraints) {
                if (constraint instanceof Implication &&
                    constraint.getScope().contains(world.getVariables().getFixed().get(b)) &&
                    constraint.isSatisfiedBy(configuration)) {
                    isFixed = true;
                    break;
                }
            }

            // Si une violation de DifferenceConstraint est détectée, on considère le bloc comme "fixé"
            if (hasDifferenceViolation) {
                isFixed = true;
            }

            configuration.put(world.getVariables().getFixed().get(b), isFixed);
        }

        // Calcul automatique des variables "free"
        for (int p = 0; p < numPiles; p++) {
            boolean isFree = true;

            for (Constraint constraint : otherConstraints) {
                if (constraint instanceof Implication &&
                    constraint.getScope().contains(world.getVariables().getFree().get(p)) &&
                    !constraint.isSatisfiedBy(configuration)) {
                    isFree = false;
                    break;
                }
            }

            // Si une violation de DifferenceConstraint est détectée, on marque la pile comme "non libre"
            if (hasDifferenceViolation) {
                isFree = false;
            }

            configuration.put(world.getVariables().getFree().get(p), isFree);
        }

        // Affichage de la configuration du monde
        System.out.println("=== Configuration du Blocksworld ===");
        for (int b = 0; b < numBlocks; b++) {
            System.out.printf("on[%d]=%s, fixed[%d]=%s%n",
                    b,
                    configuration.get(world.getOn().get(b)),
                    b,
                    configuration.get(world.getVariables().getFixed().get(b)));
        }
        for (int p = 0; p < numPiles; p++) {
            System.out.printf("free[%d]=%s%n",
                    p,
                    configuration.get(world.getVariables().getFree().get(p)));
        }

        // Affichage de toutes les contraintes
        System.out.println("\n=== Toutes les Contraintes ===");
        displayAllConstraints(configuration, "Contraintes du Blocksworld", otherConstraints);
        displayAllConstraints(configuration, "Contraintes régulières", allRegularConstraints);
        displayAllConstraints(configuration, "Contraintes croissantes", allIncreasingConstraints);

        // Affichage des violations de contraintes
        System.out.println("\n=== Violations détectées ===");
        displayConstraintViolations(configuration, "Contraintes du Blocksworld", otherConstraints);
        displayConstraintViolations(configuration, "Contraintes régulières", allRegularConstraints);
        displayConstraintViolations(configuration, "Contraintes croissantes", allIncreasingConstraints);
    }

    /**
     * Affiche toutes les contraintes dans le système.
     *
     * @param configuration La configuration actuelle des variables.
     * @param title Le titre du groupe de contraintes.
     * @param constraints La collection des contraintes à afficher.
     */
    private static void displayAllConstraints(Map<Variable,Object> configuration, String title, Collection<Constraint> constraints) {
        System.out.println("\n--- " + title + " ---");
        int count = 1;
        for (Constraint constraint : constraints) {
            System.out.println("Contrainte #" + count + " : " + constraint.getClass().getSimpleName());
            System.out.print("  Variables : ");
            for (Variable v : constraint.getScope()) {
                System.out.print(v.getName() + "=" + configuration.get(v) + " ");
            }
            System.out.println();
            count++;
        }
    }

    /**
     * Affiche les violations de contraintes dans le système.
     *
     * @param configuration La configuration actuelle des variables.
     * @param title Le titre du groupe de contraintes.
     * @param constraints La collection des contraintes à vérifier pour des violations.
     */
    private static void displayConstraintViolations(Map<Variable,Object> configuration, String title, Collection<Constraint> constraints) {
        System.out.println("\n--- Violations de " + title + " ---");
        int count = 0;
        for (Constraint constraint : constraints) {
            if (!constraint.isSatisfiedBy(configuration)) {
                count++;
                System.out.println(" Contrainte violée #" + count + " : " + constraint.getClass().getSimpleName());
                System.out.print("   Variables : ");
                for (Variable v : constraint.getScope()) {
                    System.out.print(v.getName() + "=" + configuration.get(v) + " ");
                }
                System.out.println();
            }
        }
        if (count == 0) {
            System.out.println(" Aucune violation !");
        }
    }
}

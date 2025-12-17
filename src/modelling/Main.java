package modelling;

import java.util.Set;
import java.util.HashSet;
import java.util.Map;
import java.util.HashMap;

public class Main {

    public static void main(String[] args) {
        Set<Object> domain1 = new HashSet<>();
        Set<Object> domain2 = new HashSet<>();
        domain1.add("A"); domain1.add("B");
        domain2.add("D"); domain2.add("E");

        Variable var1 = new Variable("var1", domain1);
        Variable var2 = new Variable("var2", domain2);

        // Première instanciation
        Map<Variable, Object> assignment1 = new HashMap<>();
        assignment1.put(var1, "A");
        assignment1.put(var2, "D");

        DifferenceConstraint diffConstraint1 = new DifferenceConstraint(var1, var2);
        Implication impl1 = new Implication(var1, domain1, var2, domain2);
        UnaryConstraint unary1 = new UnaryConstraint(var1, domain1);

        System.out.println(var1);
        System.out.println(var2);
        System.out.println("var1 = " + assignment1.get(var1));
        System.out.println("var2 = " + assignment1.get(var2));

        // Cas satisfaisant
        testConstraint("Contrainte var1 ≠ var2", diffConstraint1, assignment1);
        testConstraint("(var1 ∈ set1) → (var2 ∈ set2)", impl1, assignment1);
        testConstraint("(var1 ∈ set1)", unary1, assignment1);

        // Cas NON satisfaisant pour DifferenceConstraint
        Map<Variable, Object> assignment2 = new HashMap<>();
        assignment2.put(var1, "A");
        assignment2.put(var2, "A");

        System.out.println("var1 = " + assignment2.get(var1));
        System.out.println("var2 = " + assignment2.get(var2));

        DifferenceConstraint diffConstraint2 = new DifferenceConstraint(var1, var2);
        testConstraint("Contrainte var1 ≠ var2 (non satisfaite)", diffConstraint2, assignment2);

        // Cas NON satisfaisant pour Implication
        assignment2.put(var1, "A");
        assignment2.put(var2, "B");

        System.out.println("var1 = " + assignment2.get(var1));
        System.out.println("var2 = " + assignment2.get(var2));

        Implication impl2 = new Implication(var1, domain1, var2, domain2);
        testConstraint("(var1 ∈ set1) → (var2 ∈ set2) (non satisfaite)", impl2, assignment2);

        // Cas NON satisfaisant pour UnaryConstraint
        assignment2.put(var1, "E");

        System.out.println("var1 = " + assignment2.get(var1));

        UnaryConstraint unary2 = new UnaryConstraint(var1, domain1);
        testConstraint("(var1 ∈ set1) (non satisfaite)", unary2, assignment2);
    }

    public static void testConstraint(String description, Constraint constraint, Map<Variable, Object> assignment) {
        try {
            boolean satisfied = constraint.isSatisfiedBy(assignment);
            System.out.println(description + " : " + (satisfied ? "satisfaite" : "non satisfaite"));
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur lors de la vérification de la contrainte \"" + description + "\" : " + e.getMessage());
        }
    }
}

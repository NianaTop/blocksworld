package cp;

import java.util.Set;
import java.util.HashSet;
import java.util.Map;
import java.util.HashMap;
import modelling.Constraint;
import modelling.Variable;

public class ArcConsistency {

    Set<Constraint> constraints;


    public ArcConsistency(Set<Constraint> constraints) {
        for (Constraint constraint : constraints) {
            if (constraint.getScope().size() > 2) {
                throw new IllegalArgumentException("Only unary or binary constraints are allowed");
            }
        }
        this.constraints = constraints;
    }

    // Méthode pour imposer la consistance de noeud, c'est-à-dire que chaque variable doit
    // avoir un domaine qui satisfait toutes les contraintes unaires
    public boolean enforceNodeConsistency(Map<Variable, Set<Object>> domains) {
        // Pour chaque variable, vérifier si les valeurs de son domaine satisfont les contraintes unaires
        for (Variable variable : domains.keySet()) {
            Set<Object> domain = domains.get(variable);
            Set<Object> domainCopy = new HashSet<>(domain); 

            // Parcours des valeurs du domaine de la variable
            for (Object value : domainCopy) {
                // Vérifier les contraintes unaires (portant uniquement sur la variable)
                for (Constraint constraint : constraints) {
                    if (constraint.getScope().size() == 1 && constraint.getScope().contains(variable)) {
                        Map<Variable, Object> assignment = new HashMap<>();
                        assignment.put(variable, value);
                        if (!constraint.isSatisfiedBy(assignment)) {  // Si la contrainte n'est pas satisfaite
                            domain.remove(value);  // Retirer la valeur du domaine
                            break;  // Passer à la valeur suivante
                        }
                    }
                }
            }
        }

        // Vérifier si le domaine de chaque variable est vide, ce qui signifie qu'il n'y a pas de solution possible
        for (Variable variable : domains.keySet()) {
            if (domains.get(variable).isEmpty()) {
                return false;  // Il y a une variable dont le domaine est vide
            }
        }

        return true;  // Toutes les variables ont des domaines non vides
    }

    // Méthode pour réviser un arc (c'est-à-dire vérifier les contraintes binaires entre deux variables)
    public boolean revise(Variable var1, Set<Object> domain1, Variable var2, Set<Object> domain2) {
        boolean modified = false;
        Set<Object> domain1Copy = new HashSet<>(domain1);

        // Pour chaque valeur de domain1, vérifier si une valeur de domain2 satisfait les contraintes binaires
        for (Object value1 : domain1Copy) {
            boolean viable = false;

            // Vérifier toutes les contraintes binaires entre var1 et var2
            for (Object value2 : domain2) {
                boolean satisfiesAll = true;

                // Vérifier les contraintes binaires concernant var1 et var2
                for (Constraint constraint : constraints) {
                    Set<Variable> scope = constraint.getScope();
                    if (scope.contains(var1) && scope.contains(var2) && scope.size() == 2) {
                        Map<Variable, Object> assignment = new HashMap<>();
                        assignment.put(var1, value1);
                        assignment.put(var2, value2);

                        if (!constraint.isSatisfiedBy(assignment)) {  // Si la contrainte n'est pas satisfaite
                            satisfiesAll = false;
                            break;
                        }
                    }
                }

                if (satisfiesAll) {
                    viable = true;
                    break;  // Si une valeur de domain2 satisfait la contrainte, on sort de la boucle
                }
            }

            // Si aucune valeur de domain2 ne satisfait la contrainte, on supprime value1 de domain1
            if (!viable) {
                domain1.remove(value1);
                modified = true;
            }
        }

        return modified;  // je retourne vrai si le domaine d'une variable a été modifié
    }

   
    public boolean ac1(Map<Variable, Set<Object>> domains) {
        // Appliquer la consistance de noeud
        if (!enforceNodeConsistency(domains)) {
            return false;  // Si la consistance de noeud échoue, retourner false
        }
        
        boolean change;

        // Répéter l'opération de révision jusqu'à ce qu'il n'y ait plus de changements
        do {
            change = false;

            // Réviser chaque paire d'arcs (var1, var2)
            for (Variable var1 : domains.keySet()) {
                for (Variable var2 : domains.keySet()) {
                    if (!var1.equals(var2)) {  // Vérifier les arcs entre différentes variables
                        boolean modified = revise(var1, domains.get(var1), var2, domains.get(var2));
                        if (modified) {
                            change = true;  // Si un domaine a été modifié, continuer l'itération
                        }
                    }
                }
            }
        } while (change);  

        // Vérifier que tous les domaines sont non vides
        for (Variable variable : domains.keySet()) {
            if (domains.get(variable).isEmpty()) {
                return false;  
            }
        }

        return true;  
    }
}

package cp;


import modelling.Constraint;
import modelling.Variable;
import java.util.Set;
import java.util.HashSet;
import java.util.Map;  


public abstract class AbstractSolver implements Solver {
    
    Set<Variable> variables;
    Set<Constraint> contraintes;

   
    public AbstractSolver(Set<Variable> variables, Set<Constraint> contraintes) {
        this.variables = variables;
        this.contraintes = contraintes;
    }

    // Méthode pour vérifier si un ensemble d'affectations de variables est cohérent avec les contraintes
    public boolean isConsistent(Map<Variable, Object> affectations) {
        // Parcours de chaque contrainte
        for (Constraint c : contraintes) {
            // Vérifier si l'ensemble des variables de la contrainte est bien présent dans les affectations
            if (affectations.keySet().containsAll(c.getScope())) {
                if (!c.isSatisfiedBy(affectations)) {
                    return false;
                }
            }
        }
       
        return true;
    }
}

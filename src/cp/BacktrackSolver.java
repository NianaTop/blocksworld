package cp;

import java.util.Set;
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import modelling.Constraint;
import modelling.Variable;

public class BacktrackSolver extends AbstractSolver {
    

    public BacktrackSolver(Set<Variable> variables, Set<Constraint> constraints) {
       super(variables, constraints);
    }

   
    @Override
    public Map<Variable, Object> solve() {
        List<Variable> variableList = new ArrayList<>(variables); 
        return backtrack(new HashMap<>(), variableList); 
    }
    
    private Map<Variable, Object> backtrack(Map<Variable, Object> assignment, List<Variable> remainingVariables) {
        // Si toutes les variables sont affectées, retourner l'affectation
        if (remainingVariables.isEmpty()) {
            return assignment; 
        }

        Variable var = remainingVariables.get(0);
        List<Variable> rest = remainingVariables.subList(1, remainingVariables.size()); // Reste des variables

        // Essayer chaque valeur du domaine de la variable
        for (Object value : var.getDomain()) {
            // Créer une nouvelle affectation en copiant l'affectation actuelle
            Map<Variable, Object> newAssignment = new HashMap<>(assignment); 
            newAssignment.put(var, value);

            // Vérifier si l'affectation est consistante
            if (isConsistent(newAssignment)) {
                // Appeler récursivement le backtracking sur les variables restantes
                Map<Variable, Object> result = backtrack(newAssignment, rest);
                if (result != null) {
                    return result;
                }
            }
        }
        return null; 
    }
}

package cp;

import modelling.Constraint;
import modelling.Variable;
import java.util.Map;
import java.util.Set;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;


public class HeuristicMACSolver extends AbstractSolver {


    private VariableHeuristic varHeuristic;
    private ValueHeuristic valHeuristic;

    public HeuristicMACSolver(Set<Variable> vars, Set<Constraint> constraints,
                              VariableHeuristic varHeuristic, ValueHeuristic valHeuristic) {
        super(vars, constraints);
        this.varHeuristic = varHeuristic;
        this.valHeuristic = valHeuristic;
    }


    @Override
    public Map<Variable, Object> solve() {
        Map<Variable, Object> assignments = new HashMap<>();
        Map<Variable, Set<Object>> domains = new HashMap<>();
        
        // Initialisation des domaines des variables
        for (Variable v : variables) {
            domains.put(v, new HashSet<>(v.getDomain())); // Copie du domaine initial
        }

        // Appel au backtracking avec les affectations et les domaines initiaux
        if (backtrack(assignments, domains)) {
            return assignments;
        } else {
            return null;
        }
    }

    private boolean backtrack(Map<Variable, Object> assignments, Map<Variable, Set<Object>> domains) {
        // Si toutes les variables sont assignées, solution trouvée
        if (assignments.size() == variables.size()) {
            return true;
        }

        // Sélection des variables non assignées
        Set<Variable> unassignedVars = new HashSet<>();
        for (Variable v : variables) {
            if (!assignments.containsKey(v)) {
                unassignedVars.add(v);
            }
        }
        Variable var = varHeuristic.best(unassignedVars, domains);
        List<Object> values = valHeuristic.ordering(var, domains.get(var));

        // Essai de chaque valeur dans l'ordre donné par l'heuristique
        for (Object value : values) {
            assignments.put(var, value);

            // Vérification de la consistance de l'affectation
            if (isConsistent(assignments)) {
                // Si la solution partielle est consistante, appel récursif au backtracking
                if (backtrack(assignments, domains)) {
                    return true; 
                }
            }
            assignments.remove(var);
        }
        return false;
    }
}

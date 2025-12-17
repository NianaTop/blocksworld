package cp;

import modelling.Constraint;
import modelling.Variable;
import java.util.Set;
import java.util.Map;

public class NbConstraintsVariableHeuristic implements VariableHeuristic {

    private Set<Constraint> constraints;
    private boolean preferMostConstrained;

    public NbConstraintsVariableHeuristic(Set<Constraint> constraints, boolean preferMostConstrained) {
        this.constraints = constraints;
        this.preferMostConstrained = preferMostConstrained;
    }

    @Override
    public Variable best(Set<Variable> vars, Map<Variable, Set<Object>> domains) {
        Variable best = null;
        int bestCount = preferMostConstrained ? -1 : Integer.MAX_VALUE;

        // Parcours des variables pour trouver celle qui respecte l'heuristique
        for (Variable v : vars) {
            int count = countConstraints(v); 
            if ((preferMostConstrained && count > bestCount) ||
                (!preferMostConstrained && count < bestCount)) {
                best = v;
                bestCount = count;
            }
        }
        return best;
    }

   
    private int countConstraints(Variable v) {
        int n = 0;
        // Parcours de toutes les contraintes pour vérifier si la variable est dans le scope
        for (Constraint c : constraints) {
            if (c.getScope().contains(v)) n++; 
        }
        return n;
    }
}

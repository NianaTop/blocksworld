package cp;

import modelling.Variable;
import java.util.Map;
import java.util.Set;

public class DomainSizeVariableHeuristic implements VariableHeuristic {

    private boolean greatest;
  
    public DomainSizeVariableHeuristic(boolean greatest) {
        this.greatest = greatest;
    }

    public Variable best(Set<Variable> vars, Map<Variable, Set<Object>> domains) {
        Variable bestVar = null;
        int bestSize = greatest ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        // Parcours des variables pour trouver celle avec le meilleur domaine
        for (Variable v : vars) {
            int size = domains.get(v).size(); 
            // Vérifier si la variable courante doit être sélectionnée selon l'heuristique
            if ((greatest && size > bestSize) || (!greatest && size < bestSize)) {
                bestVar = v; 
                bestSize = size;
            }
        }

        return bestVar; 
    }
}

package planning;

import java.util.Map;
import java.util.HashMap;
import modelling.Variable;

public class BasicGoal implements Goal {

    private Map<Variable, Object> partialAssignment;

    public BasicGoal(Map<Variable, Object> partialAssignment) {
        this.partialAssignment = partialAssignment;
    }

    public boolean isSatisfiedBy(Map<Variable, Object> state) {
        if (state == null) return false;

        // On vérifie que tous les éléments de partialAssignment sont dans state
        for (Map.Entry<Variable, Object> entry : partialAssignment.entrySet()) {
            Variable var = entry.getKey();
            Object value = entry.getValue();

            if (!state.containsKey(var) || !state.get(var).equals(value)) {
                return false;
            }
        }
        return true;
    }
}

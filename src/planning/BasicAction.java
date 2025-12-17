package planning;
import java.util.Set;
import java.util.HashSet;
import java.util.Map;
import java.util.HashMap;
import modelling.Variable;

public class BasicAction implements Action {

    Map<Variable, Object> precondition, effect; 
    int cost;

    public BasicAction(Map<Variable, Object> precondition, Map<Variable, Object> effect, int cost) {
        this.precondition = precondition;
        this.effect = effect;
        this.cost = cost;
    }

    @Override
    public boolean isApplicable(Map<Variable, Object> etat) {
        if (precondition == null || etat == null) return false;

        for (Map.Entry<Variable, Object> entry : precondition.entrySet()) {
            Variable var = entry.getKey();
            Object expectedValue = entry.getValue();

            if (!etat.containsKey(var) || !etat.get(var).equals(expectedValue)) {
                return false; 
            }
        }
        return true; 
    }

    public Map<Variable, Object> successor(Map<Variable, Object> etat) {
        // On copie l'état actuel et on applique les effets
        Map<Variable, Object> newState = new HashMap<>(etat);
        for (Map.Entry<Variable, Object> entry : effect.entrySet()) {
            newState.put(entry.getKey(), entry.getValue());
        }
        return newState;
    }   

    public int getCost() {
        return cost;
    }

    public String toString() {
        return "action :" + precondition + "," + effect + ",cost=" + this.cost;
    }

    public Map<Variable, Object> getEffects() {
        return this.effect;
    }

    public Map<Variable, Object> getPreconditions() {
        return this.precondition;
    }
}

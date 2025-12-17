package planning;

import java.util.Set;
import java.util.HashSet;
import java.util.Map;
import java.util.HashMap;
import java.util.Queue;
import java.util.LinkedList;
import java.util.List;
import java.util.ArrayList;

import modelling.Variable;
public class DijkstraPlanner implements Planner {

    private Map<Variable, Object> initialState;
    private Set<Action> actions;
    private Goal goal;

    // Probe variables
    private boolean probeActive;
    private float nodeCount;

    public DijkstraPlanner(Map<Variable, Object> initialState, Set<Action> actions, Goal goal) {
        this.initialState = initialState;
        this.actions = actions;
        this.goal = goal;
    }

    @Override
    public List<Action> plan() {
        Map<Map<Variable, Object>, Map<Variable, Object>> parent = new HashMap<>();
        Map<Map<Variable, Object>, Action> planMap = new HashMap<>();
        Map<Map<Variable, Object>, Float> distance = new HashMap<>();
        Set<Map<Variable, Object>> openSet = new HashSet<>();

        openSet.add(initialState);
        distance.put(initialState, 0f);
        parent.put(initialState, null);

        if (probeActive) nodeCount++; 

        while (!openSet.isEmpty()) {
            Map<Variable, Object> currentState = argmin(openSet, distance);
            openSet.remove(currentState);

            if (goal.isSatisfiedBy(currentState)) {
                return reconstructPlan(parent, planMap, currentState);
            }

            for (Action action : actions) {
                if (action.isApplicable(currentState)) {
                    Map<Variable, Object> nextState = action.successor(currentState);
                    float currentDistance = distance.get(currentState) + action.getCost();

                    if (!distance.containsKey(nextState) || currentDistance < distance.get(nextState)) {
                        distance.put(nextState, currentDistance);
                        parent.put(nextState, currentState);
                        planMap.put(nextState, action);
                        openSet.add(nextState);

                        if (probeActive) nodeCount++; 
                    }
                }
            }
        }

        return null;
    }

    private Map<Variable, Object> argmin(Set<Map<Variable, Object>> openSet, Map<Map<Variable, Object>, Float> distance) {
        Map<Variable, Object> minState = null;
        float minDistance = Float.MAX_VALUE;

        for (Map<Variable, Object> state : openSet) {
            float d = distance.getOrDefault(state, Float.MAX_VALUE);
            if (d < minDistance) {
                minDistance = d;
                minState = state;
            }
        }

        return minState;
    }

    private List<Action> reconstructPlan(Map<Map<Variable, Object>, Map<Variable, Object>> parent,
                                         Map<Map<Variable, Object>, Action> planMap,
                                         Map<Variable, Object> goalState) {
        LinkedList<Action> fullPlan = new LinkedList<>();
        Map<Variable, Object> currentState = goalState;

        while (parent.get(currentState) != null) {
            Action action = planMap.get(currentState);
            if (action != null) {
                fullPlan.addFirst(action);
            }
            currentState = parent.get(currentState);
        }

        return fullPlan;
    }

    public void activateNodeCount(boolean activate) {
        this.probeActive = activate;
        this.nodeCount = 0;
    }

    public float getExploredNodeCount() {
        return nodeCount;
    }

    public Map<Variable, Object> getInitialState() {
        return initialState;
    }

    public Set<Action> getActions() {
        return actions;
    }

    public Goal getGoal() {
        return goal;
    }
}

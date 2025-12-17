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

public class BFSPlanner implements Planner {

    Map<Variable, Object> initialState;
    Set<Action> actions;
    Goal goal;

    // Probe variables
    private boolean probeActive = false;
    private float nodeCount = 0;

    public BFSPlanner(Map<Variable, Object> initialState, Set<Action> actions, Goal goal) {
        this.initialState = initialState;
        this.actions = actions;
        this.goal = goal;
    }

    @Override
    public List<Action> plan() {
        Map<Map<Variable, Object>, Map<Variable, Object>> parent = new HashMap<>();
        Map<Map<Variable, Object>, Action> planMap = new HashMap<>();
        Set<Map<Variable, Object>> closed = new HashSet<>();
        Queue<Map<Variable, Object>> open = new LinkedList<>();

        closed.add(initialState);
        open.add(initialState);
        parent.put(initialState, null);

        
        if (probeActive) nodeCount++;

        Map<Variable, Object> state;

        if (goal.isSatisfiedBy(initialState)) {
            return new ArrayList<>();
        }

        while (!open.isEmpty()) {
            state = open.poll();
            closed.add(state);

            for (Action action : actions) {
                if (action.isApplicable(state)) {
                    Map<Variable, Object> nextState = action.successor(state);

                    if (!closed.contains(nextState) && !open.contains(nextState)) {
                        parent.put(nextState, state);
                        planMap.put(nextState, action);

                        if (probeActive) nodeCount++;  

                        if (goal.isSatisfiedBy(nextState)) {
                            return reconstructPlan(parent, planMap, nextState);
                        } else {
                            open.add(nextState);
                        }
                    }
                }
            }
        }

        return null;
    }

    private List<Action> reconstructPlan(
            Map<Map<Variable, Object>, Map<Variable, Object>> parent,
            Map<Map<Variable, Object>, Action> planMap,
            Map<Variable, Object> goalState
    ) {
        LinkedList<Action> bfsPlan = new LinkedList<>();
        Map<Variable, Object> currentState = goalState;

        while (parent.get(currentState) != null) {
            Action action = planMap.get(currentState);
            if (action != null) {
                bfsPlan.addFirst(action);
            }
            currentState = parent.get(currentState);
        }

        return bfsPlan;
    }

    
    public void activateNodeCount(boolean active) {
        this.probeActive = active;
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

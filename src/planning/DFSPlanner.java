package planning;
import java.util.Set;
import java.util.HashSet;
import java.util.Map;
import java.util.HashMap;
import java.util.Queue;
import java.util.LinkedList;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

import modelling.Variable;
public class DFSPlanner implements Planner {

    private Map<Variable, Object> initialState;
    private Set<Action> actions;
    private Goal goal;

    // Probe variables
    private boolean probeActive;
    private float nodeCount;

    public DFSPlanner(Map<Variable, Object> initialState, Set<Action> actions, Goal goal) {
        this.initialState = initialState;
        this.actions = actions;
        this.goal = goal;
    }

    @Override
    public List<Action> plan() {
        Set<Map<Variable, Object>> visited = new HashSet<>();
        return dfs(initialState, visited);
    }

    private List<Action> dfs(Map<Variable, Object> state, Set<Map<Variable, Object>> visited) {
        if (goal.isSatisfiedBy(state)) {
            return new ArrayList<>();
        }

        visited.add(state);
        if (probeActive) this.nodeCount++;

        for (Action action : actions) {
            if (action.isApplicable(state)) {
                Map<Variable, Object> nextState = action.successor(state);

                if (!visited.contains(nextState)) {
                    List<Action> subplan = dfs(nextState, visited);

                    if (subplan != null) {
                        subplan.add(0, action);
                        return subplan;
                    }
                }
            }
        }

        return null;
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

    public void activateNodeCount(boolean activate) {
        this.probeActive = activate;
        this.nodeCount = 0;
    }

    public float getExploredNodeCount() {
        return nodeCount;
    }
}

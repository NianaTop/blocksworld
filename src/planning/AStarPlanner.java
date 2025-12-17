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

public class AStarPlanner implements Planner {

    private Map<Variable, Object> initialState;
    private Set<Action> actions;
    private Goal goal;
    private Heuristic heuristic;

    // Node counter variables
    private boolean countActive;
    private int exploredNodes;

    public AStarPlanner(Map<Variable, Object> initialState, Set<Action> actions, Goal goal, Heuristic heuristic) {
        this.initialState = initialState;
        this.actions = actions;
        this.goal = goal;
        this.heuristic = heuristic;
    }

    @Override
    public List<Action> plan() {
        Map<Map<Variable, Object>, Map<Variable, Object>> parent = new HashMap<>();
        Map<Map<Variable, Object>, Action> actionMap = new HashMap<>();
        Map<Map<Variable, Object>, Float> gScore = new HashMap<>();
        Map<Map<Variable, Object>, Float> fScore = new HashMap<>();
        Set<Map<Variable, Object>> openSet = new HashSet<>();

        openSet.add(initialState);
        parent.put(initialState, null);
        gScore.put(initialState, 0f);
        fScore.put(initialState, heuristic.estimate(initialState));

        while (!openSet.isEmpty()) {
            Map<Variable, Object> current = argmin(openSet, fScore);
            if (countActive) exploredNodes++;
            openSet.remove(current);

            if (goal.isSatisfiedBy(current)) {
                return reconstructPlan(parent, actionMap, current);
            }

            for (Action action : actions) {
                if (action.isApplicable(current)) {
                    Map<Variable, Object> nextState = action.successor(current);
                    float tentativeG = gScore.get(current) + action.getCost();

                    if (!gScore.containsKey(nextState) || tentativeG < gScore.get(nextState)) {
                        gScore.put(nextState, tentativeG);
                        fScore.put(nextState, tentativeG + heuristic.estimate(nextState));
                        parent.put(nextState, current);
                        actionMap.put(nextState, action);
                        openSet.add(nextState);
                    }
                }
            }
        }

        return null;
    }

    private Map<Variable, Object> argmin(Set<Map<Variable, Object>> openSet,
                                         Map<Map<Variable, Object>, Float> fScore) {
        Map<Variable, Object> bestState = null;
        float minValue = Float.MAX_VALUE;

        for (Map<Variable, Object> state : openSet) {
            float value = fScore.getOrDefault(state, Float.MAX_VALUE);
            if (value < minValue) {
                minValue = value;
                bestState = state;
            }
        }

        return bestState;
    }

    private List<Action> reconstructPlan(Map<Map<Variable, Object>, Map<Variable, Object>> parent,
                                         Map<Map<Variable, Object>, Action> actionMap,
                                         Map<Variable, Object> goalState) {
        LinkedList<Action> plan = new LinkedList<>();
        Map<Variable, Object> currentState = goalState;

        while (parent.get(currentState) != null) {
            Action action = actionMap.get(currentState);
            if (action != null) {
                plan.addFirst(action);
            }
            currentState = parent.get(currentState);
        }

        return plan;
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
        this.countActive = activate;
        this.exploredNodes = 0;
    }

    public int getExploredNodeCount() {
        return exploredNodes;
    }
}

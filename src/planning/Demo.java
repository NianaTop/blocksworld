package planning;

import java.util.Set;
import java.util.HashSet;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import modelling.Variable;

public class Demo {

    public static void main(String[] args) {
        Map<Variable, Object> preconditions = new HashMap<>();
        Map<Variable, Object> effects = new HashMap<>();
        Map<Variable, Object> state1 = new HashMap<>();
        Map<Variable, Object> state2 = new HashMap<>();
        Map<Variable, Object> goalState = new HashMap<>();
        
        Set<Object> domain1 = new HashSet<>();
        domain1.add(1); domain1.add(2);
        domain1.add(3); domain1.add(4);

        Variable x = new Variable("x", domain1);
        Variable y = new Variable("y", domain1);
        Variable z = new Variable("z", domain1);
        Variable t = new Variable("t", domain1);

        preconditions.put(x, 1);
        preconditions.put(z, 2);
        effects.put(x, 3);
        effects.put(y, 3);

        state1.put(x, 1);
        state1.put(y, 2);
        state1.put(z, 3);
        state1.put(t, 4);

        state2.put(x, 1);
        state2.put(y, 3);
        state2.put(z, 2);
        state2.put(t, 4);

        BasicAction action1 = new BasicAction(preconditions, effects, 2);
        BasicAction action2 = new BasicAction(preconditions, effects, 3);
        Set<Action> actions = new HashSet<>();
        actions.add(action1);
        actions.add(action2);

        testPrecondition(action1, state1);
        testPrecondition(action1, state2);

        goalState.put(x, 1);
        goalState.put(y, 3);
        goalState.put(z, 2);

        BasicGoal goal = new BasicGoal(goalState);
        testGoal(goal, state1);
        testGoal(goal, state2);

        Planner planner = new DFSPlanner(state1, actions, goal);
        List<Action> plan = planner.plan();

        if (plan == null) {
            System.out.println("Pas de plan valide.");
        } else {
            System.out.println("Plan :");
            for (Action act : plan) {
                System.out.println(act);
            }
        }
    }

    public static void testPrecondition(BasicAction action, Map<Variable, Object> state) {
        try {
            boolean satisfied = action.isApplicable(state);
            System.out.println("Précondition " + (satisfied 
                ? "satisfaite et l'état résultant est :\n" + action.successor(state) 
                : "non satisfaite"));
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur dans la vérification de la contrainte : " + e.getMessage());
        }
    }

    public static void testGoal(BasicGoal goal, Map<Variable, Object> state) {
        try {
            boolean satisfied = goal.isSatisfiedBy(state);
            System.out.println("But " + (satisfied ? "atteint" : "non atteint"));
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur dans la vérification de la contrainte : " + e.getMessage());
        }
    }
}

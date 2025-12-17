package planning;

import java.util.Set;
import java.util.HashSet;
import java.util.Map;
import java.util.HashMap;
import modelling.Variable;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

public class DemoBFS{
    public static void main(String[] args ){
        System.out.println("\n=== BFS ===");

        Set<Object> domain = new HashSet<>(Arrays.asList("a","b","c","d","e","f","g","h"));
        Variable state = new Variable("etat", domain);

        Map<Variable,Object> initial = new HashMap<>();
        initial.put(state, "a");

        Map<Variable,Object> goalState = new HashMap<>();
        goalState.put(state, "h");
        BasicGoal goal = new BasicGoal(goalState);

        Set<Action> actions = new HashSet<>();
        actions.add(makeAction(state, "a","d",1));
        actions.add(makeAction(state, "a","b",1));
        actions.add(makeAction(state, "b","c",1));
        actions.add(makeAction(state, "c","f",1));
        actions.add(makeAction(state, "d","e",1));
        actions.add(makeAction(state, "e","g",1));
        actions.add(makeAction(state, "f","h",1));
        actions.add(makeAction(state, "g","h",1));

    
        BFSPlanner bfsPlanner = new BFSPlanner(initial, actions, goal);
        bfsPlanner.activateNodeCount(true);
        List<Action> bfsPlan = bfsPlanner.plan();
        System.out.println("Plan BFS :");
        printPlan(bfsPlan);
        System.out.println("Nœuds explorés (BFS) : " + bfsPlanner.getExploredNodeCount());
    }

       private static BasicAction makeAction(Variable v, String from, String to, int cost) {
        Map<Variable,Object> pre = new HashMap<>();
        Map<Variable,Object> eff = new HashMap<>();
        pre.put(v, from);
        eff.put(v, to);
        return new BasicAction(pre, eff, cost);
    }

    private static void printPlan(List<Action> plan) {
        if (plan == null || plan.isEmpty()) {
            System.out.println("Pas de plan trouvé.");
            return;
        }
        for (Action a : plan) {
            System.out.println(a);
        }
    }

}
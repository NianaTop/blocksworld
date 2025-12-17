package planning;
import java.util.Set;
import java.util.HashSet;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

import modelling.Variable;
public class DemoDijkstra{
    public static void main(String[] args ){
       System.out.println("\n=== Dijkstra ===");

        Set<Object> domain = new HashSet<>(Arrays.asList("a","b","c","d","e","f","g"));
        Variable state = new Variable("etat", domain);

        Map<Variable,Object> initial = new HashMap<>();
        initial.put(state, "a");

        Map<Variable,Object> goalState = new HashMap<>();
        goalState.put(state, "g");
        BasicGoal goal = new BasicGoal(goalState);

        Set<Action> actions = new HashSet<>();
        
        actions.add(makeAction(state,"a","b",7));
        actions.add(makeAction(state,"a","d",9));
        actions.add(makeAction(state,"a","f",14));
        actions.add(makeAction(state,"b","c",10));
        actions.add(makeAction(state,"b","d",15));
        actions.add(makeAction(state,"c","d",11));
        actions.add(makeAction(state,"c","g",2));
        actions.add(makeAction(state,"d","e",6));
        actions.add(makeAction(state,"d","f",9));
        actions.add(makeAction(state,"e","g",9));
        actions.add(makeAction(state,"f","g",15));

        // Graphe non orienté
        Set<Action> undirected = new HashSet<>(actions);
        for (Action a : actions) {
            BasicAction ba = (BasicAction) a;
            String from = (String) ba.getPreconditions().values().iterator().next();
            String to = (String) ba.getEffects().values().iterator().next();
            undirected.add(makeAction(state,to,from,ba.getCost()));
        }

        DijkstraPlanner dijkstraPlanner = new DijkstraPlanner(initial, undirected, goal);
        dijkstraPlanner.activateNodeCount(true);
        List<Action> dijkstraPlan = dijkstraPlanner.plan();
        System.out.println("Plan Dijkstra :");
        printPlan(dijkstraPlan);
        System.out.println("Nœuds explorés (Dijkstra) : " + dijkstraPlanner.getExploredNodeCount());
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
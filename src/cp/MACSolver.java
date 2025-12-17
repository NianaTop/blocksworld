package cp;

import java.util.Map;
import java.util.Set;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import modelling.Constraint;
import modelling.Variable;


public class MACSolver extends AbstractSolver {

    public MACSolver(Set<Variable> variables, Set<Constraint> constraints) {
        super(variables, constraints);
    }

    public Map<Variable, Object> solve() {
        // Initialisation des domaines des variables
        Map<Variable, Set<Object>> ED = new HashMap<>();
        for (Variable var : variables) {
            ED.put(var, new HashSet<>(var.getDomain())); 
        }

        // Liste des variables non instanciées
        LinkedList<Variable> V = new LinkedList<>(variables);
        ArcConsistency ac = new ArcConsistency(contraintes);

        return MAC(new HashMap<>(), V, ED, ac);
    }


    private Map<Variable, Object> MAC(Map<Variable, Object> instantiation, LinkedList<Variable> unassignedVars,
                                      Map<Variable, Set<Object>> domains, ArcConsistency ac) {
        if (unassignedVars.isEmpty()) {
            return instantiation;
        }

        // Propagation de l'arc-consistency et cohérence de noeud
        if (!ac.ac1(domains)) {
            return null; 
        }

        // Choisir une variable non instanciée
        Variable xi = unassignedVars.removeFirst();

        // Essayer chaque valeur dans le domaine de la variable xi
        for (Object vi : domains.get(xi)) {
            // Étendre l’instanciation partielle
            Map<Variable, Object> newInstantiation = new HashMap<>(instantiation);
            newInstantiation.put(xi, vi);

            // Vérifier la cohérence locale de l'affectation
            if (isConsistent(newInstantiation)) {
                // Appel récursif pour traiter les variables restantes
                Map<Variable, Object> result = MAC(newInstantiation, unassignedVars, domains, ac);
                if (result != null) {
                    return result; 
                }
            }
        }

        // Remettre la variable dans la liste pour essayer d’autres branches
        unassignedVars.addFirst(xi);

        return null; 
    }
}

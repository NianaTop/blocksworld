package blocksworld;

import java.util.Map;
import planning.*;
import modelling.*;
import java.util.Set;
import java.util.HashSet;

/**
 * Heuristique admissible qui compte le nombre de blocs 
 * au-dessus de leur position finale ou bloquant leur placement.
 */
public class HeuristicBlocksAboveGoal implements Heuristic {

    private Map<Variable, Object> goalState; // État objectif

    /**
     * Constructeur : prend l'état objectif du monde des blocs.
     * @param goalState la configuration finale désirée
     */
    public HeuristicBlocksAboveGoal(Map<Variable, Object> goalState) {
        this.goalState = goalState;
    }

    /**
     * Estime le coût restant pour atteindre l'objectif depuis un état donné.
     * Compte les blocs qui empêchent d'autres blocs d'atteindre leur position finale.
     * @param etat l'état courant du monde
     * @return nombre de blocs bloquants
     */
    @Override
    public float estimate(Map<Variable, Object> etat) {
        float count = 0;
        // Ensemble des positions correctes des blocs
        Set<Object> correctPositions = new HashSet<>(goalState.values());

        for (Map.Entry<Variable, Object> entry : etat.entrySet()) {
            Object current = entry.getValue();
            if (current instanceof Integer) {
                Integer val = (Integer) current;
                // Si le bloc n'est pas à sa position correcte et qu'il est sur un autre bloc (val >=0)
                if (!correctPositions.contains(val) && val >= 0) {
                    count += 1; // incrémente le compteur des blocs bloquants
                }
            }
        }
        return count;
    }
}

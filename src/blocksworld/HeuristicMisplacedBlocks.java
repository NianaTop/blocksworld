package blocksworld;

import java.util.Map;
import planning.*;
import modelling.*;
/**
 * Heuristique admissible pour le BlocksWorld basée sur les blocs mal placés.
 * Elle compte le nombre de variables dont la valeur actuelle ne correspond pas
 * à l'état objectif.
 */
public class HeuristicMisplacedBlocks implements Heuristic {

    private Map<Variable, Object> goalState; // État objectif à atteindre

    /**
     * Constructeur : prend l'état objectif du monde des blocs.
     * @param goalState la configuration finale désirée
     */
    public HeuristicMisplacedBlocks(Map<Variable, Object> goalState) {
        this.goalState = goalState;
    }

    /**
     * Estime le coût restant pour atteindre l'objectif depuis un état donné.
     * @param state l'état courant du monde
     * @return nombre de blocs mal placés
     */
    @Override
    public float estimate(Map<Variable, Object> state) {
        float misplaced = 0; // compteur de blocs mal placés
        for (Map.Entry<Variable, Object> entry : goalState.entrySet()) {
            Variable var = entry.getKey();
            Object goalValue = entry.getValue();
            // Si la valeur actuelle ne correspond pas à la valeur cible, incrémente le compteur
            if (!state.get(var).equals(goalValue)) {
                misplaced += 1;
            }
        }
        return misplaced;
    }
}

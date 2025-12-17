package blocksworld;

import planning.BasicAction;
import modelling.*;
import java.util.*;

/**
 * Classe pour générer et gérer toutes les actions possibles dans le problème Blocksworld.
 * Les actions sont regroupées en quatre types :
 * 1. Bloc → Bloc
 * 2. Bloc → Pile vide
 * 3. Pile → Bloc
 * 4. Pile → Pile vide
 */
public class BlocksWorldActions {

    private Blocksworld blocksworld;
    private int numBlocks;
    private int numPiles;
    private List<BasicAction> allActions;

    /**
     * Constructeur qui initialise le problème Blocksworld et génère toutes les actions possibles.
     *
     * @param numBlocks Nombre de blocs dans le monde.
     * @param numPiles Nombre de piles dans le monde.
     */
    public BlocksWorldActions(int numBlocks, int numPiles) {
        this.blocksworld = new Blocksworld(numBlocks, numPiles);
        this.numBlocks = numBlocks;
        this.numPiles = numPiles;
        this.allActions = new ArrayList<>();
        generateAllActions();
    }

    /**
     * Génère toutes les actions possibles en appelant les méthodes de génération pour chaque type.
     */
    private void generateAllActions() {
        generateType1Actions();
        generateType2Actions();
        generateType3Actions();
        generateType4Actions();
    }

    /**
     * Type 1 : Déplacer un bloc b du dessus d'un bloc b' vers le dessus d'un bloc b''.
     */
    private void generateType1Actions() {
        Map<Integer, Variable> on = blocksworld.getVariables().getOn();
        Map<Integer, BooleanVariable> fixed = blocksworld.getVariables().getFixed();

        for (int b = 0; b < numBlocks; b++) {
            for (int bPrime = 0; bPrime < numBlocks; bPrime++) {
                if (bPrime == b) continue;
                for (int bSecond = 0; bSecond < numBlocks; bSecond++) {
                    if (bSecond == b || bSecond == bPrime) continue;

                    Map<Variable,Object> preconditions = new HashMap<>();
                    preconditions.put(on.get(b), bPrime);
                    preconditions.put(fixed.get(b), false);
                    preconditions.put(fixed.get(bSecond), false);

                    Map<Variable,Object> effects = new HashMap<>();
                    effects.put(on.get(b), bSecond);
                    effects.put(fixed.get(bPrime), false);
                    effects.put(fixed.get(bSecond), true);

                    allActions.add(new BasicAction(preconditions, effects, 1));
                }
            }
        }
    }

    /**
     * Type 2 : Déplacer un bloc b du dessus d'un bloc b' vers une pile vide p.
     */
    private void generateType2Actions() {
        Map<Integer, Variable> on = blocksworld.getVariables().getOn();
        Map<Integer, BooleanVariable> fixed = blocksworld.getVariables().getFixed();
        Map<Integer, BooleanVariable> free = blocksworld.getVariables().getFree();

        for (int b = 0; b < numBlocks; b++) {
            for (int bPrime = 0; bPrime < numBlocks; bPrime++) {
                if (bPrime == b) continue;
                for (int p = 0; p < numPiles; p++) {
                    Map<Variable,Object> preconditions = new HashMap<>();
                    preconditions.put(on.get(b), bPrime);
                    preconditions.put(fixed.get(b), false);
                    preconditions.put(free.get(p), true);

                    Map<Variable,Object> effects = new HashMap<>();
                    effects.put(on.get(b), -(p + 1));
                    effects.put(fixed.get(bPrime), false);
                    effects.put(free.get(p), false);

                    allActions.add(new BasicAction(preconditions, effects, 1));
                }
            }
        }
    }

    /**
     * Type 3 : Déplacer un bloc b du dessus d'une pile p vers le dessus d'un bloc b'.
     */
    private void generateType3Actions() {
        Map<Integer, Variable> on = blocksworld.getVariables().getOn();
        Map<Integer, BooleanVariable> fixed = blocksworld.getVariables().getFixed();
        Map<Integer, BooleanVariable> free = blocksworld.getVariables().getFree();

        for (int b = 0; b < numBlocks; b++) {
            for (int p = 0; p < numPiles; p++) {
                for (int bPrime = 0; bPrime < numBlocks; bPrime++) {
                    if (bPrime == b) continue;

                    Map<Variable,Object> preconditions = new HashMap<>();
                    preconditions.put(on.get(b), -(p + 1));
                    preconditions.put(fixed.get(b), false);
                    preconditions.put(fixed.get(bPrime), false);

                    Map<Variable,Object> effects = new HashMap<>();
                    effects.put(on.get(b), bPrime);
                    effects.put(free.get(p), true);
                    effects.put(fixed.get(bPrime), true);

                    allActions.add(new BasicAction(preconditions, effects, 1));
                }
            }
        }
    }

    /**
     * Type 4 : Déplacer un bloc b du dessus d'une pile p vers une pile vide p'.
     */
    private void generateType4Actions() {
        Map<Integer, Variable> on = blocksworld.getVariables().getOn();
        Map<Integer, BooleanVariable> fixed = blocksworld.getVariables().getFixed();
        Map<Integer, BooleanVariable> free = blocksworld.getVariables().getFree();

        for (int b = 0; b < numBlocks; b++) {
            for (int p = 0; p < numPiles; p++) {
                for (int pPrime = 0; pPrime < numPiles; pPrime++) {
                    if (pPrime == p) continue;

                    Map<Variable,Object> preconditions = new HashMap<>();
                    preconditions.put(on.get(b), -(p + 1));
                    preconditions.put(fixed.get(b), false);
                    preconditions.put(free.get(pPrime), true);

                    Map<Variable,Object> effects = new HashMap<>();
                    effects.put(on.get(b), -(pPrime + 1));
                    effects.put(free.get(p), true);
                    effects.put(free.get(pPrime), false);

                    allActions.add(new BasicAction(preconditions, effects, 1));
                }
            }
        }
    }

    /**
     * Retourne toutes les actions générées.
     *
     * @return Liste des actions possibles.
     */
    public List<BasicAction> getAllActions() {
        return allActions;
    }

    /**
     * Retourne les actions applicables dans un état donné.
     *
     * @param state État courant.
     * @return Liste des actions applicables.
     */
    public List<BasicAction> getApplicableActions(Map<Variable,Object> state) {
        List<BasicAction> applicable = new ArrayList<>();
        for (BasicAction action : allActions) {
            if (action.isApplicable(state)) {
                applicable.add(action);
            }
        }
        return applicable;
    }

    /**
     * Retourne le problème Blocksworld associé.
     *
     * @return L'instance de Blocksworld.
     */
    public Blocksworld getBlocksworld() {
        return blocksworld;
    }

    /**
     * Retourne les variables du problème Blocksworld.
     *
     * @return Variables Blocksworld.
     */
    public BlocksworldVariables getVariables() {
        return blocksworld.getVariables();
    }
}

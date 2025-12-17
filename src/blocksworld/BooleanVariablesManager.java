package blocksworld;

import modelling.*;
import java.util.*;

/**
 * Classe pour gérer toutes les variables booléennes du problème Blocksworld.
 * Elle permet de générer les variables booléennes nécessaires et de convertir un état 
 * (représenté par une liste de piles) en une instance booléenne.
 */
public class BooleanVariablesManager {

    private int numBlocks; // nombre de blocs
    private int numPiles;  // nombre de piles
    private Set<BooleanVariable> allVariables;

    /**
     * Constructeur : initialise le gestionnaire et génère toutes les variables booléennes.
     *
     * @param numBlocks Nombre de blocs dans le problème.
     * @param numPiles Nombre de piles disponibles.
     */
    public BooleanVariablesManager(int numBlocks, int numPiles) {
        this.numBlocks = numBlocks;
        this.numPiles = numPiles;
        this.allVariables = new HashSet<>();
        generateAllVariables();
    }

    /**
     * Génère toutes les variables booléennes selon la modélisation du problème Blocksworld.
     * Crée quatre types de variables : relations "on", relations "onTable", 
     * variables "fixed" et variables "free".
     */
    private void generateAllVariables() {
        // 1. Variables on_b_b' pour chaque couple de blocs différents
        for (int b = 0; b < numBlocks; b++) {
            for (int bPrime = 0; bPrime < numBlocks; bPrime++) {
                if (b != bPrime) {
                    allVariables.add(new BooleanVariable("on_" + b + "_" + bPrime));
                }
            }
        }

        // 2. Variables onTable_b_p pour chaque bloc et chaque pile
        for (int b = 0; b < numBlocks; b++) {
            for (int p = 0; p < numPiles; p++) {
                allVariables.add(new BooleanVariable("onTable_" + b + "_" + p));
            }
        }

        // 3. Variables fixed_b pour chaque bloc
        for (int b = 0; b < numBlocks; b++) {
            allVariables.add(new BooleanVariable("fixed_" + b));
        }

        // 4. Variables free_p pour chaque pile
        for (int p = 0; p < numPiles; p++) {
            allVariables.add(new BooleanVariable("free_" + p));
        }
    }

    /**
     * Retourne toutes les variables booléennes générées.
     *
     * @return Ensemble de toutes les variables booléennes.
     */
    public Set<BooleanVariable> getAllVariables() {
        return new HashSet<>(allVariables);
    }

    /**
     * Convertit un état (représenté par une liste de piles) en une instance booléenne.
     * Une instance booléenne est un ensemble de variables qui sont vraies dans cet état.
     *
     * @param state Liste de piles représentant l'état du monde.
     * @return Ensemble des variables booléennes qui sont vraies dans cet état.
     */
    public Set<BooleanVariable> stateToInstance(List<List<Integer>> state) {
        Set<BooleanVariable> instance = new HashSet<>();

        processBlockRelations(state, instance);
        processTableRelations(state, instance);
        processFixedVariables(state, instance);
        processFreeVariables(state, instance);

        return instance;
    }

    /**
     * Traite les relations entre blocs (variables "on") pour l'état donné.
     *
     * @param state Liste de piles représentant l'état.
     * @param instance Ensemble d'instance en cours de construction.
     */
    private void processBlockRelations(List<List<Integer>> state, Set<BooleanVariable> instance) {
        for (List<Integer> pile : state) {
            for (int i = 1; i < pile.size(); i++) {
                int topBlock = pile.get(i);
                int belowBlock = pile.get(i - 1);
                BooleanVariable var = getVariableByName("on_" + topBlock + "_" + belowBlock);
                if (var != null) instance.add(var);
            }
        }
    }

    /**
     * Traite les relations avec la table (variables "onTable") pour l'état donné.
     *
     * @param state Liste de piles représentant l'état.
     * @param instance Ensemble d'instance en cours de construction.
     */
    private void processTableRelations(List<List<Integer>> state, Set<BooleanVariable> instance) {
        for (int p = 0; p < state.size(); p++) {
            List<Integer> pile = state.get(p);
            if (!pile.isEmpty()) {
                int baseBlock = pile.get(0);
                BooleanVariable var = getVariableByName("onTable_" + baseBlock + "_" + p);
                if (var != null) instance.add(var);
            }
        }
    }

    /**
     * Traite les variables "fixed" pour l'état donné.
     * Un bloc est fixé s'il n'est pas au sommet d'une pile.
     *
     * @param state Liste de piles représentant l'état.
     * @param instance Ensemble d'instance en cours de construction.
     */
    private void processFixedVariables(List<List<Integer>> state, Set<BooleanVariable> instance) {
        Set<Integer> topBlocks = new HashSet<>();
        for (List<Integer> pile : state) {
            if (!pile.isEmpty()) topBlocks.add(pile.get(pile.size() - 1));
        }
        for (int b = 0; b < numBlocks; b++) {
            if (!topBlocks.contains(b)) {
                BooleanVariable var = getVariableByName("fixed_" + b);
                if (var != null) instance.add(var);
            }
        }
    }

    /**
     * Traite les variables "free" pour l'état donné.
     * Une pile est libre si elle est vide.
     *
     * @param state Liste de piles représentant l'état.
     * @param instance Ensemble d'instance en cours de construction.
     */
    private void processFreeVariables(List<List<Integer>> state, Set<BooleanVariable> instance) {
        for (int p = 0; p < state.size(); p++) {
            if (state.get(p).isEmpty()) {
                BooleanVariable var = getVariableByName("free_" + p);
                if (var != null) instance.add(var);
            }
        }
    }

    /**
     * Recherche une variable booléenne par son nom.
     *
     * @param name Nom de la variable à rechercher.
     * @return La variable booléenne correspondante, ou null si non trouvée.
     */
    private BooleanVariable getVariableByName(String name) {
        for (BooleanVariable var : allVariables) {
            if (var.getName().equals(name)) return var;
        }
        return null;
    }

    /**
     * Affiche une instance booléenne pour le débogage.
     * Affiche le nombre de variables vraies et leur liste.
     *
     * @param instance Ensemble de variables booléennes à afficher.
     */
    public void printInstance(Set<BooleanVariable> instance) {
        System.out.println("Instance (" + instance.size() + " variables true) :");
        for (BooleanVariable var : instance) {
            System.out.println("  " + var.getName());
        }
    }
}
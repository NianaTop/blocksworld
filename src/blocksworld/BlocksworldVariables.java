package blocksworld;

import modelling.*;
import java.util.*;

/**
 * Classe représentant les variables utilisées dans le problème Blocksworld.
 * 
 * Cette classe gère les variables qui définissent l'état du problème Blocksworld :
 * - La position des blocs (qui est stockée dans les variables "on")
 * - L'état de fixation des blocs (stocké dans les variables "fixed")
 * - L'état de disponibilité des piles (stocké dans les variables "free")
 */
public class BlocksworldVariables {
    
    /** Le nombre de blocs dans le problème. */
    private int n; 
    
    /** Le nombre de piles disponibles pour empiler les blocs. */
    private int m; 
    
    /** Carte associant chaque bloc à sa variable de position (où le bloc est posé). */
    private Map<Integer, Variable> on;  
    
    /** Carte associant chaque bloc à sa variable indiquant s'il est fixé. */
    private Map<Integer, BooleanVariable> fixed; 
    
    /** Carte associant chaque pile à sa variable indiquant si elle est libre. */
    private Map<Integer, BooleanVariable> free;

    /**
     * Constructeur de la classe BlocksworldVariables.
     * Initialise les variables pour la position, la fixation et la disponibilité des piles.
     *
     * @param n Le nombre de blocs
     * @param m Le nombre de piles
     */
    public BlocksworldVariables(int n, int m) {
        this.n = n;
        this.m = m;

        on = new HashMap<>();
        fixed = new HashMap<>();
        free = new HashMap<>();

        createOnVariables();
        createFixedVariables();
        createFreeVariables();
    }

    /**
     * Crée les variables représentant la position des blocs (on).
     * Chaque bloc peut être posé sur un autre bloc ou sur une pile vide.
     */
    private void createOnVariables() {
        for (int b = 0; b < n; b++) {
            Set<Object> domain = new HashSet<>();
          
            // Ajoute les piles comme positions possibles pour chaque bloc
            for (int p = 0; p < m; p++) domain.add(-(p + 1));
            
            // Ajoute les autres blocs comme positions possibles pour chaque bloc
            for (int b2 = 0; b2 < n; b2++) if (b2 != b) domain.add(b2);

            on.put(b, new Variable("on" + b, domain));
        }
    }

    /**
     * Crée les variables représentant l'état de fixation des blocs (fixed).
     * Chaque bloc peut être fixé ou non fixé.
     */
    private void createFixedVariables() {
        for (int b = 0; b < n; b++) fixed.put(b, new BooleanVariable("fixed" + b));
    }

    /**
     * Crée les variables représentant l'état de disponibilité des piles (free).
     * Chaque pile peut être libre ou occupée.
     */
    private void createFreeVariables() {
        for (int p = 0; p < m; p++) free.put(p, new BooleanVariable("free" + p));
    }

    /**
     * Retourne la carte des variables représentant la position des blocs.
     * 
     * @return La carte des variables "on" (position des blocs)
     */
    public Map<Integer, Variable> getOn() { return on; }

    /**
     * Retourne la carte des variables représentant l'état de fixation des blocs.
     * 
     * @return La carte des variables "fixed" (fixation des blocs)
     */
    public Map<Integer, BooleanVariable> getFixed() { return fixed; }

    /**
     * Retourne la carte des variables représentant l'état de disponibilité des piles.
     * 
     * @return La carte des variables "free" (disponibilité des piles)
     */
    public Map<Integer, BooleanVariable> getFree() { return free; }

    /**
     * Retourne la collection de toutes les variables utilisées dans le problème Blocksworld.
     * 
     * @return La collection de toutes les variables (on, fixed, free)
     */
    public Collection<Variable> getAllVariables() {
        List<Variable> all = new ArrayList<>();
        all.addAll(on.values());
        all.addAll(fixed.values());
        all.addAll(free.values());
        return all;
    }
}

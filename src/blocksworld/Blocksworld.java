package blocksworld;
import modelling.*;
import java.util.*;

/**
 * Représente le problème Blocksworld avec ses variables et ses contraintes.
 * 
 * Cette classe gère l'initialisation des variables, la génération des contraintes
 * et fournit des méthodes d'accès aux différentes variables et contraintes du problème.
 */
public class Blocksworld {

    /** Nombre de blocs dans le problème. */
    private int n;

    /** Nombre de piles disponibles pour empiler les blocs. */
    private int m; 

    /** Contient toutes les variables du modèle Blocksworld. */
    private BlocksworldVariables variables;

    /** Liste des contraintes qui doivent être respectées dans le modèle Blocksworld. */
    private List<Constraint> constraints;

    /**
     * Constructeur de la classe Blocksworld.
     * Initialise les variables et génère les contraintes en fonction de {@code n} et {@code m}.
     *
     * @param n Le nombre de blocs
     * @param m Le nombre de piles
     */
    public Blocksworld(int n, int m) {
        this.n = n;
        this.m = m;
        this.variables = new BlocksworldVariables(n, m);
        this.constraints = new ArrayList<>();

        // Appel à la méthode pour générer les contraintes
        generateConstraints();
    }

    /**
     * Génère toutes les contraintes nécessaires pour le modèle Blocksworld.
     * Cela inclut des contraintes sur la position des blocs, leur état fixe ou libre,
     * et des contraintes anti-cycles.
     */
    private void generateConstraints() {
        // Accès aux variables du monde des blocs
        Map<Integer,Variable> on = variables.getOn();
        Map<Integer, BooleanVariable> fixed = variables.getFixed();
        Map<Integer, BooleanVariable> free = variables.getFree();

        // 1. Deux blocs différents ne peuvent pas être sur le même support
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                constraints.add(new DifferenceConstraint(on.get(i), on.get(j)));
            }
        }

        // 2. Si on[b] = b′ alors fixed[b′] = true
        for (int b = 0; b < n; b++) {
            for (int b2 = 0; b2 < n; b2++) {
                if (b != b2) {
                    Set<Object> condOn = Set.of(b2);
                    Set<Object> condFixed = Set.of(true); 

                    // Ajout de l'implication : Si on[b] = b2 alors fixed[b2] = true
                    constraints.add(new Implication(
                            on.get(b),
                            condOn,
                            fixed.get(b2),
                            condFixed
                    ));
                }
            }
        }

        // 3. Si on[b] = −(p + 1) alors free[p] = false
        for (int b = 0; b < n; b++) {
            for (int p = 0; p < m; p++) {
                Set<Object> condOn = Set.of(-(p + 1));
                Set<Object> condFree = Set.of(false); 

                // Ajout de l'implication : Si on[b] = −(p + 1) alors free[p] = false
                constraints.add(new Implication(
                        on.get(b),
                        condOn,
                        free.get(p),
                        condFree
                ));
            }
        }

        // 4. Contraintes anti-cycles : éviter les cycles dans les relations entre blocs
        constraints.addAll(creerContraintesAntiCycleBinaires(on));
    }

    /**
     * Crée des contraintes binaires d'implication pour éviter les cycles.
     * Cela empêche les relations cycliques telles que {@code i -> j -> i}.
     *
     * @param on La map des variables {@code on[b]} pour chaque bloc.
     * @return Un ensemble de contraintes garantissant l'absence de cycles.
     */
    private Set<Constraint> creerContraintesAntiCycleBinaires(Map<Integer, Variable> on) {
        Set<Constraint> constraints = new HashSet<>();
        
        System.out.println(" Création des contraintes anti-cycles (Implication) pour " + n + " blocs");
        
        // Pour chaque paire de blocs (i, j)
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {

                // Ensemble de toutes les valeurs possibles sauf celles qui créeraient un cycle
                Set<Object> toutesValeursSaufCycle = new HashSet<>();
                
                // Ajouter tous les blocs sauf i et j
                for (int k = 0; k < n; k++) {
                    if (k != i && k != j) {
                        toutesValeursSaufCycle.add(k);
                    }
                }
                // Ajouter toutes les piles (réprésentées par des nombres négatifs)
                for (int p = 0; p < m; p++) {
                    toutesValeursSaufCycle.add(-(p + 1));
                }
                
                // Contrainte 1: Si i est sur j, alors j ne peut pas être sur i
                constraints.add(new Implication(
                    on.get(i),
                    Set.of(j),
                    on.get(j),
                    toutesValeursSaufCycle
                ));
                
                // Contrainte 2: Si j est sur i, alors i ne peut pas être sur j
                constraints.add(new Implication(
                    on.get(j),
                    Set.of(i),
                    on.get(i),
                    toutesValeursSaufCycle
                ));
            }
        }
        
        System.out.println("✓ " + constraints.size() + " contraintes d'implication anti-cycles créées");
        return constraints;
    }

    /**
     * @return Les variables du modèle Blocksworld.
     */
    public BlocksworldVariables getVariables() { 
        return variables; 
    }

    /**
     * @return La liste des contraintes du modèle Blocksworld.
     */
    public List<Constraint> getConstraints() { 
        return constraints; 
    }

    /**
     * @return La map des variables {@code on[b]} représentant les supports des blocs.
     */
    public Map<Integer, Variable> getOn() { 
        return variables.getOn(); 
    }

    /**
     * @return La collection de toutes les variables (on, fixed, free).
     */
    public Collection<Variable> getAllVariables() { 
        return variables.getAllVariables(); 
    }
}

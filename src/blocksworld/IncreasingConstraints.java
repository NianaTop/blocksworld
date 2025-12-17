package blocksworld;
import modelling.*;
import java.util.*;

/**
 * Classe pour gérer les contraintes croissantes dans le problème Blocksworld.
 * Ces contraintes assurent que lorsqu'un bloc est posé sur un autre bloc,
 * le bloc supérieur doit avoir un identifiant plus grand que le bloc inférieur.
 * Cela permet de maintenir un ordre croissant dans l'empilement des blocs.
 */
public class IncreasingConstraints {
    private Blocksworld blocksworld; 
    private int n; 
    private int m; 
    
    /**
     * Constructeur de la classe IncreasingConstraints.
     * @param blocksworld le monde des blocs
     */
    public IncreasingConstraints(Blocksworld blocksworld) {
        this.blocksworld = blocksworld;
        BlocksworldVariables variables = blocksworld.getVariables();
        this.n = variables.getOn().size(); 
        this.m = variables.getFree().size(); 
    }
    
    /**
     * Méthode qui génère et retourne l'ensemble des contraintes croissantes pour le problème des blocs.
     * @return ensemble des contraintes croissantes
     */
    public Set<Constraint> getConstraints() {
        Set<Constraint> constraints = new HashSet<>();
        Map<Integer, Variable> on = blocksworld.getVariables().getOn(); // Variables "on"
        
        // Pour chaque paire de blocs (i, j), si i est sur j, alors i < j
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i != j) {
                    final int upperBlock = i; 
                    final int lowerBlock = j; 
                    
                    // Implication : Si upperBlock est sur lowerBlock, alors upperBlock > lowerBlock
                    Set<Object> condition = Set.of(lowerBlock); // on[upperBlock] = lowerBlock
                    Set<Object> conclusion = new HashSet<>();
                    
                  
                    
                    // On crée une contrainte personnalisée
                    Constraint increasing = new Constraint() {
                        @Override
                        public Set<Variable> getScope() {
                            return Set.of(on.get(upperBlock), on.get(lowerBlock));
                        }
                        
                        @Override
                        public boolean isSatisfiedBy(Map<Variable, Object> assignment) {
                            if (!assignment.containsKey(on.get(upperBlock)) || 
                                !assignment.containsKey(on.get(lowerBlock))) {
                                return true; 
                            }
                            
                            Object posUpper = assignment.get(on.get(upperBlock));
                            Object posLower = assignment.get(on.get(lowerBlock));
                            
                            // Si le bloc supérieur est sur le bloc inférieur
                            if (posUpper instanceof Integer && posUpper.equals(lowerBlock)) {
                                // Alors, le bloc supérieur doit être plus grand que le bloc inférieur
                                return upperBlock > lowerBlock;
                            }
                            
                            return true;
                        }
                    };
                    
                    constraints.add(increasing); 
                }
            }
        }
        
        return constraints; 
    }
}

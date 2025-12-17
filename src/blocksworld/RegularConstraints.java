package blocksworld;
import modelling.*;
import java.util.*;

/**
 * Classe pour gérer les contraintes régulières dans le problème Blocksworld.
 * Ces contraintes assurent que les blocs sont organisés de manière régulière
 * selon une progression arithmétique dans leurs relations de superposition.
 */
public class RegularConstraints {
    private Blocksworld blocksworld; 
    private int n; 
    private int m; 
    
    /**
     * Constructeur de la classe RegularConstraints.
     * @param blocksworld le monde des blocs
     */
    public RegularConstraints(Blocksworld blocksworld) {
        this.blocksworld = blocksworld;
        BlocksworldVariables variables = blocksworld.getVariables();
        this.n = variables.getOn().size();
        this.m = variables.getFree().size(); 
    }
    
    /**
     * Génère toutes les contraintes de type Implication pour assurer 
     * une configuration régulière.
     * 
     * Principe : Pour chaque triplet de blocs (b, b', b''), si b est sur b' 
     * et b' est sur b'', alors l'écart (b - b') doit être égal à (b' - b'').
     * 
     * On interdit donc les cas où : on[b] = b' ET on[b'] = b'' ET (b - b') ≠ (b' - b'')
     */
    public Set<Constraint> getConstraints() {
        Set<Constraint> constraints = new HashSet<>();
        Map<Integer, Variable> on = blocksworld.getVariables().getOn(); // Variables "on"
        
        // Pour chaque triplet de blocs distincts (b, b', b'')
        for (int b = 0; b < n; b++) {
            for (int bPrime = 0; bPrime < n; bPrime++) {
                if (b == bPrime) continue; // On évite les doublons
                
                for (int bSecond = 0; bSecond < n; bSecond++) {
                    if (bSecond == b || bSecond == bPrime) continue; // On évite les doublons
                    
                    // Calcul des écarts entre les blocs
                    int gap1 = b - bPrime;      // écart entre b et b'
                    int gap2 = bPrime - bSecond; // écart entre b' et b''
                    
                    // Si les écarts sont différents, cette configuration doit être interdite
                    if (gap1 != gap2) {
                        // Implication : si on[b] = b', alors on[b'] ≠ b''
                        
                        // Ensemble contenant uniquement b'
                        Set<Object> onBEqualsBPrime = new HashSet<>();
                        onBEqualsBPrime.add(bPrime);
                        
                        // Ensemble contenant toutes les valeurs SAUF b''
                        Set<Object> onBPrimeNotEqualsBSecond = new HashSet<>();
                        
                        // Ajouter toutes les piles
                        for (int p = 0; p < m; p++) {
                            onBPrimeNotEqualsBSecond.add(-(p + 1)); // Les piles vides sont représentées par des valeurs négatives
                        }
                        
                        // Ajouter tous les blocs sauf bPrime lui-même et bSecond
                        for (int bloc = 0; bloc < n; bloc++) {
                            if (bloc != bPrime && bloc != bSecond) {
                                onBPrimeNotEqualsBSecond.add(bloc);
                            }
                        }
                        
                        // Créer la contrainte d'implication
                        Implication constraint = new Implication(
                            on.get(b),                   
                            onBEqualsBPrime,             
                            on.get(bPrime),             
                            onBPrimeNotEqualsBSecond     
                        );
                        
                        constraints.add(constraint); 
                    }
                }
            }
        }
        
        return constraints; 
    }
}

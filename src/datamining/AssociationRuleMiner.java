package datamining;

import modelling.Variable;
import java.util.Set;
import modelling.BooleanVariable;

public interface AssociationRuleMiner {

   
    BooleanDatabase getDatabase();

    /**
     * Extrait les règles d’association dont la fréquence et la confiance
     * sont supérieures ou égales aux seuils donnés.
     * 
     * @param minFrequency  fréquence minimale (entre 0.0 et 1.0)
     * @param minConfidence confiance minimale (entre 0.0 et 1.0)
     * @return ensemble de règles d’association valides
     */
    Set<AssociationRule> extract(float minFrequency, float minConfidence);
}

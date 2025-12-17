package datamining;

import modelling.Variable;
import java.util.Set;
import modelling.BooleanVariable;
import java.util.HashSet;

public abstract class AbstractAssociationRuleMiner implements AssociationRuleMiner {

    protected BooleanDatabase database;

   
    public AbstractAssociationRuleMiner(BooleanDatabase db) {
        this.database = db;
    }

    @Override
    public BooleanDatabase getDatabase() {
        return database;
    }

    
    @Override
    public abstract Set<AssociationRule> extract(float minFrequency, float minConfidence);

    public static float frequency(Set<BooleanVariable> items, Set<Itemset> itemsets) {
        // Recherche de l'Itemset correspondant et récupération de sa fréquence
        for (Itemset itemset : itemsets) {
            if (itemset.getItems().equals(items)) {
                return itemset.getFrequency();
            }
        }
        return 0.0f; 
    }

    public static float confidence(Set<BooleanVariable> premise, Set<BooleanVariable> conclusion, Set<Itemset> itemsets) {
        // Calculer l'union des ensembles d'items (prémisse et conclusion)
        Set<BooleanVariable> premiseAndConclusion = new HashSet<>(premise);
        premiseAndConclusion.addAll(conclusion);

        // Fréquence de l'union (A ∪ B)
        float frequencyPremiseAndConclusion = frequency(premiseAndConclusion, itemsets);

        // Fréquence de la prémisse (A)
        float frequencyPremise = frequency(premise, itemsets);

        // Si la fréquence de la prémisse est 0, la confiance est définie comme 0 (évite la division par zéro)
        if (frequencyPremise == 0.0f) {
            return 0.0f;
        }

        // Calcule de  la confiance : confiance(A ⇒ B) = Fréquence(A ∪ B) / Fréquence(A)
        return frequencyPremiseAndConclusion / frequencyPremise;
    }

}

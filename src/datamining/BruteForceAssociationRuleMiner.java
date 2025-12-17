package datamining;
import modelling.Variable;
import java.util.Set;
import modelling.BooleanVariable;
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;

public class BruteForceAssociationRuleMiner extends AbstractAssociationRuleMiner {

    public BruteForceAssociationRuleMiner(BooleanDatabase db) {
        super(db);
    }

    /**
     * Génère tous les sous-ensembles non vides d'un ensemble d'items, à l'exception
     * de l'ensemble vide et de l'ensemble complet.
     */
    public static Set<Set<BooleanVariable>> allCandidatePremises(Set<BooleanVariable> items) {
        Set<Set<BooleanVariable>> subsets = new HashSet<>();
        subsets.add(new HashSet<>());

        // Convertir l'ensemble en liste pour accéder aux éléments
        List<BooleanVariable> itemList = new ArrayList<>(items);

        // Parcourir tous les éléments et les ajouter aux sous-ensembles existants
        for (BooleanVariable item : itemList) {
            Set<Set<BooleanVariable>> newSubsets = new HashSet<>();
            for (Set<BooleanVariable> subset : subsets) {
                Set<BooleanVariable> newSubset = new HashSet<>(subset);
                newSubset.add(item);
                newSubsets.add(newSubset);
            }
            subsets.addAll(newSubsets);
        }

        subsets.remove(new HashSet<>()); 
        subsets.remove(items);       

        return subsets;
    }
@Override
public Set<AssociationRule> extract(float minfr, float minconf) {
    Set<AssociationRule> rules = new HashSet<>();

    // Utiliser la classe Apriori pour extraire les itemsets fréquents
    Apriori apriori = new Apriori(getDatabase());
    Set<Itemset> frequentItemsets = apriori.extract(minfr); 

    //  Pour chaque itemset X dans les itemsets fréquents
    for (Itemset itemset : frequentItemsets) {
        Set<BooleanVariable> itemsetItems = itemset.getItems();
        
        // Pour chaque sous-ensemble Y de X (avec Y ≠ ∅)
        Set<Set<BooleanVariable>> subsets = allCandidatePremises(itemsetItems);

        for (Set<BooleanVariable> premise : subsets) {
            // Conclusion X \ Y
            Set<BooleanVariable> conclusion = new HashSet<>(itemsetItems);
            conclusion.removeAll(premise);

            // Vérifier si le support de la règle {premise} => {conclusion} est suffisant
            float frequencyX = frequency(itemsetItems, frequentItemsets); 
            float frequencyPremise = frequency(premise, frequentItemsets); 
            float frequencyConclusion = frequency(conclusion, frequentItemsets); 

            //Calculer la confiance et vérifier le support
            if (frequencyPremise > 0 && frequencyConclusion > 0) {
                float confidence = frequencyX / frequencyPremise;

                // Vérifier si la confiance est supérieure au seuil et que le support de la conclusion est suffisant
                if (confidence >= minconf && frequencyX >= minfr) {
                    // Créer la règle d'association et l'ajouter à l'ensemble des règles
                    AssociationRule rule = new AssociationRule(premise, conclusion, frequencyX, confidence);
                    rules.add(rule);
                }
            }
        }
    }

    return rules;
}

}

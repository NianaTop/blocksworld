package datamining;

import java.util.Set;
import java.util.HashSet;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.List;
import java.util.ArrayList;
import java.util.Collection;
import modelling.Variable;
import modelling.BooleanVariable;

public class Apriori extends AbstractItemsetMiner {

   
    public Apriori(BooleanDatabase db) {
        super(db);
    }
   
    public Set<Itemset> frequentSingletons(float minFrequency) {
        Set<Itemset> res = new HashSet<>();
        for (BooleanVariable item : getDatabase().getItems()) {
            Set<BooleanVariable> singleton = new HashSet<>();
            singleton.add(item);

            float freq = frequency(singleton);
            if (freq >= minFrequency) {
                res.add(new Itemset(singleton, freq));
            }
        }

        return res;
    }

    /**
     * Combine deux ensembles triés de taille k pour produire un candidat
     * de taille k+1, si :
     */
    public static SortedSet<BooleanVariable> combine(
            SortedSet<BooleanVariable> firstSet,
            SortedSet<BooleanVariable> secondSet) {

        if (firstSet.size() != secondSet.size() || firstSet.isEmpty()) {
            return null;
        }

        int k = firstSet.size();

        // Convertir les ensembles en listes pour pouvoir accéder aux éléments par index
        List<BooleanVariable> list1 = new ArrayList<>(firstSet);
        List<BooleanVariable> list2 = new ArrayList<>(secondSet);

        // Vérifier que les k-1 premiers éléments sont identiques
        for (int i = 0; i < k - 1; i++) {
            if (!list1.get(i).equals(list2.get(i))) {
                return null;
            }
        }

        // Vérifier que les derniers éléments sont différents
        BooleanVariable last1 = list1.get(k - 1);
        BooleanVariable last2 = list2.get(k - 1);
        if (last1.equals(last2)) {
            return null;
        }

        // Créer le nouvel ensemble combiné (trié avec le comparateur global)
        SortedSet<BooleanVariable> combined = new TreeSet<>(AbstractItemsetMiner.COMPARATOR);
        combined.addAll(firstSet);
        combined.add(last2);

        return combined;
    }

    /**
     * Vérifie que tous les sous-ensembles obtenus en retirant exactement un élément
     * d'un itemset donné sont contenus dans la collection de fréquents (taille k−1).
     */
    public static boolean allSubsetsFrequent(
            Set<BooleanVariable> itemset,
            Collection<SortedSet<BooleanVariable>> frequentKMinus1) {

        // Pour chaque élément de l’ensemble:
        for (BooleanVariable elem : itemset) {
            // Créer une copie triée sans cet élément 
            SortedSet<BooleanVariable> subset = new TreeSet<>(AbstractItemsetMiner.COMPARATOR);
            subset.addAll(itemset);
            subset.remove(elem);

            // Vérifier si ce sous-ensemble est connu comme fréquent
            if (!frequentKMinus1.contains(subset)) {
                return false; 
        }
        }
        
        return true;
    }

    
    @Override
    public Set<Itemset> extract(float minFrequency) {

        Set<Itemset> allFrequentItemsets = new HashSet<>();

        // Calcul des singletons fréquents
        Set<Itemset> currentFrequentItemsets = frequentSingletons(minFrequency);
        allFrequentItemsets.addAll(currentFrequentItemsets);

        // Liste des itemsets fréquents de taille k (triés)
        List<SortedSet<BooleanVariable>> frequentK = new ArrayList<>();
        for (Itemset itemset : currentFrequentItemsets) {
            frequentK.add(new TreeSet<>(AbstractItemsetMiner.COMPARATOR));
            frequentK.get(frequentK.size() - 1).addAll(itemset.getItems());
        }

        // Tant qu'on trouve des itemsets fréquents, on continue à générer les suivants
        while (!frequentK.isEmpty()) {
            List<SortedSet<BooleanVariable>> candidateKPlus1 = new ArrayList<>();

            // je genere  tous les candidats possibles à partir de frequentK
            for (int i = 0; i < frequentK.size(); i++) {
                for (int j = i + 1; j < frequentK.size(); j++) {
                    SortedSet<BooleanVariable> candidate = combine(frequentK.get(i), frequentK.get(j));

                    if (candidate != null && allSubsetsFrequent(candidate, frequentK)) {
                        candidateKPlus1.add(candidate);
                    }
                }
            }

            // Vérification de la fréquence de chaque candidat et conservation des fréquents
            List<SortedSet<BooleanVariable>> nextFrequentK = new ArrayList<>();
            for (SortedSet<BooleanVariable> candidate : candidateKPlus1) {
                float freq = frequency(candidate);
                if (freq >= minFrequency) {
                    allFrequentItemsets.add(new Itemset(candidate, freq));
                    nextFrequentK.add(candidate);
                }
            }
            frequentK = nextFrequentK;
        }

        return allFrequentItemsets;
    }
}

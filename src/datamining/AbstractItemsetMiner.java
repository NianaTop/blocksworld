package datamining;

import java.util.Set;
import java.util.Comparator;
import modelling.Variable;
import modelling.BooleanVariable;

public abstract class AbstractItemsetMiner implements ItemsetMiner {

    // Comparateur pour trier les variables booléennes par nom
    public static final Comparator<BooleanVariable> COMPARATOR = (var1, var2) -> var1.getName().compareTo(var2.getName());
    BooleanDatabase database;


    public AbstractItemsetMiner(BooleanDatabase db) {
        database = db;
    }

    public BooleanDatabase getDatabase() {
        return database;
    }

   
    public float frequency(Set<BooleanVariable> items) {
        
        if (database.getTransactions().isEmpty()) {
            return 0.0f;
        }

        int count = 0;
        // Pour chaque transaction dans la base de données
        for (Set<BooleanVariable> transaction : database.getTransactions()) {
            // Si la transaction contient tous les items de l'ensemble donné
            if (transaction.containsAll(items)) {
                count++;
            }
        }

      
        return (float) count / database.getTransactions().size();
    }
}

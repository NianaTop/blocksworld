package datamining;

import modelling.*;
import java.util.Set;
import java.util.HashSet;

public class Main {
    public static void main(String[] args) {
        
        Set<BooleanVariable> items = new HashSet<>();
        
        // Items représentant des produits
        BooleanVariable milk = new BooleanVariable("milk");
        BooleanVariable bread = new BooleanVariable("bread");
        BooleanVariable butter = new BooleanVariable("butter");
        BooleanVariable cheese = new BooleanVariable("cheese");
        BooleanVariable eggs = new BooleanVariable("eggs");
        BooleanVariable apple = new BooleanVariable("apple");
        BooleanVariable orange = new BooleanVariable("orange");
        BooleanVariable juice = new BooleanVariable("juice");
        BooleanVariable flour = new BooleanVariable("flour");
        BooleanVariable yogurt = new BooleanVariable("yogurt");
        

        items.add(milk);
        items.add(bread);
        items.add(butter);
        items.add(cheese);
        items.add(eggs);
        items.add(apple);
        items.add(orange);
        items.add(juice);
        items.add(flour);
        items.add(yogurt);
        
       
        BooleanDatabase database = new BooleanDatabase(items);

  
        System.out.println("Ajout des transactions à la base de données...");
        database.add(Set.of(milk, bread, butter));  
        database.add(Set.of(eggs, bread, butter));  
        database.add(Set.of(milk, bread, cheese)); 
        database.add(Set.of(apple, yogurt, bread)); 
        database.add(Set.of(milk, butter, yogurt)); 
        database.add(Set.of(milk, eggs, orange));   
        database.add(Set.of(juice, yogurt));        
        database.add(Set.of(milk, eggs, bread));   
        database.add(Set.of(bread, butter, flour)); 
        database.add(Set.of(orange, yogurt, juice)); 
        

        System.out.println("Transactions ajoutées à la base de données :");
        for (Set<BooleanVariable> transaction : database.getTransactions()) {
            System.out.println(transaction);
        }

        //  Extraction des itemsets fréquents 
        Apriori apriori = new Apriori(database);
        Set<Itemset> frequentItemsets = apriori.extract(0.3f); 
       
       
        System.out.println("\nItemsets fréquents extraits avec Apriori (fréquence ≥ 0.3) :");
        for (Itemset itemset : frequentItemsets) {
            System.out.println(itemset.getItems() + " -> Fréquence: " + itemset.getFrequency());
        }

        //  Extraction des règles d'association 
        BruteForceAssociationRuleMiner bruteForceMiner = new BruteForceAssociationRuleMiner(database);
        Set<AssociationRule> associationRules = bruteForceMiner.extract(0.3f, 0.6f);  

  
        System.out.println("\nRègles d'association extraites (fréquence ≥ 0.3, confiance ≥ 0.6) :");
        if (associationRules.isEmpty()) {
            System.out.println("Aucune règle d'association extraite.");
        } else {
            for (AssociationRule rule : associationRules) {
                System.out.println(rule.getPremise() + " => " + rule.getConclusion() + 
                                   " (Fréquence: " + rule.getFrequency() + ", Confiance: " + rule.getConfidence() + ")");
            }
        }

        System.out.println("\n--- Fin de l'exécution ---");
    }
}

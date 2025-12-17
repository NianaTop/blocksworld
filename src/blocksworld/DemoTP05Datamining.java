package blocksworld;

import datamining.*;
import modelling.*;
import java.util.*;
import bwgenerator.BWGenerator;

/**
 * Démonstration du TP05 sur l'extraction de connaissances dans le monde des blocs
 * Cette classe illustre l'utilisation des algorithmes Apriori et BruteForce
 * pour découvrir des motifs fréquents et des règles d'association
 */
public class DemoTP05Datamining {
    
    /**
     * Méthode principale exécutant la démonstration complète
     * @param args Arguments de la ligne de commande (non utilisés)
     */
    public static void main(String[] args) {
        // Configuration des paramètres
        int numberOfBlocks = 5; 
        int numberOfStacks = 5;
        int numberOfInstances = 10000; 
        
        System.out.println(" EXTRACTION DE CONNAISSANCES - MONDE DES BLOCS");
        System.out.println("Configuration : " + numberOfBlocks + " blocs, " + numberOfStacks + " piles, " + numberOfInstances + " états générés\n");
        
        BooleanVariablesManager variablesManager = new BooleanVariablesManager(numberOfBlocks, numberOfStacks);
        BooleanDatabase database = new BooleanDatabase(variablesManager.getAllVariables());
        
        BWGenerator generator = new BWGenerator(numberOfBlocks, numberOfStacks);

        generator.setOnBlock(0, 1, 0.8); // bloc 0 sur bloc 1 (80%)
        generator.setOnBlock(1, 2, 0.7); // bloc 1 sur bloc 2 (70%)
        generator.setOnBlock(2, 3, 0.6); // bloc 2 sur bloc 3 (60%)
        generator.setOnTable(3, 0, 0.9); // bloc 3 sur table pile 0 (90%)
        generator.setOnTable(4, 1, 0.8); // bloc 4 sur table pile 1 (80%)
        generator.setClear(0, 0.6);      // bloc 0 clair (60%)
        generator.setClear(4, 0.7);      // bloc 4 clair (70%)
        
        System.out.println(" CONTRAINTES APPLIQUÉES :");
        System.out.println("  • Bloc 0 sur Bloc 1 (80% du temps)");
        System.out.println("  • Bloc 1 sur Bloc 2 (70% du temps)");
        System.out.println("  • Bloc 2 sur Bloc 3 (60% du temps)");
        System.out.println("  • Bloc 3 sur Table Pile 0 (90% du temps)");
        System.out.println("  • Bloc 4 sur Table Pile 1 (80% du temps)");
        System.out.println("  • Bloc 0 libre (60% du temps)");
        System.out.println("  • Bloc 4 libre (70% du temps)\n");
        
        //  Générer les instances et peupler la base de données
        Random randomGenerator = new Random();
        for (int instanceIndex = 0; instanceIndex < numberOfInstances; instanceIndex++) {
            List<List<Integer>> generatedState = generator.generate(randomGenerator);
            Set<BooleanVariable> currentInstance = variablesManager.stateToInstance(generatedState);
            database.add(currentInstance);
            if (instanceIndex % 1000 == 0 && instanceIndex > 0) System.out.println(" " + instanceIndex + " états générés");
        }
        
        System.out.println(" BASE DE DONNÉES CRÉÉE : " + database.getTransactions().size() + " états valides\n");
        
        //  Extraction des motifs fréquents avec Apriori
        System.out.println(" RECHERCHE DE CONFIGURATIONS FRÉQUENTES");
        Apriori itemsetMiner = new Apriori(database);
        
        float minimumFrequency = 0.5f;
        Set<Itemset> frequentItemsets = itemsetMiner.extract(minimumFrequency);
        
        System.out.println(" " + frequentItemsets.size() + " CONFIGURATIONS TROUVÉES (apparaissent dans ≥ " + (minimumFrequency*100) + "% des états)");
        
        if (!frequentItemsets.isEmpty()) {
            System.out.println("\n TOP 10 DES CONFIGURATIONS LES PLUS FRÉQUENTES :");
            List<Itemset> sortedItemsets = new ArrayList<>(frequentItemsets);
            sortedItemsets.sort((firstItemset, secondItemset) -> Float.compare(secondItemset.getFrequency(), firstItemset.getFrequency()));
            
            for (int rank = 0; rank < Math.min(10, sortedItemsets.size()); rank++) {
                Itemset currentItemset = sortedItemsets.get(rank);
                System.out.printf("%n%d️⃣  %.1f%% : ", rank+1, currentItemset.getFrequency() * 100);
                printConfiguration(currentItemset.getItems());
            }
        }
        
        //  Extraction des règles d'association
        System.out.println("\n\n RECHERCHE DE RÈGLES LOGIQUES");
        BruteForceAssociationRuleMiner ruleMiner = new BruteForceAssociationRuleMiner(database);
        
        float minimumConfidence = 0.8f;
        Set<AssociationRule> associationRules = ruleMiner.extract(minimumFrequency, minimumConfidence);
        
        System.out.println(" " + associationRules.size() + " RÈGLES TROUVÉES (fiabilité ≥ " + (minimumConfidence*100) + "%)");
        
        if (!associationRules.isEmpty()) {
            System.out.println("\n TOP 10 DES RÈGLES LES PLUS FIABLES :");
            List<AssociationRule> sortedRules = new ArrayList<>(associationRules);
            sortedRules.sort((firstRule, secondRule) -> Float.compare(secondRule.getConfidence(), firstRule.getConfidence()));
            
            for (int rank = 0; rank < Math.min(10, sortedRules.size()); rank++) {
                AssociationRule currentRule = sortedRules.get(rank);
                System.out.printf("%n%d️⃣  ", rank+1);
                printRule(currentRule);
            }
        }
        
        //  Analyse détaillée et statistiques
        System.out.println("\n\n RAPPORT D'ANALYSE");
        System.out.println("=" .repeat(50));
        
        if (!frequentItemsets.isEmpty()) {
            // Statistiques sur les motifs
            long blockRelationPatterns = frequentItemsets.stream()
                .filter(itemset -> itemset.getItems().stream()
                    .anyMatch(variable -> variable.getName().startsWith("on_")))
                .count();
            long tablePatterns = frequentItemsets.stream()
                .filter(itemset -> itemset.getItems().stream()
                    .anyMatch(variable -> variable.getName().startsWith("on-table_")))
                .count();
            
            System.out.println(" CONFIGURATIONS FRÉQUENTES :");
            System.out.println("   • " + blockRelationPatterns + " configurations avec empilements de blocs");
            System.out.println("   • " + tablePatterns + " configurations avec blocs sur table");
            System.out.println("   • Taille moyenne : " + String.format("%.1f", 
                frequentItemsets.stream().mapToInt(itemset -> itemset.getItems().size()).average().orElse(0)) + " conditions");
        }
        
        if (!associationRules.isEmpty()) {
            // Statistiques sur les règles
            long blockRelationRules = associationRules.stream()
                .filter(rule -> 
                    rule.getPremise().stream().anyMatch(variable -> variable.getName().startsWith("on_")) ||
                    rule.getConclusion().stream().anyMatch(variable -> variable.getName().startsWith("on_")))
                .count();
            
            System.out.println("\n RÈGLES LOGIQUES :");
            System.out.println("   • " + blockRelationRules + " règles concernent les empilements");
            System.out.println("   • Fiabilité moyenne : " + String.format("%.1f", 
                associationRules.stream().mapToDouble(rule -> rule.getConfidence()).average().orElse(0) * 100) + "%");
            System.out.println("   • " + associationRules.stream().filter(rule -> rule.getConfidence() == 1.0).count() + " règles absolument certaines (100%)");
        }
        
      }
    
    /**
     * Affiche une configuration d'items de manière explicite en français
     * @param items Ensemble des variables booléennes représentant la configuration
     */
    private static void printConfiguration(Set<BooleanVariable> items) {
        List<String> blockRelations = new ArrayList<>();
        List<String> tableRelations = new ArrayList<>();
        List<String> fixedBlocks = new ArrayList<>();
        List<String> freeStacks = new ArrayList<>();
        
        for (BooleanVariable variable : items) {
            String variableName = variable.getName();
            if (variableName.startsWith("on_")) {
                String[] nameParts = variableName.split("_");
                blockRelations.add("bloc " + nameParts[1] + " sur bloc " + nameParts[2]);
            } else if (variableName.startsWith("on-table_")) {
                String[] nameParts = variableName.split("_");
                tableRelations.add("bloc " + nameParts[1] + " sur table (pile " + nameParts[2] + ")");
            } else if (variableName.startsWith("fixed_")) {
                fixedBlocks.add("bloc " + variableName.substring(6) + " fixe");
            } else if (variableName.startsWith("free_")) {
                freeStacks.add("pile " + variableName.substring(5) + " libre");
            }
        }
        
        List<String> allDescriptions = new ArrayList<>();
        if (!blockRelations.isEmpty()) allDescriptions.add("Empilements: " + String.join(", ", blockRelations));
        if (!tableRelations.isEmpty()) allDescriptions.add("Sur table: " + String.join(", ", tableRelations));
        if (!fixedBlocks.isEmpty()) allDescriptions.add("Blocs fixes: " + String.join(", ", fixedBlocks));
        if (!freeStacks.isEmpty()) allDescriptions.add("Piles libres: " + String.join(", ", freeStacks));
        
        System.out.print(String.join(" | ", allDescriptions));
    }
    
    /**
     * Affiche une règle d'association de manière explicite en français
     * @param rule La règle d'association à afficher
     */
    private static void printRule(AssociationRule rule) {
        System.out.printf("FIABILITÉ %.1f%% : ", rule.getConfidence() * 100);
        
        // Affichage des prémisses
        List<String> premises = new ArrayList<>();
        for (BooleanVariable variable : rule.getPremise()) {
            premises.add(translateVariable(variable.getName()));
        }
        System.out.print("SI " + String.join(" ET ", premises));
        
        // Affichage des conclusions
        List<String> conclusions = new ArrayList<>();
        for (BooleanVariable variable : rule.getConclusion()) {
            conclusions.add(translateVariable(variable.getName()));
        }
        System.out.print(" ALORS " + String.join(" ET ", conclusions));
    }
    
    /**
     * Traduit le nom d'une variable booléenne en description française
     * @param variableName Le nom de la variable à traduire
     * @return La description en français de la variable
     */
    private static String translateVariable(String variableName) {
        if (variableName.startsWith("on_")) {
            String[] nameParts = variableName.split("_");
            return "bloc " + nameParts[1] + " sur bloc " + nameParts[2];
        } else if (variableName.startsWith("on-table_")) {
            String[] nameParts = variableName.split("_");
            return "bloc " + nameParts[1] + " sur table (pile " + nameParts[2] + ")";
        } else if (variableName.startsWith("fixed_")) {
            return "bloc " + variableName.substring(6) + " fixe";
        } else if (variableName.startsWith("free_")) {
            return "pile " + variableName.substring(5) + " libre";
        }
        return variableName;
    }
}
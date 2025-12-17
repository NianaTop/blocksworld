package datamining;

import modelling.Variable;
import java.util.Set;
import modelling.BooleanVariable;

public class AssociationRule {

    private Set<BooleanVariable> premise;     
    private Set<BooleanVariable> conclusion;
    private float frequency;                 
    private float confidence;                 

    public AssociationRule(Set<BooleanVariable> premise,
                           Set<BooleanVariable> conclusion,
                           float frequency,
                           float confidence) {

        // Vérification des valeurs de fréquence et de confidence
        if (frequency < 0.0f || frequency > 1.0f) {
            throw new IllegalArgumentException("La fréquence doit être comprise entre 0.0 et 1.0");
        }

        if (confidence < 0.0f || confidence > 1.0f) {
            throw new IllegalArgumentException("La confidence doit être comprise entre 0.0 et 1.0");
        }
        this.premise = premise;
        this.conclusion = conclusion;
        this.frequency = frequency;
        this.confidence = confidence;
    }

    public Set<BooleanVariable> getPremise() {
        return premise;
    }

    public Set<BooleanVariable> getConclusion() {
        return conclusion;
    }

    public float getFrequency() {
        return frequency;
    }

    public float getConfidence() {
        return confidence;
    }

    @Override
    public String toString() {
        String premiseStr = setToString(premise);       // Conversion de la prémisse en chaîne
        String conclusionStr = setToString(conclusion); // Conversion de la conclusion en chaîne
        return String.format("Règle : %s => %s [Fréquence = %.2f, confidence = %.2f]", premiseStr, conclusionStr, frequency, confidence);
    }

    private String setToString(Set<BooleanVariable> set) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        for (BooleanVariable var : set) {
            sb.append(var.getName()).append(", ");  // Ajoute chaque élément de l'ensemble
        }
        if (sb.length() > 1) {
            sb.setLength(sb.length() - 2);  // Enlever la dernière virgule et l'espace
        }
        sb.append("}");
        return sb.toString();
    }
}

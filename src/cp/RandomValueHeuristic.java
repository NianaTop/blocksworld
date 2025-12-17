package cp;

import modelling.Variable;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import java.util.Set;

public class RandomValueHeuristic implements ValueHeuristic {

    private Random rand;

    public RandomValueHeuristic(Random rand) {
        this.rand = rand;
    }

    // Méthode qui génère un ordre aléatoire des valeurs dans le domaine d'une variable
    @Override
    public List<Object> ordering(Variable var, Set<Object> domain) {
        List<Object> values = new ArrayList<>(domain);
        Collections.shuffle(values, rand); // Mélanger les valeurs de manière aléatoire
        return values;
    }
}

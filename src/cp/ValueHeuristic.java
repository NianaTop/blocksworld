package cp;

import modelling.Variable;
import java.util.List;
import java.util.Set;

public interface ValueHeuristic {
    /**
     * Retourne la liste des valeurs du domaine de la variable, ordonnée selon l'heuristique.
     * @param var la variable
     * @param domaine le domaine de la variable
     * @return liste ordonnée des valeurs
     */
    List<Object> ordering(Variable var, Set<Object> domaine);
}

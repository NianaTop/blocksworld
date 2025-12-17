package modelling;
import java.util.Set;
import java.util.HashSet;

public class BooleanVariable extends Variable{
    static final Set<Object> DOM = new HashSet<>();
    // Bloc statique exécuté une seule fois pour initialiser le domain
    static {
        DOM.add(true);
        DOM.add(false);
    }   
    public BooleanVariable(String nom){
        super(nom,DOM);
    }
    
}
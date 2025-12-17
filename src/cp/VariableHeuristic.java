package cp;
import modelling.Variable;
import java.util.Set;
import java.util.Map;
public interface VariableHeuristic{
    public Variable best(Set<Variable> variables, Map<Variable, Set<Object>> domaines);
}
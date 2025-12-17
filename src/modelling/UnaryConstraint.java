package modelling;

import java.util.Set;
import java.util.HashSet;
import java.util.Map;

public class UnaryConstraint implements Constraint {

    private Variable variable;            
    private Set<Object> allowedValues; 

    public UnaryConstraint(Variable variable, Set<Object> allowedValues) {
        this.variable = variable;
        this.allowedValues = allowedValues;
    }

    private Set<Variable> scopeSet = new HashSet<>();

    public Set<Variable> getScope() {
        scopeSet.add(variable);
        return scopeSet;
    }
   
    public boolean isSatisfiedBy(Map<Variable, Object> assignment) {
        if (!assignment.containsKey(variable)) {
                        throw new IllegalArgumentException("L'affectation ne contient pas les variables requises.");
        }
        return assignment.containsKey(variable) && allowedValues.contains(assignment.get(variable));
    }
}

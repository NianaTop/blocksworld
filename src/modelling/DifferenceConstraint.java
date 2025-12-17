package modelling;

import java.util.Set;
import java.util.HashSet;
import java.util.Map;

public class DifferenceConstraint implements Constraint {

    private Variable var1, var2;

    public DifferenceConstraint(Variable var1, Variable var2) {
        this.var1 = var1;
        this.var2 = var2;
    }

    public Set<Variable> getScope() {
        Set<Variable> scope = new HashSet<>();
        scope.add(var1);
        scope.add(var2);
        return scope;
    }


    public boolean isSatisfiedBy(Map<Variable, Object> assignment) {

        if (!assignment.containsKey(var1) || !assignment.containsKey(var2)) {
            throw new IllegalArgumentException("Assignment does not contain required variables.");
        }

        Object value1 = assignment.get(var1);
        Object value2 = assignment.get(var2);

        if (value1 == null || value2 == null) {
            return false;
        }

        return !value1.equals(value2);
    }
}

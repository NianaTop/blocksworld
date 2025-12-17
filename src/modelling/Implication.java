package modelling;

import java.util.Set;
import java.util.HashSet;
import java.util.Map;

public class Implication implements Constraint {

    private Variable var1, var2;
    private Set<Object> set1, set2;

    public Implication(Variable var1, Set<Object> set1, Variable var2, Set<Object> set2) {
        this.var1 = var1;
        this.var2 = var2;
        this.set1 = set1;
        this.set2 = set2;
    }

    private Set<Variable> scopeSet = new HashSet<>();

    public Set<Variable> getScope() {
        scopeSet.add(var1);
        scopeSet.add(var2);
        return scopeSet;
    }

    public boolean isSatisfiedBy(Map<Variable, Object> assignment) {
        if (!assignment.containsKey(var1) || !assignment.containsKey(var2)) {
            throw new IllegalArgumentException("Assignment is missing required variables.");
        }

        return (set1.contains(assignment.get(var1)) && set2.contains(assignment.get(var2)))
                || !set1.contains(assignment.get(var1));
    }
}

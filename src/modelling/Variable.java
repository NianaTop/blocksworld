package modelling;
import java.util.Set;
import java.util.HashSet;
import java.util.Map;
import java.util.HashMap;
public class Variable{
    private String name;
    private Set<Object> domain;

    public Variable(String name, Set<Object> domain){
        this.name=name;
        this.domain=domain;
    } 

    @Override
    public boolean equals(Object o) {
        Variable var = (Variable) o;
        return this.name.equals(var.name);
    }

    @Override
    public int hashCode() {
        return this.name.hashCode();
    }

    public String getName(){return name;}
    public Set<Object> getDomain(){return domain;}

    public String toString(){return name;}
}   
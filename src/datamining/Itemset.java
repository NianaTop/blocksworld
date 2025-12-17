package datamining;

import java.util.Set;
import java.util.HashSet;
import modelling.Variable;
import modelling.BooleanVariable;

public class Itemset{
    private Set<BooleanVariable> items;
    private float frequency;
    public Itemset(Set<BooleanVariable> items,float frequency){
        
        if(frequency<0.0f || frequency>1.0f){
            throw new IllegalArgumentException("un frequence compris entre 0.0 et 1.0");
        }
        this.items=items;
        this.frequency=frequency;
    }

    public Set<BooleanVariable> getItems(){
        return items;
    }

    public float getFrequency(){
        return frequency;
    }
}
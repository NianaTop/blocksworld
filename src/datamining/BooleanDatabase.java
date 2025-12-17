package datamining;

import java.util.Set;
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;
import modelling.Variable;
import modelling.BooleanVariable;

public class BooleanDatabase{
    private Set<BooleanVariable> items;
    private List<Set<BooleanVariable>> transactions;

    public BooleanDatabase(Set<BooleanVariable>  items){
        this.items=items;
        this.transactions = new ArrayList<>();
    }

    public void add(Set<BooleanVariable> newTransaction) {
        if (!items.containsAll(newTransaction)) {
            throw new IllegalArgumentException("Transaction contient des items inconnus !");
        }
        transactions.add(new HashSet<>(newTransaction));
    }


    public Set<BooleanVariable> getItems(){
        return items;
    }

    public List<Set<BooleanVariable>> getTransactions(){
        return transactions;
    }
}
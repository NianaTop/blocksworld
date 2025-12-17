package datamining;
import modelling.Variable;
import java.util.Set;
import modelling.BooleanVariable;
public interface ItemsetMiner{
    public BooleanDatabase getDatabase();
    public Set<Itemset> extract(float frequency);
}
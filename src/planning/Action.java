package planning;
import java.util.Map;
import modelling.Variable;
public interface Action{
public boolean isApplicable(Map<Variable,Object> instanciations);
public Map<Variable,Object> successor(Map<Variable, Object> instanciations);
public int getCost();

}
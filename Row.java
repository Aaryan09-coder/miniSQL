import java.util.HashMap;
import java.util.Map;

public class Row {

    public Map<String, Object> values = new HashMap<>();

    public void setAttributes(String fieldName, Object value){
        values.put(fieldName, value);
    }

    public Object getValue(String fieldName){
        return values.get(fieldName);
    }

    @Override
    public String toString(){
        return values.toString();
    }
}

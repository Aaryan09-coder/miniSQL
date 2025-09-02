public class Columns {

    private String fieldName;
    private Class<?> type;
    private boolean isPrimary;
    private boolean isNullable;

    public Columns(String fieldName, Class<?> type, boolean isPrimary, boolean isNullable){
        this.fieldName = fieldName;
        this.type = type;
        this.isPrimary = isPrimary;
        this.isNullable = isNullable;
    }

    public String getFieldName(){
        return fieldName;
    }

    public Class<?> getType(){
        return type;
    }

    public boolean isPrimary(){
        return isPrimary;
    }

    public boolean isNullable(){
        return isNullable;
    }
}

package erp.core;

import java.io.Serializable;
import java.util.List;


public abstract class SplitStrategy implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    private final String _name;

    protected SplitStrategy(String name){
        this._name = name;
    }

    public String getName(){
        return this._name;
    }

    public abstract  List<List<OrderItem>> split(List<OrderItem>  orderItems);
    
    
}

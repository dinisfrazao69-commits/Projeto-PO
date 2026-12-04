package erp.core;

import java.io.Serializable;

public class ExtraService implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    private final String _name;
    private final int _cost;
    private final int _processingTime;

    public ExtraService(String name, int cost, int processingTime){
        this._name= name;
        this._cost = cost;
        this._processingTime = processingTime;
    }

    public int getCost(){
        return this._cost;
    }

    public int getProcessingTime(){
        return this._processingTime;
    }

    public String getName(){
        return this._name;
    }

    @Override
    public String toString(){
        return this._name;
    }
    
    
}

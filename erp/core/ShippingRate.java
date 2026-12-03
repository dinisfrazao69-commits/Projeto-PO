package erp.core;

import java.io.Serializable;


public class ShippingRate implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    private final String _modality;
    private final int _cost;
    private final int _shippingTime;


    public ShippingRate(String modality, int cost, int shippingTime){
        this._modality = modality;
        this._cost = cost;
        this._shippingTime = shippingTime;
    }

    public int getCost(){
        return this._cost;
    }

    public int getShippingTime(){
        return this._shippingTime;
    }

    public String getModality(){
        return this._modality;
    }
}

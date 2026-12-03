package erp.core.exception;

public class InsuficientUnitsException extends Exception{

    @java.io.Serial 
    private static final long serialVersionUID = 202608261200L;

    private int _productId;

    public InsuficientUnitsException(int productId){
        this._productId = productId;
    }

    public int getProductId(){
        return this._productId;
    }
    
}

package erp.core.exception;

public class ProductNotInBasketException extends Exception{

    @java.io.Serial 
    private static final long serialVersionUID = 202608261200L;

    private int _productId;

    public ProductNotInBasketException(int productId){
        this._productId = productId;
    }

    public int getProductId(){
        return this._productId;
    }
    
}

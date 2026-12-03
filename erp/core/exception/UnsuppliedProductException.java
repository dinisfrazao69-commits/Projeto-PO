package erp.core.exception;

public class UnsuppliedProductException extends Exception{

    @java.io.Serial 
    private static final long serialVersionUID = 202608261200L;

    private int _productId;
    private int _companyId;


    public UnsuppliedProductException(int productId, int companyId){
        
        this._companyId = companyId;
        this._productId = productId; 
    }

    public int getProductId(){
        return this._productId;
    }

    public int getCompanyId(){
        return this._companyId;
    }


}

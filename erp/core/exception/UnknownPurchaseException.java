package erp.core.exception;



public class UnknownPurchaseException extends Exception {

    @java.io.Serial 
    private static final long serialVersionUID = 202608261200L;

    private int _purchaseId;

    public UnknownPurchaseException(int purchaseId){
        this._purchaseId = purchaseId;
    }

    public int getId(){
        return this._purchaseId;
    }
}

package erp.core;

import java.io.Serializable;

public class OrderItem implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    private final int _quantity;
    private final double _price;
    private final Product _product;


    public OrderItem(BasketItem basketItem){
        this._quantity = basketItem.getQuantity();
        this._price = basketItem.getProduct().price();
        this._product = basketItem.getProduct().getProduct();
    }
    public int getQuantity(){
        return this._quantity;
    }

    public double getPrice(){
        return this._price;
    }

    public Product getProduct(){
        return this._product;
    }

    public double totalLinePrice(){
        return this._price * this._quantity;
    }

    public int deliveryTime(){
        return this._product.getBaseDeliveryTime();
    }

    public int getProductId(){
        return this._product.getId();
    }

    @Override 
    public String toString(){
        return this._product.getId() + " - " + this._product.getName() + " - " + this._quantity + " - "  + 
        Format.money(this._price) + " - " + Format.money(totalLinePrice());
    }
}

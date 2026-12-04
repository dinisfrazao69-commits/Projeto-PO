package erp.core;

import java.io.Serializable;

public class BasketItem implements Serializable {
    
  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;


  private int _quantity;
  private final SuppliedProduct _product;

  public BasketItem(SuppliedProduct product, int quantity){
    this._product = product;
    this._quantity = quantity;
  }

  public int getQuantity(){
    return this._quantity;
  }

  public SuppliedProduct getProduct(){
    return this._product;
  }
  
  int update(int quantity){
    this._quantity += quantity;
    return this._quantity;
  }

  public double totalPrice(){
    return this._product.price() * this._quantity;
  }


  @Override 
  public String toString(){
    return this._product.getProduct().getId() + " - " + this._product.getProduct().getName() + " - " + this._quantity + " - "  + 
    Format.money(this._product.price()) + " - " + Format.money(totalPrice());
  }


}

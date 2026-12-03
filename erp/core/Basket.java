package erp.core;

import java.io.Serializable;
import java.util.Map;
import java.util.TreeMap;
import erp.core.exception.ProductNotInBasketException;
import erp.core.exception.UnsuppliedProductException;
import erp.core.exception.InsuficientUnitsException;


/**
 * A client's shopping basket at one company: what it intends to buy, and how it
 * wants the purchase shipped.
 *
 * <p>The basket menu is opened <em>over</em> a basket, so this class is the
 * receiver of every command in {@code erp.app.basket}. Its name and package are
 * fixed by that code; its content is yours to define.</p>
 */
public class Basket implements Serializable {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  private Client _client;
  private Company _company;
  private Map<Integer, BasketItem> _items;

  public Basket(Client client, Company company){
    this._client = client;
    this._company = company;
    this._items = new TreeMap<>();
  }

  public Client getClient(){
    return this._client;
  }

  public Company getCompany(){
    return this._company;
  }

  public int changeProduct(int productId, int quantity) throws UnsuppliedProductException, InsuficientUnitsException, ProductNotInBasketException{
    
    SuppliedProduct supplied = this._company.getProduct(productId);
    if (supplied  == null){
      throw new UnsuppliedProductException(productId, this._company.getId());
    }
    
    BasketItem item = this._items.get(productId);
    
    if( item == null){
      if (quantity <= 0){
        throw new ProductNotInBasketException(productId);
      }
      if (quantity > supplied.getQuantity()){
        throw new InsuficientUnitsException(productId);
      }
      _items.put(productId, new BasketItem(supplied, quantity));
      return quantity;
    }

    int result = item.getQuantity() + quantity;
    
    if (result > supplied.getQuantity() && quantity > 0){
      throw new InsuficientUnitsException(productId);
    }

    if (result <= 0){
      _items.remove(productId);
      return 0;
    }
    return item.update(quantity);
  }




  public double totalBasketPrice(){
    double total = 0.0;
    for(BasketItem item : this._items.values()){
      total += item.totalPrice();
    }
    return total;
  }

  //Fazer o toString(), envolve percorrer a lista de items e chamar o toString() de cada item, e depois somar o total do basket, Falta fazer transporte e Modalidade
  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append(_client.getEmail()).append(" - ").append(_company.getId()).append(" - ").append("UNICA").append(" - ")
      .append("SEM_TRANSPORTE").append(" - ").append(Format.money(totalBasketPrice()));

    for (BasketItem item : _items.values()) {
      sb.append("\n  ").append(item);
    }
    
    return sb.toString();
  }
}
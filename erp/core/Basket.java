package erp.core;

import java.io.Serializable;
import java.util.Map;
import java.util.TreeMap;
import java.util.List;
import java.util.ArrayList;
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
  private SplitStrategy _splitStrategy;
  private ShippingRate _shippingRate;
  private List<ExtraService> _extraServices;



  public Basket(Client client, Company company){
    this._client = client;
    this._company = company;
    this._items = new TreeMap<>();
    this._splitStrategy = defaultSplitStrategy();
    this._shippingRate = null;
    this._extraServices = new ArrayList<>();
  }

  public Client getClient(){
    return this._client;
  }

  public Company getCompany(){
    return this._company;
  }

  int changeProduct(int productId, int quantity) throws UnsuppliedProductException, InsuficientUnitsException, ProductNotInBasketException{
    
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

    long result = (long) item.getQuantity() + quantity;
    
    if (result <= 0) {
      _items.remove(productId);
      return 0;
    }

    if (result > supplied.getQuantity()) {
      throw new InsuficientUnitsException(productId);
    }
    return item.update(quantity);
  }

  void validateStock() throws UnsuppliedProductException, InsuficientUnitsException {
    for (var entry : _items.entrySet()) {
      int productId = entry.getKey();
      BasketItem item = entry.getValue();
      SuppliedProduct supplied = _company.getProduct(productId);

      if (supplied == null) {
        throw new UnsuppliedProductException(productId, _company.getId());
      }

      if (item.getQuantity() > supplied.getQuantity()) {
        throw new InsuficientUnitsException(productId);
      }
    }
  }

  List<Order> createOrders(int purchaseDate, int purchaseId) {
    List<OrderItem> orderItems = new ArrayList<>();
    for (BasketItem item : _items.values()) {
      orderItems.add(new OrderItem(item));
    }

    List<Order> orders = new ArrayList<>();
    for (List<OrderItem> listProducts : _splitStrategy.split(orderItems)) {
      orders.add(new Order(purchaseDate, purchaseId, listProducts, _shippingRate, _extraServices));
    }
    return orders;
  }

  void deductStock() {
    for (int productId : _items.keySet()) {
      BasketItem item = _items.get(productId);
      int quantity = item.getQuantity();

      SuppliedProduct supplied = _company.getProduct(productId);
      supplied.update(-quantity, supplied.getFactor());
    }
  }

  void resetAfterCheckout() {
    _items.clear();
    _shippingRate = null;
    _extraServices.clear();
    _splitStrategy = defaultSplitStrategy();
  }

  private static SplitStrategy defaultSplitStrategy() {
    return new SingleOrderStrategy();
  }

  void setSplitStrategy(SplitStrategy strategy){
    this._splitStrategy = strategy;
  }


  public SplitStrategy getSplitStrategy(){
    return this._splitStrategy;
  }


  void setShippingRate(ShippingRate rate){
    this._shippingRate = rate;
  }

  void addExtraService(ExtraService service){
    this._extraServices.add(service);
  }

  public boolean isThereModality(){
    if (this._shippingRate == null){
      return false;
    }
    return true;
  }

  public boolean canCheckout() {
    return !_items.isEmpty() && isThereModality();
  }


  private String transportModality(){
    
    String description;
    if (this._shippingRate == null){
      description = "SEM TRANSPORTE";
    }
    else{
      description = this._shippingRate.getModality();
    }

    for (int i = _extraServices.size() - 1;i >= 0;i--){
      ExtraService service = this._extraServices.get(i);
      description += "+" + service.getName();
    }
    return description;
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
    sb.append(_client.getEmail()).append(" - ").append(_company.getId()).append(" - ").append(this.getSplitStrategy().getName()).append(" - ")
      .append(this.transportModality()).append(" - ").append(Format.money(totalBasketPrice()));

    for (BasketItem item : _items.values()) {
      sb.append("\n  ").append(item);
    }
    
    return sb.toString();
  }
}
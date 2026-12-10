package erp.core;

import erp.core.exception.*;

import java.io.IOException;
import java.io.Serializable;
import java.util.Map;
import java.util.TreeMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


/**
 * The whole ERP system: holds all the state and the domain logic.
 */
class Erp implements Serializable {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;


  private int _companiesId = 1;
  private int _productsId = 1;
  private int _dateAtual = 1;
  private int _nextPurchaseId = 1;
  private Map<Integer, Company> _companies= new TreeMap<>();
  private Map<String, Client> _clients = new TreeMap<>(); 
  private Map<Integer, Product> _products = new TreeMap<>();
  private Map<String, ShippingRate> _shippingRates = new TreeMap<>();
  private Map<String, ExtraService> _extraServices = new TreeMap<>();
  private Map<String, SplitStrategy> _splitStrategies = new TreeMap<>();
  private Map<Integer, Purchase> _purchases = new TreeMap<>();


  Erp() {
    this._extraServices.put("EMBRULHO", new ExtraService("EMBRULHO", 2, 1));
    this._extraServices.put("CARTAO_OFERTA", new ExtraService("CARTAO_OFERTA", 1, 0));
    registerSplitStrategy(new SingleOrderStrategy());
    registerSplitStrategy(new DeliveryTimeStrategy());
  }

  private void registerSplitStrategy(SplitStrategy strategy) {
    _splitStrategies.put(strategy.getName(), strategy);
  }



  /**
   * @return all clients, sorted by name and then by email (case-insensitive).
   */
  List <Client> listClients() {
    List<Client> clients = new ArrayList<>(_clients.values());

    clients.sort(Comparator.comparing(Client::getName, 
      String.CASE_INSENSITIVE_ORDER).thenComparing(Client::getEmail, String.CASE_INSENSITIVE_ORDER));
    return clients;
  }

  
  /**
   * Registers a new client.
   *
   * @param name the client's name
   * @param email the client's email, which is also its unique identifier
   * @throws ClientRegistrationException if the name or email is blank, or the email already exists
   */
  void registerClient(String name, String email) throws ClientRegistrationException {
    if (name.isBlank() || email.isBlank() || _clients.containsKey(email)) {
      throw new ClientRegistrationException(name, email);
        }
          
        Client client = new Client(name, email);
        _clients.put(email, client);
  }


  /**
   * @param email the client's identifier
   * @return the client with the given email
   * @throws UnknownClientException if no client has that email
   */
  Client searchClient(String email) throws UnknownClientException {
    if (!_clients.containsKey(email)) {
      throw new UnknownClientException(email);
    }
    return _clients.get(email);
  }



  /**
   * @param id the product's identifier
   * @return the product with the given id
   * @throws UnknownProductException if no product has that id
   */
  Product searchProduct(int id) throws UnknownProductException{
    if(!_products.containsKey(id)){
      throw new UnknownProductException(id);
    }
    return _products.get(id);
  }

  /**
   * @return all products, ordered by identifier.
   */
  List <Product> listProducts() {
    List<Product> products = new ArrayList<>();

    for (Product p: this._products.values()){
      products.add(p);
    }
    return products;
  }

  /**
   * Registers a new national product.
   *
   * @param name the product's name
   * @param basePrice the base price (must be positive)
   * @param category the name of a {@link ProductCategory}
   * @param baseDeliveryTime the base delivery time, in days
   * @return the identifier given to the new product
   * @throws ProductRegistrationException if the name is blank, the price is not positive
   *         or the category does not exist
   */
  int registerNationalProduct(String name, int basePrice, String category, int baseDeliveryTime)
      throws ProductRegistrationException {
        if (name.isBlank() || basePrice <= 0) {
          throw new ProductRegistrationException(name);
        }

        ProductCategory productCategory;

        try {
          productCategory = ProductCategory.valueOf(category); //basicamente verifica se a categoria existe 
        } catch (IllegalArgumentException e) {
             throw new ProductRegistrationException(name);
          }
        NationalProduct product = new NationalProduct(_productsId, name, productCategory, basePrice, baseDeliveryTime);

        _products.put(product.getId(), product);
        return this._productsId++;
      }

  /**
   * Registers a new imported product.
   *
   * @param name the product's name
   * @param basePrice the base price (must be positive)
   * @param category the name of a {@link ProductCategory}
   * @param baseDeliveryTime the base delivery time, in days
   * @param country the country of origin
   * @param tax the import tax
   * @return the identifier given to the new product
   * @throws ProductRegistrationException if the name or country is blank, the price is not
   *         positive or the category does not exist
   */
  int registerImportedProduct(String name, int basePrice, String category, int baseDeliveryTime, String country, double tax)
      throws ProductRegistrationException {
        if (name.isBlank() || basePrice <= 0 || country.isBlank()) {
          throw new ProductRegistrationException(name);
        }
        ProductCategory productCategory;

        try {
          productCategory = ProductCategory.valueOf(category);
        } catch (IllegalArgumentException e) {
            throw new  ProductRegistrationException(name);
        }
        ImportedProduct product = new ImportedProduct(_productsId, name, productCategory, basePrice, baseDeliveryTime, tax, country);

        _products.put(product.getId(), product);
        return this._productsId++;
      }
  


  String[] productTypes() {
    return new String[] { "NACIONAL", "IMPORTADO" };
  }

  String[] searchCriteria(){
    return new String[] { "NOME", "CATEGORIA", "ORIGEM"};
  }

  String[] productCategories() {
    ProductCategory[] values = ProductCategory.values();
    String[] names = new String[values.length];
    for (int i = 0; i < values.length; i++)
      names[i] = values[i].name();
    return names;
  }
      

      
  /**
   * Searches products by an exact, case-insensitive match.
   *
   * @param criterio the search criterion: "NOME", "CATEGORIA" or "ORIGEM"
   * @param objetivo the value to look for
   * @return the matching products (may be empty)
   */
  List<Product> searchProducts(String criterio, String objetivo){
    List<Product> procura = new ArrayList<>();
    for (Product p: _products.values()){
      switch (criterio){
        case "NOME":
          if (p.getName().equalsIgnoreCase(objetivo)){
            procura.add(p);
          }
          break;
        case "CATEGORIA":
          if(p.getCategory().name().equalsIgnoreCase(objetivo)){
            procura.add(p);
          }
          break;
        case "ORIGEM":
          if(p.hasOrigin(objetivo)){
            procura.add(p);
          }
          break;
      }
    }
    return procura;
  }

  void registerShippingRate(String modality, int cost, int shippingTime){
    ShippingRate shippingRate = new ShippingRate(modality, cost, shippingTime);
    this._shippingRates.put(modality, shippingRate);
  }


  List<String> listShippingRates(){
    List<String> shippingRates = new ArrayList<>();
    for (ShippingRate s: this._shippingRates.values()){
      shippingRates.add(s.getModality());
    }
    return shippingRates;
  }


  ShippingRate getShippingRate(String modality){
    return this._shippingRates.get(modality);
  }

  /**
   * Registers a new company.
   *
   * @param name the company's name
   * @return the identifier given to the new company
   * @throws CompanyRegistrationException if the name is blank
   */
  int registerCompany(String name) throws CompanyRegistrationException{
    if (name.isBlank()){
      throw new CompanyRegistrationException(name);
    }
    Company company = new Company(this._companiesId, name);
    _companies.put(company.getId(), company);
    return this._companiesId++;
  }

  /**
   * @param id the company's identifier
   * @return the company with the given id
   * @throws UnknownCompanyException if no company has that id
   */
  Company searchCompany(int id) throws UnknownCompanyException{
    if(!_companies.containsKey(id)){
      throw new UnknownCompanyException(id);
    }
    return _companies.get(id);
  }

  /**
   * @return all companies, ordered by identifier.
   */
  List<Company> listCompanies(){
    List<Company> companies = new ArrayList<>();

    for (Company p: this._companies.values()){
      companies.add(p);
    }
    return companies;
  }



  /**
   * Changes the inventory of a product in a company. If the company does not supply
   * the product yet, a new supply is created (only if quantity and factor are positive).
   *
   * @param productId the product's identifier
   * @param companyId the company's identifier
   * @param quantity the number of units to add
   * @param factor the company's price factor for this product
   * @return true if the inventory was changed, false otherwise
   * @throws UnknownCompanyException if the company does not exist
   * @throws UnknownProductException if the product does not exist
   */
  boolean changeProductInventory(int productId, int companyId, int quantity, double factor) throws UnknownCompanyException, UnknownProductException{
    Company c = searchCompany(companyId);
    Product p = searchProduct(productId);
    SuppliedProduct stock = c.getProduct(productId);
    if (stock != null){
      return stock.update(quantity,factor);//O update atualiza os dados daquele produto naquela empresa
    }
    if (quantity <=0 || !(factor > 0)){
      return false;
    }
    SuppliedProduct novo = new SuppliedProduct(c, p, quantity, factor);
    c.addProduct(novo);
    p.addSupply(novo);
    return true;
    }

  
  /**
   * @param companyID the company's identifier
   * @return the products the company has in stock
   * @throws UnknownCompanyException if the company does not exist
   */
  List<SuppliedProduct> listCompanyProducts(int companyID) throws UnknownCompanyException{
    Company company = searchCompany(companyID);
    return company.listProducts();
    
  }

  List<Client> listCompanyClients(int id) throws UnknownCompanyException {
    Company company = searchCompany(id);
    Map<String, Client> clients = new TreeMap<>();

    for(Purchase purchase : _purchases.values()) {
      if (purchase.getCompany().getId() == company.getId()) {
        Client client = purchase.getClient();
        clients.put(client.getEmail(), client);
      }
    }
    return new ArrayList<>(clients.values());
  }

  /**
   * Returns the client's basket for a company, creating it if it does not exist yet.
   *
   * @param clientId the client's email
   * @param companyId the company's identifier
   * @return the basket of that client in that company
   * @throws UnknownClientException if the client does not exist
   * @throws UnknownCompanyException if the company does not exist
   */
  Basket getBasket(String clientId, int companyId) throws UnknownClientException, UnknownCompanyException{
    Client client = searchClient(clientId);
    Company company = searchCompany(companyId);
    return client.getBasket(company);
  }

  /**
   * Validates the basket's stock and prepares a purchase for registration.
   *
   * @param basket the basket to turn into a purchase
   * @return the prepared purchase with its orders
   * @throws UnsuppliedProductException if the company no longer supplies a product in the basket
   * @throws InsuficientUnitsException if the company has insufficient stock for a product in the basket
   */
  Purchase preparePurchase(Basket basket) throws UnsuppliedProductException, InsuficientUnitsException {
    
    basket.validateStock();

    int id = _nextPurchaseId;
    int date = getDateAtual();
    List<Order> orders = basket.createOrders(date, id);

    return new Purchase(id, date, basket.getClient(), basket.getCompany(), orders);
  }

  /**
   * Finalizes a basket by recording a purchase, deducting stock, updating the client's total spending, and resetting the basket.
   * If the stock validation fails, the basket and inventory remain unchanged.
   *
   * @param basket the basket to finalize
   * @return the completed purchase
   * @throws UnsuppliedProductException if the company no longer supplies a product in the basket
   * @throws InsuficientUnitsException if the company has insufficient stock for a product in the basket
   */
  Purchase checkout(Basket basket) throws UnsuppliedProductException, InsuficientUnitsException {
    Purchase purchase = preparePurchase(basket);
    double total = purchase.totalCost();

    basket.deductStock();
    basket.getClient().addToTotalSpent(total);
    _purchases.put(purchase.getId(), purchase);
    _nextPurchaseId++;
    basket.resetAfterCheckout();

    return purchase;
  }

  Purchase searchPurchase(int id) throws UnknownPurchaseException {
    if (_purchases.get(id) == null){
      throw new UnknownPurchaseException(id);
    }
    return _purchases.get(id);
  }

  List<Purchase> listPurchases() {
    return new ArrayList<>(_purchases.values());
  }

  int getDateAtual() {
    return _dateAtual;
  } 

  /**
   * Advances the current date.
   *
   * @param days number of days to advance
   */
  void advanceDate(int days) {
    for (int i = 0; i < days; i++) {
      _dateAtual++;

      for (Purchase purchase : _purchases.values()) {
        purchase.sendDeliveryNotifications(_dateAtual);
      }
    }
  }


  List<String> listExtraServices(){
    List<String> all = new ArrayList<>();
    for (ExtraService e: this._extraServices.values()){
      all.add(e.getName());
    }
    return all;
  }


  ExtraService searchExtraService(String name){
    return this._extraServices.get(name);
  }


  List<String> listStrategy(){
    List<String> all = new ArrayList<>();
    for (SplitStrategy s: this._splitStrategies.values()){
      all.add(s.getName());
    }
    return all;
  }


  SplitStrategy searchSplitStrategy(String name){
    return this._splitStrategies.get(name);
  }



  void setBasketStrategy(Basket basket, String strategy){
    basket.setSplitStrategy(searchSplitStrategy(strategy));
  }

  void setBasketShippingRate(Basket basket, String rate){
    basket.setShippingRate(getShippingRate(rate));
  }

  void addBasketService(Basket basket,String service){
    basket.addExtraService(searchExtraService(service));
  }



  /**
   * Read text input file at the beginning of the program and populates the
   * the state of this application with the domain entities represented in the text file.
   * 
   * @param filename name of the text input file to process
   * @throws UnrecognizedEntryException if some entry is not correct
   * @throws IOException if there is an IO erro while processing the text file
   **/
  void importFile(String filename) throws UnrecognizedEntryException, IOException{
    new Parser(this).parseFile(filename);
    
  }
}

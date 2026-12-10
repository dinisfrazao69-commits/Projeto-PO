package erp.core;

import java.io.Serializable;
import java.util.List;
import java.util.ArrayList;
import java.util.TreeMap;

public class Order implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    private final int _deliveryDate;
    private final int _purchaseId;
    private TreeMap<Integer, OrderItem> _orderItems;
    private ShippingRate _shippingRate;
    private List<ExtraService> _services;


    public Order(int purchaseDate, int purchaseId, List<OrderItem> items, ShippingRate shippingRate, List<ExtraService> services) {
        this._purchaseId = purchaseId;
        this._shippingRate = shippingRate;
        this._services = new ArrayList<>(services);
        this._orderItems = new TreeMap<>();

        int maxDeliveryTime = 0;
        for (OrderItem item : items) {
            this._orderItems.put(item.getProductId(), item);
            if (item.deliveryTime() > maxDeliveryTime) {
                maxDeliveryTime = item.deliveryTime();
            }
        }

        int date = purchaseDate + maxDeliveryTime + shippingRate.getShippingTime();
        for (ExtraService service : this._services) {
            date += service.getProcessingTime();
        }
        this._deliveryDate = date;
    }

    public int getDeliveryDate(){
        return this._deliveryDate;
    }

    public int getPurchaseId(){
        return this._purchaseId;
    }


    public double linesTotal(){
        double total = 0;
        for (OrderItem item : this._orderItems.values()) {
            total += item.totalLinePrice();
        }
        return total;
    }

    public double servicesTotal(){
        double total = 0;
        for (ExtraService service : this._services) {
            total += service.getCost();
        }
        return total;
    }

    public double shippingTotal(){
        return this._shippingRate.getCost() + this.servicesTotal();
    }

    public int getFirstProductId(){
        return this._orderItems.firstKey();
    }


    public double totalCost(){
        long totalCents = 0;
        for (OrderItem item : this._orderItems.values()) {
            long unitPriceCents = Math.round(item.getPrice() * 100);
            totalCents += unitPriceCents * item.getQuantity();
        }
        double processing = totalCents > 5_000 ? 0 : 5;
        return processing + this.shippingTotal();
        //temos de fazer desta maneira porque o 50,00 pode ser 50,0000001 e considera que é superior a 50 e não aplica a taxa
        //ou seja comparamos os centimos, se forem 5 000 centimos é os 50 euros certos
    }



    private String header(){ //Parte que é igual para o toString() e o toStringDetailed()
        double cost = this.totalCost();
        return this._purchaseId + " - " + Format.additionalServices(this._shippingRate, this._services)
            + " - " + this._deliveryDate + " - " + Format.money(cost);
    }

    @Override
    public String toString(){ //Para as notificações
        String text = header() + " -";
        for (int productId : this._orderItems.keySet()) {
            text += " " + productId;
        }
        return text;
    }

    public String toStringDetailed(){ //Para as compras
        String text = header();
        for (OrderItem item : this._orderItems.values()) {
            text += "\n  " + item;
        }
        return text;
    }
    
}

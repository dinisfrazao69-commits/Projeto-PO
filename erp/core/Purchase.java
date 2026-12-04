package erp.core;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;

public class Purchase implements Serializable {
    private static final long serialVersionUID = 202608261200L;

    private final int _id;
    private final int _date;
    private final Client _client;
    private final Company _company;
    private final List<Order> _orders;

    public Purchase(int id, int date, Client client, Company company, List<Order> orders) {
        this._id = id;
        this._date = date;
        this._client = client;
        this._company = company;
        this._orders = new ArrayList<>(orders);
    }

    int getId() {
        return this._id;
    }

    Client getClient() {
        return this._client;
    }

    Company getCompany() {
        return this._company;
    }

    void sendDeliveryNotifications(int date) {
        for (Order order : _orders) {
            int deliveryDate = order.getDeliveryDate();

            if (deliveryDate == date + 1) {
                _client.receiveNotification("ENTREGA_AMANHA: " + order);
            } else if (deliveryDate == date) {
                _client.receiveNotification("ENTREGUE: " + order);
            }
        }
    }

    double totalCost() {
        double total = 0;
        for (Order order : _orders) {
            total += order.linesTotal() + order.totalCost();
        }
        return total;
    }

    @Override
    public String toString() {
        double itemsTotal = 0;
        double ordersTotal = 0;

        for (Order order : _orders) {
            itemsTotal += order.linesTotal();
            ordersTotal += order.totalCost();
        }

        double total = itemsTotal + ordersTotal;
        return _id + " - " + _client.getEmail() 
            + " - " + _company.getId() + " - " 
            + _date + " - " + Format.money(itemsTotal)
            + " - " + Format.money(ordersTotal) 
            + " - " + Format.money(total);
    }

    public String toStringDetailed() {
        List<Order> sortedOrders = new ArrayList<>(_orders);
        sortedOrders.sort(Comparator.comparingInt(Order::getDeliveryDate).thenComparingInt(Order::getFirstProductId));

        StringBuilder text = new StringBuilder(toString());
        for (Order order : sortedOrders) {
            text.append('\n').append(order.toStringDetailed());
        }
        return text.toString();
    }
}

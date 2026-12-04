package erp.core;

import java.util.ArrayList;
import java.util.List;

public class DeliveryTimeStrategy extends SplitStrategy {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    public DeliveryTimeStrategy(){
        super("PRAZO");
    }

    @Override 
    public List<List<OrderItem>> split(List<OrderItem> orderItems){
        List<List<OrderItem>> orders = new ArrayList<>();
        List<OrderItem> order = new ArrayList<>();
        double media;
        double sum = 0;
        for(OrderItem o: orderItems){
            sum += o.getProduct().getBaseDeliveryTime();
        }
        media = sum/orderItems.size();
        for(OrderItem o: orderItems){
            if (o.getProduct().getBaseDeliveryTime() <= media){
                order.add(o);
            }
            else{   
                List<OrderItem> temp = new ArrayList<>();
                temp.add(o);
                orders.add(temp);
                
            }
        }
        orders.add(order);
        return orders;
    }
}


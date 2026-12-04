package erp.core;


import java.util.List;

public class SingleOrderStrategy extends SplitStrategy{
    
    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    public SingleOrderStrategy(){
        super("UNICA");
    }

    @Override
    public List<List<OrderItem>> split(List<OrderItem> orderItems){
        List<List<OrderItem>> orders = new java.util.ArrayList<>();
        List<OrderItem> order = new java.util.ArrayList<>();
        for (OrderItem o: orderItems){
            order.add(o);
        }
        orders.add(order);
        return orders;
    }

}

package erp.core;

import java.util.Locale;
import java.util.List;

class Format{
    static String money(double value){
        return String.format(Locale.US, "%.2f", value);
    } 


    static String additionalServices(ShippingRate shippingRate, List<ExtraService> services){
        String text = shippingRate.getModality();
        for (int i = services.size() - 1; i >= 0; i--) {
            text += "+" + services.get(i).getName();
        }
        return text;
    }
}
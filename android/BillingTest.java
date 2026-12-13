package co.valinor.cuentas;

import java.util.Arrays;

public class BillingTest {
    public static void main(String[] args){
        Billing bill=new Billing();
        int[] cart=new int[Billing.products.length];
        assert bill.summary(cart).equals("Total $0");
        cart[Arrays.asList(Billing.products).indexOf("Pasadía")]=2;
        int snack=Arrays.asList(Billing.products).indexOf("Gansito");
        cart[snack]=3;
        assert bill.summary(cart).equals("Total $17.200");
        cart[snack]--;
        assert bill.summary(cart).equals("Total $14.800");
        Arrays.fill(cart,1);
        assert bill.summary(cart).equals("Total $77.900");
        bill.prices[snack]=2500;
        assert bill.summary(cart).equals("Total $78.000");
    }
}

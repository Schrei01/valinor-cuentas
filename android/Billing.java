package co.valinor.cuentas;

import java.util.Locale;

final class Billing {
    static final String[] products={"Coca Cola","Monster","Agua","Poker","Gatorade","Hit",
        "Chocorramo","Gansito","Tostacos","Doritos","Choclitos","Detodito","Pasadía"};
    final int[] prices={4000,10000,2000,5000,5000,4000,3000,2400,8500,10000,9000,10000,5000};

    static String money(long pesos){
        return "$"+String.format(Locale.US,"%,d",pesos).replace(',','.');
    }
    String price(int i){
        return prices[i]>0?money(prices[i]):"Sin precio";
    }
    String summary(int[] counts){
        long sum=0;
        boolean missing=false;
        for(int i=0;i<products.length;i++){
            sum+=(long)counts[i]*prices[i];
            if(counts[i]>0 && prices[i]==0) missing=true;
        }
        return missing?"Parcial "+money(sum)+" · Faltan precios":"Total "+money(sum);
    }
}

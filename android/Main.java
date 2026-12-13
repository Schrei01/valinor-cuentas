package co.valinor.cuentas;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.util.*;

public class Main extends Activity {
    static final String[] products=Billing.products;
    final Billing billing=new Billing();
    static final int forest=0xff103c31, gold=0xfff1d290, paper=0xfff7f6ef,
        ink=0xff143a30, muted=0xff536960, mint=0xffdceee4, white=Color.WHITE;
    final LinkedHashMap<String,int[]> accounts=new LinkedHashMap<>();
    String selected;
    LinearLayout root,body;
    TextView summary;
    ScrollView scroll;
    SharedPreferences prefs;
    Typeface icons;

    public void onCreate(Bundle state){
        Startup.begin(this);
        super.onCreate(state);
        root=box(true);
        root.setBackgroundColor(forest);
        root.setFitsSystemWindows(true);
        setContentView(root);
        Startup.log(this,"Vista inicial creada");
        if(android.os.Build.VERSION.SDK_INT>=33)
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(0,this::back);
        startLoading(state);
    }
    void startLoading(Bundle state){
        root.removeAllViews();
        TextView title=label("Valinor · Cuentas",26,gold);
        title.setGravity(Gravity.CENTER);
        title.setPadding(dp(16),dp(60),dp(16),dp(16));
        root.addView(title);
        TextView status=label("Abriendo cuentas…",16,white);
        status.setGravity(Gravity.CENTER);
        root.addView(status);
        new Thread(()->{
            try{
                readAccounts();
                Startup.log(this,"Lectura completada");
            }catch(Exception e){
                Startup.error(this,e);
                android.util.Log.e("Valinor","Error leyendo cuentas",e);
                runOnUiThread(()->{
                    if(isFinishing()||isDestroyed())return;
                    status.setText("No se pudieron leer las cuentas guardadas.");
                    root.addView(button("Reintentar",gold,ink,v->startLoading(state)));
                });
                return;
            }
            try{
                icons=Typeface.createFromAsset(getAssets(),"materialicons-regular.otf");
                Startup.log(this,"Iconos listos");
            }catch(RuntimeException e){
                Startup.error(this,e);
                android.util.Log.w("Valinor","Iconos no disponibles",e);
            }
            runOnUiThread(()->{
                if(isFinishing()||isDestroyed())return;
                if(state!=null && accounts.containsKey(state.getString("mesa"))) selected=state.getString("mesa");
                render();
                root.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener(){
                  public void onGlobalLayout(){
                    root.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    if(isDestroyed()||body.getChildCount()==0)return;
                    android.graphics.Rect area=new android.graphics.Rect();
                    boolean shown=body.getChildAt(0).getGlobalVisibleRect(area);
                    Startup.log(Main.this,"Alto pantalla="+root.getHeight()+" cabecera="+root.getChildAt(0).getHeight()
                        +" zona de cuentas="+scroll.getHeight()+" primer control visible="+shown+" area="+area);
                  }
                });
            });
        },"ValinorLoad").start();
    }
    void readAccounts() throws JSONException {
        prefs=getSharedPreferences("cuentas",MODE_PRIVATE);
        for(int i=0;i<products.length;i++)
            billing.prices[i]=prefs.getInt("precio."+products[i],billing.prices[i]);
        accounts.clear();
        JSONArray data=new JSONArray(prefs.getString("data","[]"));
        for(int i=0;i<data.length();i++){
            JSONObject a=data.getJSONObject(i);
            int[] counts=new int[products.length];
            for(int j=0;j<counts.length;j++) counts[j]=a.optInt(products[j]);
            accounts.put(a.getString("name"),counts);
        }
    }
    protected void onSaveInstanceState(Bundle b){
        b.putString("mesa",selected);
        super.onSaveInstanceState(b);
    }
    void back(){
        if(selected==null) finish();
        else {selected=null; render();}
    }
    public void onBackPressed(){back();}
    void save(){
        JSONArray data=new JSONArray();
        try{
            for(String name:accounts.keySet()){
                JSONObject a=new JSONObject().put("name",name);
                for(int i=0;i<products.length;i++) a.put(products[i],accounts.get(name)[i]);
                data.put(a);
            }
            prefs.edit().putString("data",data.toString()).apply();
        }catch(JSONException e){throw new IllegalStateException(e);}
    }
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    LinearLayout box(boolean vertical){
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(vertical?1:0);
        if(!vertical) l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }
    void round(View v,int color,int radius){
        GradientDrawable g=new GradientDrawable();
        g.setColor(color); g.setCornerRadius(dp(radius)); v.setBackground(g);
    }
    TextView label(String s,int size,int color){
        TextView v=new TextView(this);
        v.setText(s);v.setTextSize(size);v.setTextColor(color);
        v.setPadding(dp(8),dp(6),dp(8),dp(6));
        return v;
    }
    TextView withIcon(TextView view,String glyph,boolean trailing){
        if(icons==null)return view;
        int size=dp(22);
        Bitmap image=Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888);
        Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTypeface(icons);
        paint.setTextSize(size);
        paint.setColor(view.getCurrentTextColor());
        paint.setTextAlign(Paint.Align.CENTER);
        new Canvas(image).drawText(glyph,size/2f,(size-paint.ascent()-paint.descent())/2f,paint);
        android.graphics.drawable.BitmapDrawable icon=new android.graphics.drawable.BitmapDrawable(getResources(),image);
        view.setCompoundDrawablePadding(dp(6));
        view.setCompoundDrawablesRelativeWithIntrinsicBounds(trailing?null:icon,null,trailing?icon:null,null);
        return view;
    }
    TextView button(String s,int bg,int fg,View.OnClickListener click){
        TextView v=label(s,s.length()==1?24:15,fg);
        v.setGravity(Gravity.CENTER);v.setTypeface(Typeface.DEFAULT_BOLD);
        v.setMinHeight(dp(48));v.setMinWidth(dp(48));round(v,bg,14);
        v.setOnClickListener(click);v.setFocusable(true);
        v.setAccessibilityDelegate(new View.AccessibilityDelegate(){
            public void onInitializeAccessibilityNodeInfo(View host,android.view.accessibility.AccessibilityNodeInfo info){
                super.onInitializeAccessibilityNodeInfo(host,info);
                info.setClassName(Button.class.getName());
            }
        });
        return v;
    }
    void expand(LinearLayout row,View v){row.addView(v,new LinearLayout.LayoutParams(0,-2,1));}
    void append(View v){
        LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,-2);
        params.bottomMargin=dp(7); body.addView(v,params);
    }
    long total(int[] counts){long sum=0;for(int n:counts)sum+=n;return sum;}
    String units(long n){return n+(n==1?" unidad":" unidades");}
    String summaryText(){
        return billing.summary(accounts.get(selected));
    }
    void render(){
        root.removeAllViews();
        LinearLayout header=box(true);
        header.setPadding(dp(12),dp(12),dp(12),dp(14));
        LinearLayout bar=box(false);
        if(selected!=null) bar.addView(withIcon(button("Cuentas",forest,gold,v->back()),"\ue092",false));
        bar.addView(new Space(this),new LinearLayout.LayoutParams(0,0,1));
        ImageView logo=new ImageView(this);
        logo.setImageResource(R.drawable.valinor);
        logo.setContentDescription("Valinor Ludoteca");
        logo.setPadding(dp(5),dp(5),dp(5),dp(5));
        round(logo,white,8);
        bar.addView(logo,dp(86),dp(70));
        if(selected==null) bar.addView(new Space(this),new LinearLayout.LayoutParams(0,0,1));
        header.addView(bar);
        LinearLayout title=box(false);
        TextView name=label(selected==null?"Cuentas abiertas":selected,29,white);
        name.setTypeface(Typeface.SERIF);expand(title,name);
        if(selected!=null)title.addView(withIcon(button("Editar",forest,gold,v->edit(true)),"\uf00d",false));
        header.addView(title);root.addView(header);
        scroll=new ScrollView(this);scroll.setBackgroundColor(paper);
        body=box(true);body.setPadding(dp(12),dp(14),dp(12),dp(18));
        scroll.addView(body);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        if(selected==null){
            append(withIcon(button("Nueva cuenta",gold,ink,v->edit(false)),"\ue047",false));
            if(accounts.isEmpty()){
                TextView empty=label("Abre una cuenta por mesa o persona para empezar a anotar consumos.",17,muted);
                empty.setGravity(Gravity.CENTER);empty.setPadding(dp(24),dp(48),dp(24),dp(24));append(empty);
            }
            for(String key:accounts.keySet()){
                LinearLayout card=box(false);round(card,white,16);
                card.setPadding(dp(8),dp(12),dp(8),dp(12));
                LinearLayout desc=box(true);
                TextView t=label(key,20,ink);t.setTypeface(Typeface.DEFAULT_BOLD);desc.addView(t);
                desc.addView(label(billing.summary(accounts.get(key)),17,muted));expand(card,desc);
                TextView arrow=label("\ue15f",26,forest);
                if(icons==null)arrow.setText("›");else arrow.setTypeface(icons);
                arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                card.addView(arrow);
                card.setOnClickListener(v->{selected=key;render();});append(card);
            }
            append(button("Diagnóstico",paper,muted,v->startActivity(new Intent(this,Diagnostics.class))));
        }else{
            int[] counts=accounts.get(selected);
            append(withIcon(button("Agregar producto",gold,ink,this::chooseProduct),"\ue246",true));
            if(total(counts)==0){
                append(label("Elige el primer producto para empezar la cuenta.",16,muted));
            }else{
                summary=label(summaryText(),20,ink);
                summary.setTypeface(Typeface.DEFAULT_BOLD);
                round(summary,mint,12);append(summary);
                for(int i=0;i<products.length;i++) if(counts[i]>0) product(i);
            }
            append(withIcon(button("Eliminar cuenta",paper,0xff973c32,v->deleteAccount()),"\ue1bb",false));
        }
    }
    void chooseProduct(View anchor){
        PopupMenu menu=new PopupMenu(this,anchor);
        int[] counts=accounts.get(selected);
        for(int i=0;i<products.length;i++){
            menu.getMenu().add(0,i+1,i,products[i]+"   ·   "+billing.price(i)).setEnabled(counts[i]<Integer.MAX_VALUE);
        }
        menu.setOnMenuItemClickListener(item->{
            counts[item.getItemId()-1]++;
            save();
            render();
            return true;
        });
        menu.show();
    }
    void setPrice(int i){
        EditText field=new EditText(this);
        field.setInputType(InputType.TYPE_CLASS_NUMBER);
        field.setHint("Precio en pesos");
        field.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(8)});
        if(billing.prices[i]>0)field.setText(Integer.toString(billing.prices[i]));
        field.selectAll();
        LinearLayout wrap=box(true);
        wrap.setPadding(dp(24),dp(12),dp(24),0);
        wrap.addView(field);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(products[i])
            .setMessage("Precio por unidad en pesos colombianos. Se aplicará a todas las cuentas abiertas y futuras.")
            .setView(wrap).setNegativeButton("Cancelar",null).setPositiveButton("Guardar",null).create();
        dialog.show();
        dialog.getButton(-1).setOnClickListener(v->{
            int price;
            try{price=Integer.parseInt(field.getText().toString());}
            catch(NumberFormatException e){price=0;}
            if(price<1){field.setError("Escribe un precio mayor que cero");return;}
            billing.prices[i]=price;
            prefs.edit().putInt("precio."+products[i],price).apply();
            dialog.dismiss();
            render();
        });
    }
    void product(int i){
        int[] counts=accounts.get(selected);
        LinearLayout row=box(false);
        row.setPadding(dp(4),dp(4),dp(4),dp(4));
        LinearLayout detail=box(true);
        detail.addView(label(products[i],16,ink));
        TextView amount=label("",14,muted);
        detail.setOnClickListener(v->setPrice(i));
        detail.addView(amount);
        expand(row,detail);
        TextView value=label("",17,ink);
        value.setMinWidth(dp(40));value.setGravity(Gravity.CENTER);
        TextView minus=button("\ue516",paper,forest,null);
        TextView plus=button("\ue047",forest,white,null);
        if(icons==null){minus.setText("−");plus.setText("+");}
        else {minus.setTypeface(icons);plus.setTypeface(icons);}
        minus.setContentDescription("Quitar "+products[i]);
        plus.setContentDescription("Agregar "+products[i]);
        Runnable update=()->{
            value.setText(Integer.toString(counts[i]));
            amount.setText(billing.prices[i]==0?"Ingresar precio":
                billing.price(i)+" c/u\n"+Billing.money((long)counts[i]*billing.prices[i]));
            detail.setContentDescription(products[i]+", "+amount.getText()+". Editar precio");
            plus.setEnabled(counts[i]<Integer.MAX_VALUE);
            round(row,white,16);
            summary.setText(summaryText());
        };
        minus.setOnClickListener(v->{
            if(counts[i]==0)return;
            counts[i]--;
            save();
            if(counts[i]==0)render();
            else update.run();
        });
        plus.setOnClickListener(v->{if(counts[i]<Integer.MAX_VALUE){counts[i]++;save();update.run();}});
        row.addView(minus);row.addView(value);row.addView(plus);append(row);update.run();
    }
    boolean exists(String name){
        for(String k:accounts.keySet())if(k.equalsIgnoreCase(name))return true;
        return false;
    }
    void edit(boolean rename){
        int n=1;while(exists("Mesa "+n))n++;
        String suggestion=rename?selected:"Mesa "+n;
        EditText field=new EditText(this);
        field.setSingleLine();field.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        field.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(48)});
        field.setText(suggestion);field.selectAll();
        LinearLayout wrap=box(true);
        wrap.setPadding(dp(24),dp(12),dp(24),0);
        wrap.addView(field);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(rename?"Cambiar nombre":"Nueva cuenta")
            .setView(wrap).setNegativeButton("Cancelar",null)
            .setPositiveButton(rename?"Guardar":"Crear",null).create();
        dialog.show();
        dialog.getButton(-1).setOnClickListener(v->{
            String name=field.getText().toString().trim();
            if(name.isEmpty())name=suggestion;
            if(exists(name)&&!(rename&&name.equalsIgnoreCase(selected))){
                field.setError("Ya existe una cuenta con ese nombre");return;
            }
            accounts.put(name,rename?accounts.remove(selected):new int[products.length]);
            selected=name;save();dialog.dismiss();render();
        });
        field.setOnEditorActionListener((v,id,e)->{dialog.getButton(-1).performClick();return true;});
    }
    void deleteAccount(){
        new AlertDialog.Builder(this).setTitle("¿Eliminar "+selected+"?")
            .setMessage("Se borrará la cuenta con "+units(total(accounts.get(selected)))+".")
            .setNegativeButton("Cancelar",null)
            .setPositiveButton("Eliminar",(d,w)->{accounts.remove(selected);selected=null;save();render();}).show();
    }
}

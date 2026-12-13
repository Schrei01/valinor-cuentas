package co.valinor.cuentas;

import android.app.Activity;
import android.content.*;
import android.os.Bundle;
import android.widget.*;
import java.io.*;

public class Diagnostics extends Activity {
    String report;
    public void onCreate(Bundle state){
        super.onCreate(state);
        report=Startup.read(this);
        LinearLayout panel=new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setFitsSystemWindows(true);
        TextView title=new TextView(this);
        title.setText("Diagnóstico de Valinor");
        title.setTextSize(22);
        title.setPadding(24,32,24,24);
        panel.addView(title);
        Button copy=new Button(this);
        copy.setText("Copiar registro");
        copy.setOnClickListener(v->{
            getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("Valinor",report));
            Toast.makeText(this,"Registro copiado",Toast.LENGTH_SHORT).show();
        });
        panel.addView(copy);
        Button save=new Button(this);
        save.setText("Guardar archivo .txt");
        save.setOnClickListener(v->startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT)
            .addCategory(Intent.CATEGORY_OPENABLE).setType("text/plain")
            .putExtra(Intent.EXTRA_TITLE,"Valinor-diagnostico.txt"),1));
        panel.addView(save);
        ScrollView scroll=new ScrollView(this);
        TextView text=new TextView(this);
        text.setTextIsSelectable(true);
        text.setText(report);
        text.setPadding(24,20,24,24);
        scroll.addView(text);
        panel.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(panel);
    }
    protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request!=1||result!=RESULT_OK||data==null||data.getData()==null)return;
        try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){
            if(out==null)throw new IOException();
            out.write(report.getBytes("UTF-8"));
        }catch(IOException|SecurityException e){
            Toast.makeText(this,"No se pudo guardar. Usa Copiar registro.",Toast.LENGTH_LONG).show();
            return;
        }
        Toast.makeText(this,"Registro guardado",Toast.LENGTH_SHORT).show();
    }
}

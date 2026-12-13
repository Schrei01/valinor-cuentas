package co.valinor.cuentas;

import android.content.Context;
import android.os.Build;
import java.io.*;
import java.util.Date;

final class Startup {
    private static boolean installed;
    private static File file(Context c){return new File(c.getFilesDir(),"startup.log");}
    static void begin(Context c){
        Context app=c.getApplicationContext();
        if(!installed){
            installed=true;
            Thread.UncaughtExceptionHandler previous=Thread.getDefaultUncaughtExceptionHandler();
            Thread.setDefaultUncaughtExceptionHandler((thread,e)->{
                try{error(app,e);}finally{if(previous!=null)previous.uncaughtException(thread,e);}
            });
        }
        log(app,"Inicio Valinor 1.5 | "+Build.MODEL+" | Android "+Build.VERSION.RELEASE+" API "+Build.VERSION.SDK_INT);
    }
    static synchronized void log(Context c,String message){
        File f=file(c);
        try(FileWriter w=new FileWriter(f,f.length()<16000)){
            w.write(new Date()+"  "+message+"\n");
        }catch(IOException ignored){}
    }
    static void error(Context c,Throwable e){
        StringBuilder s=new StringBuilder("Error ");
        for(int i=0;i<4 && e!=null;i++,e=e.getCause()){
            s.append(e.getClass().getName()).append('\n');
            int n=0;
            for(StackTraceElement frame:e.getStackTrace()){
                if(n++==8)break;
                s.append(frame).append('\n');
            }
        }
        log(c,s.toString());
    }
    static String read(Context c){
        try(BufferedReader reader=new BufferedReader(new FileReader(file(c)))){
            StringBuilder text=new StringBuilder();
            String line;
            while((line=reader.readLine())!=null)text.append(line).append('\n');
            if(text.length()>0)return text.toString();
        }catch(IOException ignored){}
        return "Valinor 1.5 · Sin registro de arranque. Android "+Build.VERSION.RELEASE+" · "+Build.MODEL;
    }
}

package co.valinor.cuentas;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import android.view.*;
import android.widget.*;
import android.os.Looper;
@RunWith(RobolectricTestRunner.class)
@Config(sdk=35,packageName="co.valinor.cuentas")
public class StartTest {
 @Test public void launch() throws Exception {
   Main m=Robolectric.buildActivity(Main.class).setup().get();
   for(int n=0;n<100 && m.body==null;n++){Thread.sleep(25); Shadows.shadowOf(Looper.getMainLooper()).idle();}
   Assert.assertNotNull(m.body);
   TextView button=(TextView)m.body.getChildAt(0);
   visible(m,button);
   Diagnostics d=Robolectric.buildActivity(Diagnostics.class).setup().get();
   System.out.println("LAYOUT "+d.report);
   Assert.assertTrue(d.report.contains("primer control visible=true"));
   Assert.assertEquals("Nueva cuenta",button.getText().toString());
   Assert.assertNotNull(m.icons);
   button.performClick();
   android.app.AlertDialog dialog=org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();
   dialog.getButton(-1).performClick();
   Assert.assertEquals("Mesa 1",m.selected);
   Assert.assertEquals("Agregar producto",((TextView)m.body.getChildAt(0)).getText().toString());
   visible(m,(TextView)m.body.getChildAt(0));
 }
 void visible(Main m,TextView button){
   Shadows.shadowOf(Looper.getMainLooper()).idle();
   android.graphics.Rect r=new android.graphics.Rect();
   boolean shown=button.getGlobalVisibleRect(r);
   System.out.println("LAYOUT "+button.getText()+" root="+m.root.getHeight()+" header="+m.root.getChildAt(0).getHeight()+" scroll="+m.scroll.getHeight()+" rect="+r);
   Assert.assertTrue("Button clipped",shown && r.height()>0 && m.scroll.getHeight()>=button.getHeight());
 }
}

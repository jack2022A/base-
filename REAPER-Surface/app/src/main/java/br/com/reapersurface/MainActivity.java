package br.com.reapersurface;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.SharedPreferences;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.net.*;
import java.io.*;
import java.util.concurrent.*;

public class MainActivity extends Activity {
  private final int bg=0xff09111e, panel=0xff121e30, text=0xffeaf1fb, muted=0xff91a4be, blue=0xff287fce, green=0xff45c49a;
  private LinearLayout root, content;
  private TextView connection;
  private EditText address, token;
  private String base="", secret="", page="connect";
  private JSONObject snapshot=new JSONObject();
  private final ExecutorService io=Executors.newSingleThreadExecutor();
  private final android.os.Handler handler=new android.os.Handler();
  private final Runnable polling=new Runnable(){ public void run(){ if(!base.isEmpty()) refresh(); handler.postDelayed(this,1500); }};

  private int dp(float n){ return (int)(n*getResources().getDisplayMetrics().density); }
  private GradientDrawable rounded(int color){ GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(12)); return d; }
  private TextView text(String value,int size,int color,boolean bold){
    TextView v=new TextView(this); v.setText(value); v.setTextSize(size); v.setTextColor(color);
    if(bold)v.setTypeface(Typeface.DEFAULT,Typeface.BOLD); return v;
  }
  private LinearLayout column(){ LinearLayout l=new LinearLayout(this); l.setOrientation(1); return l; }
  private LinearLayout row(){ LinearLayout l=new LinearLayout(this); l.setOrientation(0); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
  private void card(View v){ LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.bottomMargin=dp(12); content.addView(v,p); }
  private TextView button(String label,Runnable action){
    TextView b=text(label,13,Color.WHITE,true); b.setGravity(Gravity.CENTER); b.setPadding(dp(14),dp(13),dp(14),dp(13)); b.setBackground(rounded(blue)); b.setOnClickListener(v->action.run()); return b;
  }

  @Override public void onCreate(Bundle state){
    super.onCreate(state); getWindow().setStatusBarColor(bg); getWindow().setNavigationBarColor(bg);
    SharedPreferences p=getPreferences(0); base=p.getString("url",""); secret=p.getString("token","");
    shell(); showConnect(); handler.post(polling);
  }
  private void shell(){
    root=column(); root.setBackgroundColor(bg);
    LinearLayout header=row(); header.setPadding(dp(16),dp(15),dp(16),dp(15)); header.setBackgroundColor(0xff0e1929);
    LinearLayout brand=column(); brand.addView(text("REAPER SURFACE",18,text,true)); brand.addView(text("ANDROID CONTROL • MVP",10,muted,true));
    header.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
    connection=text("● OFFLINE",11,0xffffb5b5,true); header.addView(connection); root.addView(header);
    ScrollView scroll=new ScrollView(this); content=column(); content.setPadding(dp(14),dp(16),dp(14),dp(12)); scroll.addView(content);
    root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
    LinearLayout nav=row(); nav.setBackgroundColor(0xff0e1929);
    nav.addView(navButton("MIXER",()->showMixer()),new LinearLayout.LayoutParams(0,-2,1));
    nav.addView(navButton("PLUGINS",()->showPlugins()),new LinearLayout.LayoutParams(0,-2,1));
    nav.addView(navButton("CONEXÃO",()->showConnect()),new LinearLayout.LayoutParams(0,-2,1));
    root.addView(nav); setContentView(root);
  }
  private TextView navButton(String s,Runnable r){ TextView b=text(s,11,muted,true); b.setGravity(Gravity.CENTER); b.setPadding(0,dp(15),0,dp(15)); b.setOnClickListener(v->r.run()); return b; }
  private void heading(String h,String sub){ content.addView(text(h,22,text,true)); TextView t=text(sub,12,muted,false); t.setPadding(0,dp(5),0,dp(14)); content.addView(t); }
  private void showConnect(){
    page="connect"; content.removeAllViews(); heading("Conectar ao REAPER","Computador e tablet precisam estar na mesma rede Wi-Fi.");
    LinearLayout c=column(); c.setPadding(dp(15),dp(15),dp(15),dp(15)); c.setBackground(rounded(panel));
    c.addView(text("ENDEREÇO DO BRIDGE",10,muted,true));
    address=new EditText(this); address.setSingleLine(true); address.setTextColor(text); address.setHintTextColor(muted); address.setHint("http://192.168.1.20:8765"); address.setText(base); c.addView(address);
    c.addView(text("TOKEN DE ACESSO",10,muted,true));
    token=new EditText(this); token.setSingleLine(true); token.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD); token.setTextColor(text); token.setHint("Token configurado no Bridge"); token.setText(secret); c.addView(token);
    TextView go=button("CONECTAR",()->connect()); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.topMargin=dp(10); c.addView(go,p); card(c);
    LinearLayout help=column(); help.setPadding(dp(15),dp(15),dp(15),dp(15)); help.setBackground(rounded(0xff0d1828));
    help.addView(text("COMO ENCONTRAR O IP",13,text,true));
    help.addView(text("No Windows, execute ipconfig e procure o IPv4 do adaptador conectado à mesma rede do tablet.",12,muted,false));
    help.addView(text("\nETAPA 1 • Conexão, transporte e leitura inicial das faixas.",12,green,true)); card(help);
  }
  private void connect(){
    String s=address.getText().toString().trim();
    String enteredToken=token.getText().toString().trim();
    if(s.isEmpty()){Toast.makeText(this,"Informe o endereço do Bridge.",Toast.LENGTH_SHORT).show();return;}
    if(enteredToken.isEmpty()){Toast.makeText(this,"Informe o token definido no Bridge.",Toast.LENGTH_SHORT).show();return;}
    if(!s.startsWith("http://")&&!s.startsWith("https://"))s="http://"+s;
    while(s.endsWith("/"))s=s.substring(0,s.length()-1);
    base=s; secret=enteredToken;
    getPreferences(0).edit().putString("url",base).putString("token",secret).apply(); refresh();
  }
  private JSONObject call(String endpoint,JSONObject body)throws Exception{
    HttpURLConnection c=(HttpURLConnection)new URL(base+endpoint).openConnection(); c.setConnectTimeout(2500); c.setReadTimeout(2500);
    c.setRequestProperty("X-Surface-Token",secret);
    if(body!=null){c.setRequestMethod("POST");c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json");c.getOutputStream().write(body.toString().getBytes("UTF-8"));}
    InputStream in=c.getResponseCode()<400?c.getInputStream():c.getErrorStream(); ByteArrayOutputStream out=new ByteArrayOutputStream(); byte[] buf=new byte[1024]; int n;
    while((n=in.read(buf))>0)out.write(buf,0,n); c.disconnect(); return new JSONObject(out.toString("UTF-8"));
  }
  private void refresh(){
    if(base.isEmpty())return;
    io.execute(()->{try{JSONObject d=call("/api/status",null);runOnUiThread(()->{
      snapshot=d; boolean ok=d.optBoolean("connected",false); connection.setText(ok?"● REAPER ONLINE":"● AGUARDANDO REASCRIPT"); connection.setTextColor(ok?green:Color.YELLOW);
      if(page.equals("mixer"))showMixer(); if(page.equals("plugins"))showPlugins();
    });}catch(Exception e){runOnUiThread(()->{connection.setText("● SEM CONEXÃO");connection.setTextColor(0xffffb5b5);});}});
  }
  private void command(String type,int track,double value){
    if(base.isEmpty())return; io.execute(()->{try{JSONObject j=new JSONObject();j.put("type",type);if(track>=0)j.put("track",track);if(type.equals("track_volume"))j.put("value",value);call("/api/command",j);}catch(Exception ignored){}});
  }
  private void showMixer(){
    page="mixer"; content.removeAllViews(); heading("Mixer","Transporte e controle inicial das faixas.");
    LinearLayout transport=row(); String[] types={"play","pause","stop"}; String[] names={"▶ PLAY","Ⅱ PAUSE","■ STOP"};
    for(int i=0;i<3;i++){final String cmd=types[i];TextView b=button(names[i],()->command(cmd,-1,0));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(dp(3),0,dp(3),dp(10));transport.addView(b,p);} content.addView(transport);
    JSONArray tracks=snapshot.optJSONArray("tracks");
    if(tracks==null||tracks.length()==0){content.addView(text("Nenhuma faixa recebida. Execute o ReaScript no REAPER e atualize a conexão.",13,muted,false));return;}
    for(int i=0;i<tracks.length();i++){
      JSONObject t=tracks.optJSONObject(i); final int index=i; LinearLayout c=column(); c.setPadding(dp(13),dp(12),dp(13),dp(12));c.setBackground(rounded(panel));
      c.addView(text(t.optString("name","Track "+(i+1)),15,text,true));
      SeekBar f=new SeekBar(this); f.setMax(2000); f.setProgress((int)(Math.max(0,Math.min(2,t.optDouble("volume",1)))*1000)); c.addView(f);
      TextView db=text("Volume: "+String.format(java.util.Locale.US,"%.1f dB",20*Math.log10(Math.max(.0001,t.optDouble("volume",1)))),11,muted,false);c.addView(db);
      f.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int p,boolean user){db.setText("Volume: "+String.format(java.util.Locale.US,"%.1f dB",20*Math.log10(Math.max(.0001,p/1000.0))));}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){command("track_volume",index,b.getProgress()/1000.0);}});
      LinearLayout toggles=row(); TextView mute=button("MUTE",()->command("track_mute",index,0));TextView solo=button("SOLO",()->command("track_solo",index,0));
      LinearLayout.LayoutParams q=new LinearLayout.LayoutParams(0,-2,1);q.setMargins(dp(3),dp(5),dp(3),0);toggles.addView(mute,q);toggles.addView(solo,q);c.addView(toggles);card(c);
    }
  }
  private void showPlugins(){
    page="plugins"; content.removeAllViews(); heading("Plugins","FX identificados nas faixas do projeto.");
    JSONArray tracks=snapshot.optJSONArray("tracks"); int total=0;
    if(tracks!=null)for(int i=0;i<tracks.length();i++){JSONObject t=tracks.optJSONObject(i);JSONArray fx=t.optJSONArray("fx");if(fx!=null)for(int j=0;j<fx.length();j++){JSONObject f=fx.optJSONObject(j);LinearLayout c=column();c.setPadding(dp(12),dp(11),dp(12),dp(11));c.setBackground(rounded(panel));c.addView(text(t.optString("name")+" · "+f.optString("name"),13,text,true));c.addView(text(f.optInt("params")+" parâmetros",11,muted,false));card(c);total++;}}
    if(total==0)content.addView(text("Nenhum FX encontrado. Abra um projeto com plugins e atualize.",13,muted,false));
  }
  @Override public void onDestroy(){handler.removeCallbacks(polling);io.shutdownNow();super.onDestroy();}
}

package com.bobandron.scanner;

import android.app.Activity;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;

public class MainActivity extends Activity {
  final ExecutorService pool=Executors.newFixedThreadPool(10);
  final LinkedHashSet<String> hosts=new LinkedHashSet<>();
  final List<String[]> results=Collections.synchronizedList(new ArrayList<>());
  LinearLayout root, rows; TextView status,count,network; EditText input; Button scan;
  int done=0; static final int IMPORT=1, EXPORT=2;
  public void onCreate(Bundle b){super.onCreate(b); Collections.addAll(hosts,"google.com","youtube.com","github.com","cloudflare.com","microsoft.com","apple.com","wikipedia.org","telegram.org","whatsapp.com","openai.com","chatgpt.com","claude.ai","discord.com","reddit.com","mozilla.org","amazon.com"); build(); updateNet(); render();}
  TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setPadding(8,8,8,8);return t;}
  Button btn(String s){Button b=new Button(this);b.setText(s);b.setAllCaps(false);return b;}
  void build(){ScrollView sc=new ScrollView(this);root=new LinearLayout(this);root.setPadding(24,16,24,24);root.setOrientation(1);sc.addView(root);setContentView(sc);
    root.addView(label("BOBANDRON Network Scanner",23));root.addView(label("DNS · IPv4/IPv6 · TCP/443 · HTTPS · TLS",14));
    network=label("Сеть: …",14);root.addView(network);status=label("Готов к проверке",16);root.addView(status);
    count=label("Сайтов: "+hosts.size(),14);root.addView(count);input=new EditText(this);input.setSingleLine();input.setHint("Добавить домен");root.addView(input);
    LinearLayout a=new LinearLayout(this);Button add=btn("Добавить");add.setOnClickListener(v->{String h=norm(input.getText().toString());if(!h.isEmpty()){hosts.add(h);input.setText("");count.setText("Сайтов: "+hosts.size());render();}});a.addView(add,new LinearLayout.LayoutParams(0,-2,1));
    scan=btn("Начать проверку");scan.setOnClickListener(v->startScan());a.addView(scan,new LinearLayout.LayoutParams(0,-2,1));root.addView(a);
    LinearLayout f=new LinearLayout(this);Button imp=btn("Импорт списка");imp.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("text/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,IMPORT);});f.addView(imp,new LinearLayout.LayoutParams(0,-2,1));
    Button exp=btn("Экспорт CSV");exp.setOnClickListener(v->export());f.addView(exp,new LinearLayout.LayoutParams(0,-2,1));root.addView(f);
    root.addView(label("РЕЗУЛЬТАТЫ ПРОВЕРКИ",14));rows=new LinearLayout(this);rows.setOrientation(1);root.addView(rows);}
  String norm(String s){s=s.trim().toLowerCase(Locale.ROOT).replaceFirst("^https?://","");int i=s.indexOf('/');if(i>=0)s=s.substring(0,i);if(s.startsWith("www."))s=s.substring(4);return s.matches("[a-z0-9][a-z0-9.-]{0,251}[a-z0-9]|[a-z0-9]")?s:"";}
  void updateNet(){try{ConnectivityManager cm=(ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);NetworkCapabilities c=cm.getNetworkCapabilities(cm.getActiveNetwork());network.setText(c==null?"Сеть неизвестна":"Сеть: "+(c.hasTransport(1)?"Wi-Fi":c.hasTransport(0)?"мобильная":"другая")+(c.hasTransport(4)?" · VPN":""));}catch(Exception e){network.setText("Сеть неизвестна");}}
  void render(){rows.removeAllViews();for(String h:hosts)rows.addView(label(h,14));}
  void startScan(){scan.setEnabled(false);rows.removeAllViews();results.clear();done=0;List<String> list=new ArrayList<>(hosts);status.setText("Проверка…");count.setText("Готово: 0 / "+list.size());for(String h:list)pool.execute(()->{String[] r=check(h);results.add(r);int n=++done;runOnUiThread(()->{rows.addView(label(r[0]+"\nDNS: "+r[1]+"\nIP: "+r[2]+"\nTCP 443: "+r[3]+" · HTTPS/TLS: "+r[4],13));count.setText("Готово: "+n+" / "+list.size());if(n==list.size()){status.setText("Проверка завершена");scan.setEnabled(true);updateNet();}});});}
  String[] check(String h){String dns="FAIL",ip="—",tcp="—",https="—";try{InetAddress[] a=InetAddress.getAllByName(h);dns="OK ("+a.length+")";StringJoiner j=new StringJoiner(", ");for(InetAddress x:a)j.add(x.getHostAddress());ip=j.toString();}catch(Exception e){return new String[]{h,dns,ip,tcp,https};}
    try(Socket s=new Socket()){s.connect(new InetSocketAddress(h,443),3500);tcp="OPEN";}catch(Exception e){tcp="TIMEOUT";}
    HttpURLConnection c=null;try{c=(HttpURLConnection)new URL("https://"+h+"/").openConnection();c.setRequestMethod("HEAD");c.setConnectTimeout(4500);c.setReadTimeout(4500);https="HTTP "+c.getResponseCode()+" / TLS OK";}catch(Exception e){https="FAIL: "+e.getClass().getSimpleName();}finally{if(c!=null)c.disconnect();}
    return new String[]{h,dns,ip,tcp,https};}
  void export(){if(results.isEmpty()){Toast.makeText(this,"Сначала запусти проверку",0).show();return;}Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.setType("text/csv");i.putExtra(Intent.EXTRA_TITLE,"bobandron-scan.csv");startActivityForResult(i,EXPORT);}
  protected void onActivityResult(int q,int r,Intent d){super.onActivityResult(q,r,d);if(r!=RESULT_OK||d==null)return;try{if(q==IMPORT){BufferedReader br=new BufferedReader(new InputStreamReader(getContentResolver().openInputStream(d.getData()),StandardCharsets.UTF_8));String s;int n=0;while((s=br.readLine())!=null&&n<10000){String h=norm(s.split(",",-1)[0].replace("\"",""));if(!h.isEmpty()&&!h.equals("domain")&&!h.equals("host")){hosts.add(h);n++;}}br.close();count.setText("Сайтов: "+hosts.size());render();Toast.makeText(this,"Список загружен",0).show();}else if(q==EXPORT){OutputStream o=getContentResolver().openOutputStream(d.getData());o.write("domain,dns,ip,tcp443,https_tls\n".getBytes(StandardCharsets.UTF_8));synchronized(results){for(String[] x:results)o.write((String.join(",",x)+"\n").getBytes(StandardCharsets.UTF_8));}o.close();Toast.makeText(this,"CSV сохранён",0).show();}}catch(Exception e){Toast.makeText(this,"Ошибка файла",1).show();}}
  public void onDestroy(){super.onDestroy();pool.shutdownNow();}
}
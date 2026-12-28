package com.onepunchman.challenge;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    static final String PREF="opm110", LOG="log";
    static final int RED=Color.rgb(255,59,48), BG=Color.rgb(16,17,20), PANEL=Color.rgb(29,31,37), WHITE=Color.WHITE, MUTED=Color.rgb(165,169,180);
    LinearLayout root, body;
    EditText push, sit, squat, steps, weight;
    TextView summary;
    int reminderHour=19, reminderMinute=0;
    String today(){ return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()); }
    JSONObject all(){
        try { return new JSONObject(getSharedPreferences(PREF,0).getString(LOG,"{}")); }
        catch(Exception e){ return new JSONObject(); }
    }
    void saveAll(JSONObject o){ getSharedPreferences(PREF,0).edit().putString(LOG,o.toString()).apply(); }
    JSONObject day(String date){
        JSONObject o=all().optJSONObject(date); return o==null?new JSONObject():o;
    }
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG);
        if(Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},10);
        getSharedPreferences(PREF,0).edit().putInt("hour",getSharedPreferences(PREF,0).getInt("hour",19)).apply();
        reminderHour=getSharedPreferences(PREF,0).getInt("hour",19); reminderMinute=getSharedPreferences(PREF,0).getInt("minute",0);
        scheduleNext(this); showHome();
    }
    static void scheduleNext(Context c){
        android.content.SharedPreferences p=c.getSharedPreferences(PREF,0);
        Calendar cal=Calendar.getInstance(); cal.set(Calendar.HOUR_OF_DAY,p.getInt("hour",19)); cal.set(Calendar.MINUTE,p.getInt("minute",0)); cal.set(Calendar.SECOND,0); cal.set(Calendar.MILLISECOND,0);
        if(cal.getTimeInMillis()<=System.currentTimeMillis()) cal.add(Calendar.DAY_OF_YEAR,1);
        Intent i=new Intent(c,ReminderReceiver.class);
        PendingIntent pi=PendingIntent.getBroadcast(c,110,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        AlarmManager am=(AlarmManager)c.getSystemService(ALARM_SERVICE);
        if(Build.VERSION.SDK_INT>=31 && !am.canScheduleExactAlarms()){ am.set(AlarmManager.RTC_WAKEUP,cal.getTimeInMillis(),pi); }
        else if(Build.VERSION.SDK_INT>=23) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,cal.getTimeInMillis(),pi);
        else am.set(AlarmManager.RTC_WAKEUP,cal.getTimeInMillis(),pi);
    }
    TextView text(String s,int size,int color,boolean bold){
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD); t.setPadding(0,5,0,5); return t;
    }
    LinearLayout column(){ LinearLayout l=new LinearLayout(this); l.setOrientation(1); return l; }
    void init(String title){
        root=column(); root.setBackgroundColor(BG);
        LinearLayout header=column(); header.setPadding(20,18,20,12);
        header.addView(text("ONE PUNCH MAN",22,WHITE,true));
        header.addView(text("110 DANA • DO 17. APRILA 2027.",12,RED,true));
        root.addView(header);
        ScrollView sc=new ScrollView(this); body=column(); body.setPadding(18,8,18,24); sc.addView(body); root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav=new LinearLayout(this); nav.setBackgroundColor(PANEL);
        addNav(nav,"Pregled",()->showHome()); addNav(nav,"Unos",()->showEntry()); addNav(nav,"Istorija",()->showHistory());
        root.addView(nav); setContentView(root);
    }
    void addNav(LinearLayout nav,String label,Runnable r){
        Button b=new Button(this); b.setText(label); b.setTextColor(WHITE); b.setTextSize(12); b.setAllCaps(false); b.setBackgroundColor(PANEL);
        nav.addView(b,new LinearLayout.LayoutParams(0,55,1)); b.setOnClickListener(v->r.run());
    }
    void card(String title,String value){
        LinearLayout c=column(); c.setPadding(16,12,16,12); c.setBackgroundColor(PANEL);
        TextView t=text(title,12,MUTED,true); c.addView(t); c.addView(text(value,23,WHITE,true));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,0,0,10); body.addView(c,p);
    }
    int dayNumber(){
        try{
            SimpleDateFormat f=new SimpleDateFormat("yyyy-MM-dd",Locale.US);
            Date start=f.parse("2026-12-29"), end=f.parse("2027-04-17"), now=f.parse(today());
            if(now.before(start)) return 0; if(now.after(end)) return 110;
            return (int)((now.getTime()-start.getTime())/86400000L)+1;
        }catch(Exception e){return 0;}
    }
    int sum(JSONObject o,String key){
        int total=0; Iterator<String> it=o.keys();
        while(it.hasNext()){ JSONObject d=o.optJSONObject(it.next()); if(d!=null)total+=d.optInt(key,0); } return total;
    }
    int countDays(JSONObject o){
        int n=0; Iterator<String> it=o.keys(); while(it.hasNext()){JSONObject d=o.optJSONObject(it.next()); if(d!=null && (d.optInt("push")+d.optInt("sit")+d.optInt("squat")+d.optInt("steps"))>0)n++;} return n;
    }
    void showHome(){
        init("Pregled"); JSONObject o=all(); int dn=dayNumber();
        card("DAN IZAZOVA",dn==0?"Počinje 29. decembra":dn+" / 110");
        card("NAPREDAK",Math.min(100,dn*100/110)+"% završeno");
        JSONObject d=day(today());
        card("DANAŠNJI REZULTAT",d.optInt("push")+" sklekova • "+d.optInt("sit")+" trbušnjaka • "+d.optInt("squat")+" čučnjeva");
        card("UKUPNO OD POČETKA",sum(o,"push")+" sklekova\n"+sum(o,"sit")+" trbušnjaka\n"+sum(o,"squat")+" čučnjeva\n"+String.format(Locale.getDefault(),"%,d",sum(o,"steps"))+" koraka");
        card("DANI SA ZABILJEŽENOM AKTIVNOŠĆU",countDays(o)+" / 110");
        String latestWeight="Nije unijeta";
        ArrayList<String> weightDates=new ArrayList<>();
        Iterator<String> wi=o.keys(); while(wi.hasNext())weightDates.add(wi.next());
        Collections.sort(weightDates,Collections.reverseOrder());
        for(String wd:weightDates){ JSONObject we=o.optJSONObject(wd); if(we!=null && we.has("weight")){ latestWeight=we.optDouble("weight")+" kg"; break; } }
        card("POSLJEDNJA ZABILJEŽENA TEŽINA",latestWeight);
        card("DO CILJA",Math.max(0,110-dn)+" dana");
        Button b=button("UNESI DANAŠNJI TRENING"); body.addView(b); b.setOnClickListener(v->showEntry());
        Button rem=button("PODEŠAVANJE PODSJETNIKA • "+String.format("%02d:%02d",reminderHour,reminderMinute)); body.addView(rem);
        rem.setOnClickListener(v->new TimePickerDialog(this,(view,h,m)->{
            reminderHour=h; reminderMinute=m;
            getSharedPreferences(PREF,0).edit().putInt("hour",h).putInt("minute",m).apply();
            scheduleNext(this); showHome();
        },reminderHour,reminderMinute,true).show());
    }
    Button button(String s){ Button b=new Button(this); b.setText(s); b.setTextColor(WHITE); b.setAllCaps(false); b.setTextSize(14); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(RED)); return b; }
    EditText field(String label,int value){
        body.addView(text(label,13,MUTED,true));
        EditText e=new EditText(this); e.setSingleLine(true); e.setInputType(2); e.setText(value>0?String.valueOf(value):""); e.setHint("0"); e.setTextColor(WHITE); e.setHintTextColor(MUTED); e.setPadding(12,4,12,4); e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(RED));
        body.addView(e); return e;
    }
    int val(EditText e){ try{return Math.max(0,Integer.parseInt(e.getText().toString().trim()));}catch(Exception ex){return 0;} }
    void showEntry(){
        init("Unos"); body.addView(text("DANAŠNJI TRENING",19,WHITE,true));
        body.addView(text("Unesi stvaran broj ponavljanja ili koraka. Ne moraš dostići cilj da bi sačuvao napredak.",13,MUTED,false));
        JSONObject d=day(today());
        push=field("SKLEKOVI • cilj 100",d.optInt("push"));
        sit=field("TRBUŠNJACI • cilj 100",d.optInt("sit"));
        squat=field("ČUČNJEVI • cilj 100",d.optInt("squat"));
        steps=field("KORACI • cilj 8.000",d.optInt("steps"));
        weight=field("TEŽINA (kg) • npr. 102.4",0);
        if(d.has("weight"))weight.setText(String.valueOf(d.optDouble("weight")));
        Button save=button("SAČUVAJ DANAŠNJI REZULTAT"); body.addView(save);
        save.setOnClickListener(v->{
            JSONObject all=all(), entry=new JSONObject();
            try{
                entry.put("push",val(push)); entry.put("sit",val(sit)); entry.put("squat",val(squat)); entry.put("steps",val(steps));
                String w=weight.getText().toString().trim().replace(',','.');
                if(!w.isEmpty())entry.put("weight",Double.parseDouble(w));
                all.put(today(),entry); saveAll(all);
                ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(save.getWindowToken(),0);
                Toast.makeText(this,"Rezultat je sačuvan.",Toast.LENGTH_SHORT).show(); showHome();
            }catch(Exception ex){Toast.makeText(this,"Provjeri unos težine.",Toast.LENGTH_SHORT).show();}
        });
        body.addView(text("Savjet: povećavaj opterećenje postepeno i prekini ako osjetiš bol. Odmor je dio napretka.",12,MUTED,false));
    }
    void showHistory(){
        init("Istorija"); JSONObject o=all(); ArrayList<String> dates=new ArrayList<>();
        Iterator<String> it=o.keys(); while(it.hasNext())dates.add(it.next()); Collections.sort(dates,Collections.reverseOrder());
        body.addView(text("ZABILJEŽENI DANI",18,WHITE,true));
        if(dates.isEmpty())body.addView(text("Još nema unosa. Prvi trening možeš dodati u kartici Unos.",14,MUTED,false));
        for(String date:dates){
            JSONObject d=o.optJSONObject(date); if(d==null)continue;
            String line=date+"\n"+d.optInt("push")+" sklekova  •  "+d.optInt("sit")+" trbušnjaka  •  "+d.optInt("squat")+" čučnjeva\n"+String.format(Locale.getDefault(),"%,d",d.optInt("steps"))+" koraka"+(d.has("weight")?"  •  "+d.optDouble("weight")+" kg":"");
            LinearLayout c=column(); c.setPadding(14,10,14,10); c.setBackgroundColor(PANEL); c.addView(text(line,14,WHITE,false));
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,0,0,8); body.addView(c,p);
        }
    }
}

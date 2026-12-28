package com.onepunchman.challenge;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import android.text.InputType;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    static final String PREF="opm110", LOG="log";
    static final int RED=Color.rgb(255,59,48);
    static final int BG=Color.rgb(13,14,18);
    static final int PANEL=Color.rgb(26,28,34);
    static final int WHITE=Color.WHITE;
    static final int MUTED=Color.rgb(151,155,168);

    LinearLayout root, body;
    EditText push,sit,squat,steps,weight;
    int reminderHour=19, reminderMinute=0;

    int dp(float v){ return (int)(v*getResources().getDisplayMetrics().density+0.5f); }

    String today(){
        return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());
    }

    JSONObject all(){
        try{return new JSONObject(getSharedPreferences(PREF,0).getString(LOG,"{}"));}
        catch(Exception e){return new JSONObject();}
    }

    void saveAll(JSONObject o){
        getSharedPreferences(PREF,0).edit().putString(LOG,o.toString()).apply();
    }

    JSONObject day(String date){
        JSONObject o=all().optJSONObject(date);
        return o==null?new JSONObject():o;
    }

    @Override public void onCreate(Bundle b){
        super.onCreate(b);

        // Statusna traka ostaje iznad sadržaja, bez preklapanja teksta.
        getWindow().clearFlags(
            android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN |
            android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS |
            android.view.WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        );
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(0);

        if(Build.VERSION.SDK_INT>=33 &&
           checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0){
            requestPermissions(
                new String[]{"android.permission.POST_NOTIFICATIONS"},10
            );
        }

        reminderHour=getSharedPreferences(PREF,0).getInt("hour",19);
        reminderMinute=getSharedPreferences(PREF,0).getInt("minute",0);
        scheduleNext(this);
        showHome();
    }

    static void scheduleNext(Context c){
        android.content.SharedPreferences p=c.getSharedPreferences(PREF,0);
        Calendar cal=Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY,p.getInt("hour",19));
        cal.set(Calendar.MINUTE,p.getInt("minute",0));
        cal.set(Calendar.SECOND,0);
        cal.set(Calendar.MILLISECOND,0);
        if(cal.getTimeInMillis()<=System.currentTimeMillis())
            cal.add(Calendar.DAY_OF_YEAR,1);

        Intent i=new Intent(c,ReminderReceiver.class);
        PendingIntent pi=PendingIntent.getBroadcast(
            c,110,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE
        );
        AlarmManager am=(AlarmManager)c.getSystemService(ALARM_SERVICE);

        if(Build.VERSION.SDK_INT>=31 && !am.canScheduleExactAlarms())
            am.set(AlarmManager.RTC_WAKEUP,cal.getTimeInMillis(),pi);
        else if(Build.VERSION.SDK_INT>=23)
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,cal.getTimeInMillis(),pi);
        else
            am.set(AlarmManager.RTC_WAKEUP,cal.getTimeInMillis(),pi);
    }

    GradientDrawable shape(int color,int radius,int stroke){
        GradientDrawable d=new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        if(stroke!=0)d.setStroke(dp(1),stroke);
        return d;
    }

    TextView text(String s,int size,int color,boolean bold){
        TextView t=new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        t.setIncludeFontPadding(true);
        return t;
    }

    LinearLayout column(){
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    LinearLayout row(){
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    void space(LinearLayout parent,int height){
        View v=new View(this);
        parent.addView(v,new LinearLayout.LayoutParams(1,dp(height)));
    }

    void init(String title){
        root=column();
        root.setBackgroundColor(BG);
        root.setFitsSystemWindows(true);

        LinearLayout header=column();
        header.setPadding(dp(20),dp(12),dp(20),dp(12));

        LinearLayout brand=row();
        TextView logo=text("OPM",22,RED,true);
        brand.addView(logo);
        TextView name=text("  ONE PUNCH MAN",17,WHITE,true);
        brand.addView(name);
        header.addView(brand);

        TextView sub=text("110-DNEVNI IZAZOV  •  29.12.2026 – 17.04.2027",10,MUTED,true);
        sub.setPadding(0,dp(5),0,0);
        header.addView(sub);
        root.addView(header);

        ScrollView sc=new ScrollView(this);
        sc.setFillViewport(false);
        body=column();
        body.setPadding(dp(18),dp(8),dp(18),dp(24));
        sc.addView(body);
        root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));

        LinearLayout nav=row();
        nav.setPadding(dp(8),dp(5),dp(8),dp(5));
        nav.setBackgroundColor(PANEL);
        addNav(nav,"⌂","Pregled",()->showHome());
        addNav(nav,"＋","Unos",()->showEntry());
        addNav(nav,"▤","Istorija",()->showHistory());
        root.addView(nav,new LinearLayout.LayoutParams(-1,dp(62)));

        setContentView(root);
    }

    void addNav(LinearLayout nav,String symbol,String label,Runnable action){
        LinearLayout item=column();
        item.setGravity(Gravity.CENTER);
        TextView icon=text(symbol,21,RED,true);
        icon.setGravity(Gravity.CENTER);
        TextView caption=text(label,10,MUTED,true);
        caption.setGravity(Gravity.CENTER);
        item.addView(icon);
        item.addView(caption);
        nav.addView(item,new LinearLayout.LayoutParams(0,-1,1));
        item.setOnClickListener(v->action.run());
    }

    int dayNumber(){
        try{
            SimpleDateFormat f=new SimpleDateFormat("yyyy-MM-dd",Locale.US);
            Date start=f.parse("2026-12-29");
            Date end=f.parse("2027-04-17");
            Date now=f.parse(today());
            if(now.before(start))return 0;
            if(now.after(end))return 110;
            return (int)((now.getTime()-start.getTime())/86400000L)+1;
        }catch(Exception e){return 0;}
    }

    int sum(JSONObject o,String key){
        int total=0;
        Iterator<String> it=o.keys();
        while(it.hasNext()){
            JSONObject d=o.optJSONObject(it.next());
            if(d!=null)total+=d.optInt(key,0);
        }
        return total;
    }

    int countDays(JSONObject o){
        int n=0;
        Iterator<String> it=o.keys();
        while(it.hasNext()){
            JSONObject d=o.optJSONObject(it.next());
            if(d!=null && (d.optInt("push")+d.optInt("sit")+
                d.optInt("squat")+d.optInt("steps"))>0)n++;
        }
        return n;
    }

    void section(String title){
        TextView t=text(title,12,MUTED,true);
        t.setPadding(dp(2),dp(14),0,dp(9));
        body.addView(t);
    }

    LinearLayout panel(){
        LinearLayout c=column();
        c.setPadding(dp(16),dp(15),dp(16),dp(15));
        c.setBackground(shape(PANEL,18,Color.rgb(39,41,49)));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
        p.setMargins(0,0,0,dp(11));
        body.addView(c,p);
        return c;
    }

    void metricCard(LinearLayout parent,String title,String value,String detail){
        LinearLayout c=column();
        c.setPadding(dp(13),dp(13),dp(13),dp(13));
        c.setBackground(shape(PANEL,16,Color.rgb(39,41,49)));
        TextView a=text(title,10,MUTED,true);
        TextView b=text(value,22,WHITE,true);
        TextView d=text(detail,10,MUTED,false);
        c.addView(a);
        space(c,5);
        c.addView(b);
        c.addView(d);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);
        p.setMargins(dp(4),0,dp(4),0);
        parent.addView(c,p);
    }

    class Ring extends View{
        Paint paint=new Paint(3);
        int percent;
        String center;
        Ring(int p,String s){super(MainActivity.this);percent=p;center=s;}
        @Override protected void onDraw(Canvas canvas){
            super.onDraw(canvas);
            float w=getWidth(),h=getHeight();
            float cx=w/2,cy=h/2;
            float r=Math.min(w,h)*0.39f;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(10));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(Color.rgb(48,49,57));
            canvas.drawCircle(cx,cy,r,paint);
            paint.setColor(RED);
            canvas.drawArc(cx-r,cy-r,cx+r,cy+r,-90,360*percent/100f,false,paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(WHITE);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTypeface(Typeface.create(Typeface.DEFAULT,Typeface.BOLD));
            paint.setTextSize(dp(25));
            canvas.drawText(center,cx,cy+dp(8),paint);
            paint.setColor(MUTED);
            paint.setTextSize(dp(10));
            canvas.drawText("ZAVRŠENO",cx,cy+dp(27),paint);
        }
    }

    void showHome(){
        init("Pregled");

        JSONObject o=all();
        JSONObject d=day(today());
        int dn=dayNumber();
        int percent=Math.min(100,dn*100/110);

        LinearLayout hero=panel();
        TextView tag=text("TVOJ IZAZOV",11,RED,true);
        hero.addView(tag);

        TextView headline=text(
            dn==0?"SPREMI SE ZA IZAZOV":"SVAKI DAN JE BITAN",
            20,WHITE,true
        );
        headline.setPadding(0,dp(5),0,dp(2));
        hero.addView(headline);

        LinearLayout progress=row();
        Ring ring=new Ring(percent,dn+"/110");
        progress.addView(ring,new LinearLayout.LayoutParams(dp(142),dp(142)));

        LinearLayout info=column();
        info.setPadding(dp(12),0,0,0);
        TextView pct=text(percent+"%",27,RED,true);
        info.addView(pct);
        info.addView(text("ukupnog trajanja",11,MUTED,false));
        space(info,12);
        info.addView(text(
            dn==0?"Početak: 29. decembar":"Dan "+dn+" od 110",
            13,WHITE,true
        ));
        info.addView(text("Završetak: 17. april 2027.",10,MUTED,false));
        progress.addView(info,new LinearLayout.LayoutParams(0,-2,1));
        hero.addView(progress);

        section("DANAŠNJI REZULTAT");
        LinearLayout todayRow=row();
        metricCard(todayRow,"SKLEKOVI",String.valueOf(d.optInt("push")),"od 100");
        metricCard(todayRow,"TRBUŠNJACI",String.valueOf(d.optInt("sit")),"od 100");
        body.addView(todayRow);
        LinearLayout todayRow2=row();
        metricCard(todayRow2,"ČUČNJEVI",String.valueOf(d.optInt("squat")),"od 100");
        metricCard(todayRow2,"KORACI",String.format(Locale.getDefault(),"%,d",d.optInt("steps")),"od 8.000");
        body.addView(todayRow2);

        section("UKUPAN UČINAK");
        LinearLayout totals=panel();
        totalLine(totals,"Sklekovi",sum(o,"push"));
        totalLine(totals,"Trbušnjaci",sum(o,"sit"));
        totalLine(totals,"Čučnjevi",sum(o,"squat"));
        totalLine(totals,"Koraci",sum(o,"steps"));

        section("TVOJ NAPREDAK");
        LinearLayout stats=row();
        metricCard(stats,"AKTIVNI DANI",countDays(o)+"/110","zabilježeni dani");
        String latest="—";
        ArrayList<String> dates=new ArrayList<>();
        Iterator<String> it=o.keys();
        while(it.hasNext())dates.add(it.next());
        Collections.sort(dates,Collections.reverseOrder());
        for(String date:dates){
            JSONObject entry=o.optJSONObject(date);
            if(entry!=null && entry.has("weight")){
                latest=String.format(Locale.getDefault(),"%.1f kg",entry.optDouble("weight"));
                break;
            }
        }
        metricCard(stats,"POSLJEDNJA TEŽINA",latest,"posljednji unos");
        body.addView(stats);

        Button enter=button("＋   UNESI DANAŠNJI TRENING");
        body.addView(enter);
        enter.setOnClickListener(v->showEntry());

        Button reminder=button("PODSJETNIK  •  "+
            String.format(Locale.getDefault(),"%02d:%02d",reminderHour,reminderMinute));
        reminder.setBackground(shape(Color.rgb(36,29,31),14,RED));
        body.addView(reminder);
        reminder.setOnClickListener(v->new TimePickerDialog(
            this,(view,h,m)->{
                reminderHour=h;
                reminderMinute=m;
                getSharedPreferences(PREF,0).edit()
                    .putInt("hour",h).putInt("minute",m).apply();
                scheduleNext(this);
                showHome();
            },reminderHour,reminderMinute,true
        ).show());
    }

    void totalLine(LinearLayout parent,String label,int value){
        LinearLayout r=row();
        TextView a=text(label,13,MUTED,false);
        r.addView(a,new LinearLayout.LayoutParams(0,-2,1));
        r.addView(text(String.format(Locale.getDefault(),"%,d",value),15,WHITE,true));
        r.setPadding(0,dp(7),0,dp(7));
        parent.addView(r);
    }

    Button button(String s){
        Button b=new Button(this);
        b.setText(s);
        b.setTextColor(WHITE);
        b.setAllCaps(false);
        b.setTextSize(13);
        b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        b.setBackground(shape(RED,14,0));
        b.setPadding(dp(10),dp(7),dp(10),dp(7));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(52));
        p.setMargins(0,dp(5),0,dp(9));
        b.setLayoutParams(p);
        return b;
    }

    EditText field(String label,String value,boolean decimal){
        TextView title=text(label,11,MUTED,true);
        title.setPadding(dp(2),dp(9),0,dp(5));
        body.addView(title);

        EditText e=new EditText(this);
        e.setSingleLine(true);
        e.setTextSize(16);
        e.setTextColor(WHITE);
        e.setHintTextColor(MUTED);
        e.setHint(decimal?"0.0":"0");
        e.setPadding(dp(14),dp(8),dp(14),dp(8));
        e.setBackground(shape(PANEL,12,Color.rgb(57,59,68)));
        e.setInputType(decimal?
            InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL:
            InputType.TYPE_CLASS_NUMBER
        );
        if(value!=null && !value.isEmpty())e.setText(value);
        body.addView(e,new LinearLayout.LayoutParams(-1,dp(52)));
        return e;
    }

    int val(EditText e){
        try{return Math.max(0,Integer.parseInt(e.getText().toString().trim()));}
        catch(Exception ex){return 0;}
    }

    void showEntry(){
        init("Unos");

        body.addView(text("DANAŠNJI TRENING",21,WHITE,true));
        TextView desc=text(
            "Zabilježi koliko si uradio. Ne moraš dostići cilj da bi sačuvao napredak.",
            12,MUTED,false
        );
        desc.setPadding(0,dp(5),0,dp(12));
        body.addView(desc);

        JSONObject d=day(today());
        push=field("SKLEKOVI  •  CILJ 100",String.valueOf(d.optInt("push")),false);
        sit=field("TRBUŠNJACI  •  CILJ 100",String.valueOf(d.optInt("sit")),false);
        squat=field("ČUČNJEVI  •  CILJ 100",String.valueOf(d.optInt("squat")),false);
        steps=field("KORACI  •  CILJ 8.000",String.valueOf(d.optInt("steps")),false);
        weight=field("TJELESNA TEŽINA (kg)",d.has("weight")?
            String.valueOf(d.optDouble("weight")):"",true);

        space(body,12);
        Button save=button("SAČUVAJ REZULTAT");
        body.addView(save);
        save.setOnClickListener(v->{
            JSONObject data=all();
            JSONObject entry=new JSONObject();
            try{
                entry.put("push",val(push));
                entry.put("sit",val(sit));
                entry.put("squat",val(squat));
                entry.put("steps",val(steps));

                String w=weight.getText().toString().trim().replace(',','.');
                if(!w.isEmpty()){
                    double kg=Double.parseDouble(w);
                    if(kg<=0 || kg>500)throw new Exception();
                    entry.put("weight",kg);
                }else if(d.has("weight")){
                    entry.put("weight",d.optDouble("weight"));
                }

                data.put(today(),entry);
                saveAll(data);
                ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE))
                    .hideSoftInputFromWindow(save.getWindowToken(),0);
                Toast.makeText(this,"Rezultat je sačuvan.",Toast.LENGTH_SHORT).show();
                showHome();
            }catch(Exception ex){
                Toast.makeText(this,"Provjeri unesenu težinu.",Toast.LENGTH_SHORT).show();
            }
        });

        TextView tip=text(
            "Slušaj svoje tijelo. Postepeno povećavaj opterećenje, a odmor je dio napretka.",
            11,MUTED,false
        );
        tip.setPadding(dp(3),dp(8),dp(3),dp(15));
        body.addView(tip);
    }

    void showHistory(){
        init("Istorija");

        body.addView(text("TVOJI ZABILJEŽENI TRENINGI",18,WHITE,true));
        space(body,8);

        JSONObject o=all();
        ArrayList<String> dates=new ArrayList<>();
        Iterator<String> it=o.keys();
        while(it.hasNext())dates.add(it.next());
        Collections.sort(dates,Collections.reverseOrder());

        if(dates.isEmpty()){
            LinearLayout empty=panel();
            empty.addView(text("Još nema unosa.",16,WHITE,true));
            empty.addView(text("Prvi trening možeš dodati u odjeljku Unos.",12,MUTED,false));
        }

        for(String date:dates){
            JSONObject d=o.optJSONObject(date);
            if(d==null)continue;

            LinearLayout c=panel();
            c.addView(text(date,13,RED,true));
            space(c,6);
            totalLine(c,"Sklekovi",d.optInt("push"));
            totalLine(c,"Trbušnjaci",d.optInt("sit"));
            totalLine(c,"Čučnjevi",d.optInt("squat"));
            totalLine(c,"Koraci",d.optInt("steps"));
            if(d.has("weight")){
                TextView kg=text(
                    String.format(Locale.getDefault(),"Težina: %.1f kg",d.optDouble("weight")),
                    12,MUTED,true
                );
                kg.setPadding(0,dp(6),0,0);
                c.addView(kg);
            }
        }
    }
}

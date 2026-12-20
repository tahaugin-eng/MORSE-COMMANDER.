package com.morsecommander.app;

import android.app.Activity;
import android.os.Bundle;
import android.media.ToneGenerator;
import android.media.AudioManager;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private final String BG="#07130E", PANEL="#10271C", GREEN="#72F5A5", MUTED="#9AB9A7", WHITE="#F3FFF7";
    private LinearLayout root, body, nav;
    private int xp=0, completed=0, quizIndex=0, correct=0;
    private final ToneGenerator tone = new ToneGenerator(AudioManager.STREAM_MUSIC, 75);
    private final LinkedHashMap<String,String> codes = new LinkedHashMap<>();
    private final Random random = new Random();
    private final String[][] quiz = {
        {"کد حرف «ا» چیست؟", ".-", "-...", "--", "..."},
        {"کد حرف «ب» چیست؟", "-...", ".-", "--.", "-.."},
        {"کد حرف «ت» چیست؟", "-", "..", "---", "-."},
        {"کد حرف «ر» چیست؟", ".-.", "--.", "-..", ".--"},
        {"کد حرف «م» چیست؟", "--", "-", ".-", "..."}
    };

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        android.content.SharedPreferences p = getSharedPreferences("commander", MODE_PRIVATE);
        xp = p.getInt("xp",0); completed=p.getInt("completed",0);
        initCodes(); showHome();
    }
    private void initCodes() {
        String letters="ا ب پ ت ث ج چ ح خ د ذ ر ز ژ س ش ص ض ط ظ ع غ ف ق ک گ ل م ن و ه ی";
        String[] chars=letters.split(" ");
        String[] morse={".-","-...",".--.","-","-.-.",".---","---.","....","-..-","-..","...-",".-.","--..","--.","...","----",".-.-","..-..","..-","-.--","---","..--","..-.","---...","-.-","--.-",".-..","--","-.",".--",".",".."};
        for(int i=0;i<chars.length;i++) codes.put(chars[i],morse[i]);
        String[] nums={"-----",".----","..---","...--","....-",".....","-....","--...","---..","----."};
        for(int i=0;i<10;i++) codes.put(""+i,nums[i]);
    }
    private void persist(){ getSharedPreferences("commander",MODE_PRIVATE).edit().putInt("xp",xp).putInt("completed",completed).apply(); }
    private GradientDrawable shape(String color,int radius,String stroke){ GradientDrawable d=new GradientDrawable(); d.setColor(android.graphics.Color.parseColor(color)); d.setCornerRadius(radius); if(stroke!=null)d.setStroke(2,android.graphics.Color.parseColor(stroke)); return d; }
    private TextView text(String s,int size,String color,boolean bold){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(android.graphics.Color.parseColor(color)); t.setGravity(Gravity.RIGHT); t.setTypeface(Typeface.DEFAULT,bold?Typeface.BOLD:Typeface.NORMAL); t.setPadding(4,5,4,5); return t; }
    private LinearLayout column(){ LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); return l; }
    private LinearLayout row(){ LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); return l; }
    private void base(String title){
        root=column(); root.setBackgroundColor(android.graphics.Color.parseColor(BG)); root.setPadding(18,16,18,10);
        TextView brand=text("◉  MORSE COMMANDER",18,GREEN,true); brand.setGravity(Gravity.CENTER); root.addView(brand);
        TextView sub=text("PERSIAN SIGNAL TRAINING  •  SYSTEM ONLINE",10,MUTED,true); sub.setGravity(Gravity.CENTER); root.addView(sub);
        TextView h=text(title,23,WHITE,true); h.setPadding(2,18,2,12); root.addView(h);
        ScrollView scroll=new ScrollView(this); body=column(); scroll.addView(body); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        nav=row(); nav.setPadding(0,8,0,0); root.addView(nav); setContentView(root);
        navButton("خانه",()->showHome()); navButton("آموزش",()->showLessons()); navButton("جدول",()->showTable()); navButton("آزمون",()->startQuiz()); navButton("تمرین",()->showPractice());
    }
    private void navButton(String label,Runnable action){ Button b=button(label,false); b.setTextSize(11); nav.addView(b,new LinearLayout.LayoutParams(0,48,1)); b.setOnClickListener(v->action.run()); }
    private Button button(String s,boolean primary){ Button b=new Button(this); b.setText(s); b.setAllCaps(false); b.setTextColor(android.graphics.Color.parseColor(primary?BG:GREEN)); b.setTextSize(14); b.setTypeface(null,Typeface.BOLD); b.setBackground(shape(primary?GREEN:PANEL,18,primary?null:GREEN)); return b; }
    private void card(String title,String desc,String badge,Runnable action){
        LinearLayout c=column(); c.setPadding(15,12,15,12); c.setBackground(shape(PANEL,18,"#234A35")); c.setElevation(2);
        c.addView(text(title,17,WHITE,true)); c.addView(text(desc,12,MUTED,false));
        if(badge!=null)c.addView(text(badge,11,GREEN,true));
        if(action!=null){ Button b=button("ورود به مأموریت  ←",true); LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,48); bp.topMargin=8;c.addView(b,bp); b.setOnClickListener(v->action.run()); }
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.bottomMargin=12; body.addView(c,p);
    }
    private void showHome(){ base("مرکز فرماندهی");
        LinearLayout stats=row(); stats.addView(stat("امتیاز کل",xp+" XP"),new LinearLayout.LayoutParams(0,-2,1)); stats.addView(stat("مراحل تکمیل",completed+" / 8"),new LinearLayout.LayoutParams(0,-2,1)); body.addView(stats);
        card("آموزش مورس فارسی","از نقطه و خط تا رمزگشایی پیام‌ها","MISSION 01  •  ۸ مرحله",()->showLessons());
        card("آزمون فرماندهی","سنجش سرعت و دقت با سوال‌های تصادفی","QUIZ MODE",()->startQuiz());
        card("جدول رمزها","مرور حروف و اعداد فارسی","REFERENCE DATABASE",()->showTable());
        card("مترجم و تمرین","متن فارسی را به مورس تبدیل کن","SIGNAL LAB",()->showPractice());
        TextView foot=text("وضعیت ارتباط: آماده دریافت و ارسال سیگنال",11,GREEN,true); foot.setGravity(Gravity.CENTER); body.addView(foot);
    }
    private View stat(String label,String value){ LinearLayout c=column(); c.setPadding(12,10,12,10); c.setBackground(shape(PANEL,16,null)); c.addView(text(label,11,MUTED,false)); c.addView(text(value,20,GREEN,true)); return c; }
    private void showLessons(){ base("مسیر آموزش");
        String[] titles={"نقطه و خط","ریتم و فاصله‌ها","حروف گروه اول","حروف گروه دوم","اعداد و نشانه‌ها","ساخت کلمه","رمزگشایی پیام","آزمون نهایی"};
        String[] desc={"آشنایی با کوتاه و بلند بودن سیگنال","شناخت مکث بین اجزای کد و حروف","تمرین حروف ساده و پرکاربرد","تکمیل الفبای فارسی","یادگیری کد اعداد و علائم","ترکیب حروف برای ساخت واژه","خواندن پیام‌های رمزگذاری‌شده","ماموریت نهایی برای دریافت نشان"};
        for(int i=0;i<titles.length;i++){ final int n=i; String status=i<completed?"✓ تکمیل‌شده":(i==completed?"● آماده شروع":"🔒 قفل است"); card(String.format(Locale.US,"مرحله %02d • %s",i+1,titles[i]),desc[i],status,i<=completed?()->lesson(n):null); }
    }
    private void lesson(int n){ base("مرحله "+(n+1));
        String[] bodyText={"در مورس دو نشانه اصلی داریم:\nنقطه (.) صدای کوتاه است.\nخط (-) صدای بلند است.\n\nمدت خط تقریباً سه برابر نقطه است.","برای خواندن درست، بین اجزای یک حرف مکث کوتاه و بین دو حرف مکث بلندتر قرار می‌دهیم. فاصله کلمات از همه بیشتر است.","چند حرف برای شروع:\nا  .-\nب  -...\nت  -\nر  .-.\nم  --","حروف دیگر را در جدول رمزها مرور کن و با صدای بوق تمرین کن.","اعداد از صفر تا نه نیز کد پنج‌نشانه‌ای دارند. جدول کامل در بخش جدول رمزهاست.","هر حرف را جداگانه به مورس تبدیل کن؛ بین حروف فاصله و بین کلمات / قرار بده.","پیام را نشانه به نشانه بخوان. از جدول استفاده کن و کد هر حرف را پیدا کن.","برای پایان دوره، آزمون بزن و امتیاز لازم را به دست بیاور."};
        TextView lesson=text(bodyText[n],18,WHITE,false); lesson.setLineSpacing(10,1); lesson.setPadding(12,20,12,24); lesson.setBackground(shape(PANEL,18,null)); body.addView(lesson);
        Button listen=button("▶  پخش نمونه صوتی",true); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,52);p.topMargin=12;body.addView(listen,p); listen.setOnClickListener(v->play(n==0?".-":"-..."));
        Button done=button("تکمیل مرحله و دریافت ۵۰ XP",true); LinearLayout.LayoutParams q=new LinearLayout.LayoutParams(-1,52);q.topMargin=10;body.addView(done,q); done.setOnClickListener(v->{ if(n>=completed){completed=Math.min(8,n+1);xp+=50;persist();} showLessons(); });
    }
    private void showTable(){ base("جدول کد مورس فارسی"); body.addView(text("برای پخش، روی ردیف بزن.",12,MUTED,false));
        for(Map.Entry<String,String> e:codes.entrySet()){ LinearLayout r=row(); r.setPadding(12,5,12,5); r.setBackground(shape(PANEL,12,null)); TextView a=text(e.getKey(),21,WHITE,true); a.setGravity(Gravity.CENTER); r.addView(a,new LinearLayout.LayoutParams(0,48,1)); TextView b=text(e.getValue(),19,GREEN,true); b.setGravity(Gravity.CENTER); r.addView(b,new LinearLayout.LayoutParams(0,48,2)); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=5;body.addView(r,p); String code=e.getValue();r.setOnClickListener(v->play(code)); }
    }
    private void startQuiz(){ quizIndex=0;correct=0; showQuestion(); }
    private void showQuestion(){ base("آزمون فرماندهی"); if(quizIndex>=quiz.length){
        int gained=correct*20; xp+=gained; persist(); card("آزمون تمام شد", "پاسخ درست: "+correct+" از "+quiz.length,"دریافت امتیاز: +"+gained+" XP",()->showHome()); return; }
        String[] q=quiz[quizIndex]; body.addView(text("سوال "+(quizIndex+1)+" از "+quiz.length+"     •     پاسخ درست: "+correct,13,GREEN,true));
        TextView prompt=text(q[0],22,WHITE,true);prompt.setPadding(5,25,5,25);body.addView(prompt);
        ArrayList<String> opts=new ArrayList<>(Arrays.asList(q).subList(1,5)); Collections.shuffle(opts,random);
        for(String opt:opts){ Button b=button(opt,false); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,58);p.bottomMargin=10;body.addView(b,p);b.setOnClickListener(v->{ if(opt.equals(q[1])){correct++;xp+=10;Toast.makeText(this,"سیگنال درست بود! +۱۰ XP",Toast.LENGTH_SHORT).show();}else Toast.makeText(this,"سیگنال اشتباه بود؛ پاسخ: "+q[1],Toast.LENGTH_SHORT).show(); quizIndex++;showQuestion(); }); }
    }
    private void showPractice(){ base("آزمایشگاه سیگنال"); body.addView(text("متن فارسی یا عدد وارد کن تا به کد مورس تبدیل شود.",13,MUTED,false)); EditText input=new EditText(this);input.setTextColor(android.graphics.Color.parseColor(WHITE));input.setHintTextColor(android.graphics.Color.parseColor(MUTED));input.setHint("مثلاً سلام ۱۲۳");input.setTextSize(18);input.setSingleLine(false);input.setMinLines(2);input.setGravity(Gravity.RIGHT);input.setPadding(12,10,12,10);input.setBackground(shape(PANEL,14,GREEN));body.addView(input);
        TextView result=text("خروجی مورس اینجا نمایش داده می‌شود",18,GREEN,true);result.setPadding(8,20,8,20);body.addView(result);
        Button convert=button("تبدیل به مورس",true);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,52);p.topMargin=12;body.addView(convert,p);convert.setOnClickListener(v->{StringBuilder out=new StringBuilder();String s=input.getText().toString().replace('ي','ی').replace('ك','ک');for(int i=0;i<s.length();i++){String ch=""+s.charAt(i);if(ch.equals(" "))out.append(" / ");else if(codes.containsKey(ch))out.append(codes.get(ch)).append("   ");else out.append("?   ");}result.setText(out.length()==0?"متنی وارد نشده است":out.toString());});
        Button sound=button("▶  پخش خروجی",false);LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,50);sp.topMargin=8;body.addView(sound,sp);sound.setOnClickListener(v->play(result.getText().toString().replace("/"," ")));
    }
    private void play(String code){ new Thread(()->{try{for(int i=0;i<code.length();i++){char c=code.charAt(i);if(c=='.'||c=='·'){tone.startTone(ToneGenerator.TONE_DTMF_1,100);Thread.sleep(150);}else if(c=='-'||c=='−'){tone.startTone(ToneGenerator.TONE_DTMF_1,300);Thread.sleep(350);}else Thread.sleep(180);}}catch(Exception ignored){} }).start(); }
    @Override protected void onDestroy(){super.onDestroy();tone.release();}
}
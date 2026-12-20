package com.morsecommander.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.text.InputType;
import java.util.*;

public class MainActivity extends Activity {
    private static final int BG=Color.rgb(7,17,15), SURFACE=Color.rgb(15,31,27), SURFACE2=Color.rgb(21,42,36);
    private static final int GREEN=Color.rgb(104,239,174), WHITE=Color.rgb(239,248,243), MUTED=Color.rgb(144,169,157), LINE=Color.rgb(42,70,59);
    private LinearLayout root, content, bottom;
    private int xp, completed, question, correct;
    private ToneGenerator tone;
    private final LinkedHashMap<String,String> codes=new LinkedHashMap<>();
    private final Random random=new Random();
    private final String[][] quiz={
        {"کد حرف «ا» چیست؟",".-","-...","--","..."},
        {"کد حرف «ب» چیست؟","-...",".-","--.","-.."},
        {"کد حرف «ت» چیست؟","-","..","---","-."},
        {"کد حرف «ر» چیست؟",".-.","--.","-..",".--"},
        {"کد حرف «م» چیست؟","--","-",".-","..."}
    };

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(0);
        android.content.SharedPreferences pref=getSharedPreferences("commander",MODE_PRIVATE);
        xp=pref.getInt("xp",0); completed=pref.getInt("completed",0);
        tone=new ToneGenerator(AudioManager.STREAM_MUSIC,75);
        initCodes(); home();
    }
    private void initCodes(){
        String[] letters={"ا","ب","پ","ت","ث","ج","چ","ح","خ","د","ذ","ر","ز","ژ","س","ش","ص","ض","ط","ظ","ع","غ","ف","ق","ک","گ","ل","م","ن","و","ه","ی"};
        String[] morse={".-","-...",".--.","-","-.-.",".---","---.","....","-..-","-..","...-",".-.","--..","--.","...","----",".-.-","..-..","..-","-.--","---","..--","..-.","---...","-.-","--.-",".-..","--","-.",".--",".",".."};
        for(int i=0;i<letters.length;i++)codes.put(letters[i],morse[i]);
        String[] nums={"-----",".----","..---","...--","....-",".....","-....","--...","---..","----."};
        for(int i=0;i<10;i++)codes.put(String.valueOf(i),nums[i]);
    }
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable bg(int color,int radius,int stroke){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(1),stroke);return d;
    }
    private LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);return l;}
    private LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);return l;}
    private TextView label(String value,int size,int color,boolean bold){
        TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        t.setTypeface(Typeface.create("sans-serif"+(bold?"-medium":""),bold?Typeface.BOLD:Typeface.NORMAL));t.setIncludeFontPadding(true);return t;
    }
    private void space(LinearLayout parent,int h){View v=new View(this);parent.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
    private void shell(String title,String eyebrow){
        root=col();root.setBackgroundColor(BG);root.setPadding(dp(20),dp(10),dp(20),0);
        LinearLayout top=horizontal();
        LinearLayout brand=col();brand.addView(label("MORSE COMMANDER",15,GREEN,true));brand.addView(label("PERSIAN SIGNAL ACADEMY",9,MUTED,true));
        top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        TextView orb=label("●",18,GREEN,true);orb.setGravity(Gravity.CENTER);orb.setBackground(bg(SURFACE2,40,LINE));top.addView(orb,new LinearLayout.LayoutParams(dp(40),dp(40)));
        root.addView(top);space(root,22);
        if(eyebrow!=null){TextView e=label(eyebrow.toUpperCase(Locale.ROOT),10,GREEN,true);root.addView(e);space(root,4);}
        if(title!=null){root.addView(label(title,25,WHITE,true));space(root,14);}
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setClipToPadding(false);scroll.setVerticalScrollBarEnabled(false);
        content=col();content.setPadding(0,0,0,dp(20));scroll.addView(content);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        bottom=horizontal();bottom.setGravity(Gravity.CENTER);bottom.setPadding(0,dp(8),0,dp(12));root.addView(bottom);
        navItem("خانه","⌂",()->home());navItem("آموزش","▤",()->lessons());navItem("رمزها","⌗",()->table());navItem("تمرین","⌁",()->practice());
        setContentView(root);
    }
    private void navItem(String name,String glyph,Runnable action){
        LinearLayout item=col();item.setGravity(Gravity.CENTER);TextView ic=label(glyph,19,GREEN,true);ic.setGravity(Gravity.CENTER);item.addView(ic);
        TextView tx=label(name,10,MUTED,true);tx.setGravity(Gravity.CENTER);item.addView(tx);
        bottom.addView(item,new LinearLayout.LayoutParams(0,dp(48),1));item.setOnClickListener(v->action.run());
    }
    private TextView pill(String value){
        TextView t=label(value,10,GREEN,true);t.setGravity(Gravity.CENTER);t.setPadding(dp(10),dp(6),dp(10),dp(6));t.setBackground(bg(SURFACE2,30,LINE));return t;
    }
    private Button actionButton(String value,boolean primary){
        Button b=new Button(this);b.setText(value);b.setAllCaps(false);b.setTextSize(13);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        b.setTextColor(primary?BG:GREEN);b.setPadding(dp(12),0,dp(12),0);b.setMinHeight(dp(48));b.setMinimumHeight(dp(48));
        b.setBackground(bg(primary?GREEN:SURFACE2,14,primary?0:LINE));return b;
    }
    private void panel(LinearLayout parent,View child){
        LinearLayout wrap=col();wrap.setPadding(dp(16),dp(14),dp(16),dp(14));wrap.setBackground(bg(SURFACE,18,LINE));wrap.addView(child);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(12);parent.addView(wrap,p);
    }
    private void mission(String icon,String title,String desc,String meta,Runnable click){
        LinearLayout box=col();box.setPadding(dp(15),dp(14),dp(15),dp(14));box.setBackground(bg(SURFACE,18,LINE));
        LinearLayout top=horizontal();TextView symbol=label(icon,21,GREEN,true);symbol.setGravity(Gravity.CENTER);symbol.setBackground(bg(SURFACE2,13,0));top.addView(symbol,new LinearLayout.LayoutParams(dp(44),dp(44)));
        LinearLayout info=col();info.setPadding(dp(12),0,0,0);info.addView(label(title,16,WHITE,true));info.addView(label(desc,11,MUTED,false));top.addView(info,new LinearLayout.LayoutParams(0,-2,1));
        TextView arrow=label("‹",26,GREEN,true);top.addView(arrow);box.addView(top);space(box,10);box.addView(label(meta,10,GREEN,true));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(11);content.addView(box,p);box.setOnClickListener(v->click.run());
    }
    private void home(){
        shell("مرکز فرماندهی","خوش آمدی، فرمانده");
        LinearLayout hero=col();hero.setPadding(dp(18),dp(18),dp(18),dp(18));hero.setBackground(bg(SURFACE2,20,GREEN));
        hero.addView(label("آماده‌ی دریافت سیگنال هستی؟",20,WHITE,true));space(hero,5);
        hero.addView(label("مهارت مورس فارسی را مرحله‌به‌مرحله یاد بگیر و امتیاز جمع کن.",12,MUTED,false));space(hero,16);
        LinearLayout stats=horizontal();stats.addView(statBox("امتیاز",""+xp+" XP"),new LinearLayout.LayoutParams(0,-2,1));View gap=new View(this);stats.addView(gap,new LinearLayout.LayoutParams(dp(8),1));stats.addView(statBox("پیشرفت",completed+"/۸"),new LinearLayout.LayoutParams(0,-2,1));hero.addView(stats);
        content.addView(hero);space(content,20);
        LinearLayout heading=horizontal();heading.addView(label("ماموریت‌های اصلی",18,WHITE,true),new LinearLayout.LayoutParams(0,-2,1));heading.addView(pill("۴ بخش"),new LinearLayout.LayoutParams(-2,-2));content.addView(heading);space(content,12);
        mission("01","مسیر آموزش","یادگیری گام‌به‌گام از پایه تا رمزگشایی","۸ مرحله آموزشی",()->lessons());
        mission("02","آزمون فرماندهی","دانسته‌هایت را در یک آزمون کوتاه بسنج","امتیازگیری و پیشرفت",()->startQuiz());
        mission("03","جدول کدها","مرجع سریع حروف و اعداد مورس فارسی","۳۲ حرف + ۱۰ عدد",()->table());
        mission("04","آزمایشگاه سیگنال","تبدیل متن به مورس و شنیدن بوق‌ها","مترجم و پخش صوتی",()->practice());
    }
    private View statBox(String name,String value){LinearLayout c=col();c.setPadding(dp(12),dp(9),dp(12),dp(9));c.setBackground(bg(BG,12,0));c.addView(label(name,10,MUTED,false));c.addView(label(value,19,GREEN,true));return c;}
    private void lessons(){
        shell("مسیر آموزش","دوره‌ی مقدماتی");
        String[] names={"نقطه و خط","ریتم و فاصله‌ها","حروف پرکاربرد","تکمیل الفبا","اعداد و نشانه‌ها","ساخت کلمه","رمزگشایی پیام","آزمون نهایی"};
        String[] desc={"شناخت دو نشانه‌ی اصلی مورس","یادگیری مکث و زمان‌بندی درست","تمرین حروف پایه و ساده","آشنایی با سایر حروف فارسی","کدهای عددی و علائم","ترکیب حروف و ساخت پیام","خواندن پیام‌های رمزگذاری‌شده","جمع‌بندی آموخته‌ها"};
        LinearLayout progress=col();progress.setPadding(dp(15),dp(13),dp(15),dp(13));progress.setBackground(bg(SURFACE2,16,LINE));
        progress.addView(label("پیشرفت دوره",13,WHITE,true));space(progress,7);progress.addView(label(completed+" از ۸ مرحله تکمیل شده",11,MUTED,false));
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(8);bar.setProgress(completed);bar.setProgressTintList(android.content.res.ColorStateList.valueOf(GREEN));bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(LINE));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(6));bp.topMargin=dp(10);progress.addView(bar,bp);content.addView(progress);space(content,15);
        for(int i=0;i<8;i++){final int n=i;String status=i<completed?"تکمیل شده":i==completed?"آماده‌ی شروع":"قفل است";mission(i<completed?"✓":i==completed?"▶":"•",String.format(Locale.US,"مرحله %02d  ·  %s",i+1,names[i]),desc[i],status,i<=completed?()->lesson(n):()->Toast.makeText(this,"ابتدا مرحله‌ی قبلی را تکمیل کن.",Toast.LENGTH_SHORT).show());}
    }
    private void lesson(int n){
        String[] titles={"نقطه و خط","ریتم و فاصله‌ها","حروف پرکاربرد","تکمیل الفبا","اعداد و نشانه‌ها","ساخت کلمه","رمزگشایی پیام","آزمون نهایی"};
        String[] details={
            "در مورس دو نشانه‌ی اصلی داریم.\n\nنقطه ( . ) صدای کوتاه است.\nخط ( - ) صدای بلند است.\n\nمدت خط تقریباً سه برابر نقطه است.",
            "زمان‌بندی، بخش مهمی از مورس است. بین اجزای یک حرف مکث کوتاه، بین دو حرف مکث بیشتر و بین کلمات مکث طولانی‌تری قرار می‌دهیم.",
            "برای شروع این حروف را به خاطر بسپار:\n\nا    .-\nب    -...\nت    -\nر    .-.\nم    --",
            "حروف باقی‌مانده را در جدول رمزها مرور کن. روی هر ردیف بزن تا کد آن با صدای بوق پخش شود.",
            "هر رقم یک کد پنج‌نشانه‌ای دارد. جدول اعداد را باز کن و کد هر رقم را چند بار تمرین کن.",
            "هر حرف را جداگانه به مورس تبدیل کن. برای خوانایی بین حروف فاصله و بین کلمات علامت / قرار بده.",
            "پیام را نشانه‌به‌نشانه بخوان. کد هر حرف را در جدول پیدا کن و سپس حروف را کنار هم قرار بده.",
            "تبریک! حالا می‌توانی دانسته‌هایت را در آزمون فرماندهی بسنجی و امتیاز بیشتری بگیری."
        };
        shell(titles[n],"درس "+(n+1)+" از ۸");
        LinearLayout lesson=col();lesson.setPadding(dp(17),dp(18),dp(17),dp(18));lesson.setBackground(bg(SURFACE,18,LINE));
        lesson.addView(label("درس امروز",12,GREEN,true));space(lesson,12);TextView detail=label(details[n],17,WHITE,false);detail.setLineSpacing(dp(7),1);lesson.addView(detail);content.addView(lesson);space(content,14);
        if(n==0){LinearLayout samples=horizontal();samples.addView(sample("نقطه",".","کوتاه"),new LinearLayout.LayoutParams(0,-2,1));View g=new View(this);samples.addView(g,new LinearLayout.LayoutParams(dp(10),1));samples.addView(sample("خط","—","بلند"),new LinearLayout.LayoutParams(0,-2,1));content.addView(samples);space(content,12);}
        Button listen=actionButton("▶   پخش نمونه‌ی صوتی",false);content.addView(listen,new LinearLayout.LayoutParams(-1,dp(50)));listen.setOnClickListener(v->play(n==0?".-":n==2?"-...":".-."));
        space(content,9);Button done=actionButton("تکمیل درس  ·  دریافت ۵۰ XP",true);content.addView(done,new LinearLayout.LayoutParams(-1,dp(52)));done.setOnClickListener(v->{if(n>=completed){completed=Math.min(8,n+1);xp+=50;save();}lessons();});
    }
    private View sample(String title,String mark,String desc){LinearLayout c=col();c.setGravity(Gravity.CENTER);c.setPadding(dp(12),dp(12),dp(12),dp(12));c.setBackground(bg(SURFACE2,14,LINE));c.addView(label(title,11,MUTED,true));TextView m=label(mark,27,GREEN,true);m.setGravity(Gravity.CENTER);c.addView(m);c.addView(label(desc,10,MUTED,false));return c;}
    private void table(){
        shell("جدول رمزها","مرجع مورس فارسی");
        content.addView(label("برای شنیدن کد هر حرف، ردیف آن را لمس کن.",12,MUTED,false));space(content,12);
        for(Map.Entry<String,String> e:codes.entrySet()){
            LinearLayout r=horizontal();r.setPadding(dp(14),dp(7),dp(14),dp(7));r.setBackground(bg(SURFACE,12,LINE));
            TextView letter=label(e.getKey(),20,WHITE,true);letter.setGravity(Gravity.CENTER);r.addView(letter,new LinearLayout.LayoutParams(dp(52),dp(42)));
            View line=new View(this);line.setBackgroundColor(LINE);r.addView(line,new LinearLayout.LayoutParams(dp(1),dp(25)));
            TextView code=label(e.getValue(),19,GREEN,true);code.setGravity(Gravity.CENTER);r.addView(code,new LinearLayout.LayoutParams(0,dp(42),1));
            TextView play=label("▶",13,MUTED,true);play.setGravity(Gravity.CENTER);r.addView(play,new LinearLayout.LayoutParams(dp(35),dp(42)));
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(6);content.addView(r,p);String c=e.getValue();r.setOnClickListener(v->play(c));
        }
    }
    private void startQuiz(){question=0;correct=0;quizScreen();}
    private void quizScreen(){
        shell("آزمون فرماندهی","تمرین و ارزیابی");
        if(question>=quiz.length){
            int gained=correct*20;xp+=gained;save();
            LinearLayout result=col();result.setGravity(Gravity.CENTER);result.setPadding(dp(20),dp(25),dp(20),dp(25));result.setBackground(bg(SURFACE,20,GREEN));
            TextView icon=label("★",38,GREEN,true);icon.setGravity(Gravity.CENTER);result.addView(icon);space(result,8);
            result.addView(label("آزمون به پایان رسید",20,WHITE,true));TextView score=label(correct+" / "+quiz.length,34,GREEN,true);score.setGravity(Gravity.CENTER);result.addView(score);result.addView(label("امتیاز دریافتی: +"+gained+" XP",13,MUTED,false));content.addView(result);space(content,14);
            Button again=actionButton("بازگشت به خانه",true);content.addView(again,new LinearLayout.LayoutParams(-1,dp(50)));again.setOnClickListener(v->home());return;
        }
        LinearLayout p=col();p.setPadding(dp(15),dp(14),dp(15),dp(14));p.setBackground(bg(SURFACE,16,LINE));
        p.addView(label("سوال "+(question+1)+" از "+quiz.length,12,GREEN,true));space(p,8);
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(quiz.length);bar.setProgress(question+1);bar.setProgressTintList(android.content.res.ColorStateList.valueOf(GREEN));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(5));p.addView(bar,bp);
        content.addView(p);space(content,16);String[] q=quiz[question];TextView prompt=label(q[0],22,WHITE,true);prompt.setPadding(dp(4),dp(12),dp(4),dp(18));content.addView(prompt);
        ArrayList<String> options=new ArrayList<>(Arrays.asList(q).subList(1,5));Collections.shuffle(options,random);
        for(String option:options){Button b=actionButton(option,false);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(56));lp.bottomMargin=dp(9);content.addView(b,lp);b.setOnClickListener(v->{if(option.equals(q[1])){correct++;xp+=10;Toast.makeText(this,"درست بود! +۱۰ XP",Toast.LENGTH_SHORT).show();}else Toast.makeText(this,"پاسخ درست: "+q[1],Toast.LENGTH_SHORT).show();question++;quizScreen();});}
    }
    private void practice(){
        shell("آزمایشگاه سیگنال","مترجم متن به مورس");
        content.addView(label("متن فارسی یا عدد را وارد کن.",13,MUTED,false));space(content,10);
        EditText input=new EditText(this);input.setTextColor(WHITE);input.setHintTextColor(MUTED);input.setHint("مثلاً سلام ۱۲۳");input.setTextSize(17);input.setGravity(Gravity.RIGHT|Gravity.TOP);input.setMinLines(3);input.setPadding(dp(14),dp(12),dp(14),dp(12));input.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE);input.setBackground(bg(SURFACE,15,LINE));content.addView(input,new LinearLayout.LayoutParams(-1,dp(115)));
        space(content,12);Button convert=actionButton("تبدیل به مورس",true);content.addView(convert,new LinearLayout.LayoutParams(-1,dp(50)));
        space(content,14);content.addView(label("خروجی سیگنال",13,GREEN,true));space(content,7);
        TextView output=label("کد مورس اینجا نمایش داده می‌شود.",18,WHITE,true);output.setGravity(Gravity.CENTER);output.setPadding(dp(14),dp(18),dp(14),dp(18));output.setBackground(bg(SURFACE2,15,LINE));content.addView(output,new LinearLayout.LayoutParams(-1,-2));
        convert.setOnClickListener(v->{StringBuilder out=new StringBuilder();String s=input.getText().toString().replace('ي','ی').replace('ك','ک');for(int i=0;i<s.length();i++){String ch=String.valueOf(s.charAt(i));if(ch.trim().isEmpty())out.append(" / ");else if(codes.containsKey(ch))out.append(codes.get(ch)).append("   ");else out.append("?   ");}output.setText(out.length()==0?"ابتدا متنی وارد کن":out.toString().trim());});
        space(content,10);Button play=actionButton("▶   پخش خروجی",false);content.addView(play,new LinearLayout.LayoutParams(-1,dp(50)));play.setOnClickListener(v->play(output.getText().toString().replace("/"," ")));
    }
    private void save(){getSharedPreferences("commander",MODE_PRIVATE).edit().putInt("xp",xp).putInt("completed",completed).apply();}
    private void play(String code){
        new Thread(()->{try{for(int i=0;i<code.length();i++){char c=code.charAt(i);if(c=='.'){tone.startTone(ToneGenerator.TONE_DTMF_1,100);Thread.sleep(150);}else if(c=='-'){tone.startTone(ToneGenerator.TONE_DTMF_1,300);Thread.sleep(350);}else Thread.sleep(180);}}catch(Exception ignored){} }).start();
    }
    @Override protected void onDestroy(){super.onDestroy();if(tone!=null)tone.release();}
}
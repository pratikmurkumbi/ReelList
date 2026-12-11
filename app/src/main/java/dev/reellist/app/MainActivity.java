package dev.reellist.app;

import android.animation.ValueAnimator;
import android.app.*;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Typeface;
import android.graphics.drawable.*;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.*;
import android.widget.*;
import java.text.DateFormat;
import java.util.Date;

public final class MainActivity extends Activity {
    private static final int INK=0xff271e20, MUTED=0xff746568, PINK=0xffaa294e, WHITE=0xffffffff, LINE=0xffeee3df;
    private static final String[] CATEGORIES={"All","Personal","Study","Work"};
    private static final String[] SYMBOLS={"✦","☀","✎","▤"};
    private static final int[] TINT={0xffffe3d6,0xffffe9d0,0xffe3efd9,0xfff6ddea};
    private TaskStore store;
    private LinearLayout root, feed, nav;
    private ScrollView scroll;
    private int category;
    private boolean completed;
    private EditText draft;
    private Spinner draftCategory;
    private long draftId;
    private int dp(float n) { return Math.round(n*getResources().getDisplayMetrics().density); }
    private LinearLayout stack(boolean horizontal) {
        LinearLayout v=new LinearLayout(this);
        v.setOrientation(horizontal?LinearLayout.HORIZONTAL:LinearLayout.VERTICAL);
        if(horizontal) v.setGravity(Gravity.CENTER_VERTICAL);
        return v;
    }
    private void pad(View v,int x,int y) { v.setPadding(dp(x),dp(y),dp(x),dp(y)); }
    private GradientDrawable shape(int color,int radius) {
        GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private TextView label(String s,int size,int color,boolean bold) {
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.create("sans-serif-medium",0));
        return t;
    }
    private void flex(LinearLayout row,View v) { row.addView(v,new LinearLayout.LayoutParams(0,-2,1)); }
    private void action(View v,String description,Runnable fn) {
        v.setContentDescription(description); v.setFocusable(true);
        v.setForeground(new RippleDrawable(ColorStateList.valueOf(0x226f2545),null,shape(WHITE,16)));
        v.setOnClickListener(view -> fn.run());
    }
    private void enter(View v) {
        if(!ValueAnimator.areAnimatorsEnabled())return;
        v.setAlpha(0); v.setTranslationY(dp(9));
        v.animate().alpha(1).translationY(0).setDuration(220).start();
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        store=new TaskStore(this);
        if(state!=null){ category=state.getInt("category"); completed=state.getBoolean("completed"); }
        getWindow().setStatusBarColor(WHITE); getWindow().setNavigationBarColor(WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        root=stack(false); root.setBackgroundColor(WHITE);
        root.setOnApplyWindowInsetsListener((v,i)->{
            v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());
            return i.consumeSystemWindowInsets();
        });
        getWindow().getDecorView().setSystemUiVisibility(getWindow().getDecorView().getSystemUiVisibility()|View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        setContentView(root);
        LinearLayout header=stack(true); pad(header,20,8); root.addView(header);
        ImageView logo = new ImageView(this);
        logo.setImageResource(getApplicationInfo().icon);
        logo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams logoSize = new LinearLayout.LayoutParams(dp(32), dp(32));
        logoSize.setMarginEnd(dp(8));
        header.addView(logo, logoSize);
        TextView brand=label("ReelList",34,INK,true); brand.setTypeface(Typeface.create("serif",Typeface.BOLD_ITALIC)); flex(header,brand);
        TextView date=label(DateFormat.getDateInstance(DateFormat.MEDIUM).format(new Date()),13,MUTED,false); header.addView(date);
        scroll=new ScrollView(this); scroll.setFillViewport(true); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        feed=stack(false); pad(feed,18,4); scroll.addView(feed);
        nav=stack(true); root.addView(nav); render(false);
        if(state!=null && state.containsKey("draft"))editor(state.getLong("draftId"),state.getString("draft"),state.getInt("draftCategory"));
    }
    @Override protected void onSaveInstanceState(Bundle b) {
        super.onSaveInstanceState(b); b.putInt("category",category); b.putBoolean("completed",completed);
        if(draft!=null){b.putString("draft",draft.getText().toString()); b.putLong("draftId",draftId); b.putInt("draftCategory",draftCategory.getSelectedItemPosition()+1);}
    }
    private void showPage(boolean done) {
        completed=done; scroll.scrollTo(0,0); render(true);
    }
    private void render(boolean animate) {
        feed.removeAllViews(); nav.removeAllViews();
        HorizontalScrollView strip=new HorizontalScrollView(this); strip.setHorizontalScrollBarEnabled(false); feed.addView(strip);
        LinearLayout stories=stack(true); strip.addView(stories);
        for(int i=0;i<CATEGORIES.length;i++){
            final int index=i;
            LinearLayout item=stack(false); item.setGravity(Gravity.CENTER); pad(item,5,4); stories.addView(item,new LinearLayout.LayoutParams(dp(72),-2));
            FrameLayout ring=new FrameLayout(this);
            GradientDrawable border=new GradientDrawable(GradientDrawable.Orientation.BL_TR, new int[]{0xffffb443,0xffeb6652,0xffbd305d});
            border.setCornerRadius(dp(40)); ring.setBackground(i==category?border:shape(LINE,40)); item.addView(ring,dp(55),dp(55));
            TextView icon=label(SYMBOLS[i],24,INK,true); GradientDrawable dot=shape(TINT[i],40); dot.setStroke(dp(3),WHITE); icon.setBackground(dot);
            icon.setGravity(Gravity.CENTER); ring.addView(icon,new FrameLayout.LayoutParams(dp(50),dp(50),Gravity.CENTER));
            addCaption(item,CATEGORIES[i],i==category); item.setSelected(i==category);
            action(item,"Filter by "+CATEGORIES[i],()->{category=index;render(true);});
        }
        int total,doneCount;
        try(Cursor c=store.getReadableDatabase().rawQuery("SELECT COUNT(*), COALESCE(SUM(done),0) FROM tasks",null)){
            c.moveToFirst();total=c.getInt(0);doneCount=c.getInt(1);
        }
        FrameLayout hero=new FrameLayout(this); hero.setBackground(shape(PINK,20));hero.setClipToOutline(true);
        LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,dp(148));hp.setMargins(0,dp(14),0,0);feed.addView(hero,hp);
        hero.addView(new Horizon(this),new FrameLayout.LayoutParams(-1,-1));
        LinearLayout copy=stack(false);pad(copy,18,14);copy.setGravity(Gravity.CENTER_VERTICAL);
        hero.addView(copy,new FrameLayout.LayoutParams(-1,-1));
        copy.addView(label("TASK JOURNAL",12,WHITE,true));
        TextView headline=label("Daily rhythm",32,WHITE,true);headline.setTypeface(Typeface.create("serif",Typeface.ITALIC));copy.addView(headline);
        copy.addView(label(doneCount+" of "+total+" completed",14,WHITE,true));
        ProgressBar progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        progress.setMax(Math.max(total,1));progress.setProgressTintList(ColorStateList.valueOf(WHITE));
        copy.addView(progress,dp(110),dp(9));progress.setProgress(doneCount,animate && ValueAnimator.areAnimatorsEnabled());
        String section=completed?"Completed":"Task feed";
        TextView title=label(section,24,INK,true);title.setPadding(0,dp(20),0,dp(10));feed.addView(title);
        String query="SELECT id,title,category FROM tasks WHERE done=?"+(category==0?"":" AND category=?")+" ORDER BY id DESC";
        String mode=completed?"1":"0";
        String[] args=category==0?new String[]{mode}:new String[]{mode,Integer.toString(category)};
        try(Cursor c=store.getReadableDatabase().rawQuery(query,args)){
            if(c.getCount()==0){
                TextView empty=label(completed?"Completed tasks will appear here.":(total==0?"What’s on your list today?":"No open tasks here."),17,MUTED,false);
                pad(empty,12,12);empty.setGravity(Gravity.CENTER);feed.addView(empty);
                if(!completed){TextView add=label("＋  Add a task",16,PINK,true);add.setGravity(Gravity.CENTER);add.setMinHeight(dp(48));feed.addView(add);action(add,"Add a task",()->newTask());}
            }
            while(c.moveToNext())card(c.getLong(0),c.getString(1),c.getInt(2));
        }
        nav.setBackground(shape(0xfffff9f6,0));pad(nav,10,5);
        navButton("⌂","Feed",!completed,()->showPage(false));navButton("＋","Create",false,()->newTask());navButton("✓","Done",completed,()->showPage(true));
        if(animate)enter(feed);
    }
    private void addCaption(LinearLayout item, String name, boolean selected) {
        TextView caption = label(name, 12, selected ? PINK : MUTED, selected);
        caption.setGravity(Gravity.CENTER);
        item.addView(caption, new LinearLayout.LayoutParams(-1, -2));
    }
    private void navButton(String symbol,String name,boolean selected,Runnable fn){
        LinearLayout item=stack(false);item.setGravity(Gravity.CENTER);flex(nav,item);
        TextView glyph=label(symbol,24,selected?PINK:INK,true);glyph.setGravity(Gravity.CENTER);
        if(name.equals("Create")){glyph.setBackground(shape(PINK,11));glyph.setTextColor(WHITE);}
        item.addView(glyph,dp(46),dp(30));addCaption(item,name,selected);
        item.setMinimumHeight(dp(48));item.setSelected(selected);action(item,name,fn);
    }
    private void card(long id,String text,int cat){
        LinearLayout row=stack(true);pad(row,6,10);
        GradientDrawable bg=shape(0xfffffcfa,16);bg.setStroke(dp(1),LINE);row.setBackground(bg);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(8);feed.addView(row,lp);
        CheckBox box=new CheckBox(this);box.setChecked(completed);box.setButtonTintList(ColorStateList.valueOf(PINK));row.addView(box,dp(48),dp(48));
        box.setContentDescription(completed?"Reopen "+text:"Complete "+text);
        box.setOnClickListener(v->{
            store.complete(id,box.isChecked());row.setEnabled(false);box.setEnabled(false);
            if(ValueAnimator.areAnimatorsEnabled()){
                row.animate().alpha(0).translationX(dp(22)).setDuration(160).withEndAction(()->render(false)).start();
            } else render(false);
        });
        LinearLayout caption=stack(false);flex(row,caption);
        TextView tag=label(CATEGORIES[cat],12,PINK,true);tag.setBackground(shape(TINT[cat],8));pad(tag,7,2);caption.addView(tag,new LinearLayout.LayoutParams(-2,-2));
        TextView task=label(text,18,INK,true);caption.addView(task);
        action(caption,"Edit "+text,()->editor(id,text,cat));
        TextView menu=label("⋯",24,INK,true);menu.setGravity(Gravity.CENTER);row.addView(menu,dp(48),dp(48));
        action(menu,"Options for "+text,()->{
            PopupMenu pop=new PopupMenu(this,menu);pop.getMenu().add("Edit");pop.getMenu().add("Delete");
            pop.setOnMenuItemClickListener(item->{
                if(item.getTitle().equals("Edit"))editor(id,text,cat);
                else new AlertDialog.Builder(this).setTitle("Delete task?").setMessage(text).setNegativeButton("Cancel",null)
                    .setPositiveButton("Delete",(dialog,w)->{store.delete(id);render(true);}).show();
                return true;
            });pop.show();
        });
    }
    private void newTask(){editor(0,"",Math.max(1,category));}
    private void editor(long id,String text,int cat){
        LinearLayout fields=stack(false);pad(fields,20,12);
        EditText input=new EditText(this);input.setSingleLine(true);input.setHint("Task name");input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(180)});
        input.setText(text);input.setSelection(text.length());fields.addView(input);
        TextView categoryLabel=label("Category",14,MUTED,true);fields.addView(categoryLabel);
        Spinner picker=new Spinner(this);picker.setContentDescription("Category");fields.addView(picker,-1,dp(48));
        ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Personal","Study","Work"});
        picker.setAdapter(adapter);picker.setSelection(cat-1);
        draft=input;draftId=id;draftCategory=picker;
        AlertDialog d=new AlertDialog.Builder(this).setTitle(id==0?"New task":"Edit task").setView(fields)
            .setNegativeButton("Cancel",null).setPositiveButton("Save",null).create();
        d.setOnDismissListener(x->{draft=null;draftCategory=null;});
        d.setOnShowListener(x->{
            enter(fields);
            d.getButton(-1).setOnClickListener(v->{
                String name=input.getText().toString().trim();if(name.isEmpty()){input.setError("Enter a task name");return;}
                int choice=picker.getSelectedItemPosition()+1;store.save(id,name,choice);
                if(category!=0)category=choice;
                if(id==0)completed=false;
                d.dismiss();render(true);
            });
        });d.show();
    }
    @Override protected void onDestroy(){store.close();super.onDestroy();}
}

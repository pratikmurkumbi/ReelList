package dev.reellist.app;

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** A sunset landscape that scales to the available card width. */
final class Horizon extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    Horizon(Context context) { super(context); setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO); }
    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        paint.setShader(new LinearGradient(0, 0, w, h, new int[]{0xff70213f,0xffb53650,0xfff28a54}, null, Shader.TileMode.CLAMP));
        c.drawRect(0,0,w,h,paint);
        paint.setShader(null);
        paint.setColor(0xffffc486);
        c.drawCircle(w*.83f,h*.54f,h*.37f,paint);
        hill(c,w,h,.84f,.36f,.76f,0xffd45a58);
        hill(c,w,h,.93f,.82f,.47f,0xffa2354e);
        hill(c,w,h,1.04f,.66f,.90f,0xff782742);
    }
    private void hill(Canvas c,float w,float h,float start,float mid,float end,int color) {
        Path p=new Path();
        p.moveTo(0,h*start);
        p.cubicTo(w*.48f,h*(start+.3f),w*.72f,h*mid,w,h*end);
        p.lineTo(w,h); p.lineTo(0,h); p.close();
        paint.setColor(color); c.drawPath(p,paint);
    }
}

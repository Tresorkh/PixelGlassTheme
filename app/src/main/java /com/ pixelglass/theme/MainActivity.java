package com.pixelglass.theme;

import android.app.Activity;
import android.app.WallpaperManager;
import android.content.ContentValues;
import android.graphics.*;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.io.OutputStream;

public class MainActivity extends Activity {

    static class Config {
        boolean qhd = false;
        boolean showSlots = true;
        boolean showDashes = true;
        boolean showFakeWidgets = true;
        int palette = 0;
        float topY = 0.02f;
        float topH = 0.315f;
        float midY = 0.455f;
        float midH = 0.245f;
        float rightOffset = 0.065f;
        float fpY = 0.735f;
        float bottomY = 0.865f;
        float bottomW = 0.70f;
    }

    private Config cfg = new Config();
    private PreviewView previewView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF12070B);
        root.setPadding(24, 24, 24, 24);

        TextView title = new TextView(this);
        title.setText("Pixel 7 Pro — Glass Theme Studio");
        title.setTextColor(0xFFFFC3B6);
        title.setTextSize(18);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        previewView = new PreviewView(this);
        LinearLayout.LayoutParams lpPreview = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(340));
        lpPreview.setMargins(0, dp(12), 0, dp(12));
        root.addView(previewView, lpPreview);

        ScrollView scroll = new ScrollView(this);
        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(controls);

        // QHD
        Switch swQhd = new Switch(this);
        swQhd.setText("QHD+ 1440×3120 (sinon FHD+ 1080×2340)");
        swQhd.setTextColor(Color.WHITE);
        swQhd.setOnCheckedChangeListener((b, v) -> { cfg.qhd = v; previewView.refresh(); });
        controls.addView(swQhd);

        // Palettes
        LinearLayout palRow = new LinearLayout(this);
        palRow.setOrientation(LinearLayout.HORIZONTAL);
        String[] palNames = {"Rose/Bordeaux", "Prune", "Menthe", "Cuivre"};
        for (int i = 0; i < palNames.length; i++) {
            final int idx = i;
            Button b = new Button(this);
            b.setText(palNames[i]);
            b.setTextSize(11);
            b.setOnClickListener(v -> { cfg.palette = idx; previewView.refresh(); });
            palRow.addView(b, new LinearLayout.LayoutParams(0, dp(48), 1f));
        }
        controls.addView(palRow);

        // Toggles
        addSwitch(controls, "Niches verre", cfg.showSlots, v -> { cfg.showSlots = v; previewView.refresh(); });
        addSwitch(controls, "Pointillés", cfg.showDashes, v -> { cfg.showDashes = v; previewView.refresh(); });
        addSwitch(controls, "Aperçu faux widgets", cfg.showFakeWidgets, v -> { cfg.showFakeWidgets = v; previewView.refresh(); });

        // Sliders
        addSlider(controls, "Haut Y", 0.00f, 0.20f, cfg.topY, v -> { cfg.topY = v; previewView.refresh(); });
        addSlider(controls, "Haut Hauteur", 0.20f, 0.40f, cfg.topH, v -> { cfg.topH = v; previewView.refresh(); });
        addSlider(controls, "Milieu Gauche Y", 0.35f, 0.58f, cfg.midY, v -> { cfg.midY = v; previewView.refresh(); });
        addSlider(controls, "Milieu Hauteur", 0.15f, 0.32f, cfg.midH, v -> { cfg.midH = v; previewView.refresh(); });
        addSlider(controls, "Décalage Droite", 0.02f, 0.14f, cfg.rightOffset, v -> { cfg.rightOffset = v; previewView.refresh(); });
        addSlider(controls, "Empreinte Y", 0.65f, 0.82f, cfg.fpY, v -> { cfg.fpY = v; previewView.refresh(); });
        addSlider(controls, "Barre Basse Y", 0.80f, 0.93f, cfg.bottomY, v -> { cfg.bottomY = v; previewView.refresh(); });
        addSlider(controls, "Barre Basse Largeur", 0.45f, 0.85f, cfg.bottomW, v -> { cfg.bottomW = v; previewView.refresh(); });

        // Actions
        LinearLayout actRow = new LinearLayout(this);
        actRow.setOrientation(LinearLayout.HORIZONTAL);

        Button bLock = new Button(this);
        bLock.setText("Verrouillage");
        bLock.setOnClickListener(v -> applyWallpaper(WallpaperManager.FLAG_LOCK));
        actRow.addView(bLock, new LinearLayout.LayoutParams(0, dp(52), 1f));

        Button bHome = new Button(this);
        bHome.setText("Accueil");
        bHome.setOnClickListener(v -> applyWallpaper(WallpaperManager.FLAG_SYSTEM));
        actRow.addView(bHome, new LinearLayout.LayoutParams(0, dp(52), 1f));

        Button bBoth = new Button(this);
        bBoth.setText("Les 2");
        bBoth.setOnClickListener(v -> applyWallpaper(WallpaperManager.FLAG_LOCK | WallpaperManager.FLAG_SYSTEM));
        actRow.addView(bBoth, new LinearLayout.LayoutParams(0, dp(52), 1f));

        controls.addView(actRow);

        Button bExport = new Button(this);
        bExport.setText("Exporter PNG exact");
        bExport.setOnClickListener(v -> exportPng());
        controls.addView(bExport, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(52)));

        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(root);
        previewView.refresh();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private void addSwitch(LinearLayout parent, String label, boolean def, java.util.function.Consumer<Boolean> cb) {
        Switch sw = new Switch(this);
        sw.setText(label);
        sw.setTextColor(Color.WHITE);
        sw.setChecked(def);
        sw.setOnCheckedChangeListener((b, v) -> cb.accept(v));
        parent.addView(sw);
    }

    private void addSlider(LinearLayout parent, String label, float min, float max, float def, java.util.function.Consumer<Float> cb) {
        TextView tv = new TextView(this);
        tv.setText(label + " : " + String.format("%.3f", def));
        tv.setTextColor(0xFFEAD0D5);
        parent.addView(tv);

        SeekBar sb = new SeekBar(this);
        int steps = 1000;
        sb.setMax(steps);
        sb.setProgress(Math.round((def - min) / (max - min) * steps));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                float val = min + (max - min) * progress / steps;
                tv.setText(label + " : " + String.format("%.3f", val));
                cb.accept(val);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        parent.addView(sb);
    }

    private void applyWallpaper(int flags) {
        try {
            Bitmap bmp = renderFull(cfg);
            WallpaperManager wm = WallpaperManager.getInstance(this);
            wm.setBitmap(bmp, null, true, flags);
            Toast.makeText(this, "Fond appliqué !", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Erreur : " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void exportPng() {
        try {
            Bitmap bmp = renderFull(cfg);
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Images.Media.DISPLAY_NAME, "pixel7pro_glass_" + System.currentTimeMillis() + ".png");
            cv.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            cv.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/PixelGlassTheme");
            Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
            OutputStream os = getContentResolver().openOutputStream(uri);
            bmp.compress(Bitmap.CompressFormat.PNG, 100, os);
            os.close();
            Toast.makeText(this, "PNG exporté dans Pictures/PixelGlassTheme", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Erreur export : " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    static Bitmap renderFull(Config s) {
        int outW = s.qhd ? 1440 : 1080;
        return render(s, outW, true);
    }

    static Bitmap render(Config s, int outW, boolean withWidgets) {
        int W = 1080, H = 2340;
        float scale = outW / (float) W;
        int outH = Math.round(H * scale);
        Bitmap bmp = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        c.scale(scale, scale);
        drawBase(c, W, H, s);
        if (withWidgets && s.showFakeWidgets) drawFakeWidgets(c, W, H, s);
        return bmp;
    }

    static int alpha(int color, int a) {
        return (color & 0x00FFFFFF) | ((a & 0xFF) << 24);
    }

    static void drawBase(Canvas c, int W, int H, Config s) {
        int[] p;
        switch (s.palette) {
            case 1: p = new int[]{0xFF180812, 0xFF3D162A, 0xFF6E2E49, 0xFF0F040A}; break;
            case 2: p = new int[]{0xFF4E1B2B, 0xFF8D475D, 0xFFB37888, 0xFF35121E}; break;
            case 3: p = new int[]{0xFF2E1B1F, 0xFF70434B, 0xFFA67C68, 0xFF1B0F12}; break;
            default: p = new int[]{0xFF4A1525, 0xFF8F3B52, 0xFFB85C71, 0xFF3E1020}; break;
        }

        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setShader(new LinearGradient(0, 0, W, H, p, null, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, W, H, bg);

        halo(c, W * 0.22f, H * 0.17f, W * 0.30f, 0xFFFFB6C1, 70);
        halo(c, W * 0.80f, H * 0.62f, W * 0.35f, 0xFFD88A9E, 80);
        halo(c, W * 0.28f, H * 0.88f, W * 0.32f, 0xFF3A0E1C, 120);

        ribbon(c, -W * 0.08f, H * 0.12f, W * 0.20f, H * 0.22f, W * 0.15f, H * 0.46f, W * 0.39f, H * 0.63f, W * 0.030f);
        ribbon(c, W * 1.07f, H * 0.34f, W * 0.85f, H * 0.45f, W * 0.81f, H * 0.61f, W * 0.65f, H * 0.73f, W * 0.022f);

        if (s.showSlots) {
            drawSlot(c, 24, H * s.topY, W - 48, H * s.topH, 160, s.showDashes);
            drawSlot(c, 18, H * s.midY, W * 0.455f, H * s.midH, 135, s.showDashes);
            drawSlot(c, W * 0.50f, H * (s.midY + s.rightOffset), W * 0.48f, H * s.midH, 135, s.showDashes);

            float fpSize = W * 0.185f;
            RectF fp = new RectF(W / 2f - fpSize / 2f, H * s.fpY,
                    W / 2f + fpSize / 2f, H * s.fpY + fpSize);
            Paint fpFill = new Paint(Paint.ANTI_ALIAS_FLAG);
            fpFill.setColor(0xB83A0F1D);
            fpFill.setShadowLayer(24, 0, 12, 0x88000000);
            c.drawRoundRect(fp, 65, 65, fpFill);
            fpFill.setStyle(Paint.Style.STROKE);
            fpFill.setStrokeWidth(3);
            fpFill.setColor(0x88FFC3B6);
            c.drawRoundRect(fp, 65, 65, fpFill);

            float botW = W * s.bottomW;
            float botH = H * 0.085f;
            drawSlot(c, (W - botW) / 2f, H * s.bottomY, botW, botH, botH / 2f, s.showDashes);
        }

        Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
        bar.setColor(0xBBFFFFFF);
        c.drawRoundRect(new RectF(W / 2f - W * 0.14f, H - 26, W / 2f + W * 0.14f, H - 16), 6, 6, bar);
    }

    static void halo(Canvas c, float cx, float cy, float r, int color, int a) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(alpha(color, a));
        p.setMaskFilter(new BlurMaskFilter(r * 0.55f, BlurMaskFilter.Blur.NORMAL));
        c.drawCircle(cx, cy, r, p);
    }

    static void ribbon(Canvas c, float sx, float sy, float c1x, float c1y,
                       float c2x, float c2y, float ex, float ey, float width) {
        Path path = new Path();
        path.moveTo(sx, sy);
        path.cubicTo(c1x, c1y, c2x, c2y, ex, ey);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(width);
        p.setShader(new LinearGradient(sx, sy, ex, ey,
                new int[]{0x00FFFFFF, 0x55FFE8EC, 0x00FFFFFF}, null, Shader.TileMode.CLAMP));
        c.drawPath(path, p);
    }

    static void drawSlot(Canvas c, float x, float y, float w, float h, float r, boolean dashes) {
        RectF rect = new RectF(x, y, x + w, y + h);
        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setShader(new LinearGradient(x, y, x + w, y + h,
                new int[]{0x38FFE3E8, 0x20D89AA8, 0x665A1A2C}, null, Shader.TileMode.CLAMP));
        fill.setShadowLayer(26, 0, 14, 0x77250711);
        c.drawRoundRect(rect, r, r, fill);

        Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
        border.setStyle(Paint.Style.STROKE);
        border.setStrokeWidth(4);
        border.setShader(new LinearGradient(x, y, x + w, y + h,
                new int[]{0xD9FFF4F7, 0x70FFC3B6, 0xA66B2035}, null, Shader.TileMode.CLAMP));
        c.drawRoundRect(rect, r, r, border);

        if (dashes) {
            RectF inner = new RectF(x + 24, y + 24, x + w - 24, y + h - 24);
            Paint dash = new Paint(Paint.ANTI_ALIAS_FLAG);
            dash.setStyle(Paint.Style.STROKE);
            dash.setStrokeWidth(2.5f);
            dash.setColor(0x66FFF3F6);
            dash.setPathEffect(new DashPathEffect(new float[]{18, 14}, 0));
            c.drawRoundRect(inner, Math.max(20, r - 20), Math.max(20, r - 20), dash);
        }
    }

    static void drawFakeWidgets(Canvas c, int W, int H, Config s) {
        // Statut
        Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
        txt.setColor(Color.WHITE);
        txt.setTypeface(Typeface.DEFAULT_BOLD);
        txt.setTextSize(34);
        c.drawText("Moov", 60, 70, txt);
        c.drawText("▂▄▆█ 71", W - 190, 70, txt);

        // Horloge
        Paint clock = new Paint(Paint.ANTI_ALIAS_FLAG);
        clock.setColor(s.palette == 2 ? 0xFFB6F0B9 : 0xFFFFC3B6);
        clock.setTypeface(Typeface.DEFAULT_BOLD);
        clock.setTextSize(190);
        c.drawText("05:38", 70, 330, clock);

        // Date/météo
        txt.setTextSize(38);
        c.drawText("Ven. 18 déc.", W - 300, 260, txt);
        c.drawText("21°C", W - 300, 320, txt);

        // Pastille notifs
        Paint dark = new Paint(Paint.ANTI_ALIAS_FLAG);
        dark.setColor(0xE6181C18);
        c.drawRoundRect(new RectF(40, 470, 340, 580), 55, 55, dark);

        // Empreinte
        float fpSize = W * 0.185f;
        float cy = H * s.fpY + fpSize / 2f;
        Paint fpCircle = new Paint(Paint.ANTI_ALIAS_FLAG);
        fpCircle.setColor(0xFF131B17);
        c.drawCircle(W / 2f, cy, 86, fpCircle);

        // Boutons bas
        c.drawCircle(95, H * 0.94f, 68, fpCircle);
        c.drawCircle(W - 95, H * 0.94f, 68, fpCircle);

        // Texte bas
        txt.setTextAlign(Paint.Align.CENTER);
        txt.setTextSize(36);
        c.drawText("29 % • Recharge...", W / 2f, H * 0.925f, txt);
    }

    class PreviewView extends View {
        private Bitmap cached;

        PreviewView(Activity ctx) {
            super(ctx);
        }

        void refresh() {
            cached = render(cfg, 540, true);
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (cached == null) return;
            canvas.drawBitmap(cached, null, new RectF(0, 0, getWidth(), getHeight()), null);
        }
    }
  }

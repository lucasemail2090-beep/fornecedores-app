package com.estelar.fornecedores;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    private static final int BG = Color.parseColor("#F6F6F4");
    private static final int CARD = Color.WHITE;
    private static final int INK = Color.parseColor("#111111");
    private static final int MUTED = Color.parseColor("#8A8A85");
    private static final int LINE = Color.parseColor("#E8E8E3");
    private static final int GREEN = Color.parseColor("#1F7A3D");
    private static final int GREEN_BG = Color.parseColor("#E7F3EA");
    private static final int CHIP_BG = Color.parseColor("#ECECE8");
    private static final int[] AVATAR_COLORS = {
            Color.parseColor("#111111"), Color.parseColor("#2F5D50"),
            Color.parseColor("#7A4A21"), Color.parseColor("#33415C"),
            Color.parseColor("#5C374C"), Color.parseColor("#6B705C")
    };

    private final List<JSONObject> items = new ArrayList<>();
    private LinearLayout content;
    private LinearLayout tabBar;
    private int tab = 0; // 0 inicio, 1 vendedores, 2 resumo
    private String filter = "Todos";
    private String query = "";
    private boolean sortByPrice = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        load();
        SplashView splash = new SplashView(this);
        setContentView(splash);
        splash.start();
        new Handler(Looper.getMainLooper()).postDelayed(this::buildMain, 1900);
    }

    private void buildMain() {
        getWindow().setStatusBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(BG);

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setFillViewport(true);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(26), dp(20), dp(110));
        scroll.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        tabBar = new LinearLayout(this);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setGravity(Gravity.CENTER_VERTICAL);
        tabBar.setBackgroundColor(Color.WHITE);
        tabBar.setPadding(dp(16), dp(8), dp(16), dp(16));
        tabBar.setElevation(dp(12));
        FrameLayout.LayoutParams barLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        barLp.gravity = Gravity.BOTTOM;
        root.addView(tabBar, barLp);

        Button fab = new Button(this);
        fab.setText("+");
        fab.setTextSize(26);
        fab.setTextColor(Color.WHITE);
        fab.setAllCaps(false);
        fab.setPadding(0, 0, 0, dp(3));
        GradientDrawable fabBg = new GradientDrawable();
        fabBg.setShape(GradientDrawable.OVAL);
        fabBg.setColor(INK);
        fab.setBackground(fabBg);
        fab.setElevation(dp(10));
        fab.setOnClickListener(v -> editDialog(null));
        FrameLayout.LayoutParams fabLp = new FrameLayout.LayoutParams(dp(58), dp(58));
        fabLp.gravity = Gravity.BOTTOM | Gravity.END;
        fabLp.rightMargin = dp(20);
        fabLp.bottomMargin = dp(96);
        root.addView(fab, fabLp);

        setContentView(root);
        render();
    }

    private void render() {
        content.removeAllViews();
        paintTabBar();
        if (tab == 0) renderHome();
        else if (tab == 1) renderList();
        else renderSummary();
    }

    // ---------- INICIO / DASHBOARD ----------
    private void renderHome() {
        content.addView(text("Olá, Estelar", 15, MUTED, false));
        TextView h = text("Seus fornecedores", 30, INK, true);
        h.setPadding(0, dp(2), 0, dp(18));
        content.addView(h);

        // Cartao principal preto
        LinearLayout hero = card(INK, 24);
        hero.setPadding(dp(22), dp(20), dp(22), dp(20));
        hero.addView(text("VENDEDORES ANOTADOS", 11, Color.parseColor("#9C9C96"), true));
        TextView big = text(String.valueOf(items.size()), 44, Color.WHITE, true);
        big.setPadding(0, dp(4), 0, dp(2));
        hero.addView(big);
        hero.addView(text(countBy("Robux") + " de Robux  ·  " + countBy("Valorant")
                + " de Valorant  ·  " + (items.size() - countBy("Robux") - countBy("Valorant"))
                + " outros", 14, Color.parseColor("#C9C9C2"), false));
        content.addView(hero);

        // Melhores precos
        content.addView(sectionTitle("Melhores preços agora"));
        JSONObject bestRobux = bestOf("Robux");
        JSONObject bestValorant = bestOf("Valorant");
        if (bestRobux != null) content.addView(dealRow(bestRobux, "Robux · milheiro"));
        if (bestValorant != null) content.addView(dealRow(bestValorant, "Valorant · conta Platina"));

        // Acoes rapidas
        content.addView(sectionTitle("Ações rápidas"));
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.addView(actionCard("＋", "Novo\nvendedor", v -> editDialog(null)),
                weighted(1, dp(6)));
        actions.addView(actionCard("☰", "Ver\ntodos", v -> { tab = 1; render(); }),
                weighted(1, dp(6)));
        actions.addView(actionCard("◔", "Resumo\nde preços", v -> { tab = 2; render(); }),
                weighted(1, 0));
        content.addView(actions);

        // Recentes
        content.addView(sectionTitle("Anotados"));
        int shown = 0;
        for (JSONObject o : items) {
            if (shown++ >= 4) break;
            content.addView(rowCard(o));
        }
        if (items.size() > 4) {
            TextView more = text("Ver todos os " + items.size() + "  →", 15, INK, true);
            more.setGravity(Gravity.CENTER);
            more.setPadding(0, dp(10), 0, dp(6));
            more.setOnClickListener(v -> { tab = 1; render(); });
            content.addView(more);
        }
    }

    private View dealRow(JSONObject o, String label) {
        LinearLayout c = card(CARD, 20);
        c.setOrientation(LinearLayout.HORIZONTAL);
        c.setGravity(Gravity.CENTER_VERTICAL);
        c.setPadding(dp(16), dp(14), dp(16), dp(14));
        c.addView(avatar(o.optString("nome")));
        LinearLayout mid = new LinearLayout(this);
        mid.setOrientation(LinearLayout.VERTICAL);
        mid.setPadding(dp(12), 0, 0, 0);
        mid.addView(text(o.optString("nome"), 16, INK, true));
        mid.addView(text(label, 13, MUTED, false));
        c.addView(mid, weighted(1, 0));
        TextView price = text(priceLabel(o), 16, GREEN, true);
        c.addView(price);
        c.setOnClickListener(v -> editDialog(o));
        return c;
    }

    private View actionCard(String icon, String label, View.OnClickListener click) {
        LinearLayout c = card(CARD, 20);
        c.setGravity(Gravity.CENTER_HORIZONTAL);
        c.setPadding(dp(8), dp(16), dp(8), dp(14));
        TextView i = text(icon, 22, INK, false);
        i.setGravity(Gravity.CENTER);
        c.addView(i);
        TextView l = text(label, 13, INK, true);
        l.setGravity(Gravity.CENTER);
        l.setPadding(0, dp(6), 0, 0);
        c.addView(l);
        c.setOnClickListener(click);
        return c;
    }

    // ---------- VENDEDORES ----------
    private void renderList() {
        TextView h = text("Vendedores", 30, INK, true);
        h.setPadding(0, 0, 0, dp(14));
        content.addView(h);

        EditText search = new EditText(this);
        search.setHint("Buscar vendedor ou produto");
        search.setHintTextColor(MUTED);
        search.setTextColor(INK);
        search.setTextSize(16);
        search.setSingleLine(true);
        search.setText(query);
        search.setSelection(query.length());
        search.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable sbg = new GradientDrawable();
        sbg.setColor(CHIP_BG);
        sbg.setCornerRadius(dp(14));
        search.setBackground(sbg);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                query = s.toString();
                renderListBody();
            }
            public void afterTextChanged(Editable s) {}
        });
        content.addView(search);

        // Chips de filtro
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chips.setPadding(0, dp(14), 0, dp(4));
        for (String f : new String[]{"Todos", "Robux", "Valorant", "Outros"}) {
            TextView chip = text(f, 14, f.equals(filter) ? Color.WHITE : INK, true);
            chip.setPadding(dp(16), dp(8), dp(16), dp(8));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(f.equals(filter) ? INK : CHIP_BG);
            bg.setCornerRadius(dp(999));
            chip.setBackground(bg);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(8);
            chip.setLayoutParams(lp);
            chip.setOnClickListener(v -> { filter = f; render(); });
            chips.addView(chip);
        }
        hsv.addView(chips);
        content.addView(hsv);

        TextView sort = text(sortByPrice ? "Ordenado por menor preço  ⇅" : "Ordenado por nome  ⇅",
                13, MUTED, true);
        sort.setPadding(0, dp(8), 0, dp(10));
        sort.setOnClickListener(v -> { sortByPrice = !sortByPrice; render(); });
        content.addView(sort);

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setTag("listBody");
        content.addView(body);
        renderListBody();
    }

    private void renderListBody() {
        LinearLayout body = content.findViewWithTag("listBody");
        if (body == null) return;
        body.removeAllViews();
        String q = query.trim().toLowerCase(Locale.ROOT);
        List<JSONObject> shown = new ArrayList<>();
        for (JSONObject o : items) {
            if (!filter.equals("Todos") && !category(o).equals(filter)) continue;
            String hay = (o.optString("nome") + " " + o.optString("produto") + " "
                    + o.optString("plataforma")).toLowerCase(Locale.ROOT);
            if (q.isEmpty() || hay.contains(q)) shown.add(o);
        }
        Collections.sort(shown, (a, b) -> sortByPrice
                ? Double.compare(price(a), price(b))
                : a.optString("nome").compareToIgnoreCase(b.optString("nome")));
        if (shown.isEmpty()) {
            TextView empty = text("Nada por aqui ainda.", 15, MUTED, false);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(36), 0, 0);
            body.addView(empty);
            return;
        }
        for (JSONObject o : shown) body.addView(rowCard(o));
    }

    private View rowCard(JSONObject o) {
        LinearLayout c = card(CARD, 20);
        c.setPadding(dp(16), dp(14), dp(16), dp(14));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(avatar(o.optString("nome")));
        LinearLayout mid = new LinearLayout(this);
        mid.setOrientation(LinearLayout.VERTICAL);
        mid.setPadding(dp(12), 0, 0, 0);
        mid.addView(text(o.optString("nome"), 16, INK, true));
        if (!o.optString("produto").isEmpty())
            mid.addView(text(o.optString("produto"), 13, MUTED, false));
        top.addView(mid, weighted(1, 0));
        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setGravity(Gravity.END);
        right.addView(text(priceLabel(o), 16, INK, true));
        if (!o.optString("minimo").isEmpty())
            right.addView(text("mín. " + o.optString("minimo"), 12, MUTED, false));
        top.addView(right);
        c.addView(top);

        StringBuilder meta = new StringBuilder();
        if (!o.optString("plataforma").isEmpty()) meta.append(o.optString("plataforma"));
        if (!o.optString("avaliacoes").isEmpty()) {
            if (meta.length() > 0) meta.append("   ·   ");
            meta.append("★ ").append(o.optString("avaliacoes"));
        }
        if (!o.optString("entrega").isEmpty()) {
            if (meta.length() > 0) meta.append("   ·   ");
            meta.append(o.optString("entrega"));
        }
        if (meta.length() > 0) {
            TextView m = text(meta.toString(), 13, MUTED, false);
            m.setPadding(dp(54), dp(8), 0, 0);
            c.addView(m);
        }
        if (!o.optString("notas").isEmpty()) {
            TextView n = text(o.optString("notas"), 13, MUTED, false);
            n.setPadding(dp(54), dp(3), 0, 0);
            c.addView(n);
        }
        c.setOnClickListener(v -> editDialog(o));
        return c;
    }

    // ---------- RESUMO ----------
    private void renderSummary() {
        TextView h = text("Resumo", 30, INK, true);
        h.setPadding(0, 0, 0, dp(6));
        content.addView(h);
        TextView sub = text("Comparando o que você anotou.", 15, MUTED, false);
        sub.setPadding(0, 0, 0, dp(18));
        content.addView(sub);

        content.addView(statRow("Vendedores", String.valueOf(items.size())));
        content.addView(statRow("De Robux", String.valueOf(countBy("Robux"))));
        content.addView(statRow("De Valorant", String.valueOf(countBy("Valorant"))));

        content.addView(sectionTitle("Preço do milheiro de Robux"));
        List<JSONObject> robux = new ArrayList<>();
        for (JSONObject o : items) if (category(o).equals("Robux") && price(o) > 0) robux.add(o);
        Collections.sort(robux, (a, b) -> Double.compare(price(a), price(b)));
        double max = robux.isEmpty() ? 1 : price(robux.get(robux.size() - 1)) * 1000;
        LinearLayout chart = card(CARD, 20);
        chart.setPadding(dp(18), dp(16), dp(18), dp(16));
        for (JSONObject o : robux) {
            double v = price(o) * 1000;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, dp(5), 0, dp(5));
            TextView name = text(o.optString("nome"), 13, INK, false);
            row.addView(name, new LinearLayout.LayoutParams(dp(92), ViewGroup.LayoutParams.WRAP_CONTENT));
            FrameLayout track = new FrameLayout(this);
            GradientDrawable tbg = new GradientDrawable();
            tbg.setColor(CHIP_BG);
            tbg.setCornerRadius(dp(999));
            track.setBackground(tbg);
            View bar = new View(this);
            GradientDrawable bbg = new GradientDrawable();
            bbg.setColor(o == robux.get(0) ? GREEN : INK);
            bbg.setCornerRadius(dp(999));
            bar.setBackground(bbg);
            track.addView(bar, new FrameLayout.LayoutParams(
                    (int) (dp(120) * (v / max)), dp(10)));
            row.addView(track, new LinearLayout.LayoutParams(dp(120), dp(10)));
            TextView val = text(String.format(Locale.forLanguageTag("pt-BR"), "R$ %.2f", v),
                    13, INK, true);
            val.setPadding(dp(10), 0, 0, 0);
            row.addView(val);
            chart.addView(row);
        }
        if (robux.isEmpty()) chart.addView(text("Sem vendedores de Robux anotados.", 14, MUTED, false));
        content.addView(chart);

        content.addView(sectionTitle("Conta Valorant Platina"));
        List<JSONObject> val = new ArrayList<>();
        for (JSONObject o : items) if (category(o).equals("Valorant") && price(o) > 0) val.add(o);
        Collections.sort(val, (a, b) -> Double.compare(price(a), price(b)));
        for (JSONObject o : val) content.addView(rowCard(o));
        if (val.isEmpty()) content.addView(text("Sem vendedores de Valorant anotados.", 14, MUTED, false));
    }

    private View statRow(String label, String value) {
        LinearLayout c = card(CARD, 18);
        c.setOrientation(LinearLayout.HORIZONTAL);
        c.setGravity(Gravity.CENTER_VERTICAL);
        c.setPadding(dp(18), dp(14), dp(18), dp(14));
        c.addView(text(label, 15, MUTED, false), weighted(1, 0));
        c.addView(text(value, 18, INK, true));
        return c;
    }

    // ---------- MENU INFERIOR ----------
    private void paintTabBar() {
        tabBar.removeAllViews();
        tabBar.addView(tabItem("⌂", "Início", 0), weighted(1, 0));
        tabBar.addView(tabItem("☰", "Vendedores", 1), weighted(1, 0));
        tabBar.addView(tabItem("◔", "Resumo", 2), weighted(1, 0));
    }

    private View tabItem(String icon, String label, int index) {
        LinearLayout t = new LinearLayout(this);
        t.setOrientation(LinearLayout.VERTICAL);
        t.setGravity(Gravity.CENTER_HORIZONTAL);
        t.setPadding(0, dp(4), 0, 0);
        int color = tab == index ? INK : MUTED;
        TextView i = text(icon, 20, color, false);
        i.setGravity(Gravity.CENTER);
        t.addView(i);
        TextView l = text(label, 11, color, tab == index);
        l.setGravity(Gravity.CENTER);
        t.addView(l);
        t.setOnClickListener(v -> { tab = index; render(); });
        return t;
    }

    // ---------- AJUDANTES ----------
    private LinearLayout card(int color, int radius) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(radius));
        if (color == CARD) bg.setStroke(1, LINE);
        c.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(12);
        c.setLayoutParams(lp);
        return c;
    }

    private TextView sectionTitle(String s) {
        TextView t = text(s, 17, INK, true);
        t.setPadding(0, dp(14), 0, dp(10));
        return t;
    }

    private TextView text(String s, float size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif",
                bold ? Typeface.BOLD : Typeface.NORMAL));
        return t;
    }

    private TextView avatar(String name) {
        TextView a = new TextView(this);
        String initial = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase(Locale.ROOT);
        a.setText(initial);
        a.setTextColor(Color.WHITE);
        a.setTextSize(17);
        a.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        a.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(AVATAR_COLORS[Math.abs(name.hashCode()) % AVATAR_COLORS.length]);
        a.setBackground(bg);
        a.setLayoutParams(new LinearLayout.LayoutParams(dp(42), dp(42)));
        return a;
    }

    private LinearLayout.LayoutParams weighted(float w, int rightMargin) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, w);
        lp.rightMargin = rightMargin;
        return lp;
    }

    private String category(JSONObject o) {
        String p = o.optString("produto").toLowerCase(Locale.ROOT);
        if (p.contains("robux")) return "Robux";
        if (p.contains("valorant")) return "Valorant";
        return "Outros";
    }

    private int countBy(String cat) {
        int n = 0;
        for (JSONObject o : items) if (category(o).equals(cat)) n++;
        return n;
    }

    private JSONObject bestOf(String cat) {
        JSONObject best = null;
        for (JSONObject o : items) {
            if (!category(o).equals(cat) || price(o) <= 0) continue;
            if (best == null || price(o) < price(best)) best = o;
        }
        return best;
    }

    private String priceLabel(JSONObject o) {
        double p = price(o);
        if (p <= 0) return "—";
        if (o.optString("minimo").contains("conta"))
            return String.format(Locale.forLanguageTag("pt-BR"), "R$ %.2f", p);
        return String.format(Locale.forLanguageTag("pt-BR"), "R$ %.2f", p * 1000);
    }

    private void editDialog(JSONObject existing) {
        boolean isNew = existing == null;
        JSONObject o = isNew ? new JSONObject() : existing;

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(8), dp(20), dp(8));

        EditText nome = field(form, "Nome do vendedor *", o.optString("nome"), false);
        EditText plataforma = field(form, "Plataforma (Eldorado, GGMax...)", o.optString("plataforma"), false);
        EditText produto = field(form, "Produto (Robux, conta...)", o.optString("produto"), false);
        EditText preco = field(form, "Preço por unidade (ex: 0,02829)", o.optString("preco"), true);
        EditText minimo = field(form, "Quantidade mínima (ex: 100)", o.optString("minimo"), false);
        EditText avaliacoes = field(form, "Avaliações (ex: 99,2% • 16.908)", o.optString("avaliacoes"), false);
        EditText entrega = field(form, "Entrega (ex: 10-20 min)", o.optString("entrega"), false);
        EditText notas = field(form, "Notas", o.optString("notas"), false);

        ScrollView sv = new ScrollView(this);
        sv.addView(form);

        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle(isNew ? "Novo vendedor" : "Editar vendedor")
                .setView(sv)
                .setPositiveButton("Salvar", (d, w) -> {
                    String n = nome.getText().toString().trim();
                    if (n.isEmpty()) {
                        Toast.makeText(this, "Coloca pelo menos o nome", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        o.put("nome", n);
                        o.put("plataforma", plataforma.getText().toString().trim());
                        o.put("produto", produto.getText().toString().trim());
                        o.put("preco", preco.getText().toString().trim());
                        o.put("minimo", minimo.getText().toString().trim());
                        o.put("avaliacoes", avaliacoes.getText().toString().trim());
                        o.put("entrega", entrega.getText().toString().trim());
                        o.put("notas", notas.getText().toString().trim());
                    } catch (Exception ignored) {}
                    if (isNew) items.add(o);
                    save();
                    render();
                })
                .setNegativeButton("Cancelar", null);
        if (!isNew) {
            b.setNeutralButton("Excluir", (d, w) -> {
                items.remove(o);
                save();
                render();
            });
        }
        b.show();
    }

    private EditText field(LinearLayout parent, String hint, String value, boolean decimal) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setHintTextColor(MUTED);
        e.setText(value);
        e.setTextColor(INK);
        e.setTextSize(16);
        e.setSingleLine(true);
        e.setPadding(dp(14), dp(11), dp(14), dp(11));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(BG);
        bg.setCornerRadius(dp(12));
        e.setBackground(bg);
        if (decimal) e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(10);
        parent.addView(e, lp);
        return e;
    }


    // ---------- ANIMACAO DE ABERTURA ----------
    private class SplashView extends View {
        private float progress = 0f;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        SplashView(Context ctx) { super(ctx); }

        void start() {
            ValueAnimator anim = ValueAnimator.ofFloat(0f, 1f);
            anim.setDuration(1500);
            anim.setInterpolator(new DecelerateInterpolator());
            anim.addUpdateListener(a -> {
                progress = (float) a.getAnimatedValue();
                invalidate();
            });
            anim.start();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawColor(BG);
            float cx = getWidth() / 2f;
            float cy = getHeight() * 0.42f;

            // etiqueta surgindo com leve giro e escala
            float t = Math.min(1f, progress / 0.55f);
            float scale = 0.6f + 0.4f * new OvershootInterpolator(1.6f).getInterpolation(t);
            float angle = -14f * (1f - t);
            float size = dp(56) * scale;

            canvas.save();
            canvas.translate(cx, cy);
            canvas.rotate(angle);
            Path tag = new Path();
            tag.moveTo(-size, -size);
            tag.lineTo(size * 0.35f, -size);
            tag.lineTo(size, -size * 0.35f);
            tag.lineTo(-size * 0.15f, size);
            tag.lineTo(-size, size * 0.15f);
            tag.close();
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(INK);
            paint.setAlpha((int) (255 * t));
            canvas.drawPath(tag, paint);
            // furo
            paint.setColor(BG);
            canvas.drawCircle(-size * 0.55f, -size * 0.55f, size * 0.16f, paint);
            // linhas desenhadas em sequencia
            paint.setColor(BG);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeWidth(size * 0.13f);
            float lineT = Math.max(0f, Math.min(1f, (progress - 0.45f) / 0.3f));
            if (lineT > 0) {
                paint.setStyle(Paint.Style.STROKE);
                canvas.drawLine(-size * 0.45f, size * 0.28f,
                        -size * 0.45f + size * 0.75f * lineT, size * 0.28f, paint);
                float line2 = Math.max(0f, Math.min(1f, (progress - 0.6f) / 0.3f));
                if (line2 > 0)
                    canvas.drawLine(-size * 0.45f, size * 0.58f,
                            -size * 0.45f + size * 0.5f * line2, size * 0.58f, paint);
            }
            canvas.restore();

            // nome subindo com fade
            float textT = Math.max(0f, Math.min(1f, (progress - 0.5f) / 0.4f));
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(INK);
            paint.setAlpha((int) (255 * textT));
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(dp(30));
            paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            canvas.drawText("Fornecedores", cx, cy + dp(105) + dp(14) * (1f - textT), paint);

            paint.setColor(MUTED);
            paint.setAlpha((int) (255 * textT));
            paint.setTextSize(dp(14));
            paint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            canvas.drawText("seus vendedores, num lugar só", cx, cy + dp(132) + dp(14) * (1f - textT), paint);

            // barra de progresso fina
            float barW = dp(120);
            float barY = getHeight() * 0.86f;
            paint.setColor(LINE);
            paint.setAlpha(255);
            canvas.drawRoundRect(new RectF(cx - barW / 2, barY, cx + barW / 2, barY + dp(4)),
                    dp(2), dp(2), paint);
            paint.setColor(INK);
            canvas.drawRoundRect(new RectF(cx - barW / 2, barY,
                    cx - barW / 2 + barW * progress, barY + dp(4)), dp(2), dp(2), paint);
        }
    }

    private double price(JSONObject o) {
        try {
            return Double.parseDouble(o.optString("preco").replace(",", "."));
        } catch (Exception e) {
            return 0;
        }
    }

    private void load() {
        SharedPreferences sp = getSharedPreferences("dados", MODE_PRIVATE);
        String raw = sp.getString("vendedores", null);
        if (raw == null) {
            seed();
            save();
            return;
        }
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) items.add(arr.getJSONObject(i));
        } catch (Exception ignored) {}
    }

    private void save() {
        JSONArray arr = new JSONArray();
        for (JSONObject o : items) arr.put(o);
        getSharedPreferences("dados", MODE_PRIVATE)
                .edit().putString("vendedores", arr.toString()).apply();
    }

    private void seed() {
        items.add(make("MadzoStore", "Eldorado", "Robux", "0,02829", "100",
                "99,2% • 16.908", "10-20 min", "Melhor pra pedido pequeno (100+)"));
        items.add(make("Ripsyy", "Eldorado", "Robux", "0,02728", "1.000",
                "98,7% • 1.499", "19 min - 1 h", "Melhor pro milheiro"));
        items.add(make("kittan_shop", "Eldorado", "Robux", "0,03491", "15",
                "134 avaliações", "", "Só pra pedido bem pequeno (25-50)"));
        items.add(make("M4L1Kv", "Eldorado", "Robux", "0,02693", "1.000",
                "98,2% • 114", "11 min - 5 h", "Mais barato, mas pouca avaliação"));
        items.add(make("SLCrew", "Eldorado", "Robux", "0,0271", "5.000",
                "99,1% • 8.139", "16 h - 2 dias", "Lote grande"));
        items.add(make("LuxBoostrl", "Eldorado", "Conta Valorant Platina LATAM", "31,30", "1 conta",
                "100% • 4.653", "Instantâneo", "Classificado pronto, smurf. Confirmar acesso total"));
        items.add(make("Loja rápida", "Eldorado", "Conta Valorant Platina LATAM nível 53", "30,95", "1 conta",
                "99,7% • 3.407", "Instantâneo", "12 agentes, acesso total"));
        items.add(make("Contas FTA", "Eldorado", "Conta Valorant Platina LATAM", "25,68", "1 conta",
                "96,4% • 4.930", "Instantâneo", "Mais barato, índice menor"));
        items.add(make("CrociSmurfs", "Eldorado", "Conta Valorant peak Platina LATAM", "29,00", "1 conta",
                "98,8% • 2.572", "Instantâneo", "Não classificado, peak platina"));
        items.add(make("AuraDrop", "Eldorado", "Conta Valorant Platina LATAM", "26,75", "1 conta",
                "99,3% • 151", "Instantâneo", ""));
    }

    private JSONObject make(String nome, String plataforma, String produto, String preco,
                            String minimo, String avaliacoes, String entrega, String notas) {
        JSONObject o = new JSONObject();
        try {
            o.put("nome", nome);
            o.put("plataforma", plataforma);
            o.put("produto", produto);
            o.put("preco", preco);
            o.put("minimo", minimo);
            o.put("avaliacoes", avaliacoes);
            o.put("entrega", entrega);
            o.put("notas", notas);
        } catch (Exception ignored) {}
        return o;
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}

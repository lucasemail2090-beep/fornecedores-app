package com.estelar.fornecedores;

import android.app.Activity;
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

    // Paleta estilo iOS
    private static final int BG = Color.parseColor("#F2F2F7");
    private static final int CARD = Color.WHITE;
    private static final int BLUE = Color.parseColor("#007AFF");
    private static final int GREEN = Color.parseColor("#248A3D");
    private static final int TEXT = Color.parseColor("#000000");
    private static final int MUTED = Color.parseColor("#8E8E93");
    private static final int SEG_BG = Color.parseColor("#E3E3E8");
    private static final int SEARCH_BG = Color.parseColor("#E3E3E8");

    private final List<JSONObject> items = new ArrayList<>();
    private LinearLayout listBox;
    private EditText search;
    private TextView countLabel;
    private Button segNome;
    private Button segPreco;
    private boolean sortByPrice = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        load();
        getWindow().setStatusBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(20), dp(24), dp(20), dp(12));

        // Cabecalho: titulo grande + botao circular de adicionar
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(this);
        title.setText("Fornecedores");
        title.setTextColor(TEXT);
        title.setTextSize(34);
        title.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        titles.addView(title);
        countLabel = new TextView(this);
        countLabel.setTextColor(MUTED);
        countLabel.setTextSize(15);
        titles.addView(countLabel);
        header.addView(titles, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Button add = new Button(this);
        add.setText("+");
        add.setTextSize(26);
        add.setTextColor(Color.WHITE);
        add.setAllCaps(false);
        add.setPadding(0, 0, 0, dp(3));
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(BLUE);
        add.setBackground(circle);
        add.setOnClickListener(v -> editDialog(null));
        header.addView(add, new LinearLayout.LayoutParams(dp(44), dp(44)));
        root.addView(header);

        // Busca estilo iOS
        search = new EditText(this);
        search.setHint("Buscar");
        search.setHintTextColor(MUTED);
        search.setTextColor(TEXT);
        search.setTextSize(17);
        search.setSingleLine(true);
        search.setPadding(dp(14), dp(10), dp(14), dp(10));
        GradientDrawable sbg = new GradientDrawable();
        sbg.setColor(SEARCH_BG);
        sbg.setCornerRadius(dp(10));
        search.setBackground(sbg);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) { render(); }
            public void afterTextChanged(Editable s) {}
        });
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(16);
        root.addView(search, slp);

        // Controle segmentado Nome | Preco
        LinearLayout seg = new LinearLayout(this);
        seg.setOrientation(LinearLayout.HORIZONTAL);
        seg.setPadding(dp(2), dp(2), dp(2), dp(2));
        GradientDrawable segBg = new GradientDrawable();
        segBg.setColor(SEG_BG);
        segBg.setCornerRadius(dp(9));
        seg.setBackground(segBg);
        segNome = segment("Nome");
        segPreco = segment("Preço");
        segNome.setOnClickListener(v -> { sortByPrice = false; render(); });
        segPreco.setOnClickListener(v -> { sortByPrice = true; render(); });
        seg.addView(segNome, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        seg.addView(segPreco, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams segLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        segLp.topMargin = dp(12);
        segLp.bottomMargin = dp(14);
        root.addView(seg, segLp);

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        listBox = new LinearLayout(this);
        listBox.setOrientation(LinearLayout.VERTICAL);
        listBox.setPadding(0, 0, 0, dp(20));
        scroll.addView(listBox);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(root);
        render();
    }

    private Button segment(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(14);
        b.setPadding(0, dp(6), 0, dp(6));
        return b;
    }

    private void paintSegments() {
        paintSegment(segNome, !sortByPrice);
        paintSegment(segPreco, sortByPrice);
    }

    private void paintSegment(Button b, boolean selected) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(selected ? Color.WHITE : Color.TRANSPARENT);
        bg.setCornerRadius(dp(7));
        b.setBackground(bg);
        b.setTextColor(TEXT);
        b.setTypeface(Typeface.create("sans-serif", selected ? Typeface.BOLD : Typeface.NORMAL));
        b.setElevation(selected ? dp(1) : 0);
    }

    private void render() {
        paintSegments();
        countLabel.setText(items.size() + (items.size() == 1 ? " vendedor anotado" : " vendedores anotados"));
        listBox.removeAllViews();
        String q = search.getText().toString().trim().toLowerCase(Locale.ROOT);

        List<JSONObject> shown = new ArrayList<>();
        for (JSONObject o : items) {
            String hay = (o.optString("nome") + " " + o.optString("produto") + " "
                    + o.optString("plataforma")).toLowerCase(Locale.ROOT);
            if (q.isEmpty() || hay.contains(q)) shown.add(o);
        }
        Collections.sort(shown, (a, b) -> sortByPrice
                ? Double.compare(price(a), price(b))
                : a.optString("nome").compareToIgnoreCase(b.optString("nome")));

        if (shown.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("Nenhum vendedor aqui ainda.\nToca no + pra anotar o primeiro.");
            empty.setTextColor(MUTED);
            empty.setTextSize(16);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(48), 0, 0);
            listBox.addView(empty);
            return;
        }
        for (JSONObject o : shown) listBox.addView(card(o));
    }

    private View card(JSONObject o) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(CARD);
        bg.setCornerRadius(dp(16));
        c.setBackground(bg);
        c.setElevation(dp(1));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(12);
        c.setLayoutParams(lp);
        c.setOnClickListener(v -> editDialog(o));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView name = new TextView(this);
        name.setText(o.optString("nome"));
        name.setTextColor(TEXT);
        name.setTextSize(17);
        name.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        top.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView chevron = new TextView(this);
        chevron.setText("›");
        chevron.setTextColor(Color.parseColor("#C7C7CC"));
        chevron.setTextSize(22);
        top.addView(chevron);
        c.addView(top);

        if (!o.optString("produto").isEmpty())
            c.addView(line(o.optString("produto"), MUTED, 15));

        double p = price(o);
        StringBuilder sb2 = new StringBuilder();
        if (p > 0 && o.optString("minimo").contains("conta")) {
            sb2.append(String.format(Locale.forLanguageTag("pt-BR"), "R$ %.2f por conta", p));
        } else if (p > 0) {
            sb2.append(String.format(Locale.forLanguageTag("pt-BR"),
                    "R$ %.5f/un  •  1.000 = R$ %.2f", p, p * 1000));
        }
        if (sb2.length() > 0) {
            TextView priceLine = line(sb2.toString(), GREEN, 16);
            priceLine.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            c.addView(priceLine);
        }

        StringBuilder sb3 = new StringBuilder();
        if (!o.optString("plataforma").isEmpty()) sb3.append(o.optString("plataforma"));
        if (!o.optString("minimo").isEmpty()) {
            if (sb3.length() > 0) sb3.append("  •  ");
            sb3.append("mín. ").append(o.optString("minimo"));
        }
        if (!o.optString("avaliacoes").isEmpty()) {
            if (sb3.length() > 0) sb3.append("  •  ");
            sb3.append("★ ").append(o.optString("avaliacoes"));
        }
        if (!o.optString("entrega").isEmpty()) {
            if (sb3.length() > 0) sb3.append("  •  ");
            sb3.append(o.optString("entrega"));
        }
        if (sb3.length() > 0) c.addView(line(sb3.toString(), MUTED, 14));

        if (!o.optString("notas").isEmpty()) c.addView(line(o.optString("notas"), MUTED, 14));
        return c;
    }

    private TextView line(String s, int color, float size) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(size);
        t.setPadding(0, dp(3), 0, 0);
        return t;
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
        e.setTextColor(TEXT);
        e.setTextSize(16);
        e.setSingleLine(true);
        e.setPadding(dp(14), dp(11), dp(14), dp(11));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(BG);
        bg.setCornerRadius(dp(10));
        e.setBackground(bg);
        if (decimal) e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(10);
        parent.addView(e, lp);
        return e;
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

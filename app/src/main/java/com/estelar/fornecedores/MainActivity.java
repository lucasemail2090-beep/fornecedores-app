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

    private static final int BG = Color.parseColor("#0F1420");
    private static final int CARD = Color.parseColor("#1A2233");
    private static final int ACCENT = Color.parseColor("#FFC400");
    private static final int TEXT = Color.parseColor("#F2F5FA");
    private static final int MUTED = Color.parseColor("#9AA7BD");

    private final List<JSONObject> items = new ArrayList<>();
    private LinearLayout listBox;
    private EditText search;
    private boolean sortByPrice = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        load();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(16), dp(20), dp(16), dp(16));

        TextView title = new TextView(this);
        title.setText("Fornecedores");
        title.setTextColor(TEXT);
        title.setTextSize(28);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Anota vendedor, preço e mínimo. Toca num card pra editar.");
        sub.setTextColor(MUTED);
        sub.setTextSize(14);
        sub.setPadding(0, dp(4), 0, dp(14));
        root.addView(sub);

        search = input("Buscar vendedor, produto, plataforma...");
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) { render(); }
            public void afterTextChanged(Editable s) {}
        });
        root.addView(search);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(10), 0, dp(10));

        Button add = button("+ Novo vendedor", true);
        add.setOnClickListener(v -> editDialog(null));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.rightMargin = dp(8);
        row.addView(add, lp);

        Button sort = button("Ordenar: preço", false);
        sort.setOnClickListener(v -> {
            sortByPrice = !sortByPrice;
            sort.setText(sortByPrice ? "Ordenar: nome" : "Ordenar: preço");
            render();
        });
        row.addView(sort, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(row);

        ScrollView scroll = new ScrollView(this);
        listBox = new LinearLayout(this);
        listBox.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(listBox);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(root);
        render();
    }

    private void render() {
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
            empty.setText("Nenhum vendedor aqui ainda.\nToca em \"+ Novo vendedor\" pra anotar o primeiro.");
            empty.setTextColor(MUTED);
            empty.setTextSize(16);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(40), 0, 0);
            listBox.addView(empty);
            return;
        }

        for (JSONObject o : shown) listBox.addView(card(o));
    }

    private View card(JSONObject o) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(14), dp(12), dp(14), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(CARD);
        bg.setCornerRadius(dp(14));
        c.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(10);
        c.setLayoutParams(lp);
        c.setOnClickListener(v -> editDialog(o));

        TextView name = new TextView(this);
        name.setText(o.optString("nome"));
        name.setTextColor(TEXT);
        name.setTextSize(19);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        c.addView(name);

        double p = price(o);
        StringBuilder sb = new StringBuilder();
        if (!o.optString("produto").isEmpty()) sb.append(o.optString("produto"));
        if (!o.optString("plataforma").isEmpty()) {
            if (sb.length() > 0) sb.append("  •  ");
            sb.append(o.optString("plataforma"));
        }
        if (sb.length() > 0) c.addView(line(sb.toString(), MUTED, 14));

        StringBuilder sb2 = new StringBuilder();
        if (p > 0 && o.optString("minimo").contains("conta")) {
            sb2.append(String.format(Locale.forLanguageTag("pt-BR"), "R$ %.2f por conta", p));
        } else if (p > 0) {
            sb2.append(String.format(Locale.forLanguageTag("pt-BR"),
                    "R$ %.5f/un  •  1.000 = R$ %.2f", p, p * 1000));
        }
        if (!o.optString("minimo").isEmpty()) {
            if (sb2.length() > 0) sb2.append("  •  ");
            sb2.append("mín. ").append(o.optString("minimo"));
        }
        if (sb2.length() > 0) c.addView(line(sb2.toString(), ACCENT, 15));

        StringBuilder sb3 = new StringBuilder();
        if (!o.optString("avaliacoes").isEmpty()) sb3.append("★ ").append(o.optString("avaliacoes"));
        if (!o.optString("entrega").isEmpty()) {
            if (sb3.length() > 0) sb3.append("  •  ");
            sb3.append("entrega ").append(o.optString("entrega"));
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
        form.setPadding(dp(20), dp(8), dp(20), 0);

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
        e.setText(value);
        if (decimal) e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        parent.addView(e);
        return e;
    }

    private EditText input(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setHintTextColor(MUTED);
        e.setTextColor(TEXT);
        e.setPadding(dp(14), dp(12), dp(14), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(CARD);
        bg.setCornerRadius(dp(12));
        e.setBackground(bg);
        e.setSingleLine(true);
        return e;
    }

    private Button button(String text, boolean primary) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(15);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(primary ? ACCENT : CARD);
        bg.setCornerRadius(dp(12));
        b.setBackground(bg);
        b.setTextColor(primary ? Color.BLACK : TEXT);
        return b;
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

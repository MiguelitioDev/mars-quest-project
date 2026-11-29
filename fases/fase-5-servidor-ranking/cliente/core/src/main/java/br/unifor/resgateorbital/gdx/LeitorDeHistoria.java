package br.unifor.resgateorbital.gdx;

import br.unifor.resgateorbital.domain.historia.Historia;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Le a campanha de historia.json. */
public final class LeitorDeHistoria {
    private LeitorDeHistoria() {
    }

    public static Historia ler(FileHandle arquivo) {
        return interpretar(new JsonReader().parse(arquivo.readString("UTF-8")));
    }

    static Historia interpretar(JsonValue r) {
        Map<String, Historia.Personagem> personagens = new LinkedHashMap<>();
        for (JsonValue p = r.get("personagens").child; p != null; p = p.next) {
            personagens.put(p.name, new Historia.Personagem(p.getString("fundo"), p.getString("traje", null),
                    p.getString("pele", null), p.getString("cabelo", null), p.getString("robo", null),
                    p.getString("olho", null), p.getBoolean("oculos", false), p.getDouble("tom")));
        }
        Map<String, List<Historia.Cartao>> finais = new LinkedHashMap<>();
        for (JsonValue f = r.get("finais").child; f != null; f = f.next) {
            finais.put(f.name, lista(f, LeitorDeHistoria::cartao));
        }
        JsonValue e = r.get("escolha");
        Historia.Escolha escolha = new Historia.Escolha(e.getString("titulo"), e.getString("texto"),
                lista(e.get("opcoes"), o -> new Historia.Opcao(o.getString("id"), o.getString("rotulo"),
                        o.getString("detalhe"), falas(o.get("falas")))));
        return new Historia(r.getString("titulo"), personagens, lista(r.get("prologo"), LeitorDeHistoria::cartao),
                textos(r.get("atos")), lista(r.get("capitulos"), LeitorDeHistoria::capitulo), escolha, finais,
                lista(r.get("derrota"), LeitorDeHistoria::cartao),
                lista(r.get("segredos"), s -> new Historia.Segredo(s.getString("id"), s.getString("local"),
                        s.getDouble("l"), s.getDouble("n"), s.getString("modelo"), s.getString("titulo"),
                        s.getString("texto"))),
                lista(r.get("geradores"), g -> new Historia.Posicao(g.getString("id"), g.getString("local"),
                        g.getDouble("l"), g.getDouble("n"))),
                lista(r.get("melhorias"), m -> new Historia.Melhoria(m.getString("id"), m.getString("nome"),
                        m.getString("efeito"))));
    }

    private static Historia.Cartao cartao(JsonValue c) {
        return new Historia.Cartao(c.getString("titulo"), c.getString("texto"));
    }

    private static Historia.Capitulo capitulo(JsonValue c) {
        return new Historia.Capitulo(c.getString("id"), c.getInt("numero"), c.getInt("ato"), c.getString("titulo"),
                c.getString("local"), c.getString("tipo"), c.getInt("recompensa"), c.getString("imprevisto"),
                textos(c.get("requer")), c.getString("sinopse"), textos(c.get("prologo")),
                lista(c.get("npcs"), n -> new Historia.Npc(n.getString("id"), n.getString("nome"), n.getInt("cor"),
                        n.getString("local"), n.getDouble("l"), n.getDouble("n"), n.getBoolean("ferido", false))),
                lista(c.get("objetos"), o -> new Historia.Objeto(o.getString("id"), o.getString("tipo"),
                        o.getString("local"), o.getDouble("l"), o.getDouble("n"), o.getString("rotulo"))),
                lista(c.get("zeladores"), z -> new Historia.Robo(z.getString("local"), z.getDouble("l"),
                        z.getDouble("n"), z.getBoolean("guarda", false), z.getInt("desperta", 0))),
                lista(c.get("passos"), LeitorDeHistoria::passo), falas(c.get("epilogo")));
    }

    private static Historia.Passo passo(JsonValue p) {
        return new Historia.Passo(Historia.TipoPasso.valueOf(p.getString("tipo").toUpperCase()), p.getString("texto"),
                p.getString("local", null), textos(p.get("objetos")), textos(p.get("npcs")), p.getInt("n", 0),
                p.getString("perigo", null), p.getBoolean("fimPerigo", false), p.getDouble("tempo", 0),
                p.getBoolean("desperta", false), falas(p.get("falas")));
    }

    private static List<Historia.Fala> falas(JsonValue v) {
        return lista(v, f -> new Historia.Fala(f.getString(0), f.getString(1)));
    }

    private static List<String> textos(JsonValue v) {
        return lista(v, JsonValue::asString);
    }

    private static <T> List<T> lista(JsonValue v, Function<JsonValue, T> ler) {
        List<T> saida = new ArrayList<>();
        if (v != null) {
            for (JsonValue item = v.child; item != null; item = item.next) {
                saida.add(ler.apply(item));
            }
        }
        return saida;
    }
}

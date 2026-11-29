package br.unifor.resgateorbital.infrastructure;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Leitor e escritor mínimo de JSON, sem biblioteca externa (o cliente não usa Jackson nem Gson). */
final class Json {
    private final String texto;
    private int posicao;

    private Json(String texto) {
        this.texto = texto;
    }

    /** Devolve Map, List, String, Double, Boolean ou null; lança IllegalArgumentException se for inválido. */
    static Object ler(String texto) {
        Json leitor = new Json(texto);
        Object valor = leitor.valor(0);
        leitor.espacos();
        if (leitor.posicao != texto.length()) {
            throw new IllegalArgumentException("JSON com sobra no fim.");
        }
        return valor;
    }

    static String texto(String valor) {
        StringBuilder saida = new StringBuilder("\"");
        for (int i = 0; i < valor.length(); i++) {
            char c = valor.charAt(i);
            if (c == '"' || c == '\\') {
                saida.append('\\').append(c);
            } else if (c < 0x20) {
                saida.append(String.format("\\u%04x", (int) c));
            } else {
                saida.append(c);
            }
        }
        return saida.append('"').toString();
    }

    private Object valor(int nivel) {
        if (nivel > 20) {
            throw new IllegalArgumentException("JSON profundo demais.");
        }
        espacos();
        char c = atual();
        if (c == '{') {
            posicao++;
            Map<String, Object> mapa = new LinkedHashMap<>();
            if (!consumir('}')) {
                do {
                    espacos();
                    String chave = cadeia();
                    exigir(':');
                    mapa.put(chave, valor(nivel + 1));
                } while (consumir(','));
                exigir('}');
            }
            return mapa;
        }
        if (c == '[') {
            posicao++;
            List<Object> lista = new ArrayList<>();
            if (!consumir(']')) {
                do {
                    lista.add(valor(nivel + 1));
                } while (consumir(','));
                exigir(']');
            }
            return lista;
        }
        if (c == '"') {
            return cadeia();
        }
        if (texto.startsWith("true", posicao)) {
            posicao += 4;
            return Boolean.TRUE;
        }
        if (texto.startsWith("false", posicao)) {
            posicao += 5;
            return Boolean.FALSE;
        }
        if (texto.startsWith("null", posicao)) {
            posicao += 4;
            return null;
        }
        int inicio = posicao;
        while (posicao < texto.length() && "+-.eE0123456789".indexOf(texto.charAt(posicao)) >= 0) {
            posicao++;
        }
        return Double.valueOf(texto.substring(inicio, posicao));
    }

    private String cadeia() {
        if (atual() != '"') {
            throw new IllegalArgumentException("Esperado um texto na posição " + posicao);
        }
        posicao++;
        StringBuilder saida = new StringBuilder();
        while (true) {
            char c = atual();
            posicao++;
            if (c == '"') {
                return saida.toString();
            }
            if (c != '\\') {
                saida.append(c);
                continue;
            }
            char escape = atual();
            posicao++;
            switch (escape) {
                case 'n' -> saida.append('\n');
                case 'r' -> saida.append('\r');
                case 't' -> saida.append('\t');
                case 'b' -> saida.append('\b');
                case 'f' -> saida.append('\f');
                case 'u' -> {
                    if (posicao + 4 > texto.length()) {
                        throw new IllegalArgumentException("Escape incompleto.");
                    }
                    saida.append((char) Integer.parseInt(texto.substring(posicao, posicao + 4), 16));
                    posicao += 4;
                }
                default -> saida.append(escape);
            }
        }
    }

    private char atual() {
        if (posicao >= texto.length()) {
            throw new IllegalArgumentException("JSON terminou antes da hora.");
        }
        return texto.charAt(posicao);
    }

    private void espacos() {
        while (posicao < texto.length() && Character.isWhitespace(texto.charAt(posicao))) {
            posicao++;
        }
    }

    private boolean consumir(char c) {
        espacos();
        if (posicao < texto.length() && texto.charAt(posicao) == c) {
            posicao++;
            return true;
        }
        return false;
    }

    private void exigir(char c) {
        if (!consumir(c)) {
            throw new IllegalArgumentException("Esperado '" + c + "' na posição " + posicao);
        }
    }
}

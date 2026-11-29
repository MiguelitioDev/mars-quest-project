package br.unifor.resgateorbital.servidor.erro;

import java.util.List;

public record ErroPadrao(String codigo, String mensagem, List<CampoErro> campos) {

    public static ErroPadrao simples(String codigo, String mensagem) {
        return new ErroPadrao(codigo, mensagem, List.of());
    }

    public record CampoErro(String campo, String erro) {
    }
}

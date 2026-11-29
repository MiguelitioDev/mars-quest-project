package br.unifor.resgateorbital.servidor.erro;

import org.springframework.http.HttpStatus;

public class ErroApiException extends RuntimeException {

    private final HttpStatus status;
    private final String codigo;

    public ErroApiException(HttpStatus status, String codigo, String mensagem) {
        super(mensagem);
        this.status = status;
        this.codigo = codigo;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCodigo() {
        return codigo;
    }
}

package br.unifor.resgateorbital.servidor.erro;

import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class TratadorGlobalDeErros {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroPadrao> tratarValidacao(MethodArgumentNotValidException ex) {
        List<ErroPadrao.CampoErro> campos = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> new ErroPadrao.CampoErro(
                        err.getField(),
                        err.getDefaultMessage() != null ? err.getDefaultMessage() : "inválido"
                ))
                .toList();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErroPadrao("VALIDACAO", "Dados inválidos", campos));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroPadrao> tratarCorpoInvalido(HttpMessageNotReadableException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErroPadrao.simples("VALIDACAO", "Corpo da requisição inválido"));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroPadrao> tratarParametroInvalido(MethodArgumentTypeMismatchException ex) {
        String campo = ex.getName() != null ? ex.getName() : "parametro";
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErroPadrao(
                        "VALIDACAO",
                        "Parâmetro inválido",
                        List.of(new ErroPadrao.CampoErro(campo, "valor inválido"))
                ));
    }

    @ExceptionHandler(ErroApiException.class)
    public ResponseEntity<ErroPadrao> tratarErroApi(ErroApiException ex) {
        return ResponseEntity.status(ex.getStatus())
                .body(ErroPadrao.simples(ex.getCodigo(), ex.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroPadrao> tratarConflitoIntegridade(DataIntegrityViolationException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErroPadrao.simples("CONFLITO", "Conflito de dados"));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErroPadrao> tratarNaoEncontrado(NoResourceFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErroPadrao.simples("NAO_ENCONTRADO", "Recurso não encontrado"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroPadrao> tratarErroInterno(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErroPadrao.simples("ERRO_INTERNO", "Erro interno do servidor"));
    }
}

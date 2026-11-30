package br.unifor.resgateorbital.gdx;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TextosDoCelularTest {
    /* No celular o jogo usa a fonte da libGDX, que só desenha os caracteres do Latin-1. */
    @Test
    void historiaUsaSomenteCaracteresQueOCelularDesenha() throws IOException {
        String historia = new String(Files.readAllBytes(Path.of("assets/historia.json")), StandardCharsets.UTF_8);
        String semDesenho = historia.codePoints().filter(c -> c > 0xFF).distinct()
                .mapToObj(c -> new String(Character.toChars(c))).collect(Collectors.joining(" "));
        assertEquals("", semDesenho);
    }
}

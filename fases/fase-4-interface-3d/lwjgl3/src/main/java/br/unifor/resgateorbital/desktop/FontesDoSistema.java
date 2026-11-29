package br.unifor.resgateorbital.desktop;

import br.unifor.resgateorbital.gdx.Fontes;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Gera as fontes do jogo a partir das fontes instaladas no computador, na hora de abrir. Nada de fonte e
 * guardado no repositorio.
 */
final class FontesDoSistema {
    private FontesDoSistema() {
    }

    /** @return a pasta com os arquivos, ou nulo se nao deu para gerar (o jogo usa a fonte da libGDX) */
    static String gerar() {
        try {
            File pasta = Files.createTempDirectory("resgate-orbital-fontes").toFile();
            pasta.deleteOnExit();
            List<String> instaladas = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getAvailableFontFamilyNames());
            String titulo = instaladas.contains("Bahnschrift") ? "Bahnschrift" : Font.SANS_SERIF;
            String corpo = instaladas.contains("Segoe UI") ? "Segoe UI" : Font.SANS_SERIF;
            criar(pasta, "pequena", new Font(corpo, Font.PLAIN, 1), 13.5f);
            criar(pasta, "media", new Font(corpo, Font.PLAIN, 1), 15.5f);
            criar(pasta, "texto", new Font(corpo, Font.PLAIN, 1), 18.5f);
            criar(pasta, "titulo", new Font(titulo, Font.BOLD, 1), 21);
            criar(pasta, "grande", new Font(titulo, Font.BOLD, 1), 34);
            criar(pasta, "enorme", new Font(titulo, Font.BOLD, 1), 62);
            return pasta.getAbsolutePath().replace('\\', '/');
        } catch (IOException | RuntimeException | Error e) {
            System.out.println("Fontes do sistema indisponiveis: " + e);
            return null;
        }
    }

    private static void criar(File pasta, String nome, Font base, float tamanho) throws IOException {
        Font fonte = base.deriveFont(tamanho * Fontes.AMPLIACAO);
        StringBuilder letras = new StringBuilder();
        for (char c = 32; c < 256; c++) {
            if (c < 127 || c > 160) {
                letras.append(c);
            }
        }
        letras.append("‘’“”…–—•");
        // A folha precisa caber todas as letras no tamanho ampliado.
        float real = tamanho * Fontes.AMPLIACAO;
        int lado = real > 70 ? 2048 : real > 28 ? 1024 : 512;
        BufferedImage imagem = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = imagem.createGraphics();
        g.setFont(fonte);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setColor(Color.WHITE);
        FontMetrics m = g.getFontMetrics();
        int linha = m.getAscent() + m.getDescent();
        StringBuilder caracteres = new StringBuilder();
        FontRenderContext contexto = g.getFontRenderContext();
        int x = 2;
        int y = 2;
        for (int k = 0; k < letras.length(); k++) {
            char c = letras.charAt(k);
            int avanco = m.charWidth(c);
            GlyphVector desenho = fonte.createGlyphVector(contexto, String.valueOf(c));
            Rectangle area = desenho.getPixelBounds(contexto, 0, 0);
            int largura = area.width == 0 ? 0 : area.width + 2;
            int alturaDaLetra = area.height == 0 ? 0 : area.height + 2;
            if (x + largura + 2 > lado) {
                x = 2;
                y += linha + 4;
            }
            if (largura > 0) {
                g.drawGlyphVector(desenho, x + 1 - area.x, y + 1 - area.y);
            }
            caracteres.append("char id=").append((int) c).append(" x=").append(x).append(" y=").append(y)
                    .append(" width=").append(largura).append(" height=").append(alturaDaLetra)
                    .append(" xoffset=").append(area.x - 1).append(" yoffset=").append(m.getAscent() + area.y - 1)
                    .append(" xadvance=").append(avanco).append(" page=0 chnl=0\n");
            x += largura + 3;
        }
        g.dispose();
        ImageIO.write(imagem, "png", new File(pasta, nome + ".png"));
        String descricao = "info face=\"" + nome + "\" size=" + Math.round(tamanho * Fontes.AMPLIACAO)
                + " padding=0,0,0,0 spacing=1,1\n"
                + "common lineHeight=" + Math.round(linha * 1.08f) + " base=" + m.getAscent() + " scaleW=" + lado
                + " scaleH=" + lado + " pages=1 packed=0\n"
                + "page id=0 file=\"" + nome + ".png\"\n"
                + "chars count=" + letras.length() + "\n" + caracteres;
        Files.write(new File(pasta, nome + ".fnt").toPath(), descricao.getBytes(StandardCharsets.UTF_8));
        for (File f : new File[] {new File(pasta, nome + ".png"), new File(pasta, nome + ".fnt")}) {
            f.deleteOnExit();
        }
    }
}

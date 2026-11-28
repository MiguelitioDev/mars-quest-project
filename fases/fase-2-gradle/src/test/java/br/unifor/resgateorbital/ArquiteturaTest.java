package br.unifor.resgateorbital;

import br.unifor.resgateorbital.application.*;
import br.unifor.resgateorbital.domain.*;
import java.io.File;
import java.nio.file.*;
import java.util.*;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ArquiteturaTest {
    private static final Path FONTES=Path.of("src/main/java");
    private static String normalizar(String texto) { return texto.replace("\r\n","\n"); }

    @Test void migracaoMantemTodosOsFontesDaFase1() throws Exception {
        var anterior=Path.of("../fase-1-refatoracao/src/main/java");
        try(var arquivos=Files.walk(FONTES)) {
            var fontes=arquivos.filter(p->p.toString().endsWith(".java")).toList();
            assertEquals(38,fontes.size());
            for(var arquivo:fontes) {
                var relativo=FONTES.relativize(arquivo);
                assertEquals(normalizar(Files.readString(anterior.resolve(relativo))),
                        normalizar(Files.readString(arquivo)),relativo.toString());
            }
        }
    }

    @Test void dominioEAplicacaoNaoDependemDeApresentacaoOuInfraestrutura() throws Exception {
        try(var arquivos=Files.walk(FONTES)) {
            for(var arquivo:arquivos.filter(p->p.toString().endsWith(".java")).toList()) {
                var codigo=Files.readString(arquivo);
                var caminho=arquivo.toString().replace('\\','/');
                if(caminho.contains("/domain/") || caminho.contains("/application/")) {
                    assertFalse(codigo.contains("com.badlogic"),arquivo.toString());
                    assertFalse(codigo.contains("import br.unifor.resgateorbital.infrastructure"),arquivo.toString());
                    assertFalse(codigo.contains("import br.unifor.resgateorbital.console"),arquivo.toString());
                    assertFalse(codigo.contains("System.out"),arquivo.toString());
                    assertFalse(codigo.contains("Instant.now") || codigo.contains("Thread.sleep"),arquivo.toString());
                }
                if(caminho.contains("/domain/"))
                    assertFalse(codigo.contains("import br.unifor.resgateorbital.application"),arquivo.toString());
            }
        }
    }

    @Test void todosOsTiposPublicosDoContratoExistemNoPacoteExato() throws Exception {
        String contrato=Files.readString(Path.of("../../docs/CONTRATO_DOMINIO.md"));
        String cerca=String.valueOf((char)96).repeat(3);
        int quantidade=0;
        for(String pacote:List.of("domain","application")) {
            var bloco=Pattern.compile("(?s)## "+pacote+"\\s+"+cerca+"java\\s+(.*?)"+cerca).matcher(contrato);
            assertTrue(bloco.find());
            var tipo=Pattern.compile("public (?:(?:sealed|final) )?(?:record|class|interface|enum) (\\w+)").matcher(bloco.group(1));
            while(tipo.find()) {
                assertNotNull(Class.forName("br.unifor.resgateorbital."+pacote+"."+tipo.group(1)));
                quantidade++;
            }
        }
        assertEquals(33,quantidade);
    }

    @Test void sessaoCampanhaEAdaptadoresPreservamAssinaturasPublicas() throws Exception {
        assertEquals(SessaoDeJogo.class,SessaoDeJogo.class.getMethod("nova",OfertaDeMissao.class,Dificuldade.class,Map.class,long.class).getReturnType());
        SessaoDeJogo.class.getConstructor(OfertaDeMissao.class,Dificuldade.class,Map.class,long.class,Random.class);
        assertEquals(VisaoDaPartida.class,SessaoDeJogo.class.getMethod("visao").getReturnType());
        assertEquals(ResultadoDaMissao.class,SessaoDeJogo.class.getMethod("resultado").getReturnType());
        SessaoDeJogo.class.getMethod("executar",Acao.class);
        SessaoDeJogo.class.getMethod("atualizar",float.class);
        SessaoDeJogo.class.getMethod("aoEvento",Consumer.class);
        Campanha.class.getConstructor(ProgressoRepository.class);
        Campanha.class.getMethod("comprar",Melhoria.class);
        for(String tipo:List.of("RankingLocalJson","ProgressoLocalJson"))
            Class.forName("br.unifor.resgateorbital.infrastructure."+tipo).getConstructor(File.class);
        assertTrue(Acao.class.isSealed()); assertTrue(EventoJogo.class.isSealed());
    }

    @Test void nomesEOrdemDosCamposDosSnapshotsSeguemContrato() {
        Map<Class<?>,String> campos=Map.of(
                Vetor3.class,"x,y,z",
                JogadorVisao.class,"posicao,velocidade,orientacaoGraus,estado,vida,vidaMaxima,oxigenio,cambaleando",
                NaveVisao.class,"posicao,velocidade,orientacaoGraus,combustivel,combustivelMaximo,casco,cascoMaximo,energia,ancorada,distanciaRestante",
                PassageiroVisao.class,"id,tipo,posicao,condicao,situacao,oxigenio",
                VisaoDaPartida.class,"local,dificuldade,semente,tipoMissao,etapa,jogador,nave,passageiros,aliens,objetos,imprevistos,noite,mapaRevelado,pontuacao,tempoDecorrido,status",
                OfertaDeMissao.class,"id,tipo,local,creditos,chaveFala",
                ResultadoDaMissao.class,"status,pontuacao,creditos,resgatados,duracaoSegundos",
                ProgressoDaCampanha.class,"creditos,melhorias,locaisConcluidos,missoesFracassadas");
        campos.forEach((tipo,esperado)->assertEquals(List.of(esperado.split(",")),
                Arrays.stream(tipo.getRecordComponents()).map(c->c.getName()).toList(),tipo.getSimpleName()));
    }
}

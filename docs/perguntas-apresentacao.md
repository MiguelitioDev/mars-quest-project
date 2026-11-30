# Respostas para as perguntas da apresentação

Respostas curtas, baseadas no código. Abra o arquivo citado se o professor pedir para ver.

### Como as responsabilidades mudaram entre a versão console e a gráfica?

No console (Fases 0 a 2), `ConsoleJogo` lê comandos, chama `SessaoDeJogo` e imprime. Na versão gráfica, a leitura
passa a ser teclado, mouse e toque, e o desenho fica em `gdx/` (interface e render). As regras continuam fora da
tela. O jogo 3D ganhou regras próprias em `domain/{geo,anim,mundo,jogo,historia}`, porque o mundo deixou de ser um
terreno plano com comandos de texto.

### Onde ficam as regras de negócio? Como os testes mostram que não dependem da interface?

Em `domain/` e `application/`. Os testes JUnit dessas camadas rodam sem abrir janela nem inicializar a libGDX, e
`tools/Verificar.java` falha se alguma classe de regra importar `com.badlogic`. Na Fase 2, `ArquiteturaTest` também
impede que regras importem console ou infraestrutura.

### Qual a diferença entre o cliente libGDX e o servidor Spring Boot?

São projetos separados, cada um com o próprio Gradle Wrapper. O cliente desenha e roda o jogo. O servidor guarda
usuários, partidas e ranking em H2 e expõe uma API REST. Eles só conversam por HTTP e JSON; o servidor não executa a
simulação do jogo.

### Como o cliente fala com a API? E se o servidor estiver fora?

Pela interface `RankingGlobal`, implementada por `RankingGlobalHttp` com `HttpURLConnection` (disponível também no
Android). As chamadas são assíncronas para não travar o desenho. Se não houver conexão, a falha chega como
`FalhaDoRanking("SEM_CONEXAO", ...)`, a tela avisa e o ranking local em arquivo continua funcionando.

### Por que a senha é guardada como hash? Onde o token é validado?

Para que um vazamento do banco não revele senhas. `AuthService` grava o resultado do `BCryptPasswordEncoder` e compara
com `matches`. O login devolve um JWT. `FiltroDeToken` lê o cabeçalho `Authorization: Bearer`, valida pelo
`JwtService` e confere se o usuário existe. Cadastro, login, saúde e consulta do ranking são públicos; o resto exige
token. O segredo vem da variável `MISSAOMARTE_JWT_SEGREDO`, sem valor padrão.

### O que é um DTO e por que usar?

É um objeto só para transportar dados da API, como os records de `servidor/dto`. Ele define e valida o contrato
(`@NotNull`, `@Min`) e evita expor entidades JPA, que carregam campos como o hash da senha.

### Como o jogo reaproveita código entre PC e Android?

O módulo `core` tem regras, interface e render. `lwjgl3` só abre a janela no PC; `android` só cria a Activity e liga
os controles por toque (`ControlesDeToque`). Os sombreadores são os mesmos: `AdaptadorDeSombreador` troca o cabeçalho
para a versão do celular.

### Qual decisão de arquitetura facilitou a melhoria da equipe?

Separar regras da tela. Armas, chefão, clima e embarque entraram como classes de domínio (`Arsenal`, `Chefao`,
`Clima`, `Equipe`) com testes próprios, e a tela só passou a desenhar o que elas informam.

### O que fariam diferente com mais tempo?

- Fazer o jogo 3D usar `SessaoDeJogo` em vez de manter dois conjuntos de regras.
- Testar no Android desde a primeira fase: o jogo compilava e todos os testes passavam, mas o APK fechava ao abrir,
  e só o emulador mostrou.
- Validar a pontuação no servidor.
- Proteger a branch `main` exigindo aprovação antes do merge.

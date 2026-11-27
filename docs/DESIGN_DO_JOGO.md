# Design do Jogo — Resgate Orbital (primeira versão)

Fonte única das ideias e dos números. Os nomes de código estão em `CONTRATO_DOMINIO.md`. Ajustes de equilíbrio são esperados; mude aqui e no contrato no mesmo PR.

## 1. Visão
Resgate em Marte e arredores, em 3D low-poly. O jogador começa **dentro da nave**, recebe missões do **Professor**, decola, atravessa o espaço desviando de asteroides, pousa, desce, resgata profissionais, volta e melhora a nave.

| Referência | O que inspira (sem copiar assets, nomes ou telas) |
|---|---|
| No Man's Sky | planetas coloridos, pousar e decolar, explorar a pé, HUD limpo |
| Astroneer | formas arredondadas e "gordinhas", paleta suave, astronautas simpáticos |
| Fall Guys | movimento divertido e elástico: inércia, achatar e esticar, tropeço; **leve**, porque são astronautas |

## 2. Fluxo
```
Tela inicial (dentro da nave)  ── andar até o painel ──► Missões (Professor) · Melhorias · Tutorial · Ranking · Servidor
Missão: 1 DECOLAGEM → 2 DESLOCAMENTO → 3 ATERRISSAGEM → 4 EMBARQUE → 5 RETORNO → Resultado (créditos) → volta à nave
```
Campanha: **vitória** ao concluir pelo menos uma missão em cada um dos 8 locais; **derrota** ao acumular 3 missões fracassadas.

## 3. Locais (1 base, 5 regiões de Marte, 2 luas, 1 estação)
A Base Ares é uma das 5 regiões e também o ponto de partida. Gravidades das luas são **valores de jogo** (as reais são quase nulas; dizer isso no tutorial e no relatório).

| Local | Gravidade (m/s²) | Atrito | Arrasto da nave | Perigos próprios |
|---|---|---|---|---|
| Base Ares (ferro) | 3,7 | 1,0 | 0,8 | poeira de óxido de ferro nos equipamentos e sensores; abastecimento e manutenção |
| Olympus Mons (montanha) | 3,7 | 1,0 | 0,8 | terreno inclinado, pouso e embarque difíceis, deslizamentos |
| Valles Marineris (cânions) | 3,7 | 1,0 | 0,8 | poucos pontos de pouso, queda de rochas, dano ao trem de pouso, comunicação ruim |
| Polo Sul (gelo) | 3,7 | 0,35 | 0,8 | frio extremo, falha de motor, mais energia de aquecimento, hipotermia, pouso no gelo |
| Planície de Hellas (tempestade) | 3,7 | 1,0 | 0,8 | tempestade de poeira, baixa visibilidade, sem energia solar, difícil achar passageiros |
| Fobos (lua) | 1,0 | 0,8 | 0,1 | rochas e crateras, ancorar a nave, passageiros com dificuldade, estações de mineração |
| Deimos (lua) | 0,7 | 0,8 | 0,1 | mais distante (planejar combustível), ancorar, transporte de cientistas |
| Estação Orbital Marte I | 0,5 | 0,9 | 0,05 | acoplamento com risco de colisão, reabastecimento, manutenção, resgate de astronautas |

**Luas irregulares:** Fobos e Deimos aparecem como corpos de formato irregular (modelo próprio) no mapa e no céu, com terreno cheio de crateras ao pousar. **Bases em órbita:** a Estação Orbital e satélites aparecem circulando Marte no mapa e no céu.

## 4. Personagens e passageiros
- **Jogadores iniciais:** três astronautas com as características faciais dos devs (Miguel, Carlos, Lucas), em estilo low-poly/pixel. Escolha na tela inicial; só aparência.
- **Professor (oferece as missões):** NPC dentro da nave, com a cara do professor **somente se ele autorizar**; até lá, visual genérico.
- **A resgatar:** Professor, Engenheiro, Astronauta, Cientista. Condições: bem, ferido, hipotermia, sem oxigênio. Em **regiões de Marte** o oxigênio de quem espera é **ilimitado**; nas luas e na estação há reserva limitada.
- Resgatado **acompanha** o jogador e embarca quando ele entra na nave. Ferido reduz a velocidade do grupo.

## 5. Recursos (gerenciamento)
| Recurso | Máx | Gasta | Recupera |
|---|---|---|---|
| Combustível | 100 | decolar e voar | geradores de CO₂ (+25), base |
| Energia | 100 | aquecimento à noite e no Polo Sul | sol (nave pousada de dia), base |
| Oxigênio do jogador | 100 | fora da nave | dentro da nave |
| Casco | 100 | asteroides, pouso forte, rochas | manutenção na base e na estação |
| Créditos | — | melhorias, reparo | recompensas de missão e rovers |

**Peso:** custo de decolar = (10 + 0,5 × pessoas a bordo) × gravidade × 0,2. **Sem atmosfera** nas luas: a nave quase não freia (continua deslizando até contraimpulso); em Marte o arrasto a segura. Nas luas e na estação é preciso **ancorar** antes de sair.
**Dia e noite:** ciclo de 240 s (150 dia, 90 noite). O **frio noturno** em Marte gasta energia; sem energia, quem está fora toma dano.

## 6. Missões, objetos e recompensas
| Tipo | Objetivo | Créditos base |
|---|---|---|
| Transporte | levar passageiros do local à base | 100 |
| Resgate | encontrar e trazer profissionais isolados | 150 |
| Evacuação | retirar todos antes que um imprevisto grave piore | 200 |

- **Geradores de CO₂:** produzem combustível; interagir coleta.
- **Rovers:** ao recuperar um rover danificado, o jogador ganha **mapas** (posição dos passageiros) e **dados** (+50 créditos).
- Aliens e asteroides continuam presentes (comportamento herdado do console).

## 7. Imprevistos (10)
| # | Imprevisto | Etapas | Locais com mais chance | Efeito |
|---|---|---|---|---|
| 1 | Falha no motor | 1, 5 | Polo Sul | empuxo −50% por 8 s |
| 2 | Tempestade de poeira | 2, 3, 4 | Hellas | visão curta, sem recarga solar |
| 3 | Chuva de asteroides | 2, 5 | todos | o dobro de asteroides por 15 s |
| 4 | Poeira nos sensores | 3, 4 | Base Ares | mapa e bússola somem até limpar (interagir na nave) |
| 5 | Queda de rochas | 3, 4 | Valles | dano ao casco e ao jogador próximo |
| 6 | Deslizamento | 3, 4 | Olympus Mons | empurra o jogador, dano ao casco |
| 7 | Perda de comunicação | 4 | Valles, luas | objetivo oculto por 20 s |
| 8 | Vazamento de combustível | 2, 5 | todos | −1 combustível/s até consertar (interagir) |
| 9 | Passageiro ferido | 4 | todos | um passageiro fica ferido (grupo mais lento) |
| 10 | Frio extremo | 4, 5 | Polo Sul, noite | energia gasta em dobro, risco de hipotermia |

Chance por etapa: Fácil 20% · Normal 35% · Difícil 50%.

## 8. Melhorias da nave
Tanque (+25 combustível máx) · Casco (+25) · Trem de pouso (dano de pouso −50%) · Aquecedor (energia de frio −50%). Nível 1 = 150 créditos, nível 2 = 300. Créditos iniciais: 100.

## 9. Interface e apresentação
- **Tela inicial dentro da nave:** o jogador anda e usa o painel (missões, melhorias, ranking, servidor) e a **aba Tutorial** (movimento, nave, recursos, perigos, controles de teclado e toque).
- **Caixa de diálogo:** retrato **pixelado** do personagem, nome, texto que aparece letra a letra e **som de fala curto por personagem** (estilo dos jogos retrô tipo Undertale; sons sintetizados por nós).
- **Movimento:** aceleração e frenagem suaves, escorrega no gelo, tropeça em quedas fortes; achatar/esticar e balanço no modelo.

## 10. Prioridades (se o prazo apertar, corta-se de baixo para cima)
- **P0 (nota):** fluxo de missão em 5 etapas, base + 4 regiões, andar, entrar/sair, resgate, 3 tipos de missão, combustível/oxigênio/casco, vitória/derrota, servidor com ranking, Android.
- **P1 (primeira versão):** luas, estação, 10 imprevistos, energia e noite, geradores, rovers, créditos e melhorias, nave por dentro, diálogos, tutorial.
- **P2 (polimento):** rostos dos devs com fidelidade, visual das bases orbitando e luas irregulares no mapa, efeitos de achatar/esticar mais ricos.

Tudo está no contrato desde o início; a prioridade define a **ordem** de implementação dentro de cada sprint.

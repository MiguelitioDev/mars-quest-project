package br.unifor.resgateorbital.gdx.render;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

/** Todos os programas GLSL do jogo. */
public final class Sombreadores {
    private Sombreadores() {
    }

    private static final String RUIDO = """
            float roHash(vec3 p) { p = mod(p, 289.0); p = fract(p * 0.1031); p += dot(p, p.yzx + 33.33);
                return fract((p.x + p.y) * p.z); }
            float roRuido(vec3 x) { vec3 i = floor(x), f = fract(x); f = f * f * (3.0 - 2.0 * f);
                return mix(mix(mix(roHash(i), roHash(i + vec3(1,0,0)), f.x), mix(roHash(i + vec3(0,1,0)), roHash(i + vec3(1,1,0)), f.x), f.y),
                    mix(mix(roHash(i + vec3(0,0,1)), roHash(i + vec3(1,0,1)), f.x), mix(roHash(i + vec3(0,1,1)), roHash(i + vec3(1,1,1)), f.x), f.y), f.z); }
            """;

    /* Mapeamento de tons e correcao de gama no fim de cada programa. */
    private static final String SAIDA = """
            vec3 tons(vec3 c) { c *= u_exposicao;
                c = clamp((c * (2.51 * c + 0.03)) / (c * (2.43 * c + 0.59) + 0.14), 0.0, 1.0);
                return pow(c, vec3(0.4545)); }
            """;

    private static final String SOLIDO_V = """
            #version 120
            attribute vec3 a_pos; attribute vec3 a_nor; attribute vec4 a_cor;
            uniform mat4 u_projVista; uniform mat4 u_modelo;
            varying vec3 vRel; varying vec3 vN; varying vec4 vCor; varying vec3 vLocal;
            void main() {
                vec4 w = u_modelo * vec4(a_pos, 1.0);
                vRel = w.xyz; vN = (u_modelo * vec4(a_nor, 0.0)).xyz; vCor = a_cor; vLocal = a_pos;
                gl_Position = u_projVista * w;
            }
            """;

    /* Estilos: 0 objeto, 1 terreno de Marte, 2 asteroide, 3 lua. Posicoes relativas a camera. */
    private static final String SOLIDO_F = """
            #version 120
            varying vec3 vRel; varying vec3 vN; varying vec4 vCor; varying vec3 vLocal;
            uniform vec3 u_sol; uniform vec3 u_solCor; uniform vec3 u_ceuCor; uniform vec3 u_chaoCor; uniform vec3 u_cima;
            uniform vec3 u_nevoaCor; uniform float u_nevoaDens; uniform float u_exposicao; uniform float u_brilho;
            uniform vec3 u_lampPos[4]; uniform vec3 u_lampCor[4];
            uniform vec3 u_centroMarte; uniform vec3 u_camGrao; uniform float u_limbo; uniform float u_tempo;
            uniform vec3 u_tempDir; uniform float u_tempAlta; uniform int u_estilo; uniform vec3 u_farolDir; uniform float u_farol;
            uniform sampler2D u_sombra; uniform mat4 u_luz; uniform float u_temSombra; uniform float u_contorno;
            uniform sampler2D u_detalhe; uniform float u_textura;
            float desempacotar(vec4 c) { return dot(c, vec4(1.0, 1.0 / 255.0, 1.0 / 65025.0, 1.0 / 16581375.0)); }
            // 1 no sol, 0 na sombra; a borda e suavizada com varias leituras.
            float luzDoSol(vec3 n) {
                if (u_temSombra < 0.5) return 1.0;
                vec4 p = u_luz * vec4(vRel + n * 0.16, 1.0);
                vec3 c = p.xyz * 0.5 + 0.5;
                if (c.x <= 0.0 || c.x >= 1.0 || c.y <= 0.0 || c.y >= 1.0 || c.z >= 1.0) return 1.0;
                // Faces quase de lado para o sol precisam de mais folga, ou ficam listradas.
                float fundo = c.z - (0.0007 + 0.002 * (1.0 - max(dot(n, u_sol), 0.0)));
                float passo = 1.2 / 2048.0;
                float s = 0.0;
                for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++)
                    s += step(fundo, desempacotar(texture2D(u_sombra, c.xy + vec2(float(i), float(j)) * passo)));
                float borda = smoothstep(0.38, 0.5, max(abs(c.x - 0.5), abs(c.y - 0.5)));
                return mix(s / 9.0, 1.0, borda);
            }
            """ + RUIDO + SAIDA + """
            // Textura de solo e rocha aplicada pelos tres eixos do mundo, sem precisar de coordenadas na malha.
            vec2 detalheEm(vec3 p, vec3 peso) {
                return texture2D(u_detalhe, p.yz).rg * peso.x + texture2D(u_detalhe, p.xz).rg * peso.y
                        + texture2D(u_detalhe, p.xy).rg * peso.z;
            }
            void main() {
                vec3 n = normalize(vN);
                vec3 cor = vCor.rgb;
                float dist = length(vRel);
                vec3 v = -vRel / max(dist, 0.001);
                vec3 luz;
                if (u_estilo == 2) {
                    float grao = roRuido(vLocal * 0.55) * 0.65 + roRuido(vLocal * 1.7) * 0.35;
                    vec3 relevo = vec3(roRuido(vLocal * 0.8), roRuido(vLocal * 0.8 + 11.0), roRuido(vLocal * 0.8 + 23.0)) - 0.5;
                    n = normalize(n + relevo * 0.55);
                    float direta = max(dot(n, u_sol), 0.0);
                    float contra = pow(max(dot(-v, u_sol), 0.0), 2.0);
                    float borda = pow(1.0 - max(dot(n, v), 0.0), 3.0);
                    vec3 base = vec3(0.022, 0.025, 0.032) * (0.4 + grao * 1.3);
                    vec3 c = base * 0.45 + base * direta * vec3(7.0, 10.0, 15.0);
                    c += vec3(0.10, 0.30, 0.62) * borda * (0.12 + contra * 1.1) * (0.25 + direta) * (0.6 + grao);
                    c = mix(c, vec3(0.0045, 0.017, 0.042), 1.0 - exp(-dist * 0.00032));
                    gl_FragColor = vec4(tons(c), 1.0);
                    return;
                }
                float dia = 1.0;
                vec3 ambiente = mix(u_chaoCor, u_ceuCor, 0.5 + 0.5 * dot(n, u_cima));
                vec3 sol = u_solCor;
                if (u_estilo == 1) {
                    vec3 mundo = u_camGrao + vRel;
                    vec3 radial = normalize(vRel - u_centroMarte);
                    dia = smoothstep(-0.14, 0.26, dot(radial, u_sol));
                    // Tudo o que e detalhe se apaga aos poucos com a distancia, ate sobrar a cor media.
                    float altura = length(vRel - u_centroMarte) - 4000.0;
                    float parede = smoothstep(0.05, 0.26, 1.0 - dot(n, radial)) * (1.0 - vCor.a);
                    float manchas = 1.0 - smoothstep(350.0, 900.0, dist);
                    float escuras = smoothstep(0.56, 0.74, roRuido(mundo / 62.0 + vec3(0, 11, 0)));
                    cor = mix(cor, vec3(0.093, 0.0285, 0.0147), escuras * 0.5 * manchas * (1.0 - vCor.a));
                    float claras = smoothstep(0.6, 0.8, roRuido(mundo / 34.0 + vec3(5, 0, 0)));
                    cor = mix(cor, vec3(0.60, 0.33, 0.21), claras * 0.3 * manchas * (1.0 - vCor.a));
                    if (parede > 0.0) {
                        float onda = roRuido(mundo / 120.0) * 3.0 + roRuido(mundo / 31.0) * 1.2;
                        float larga = 0.5 + 0.5 * sin(altura * 0.115 + onda);
                        float fina = 0.5 + 0.5 * sin(altura * 0.47 + onda * 2.3);
                        float faixa = mix(larga, larga * 0.65 + fina * 0.35, 1.0 - smoothstep(120.0, 420.0, dist));
                        vec3 rocha = mix(vec3(0.130, 0.029, 0.0145), vec3(0.443, 0.184, 0.076),
                                smoothstep(0.15, 0.95, faixa) * 0.92);
                        cor = mix(cor, rocha, parede);
                    }
                    float grao = 1.0 - smoothstep(60.0, 260.0, dist);
                    cor *= 1.0 + (roRuido(mundo * 0.31) - 0.5) * 0.22 * grao;
                    cor *= 0.88 + roRuido(mundo * 0.085) * 0.24 * (1.0 - smoothstep(500.0, 1200.0, dist))
                            + 0.12 * smoothstep(500.0, 1200.0, dist);
                    if (u_textura > 0.5) {
                        vec3 peso = pow(abs(n), vec3(4.0));
                        peso /= peso.x + peso.y + peso.z;
                        vec2 fino = detalheEm(mundo * 0.23, peso);
                        vec2 largo = detalheEm(mundo * 0.031, peso);
                        float de_perto = mix(fino.r, fino.g, parede) - 0.5;
                        float de_longe = mix(largo.r, largo.g, parede) - 0.5;
                        cor *= 1.0 + de_perto * 0.75 * (1.0 - smoothstep(30.0, 140.0, dist)) + de_longe * 0.55;
                    } else {
                        float perto = 1.0 - smoothstep(25.0, 130.0, dist);
                        if (perto > 0.0) cor *= 1.0 + (roRuido(mundo * 1.4) * 0.55 + roRuido(mundo * 4.6) * 0.45 - 0.5) * 0.5 * perto;
                    }
                    float ang = acos(clamp(dot(radial, u_tempDir), -1.0, 1.0));
                    float temp = smoothstep(0.21, 0.035, ang) * u_tempAlta;
                    if (temp > 0.0) {
                        vec3 q = radial * 34.0 + vec3(sin(ang * 55.0 - u_tempo * 0.35), cos(ang * 38.0 + u_tempo * 0.2), 0.0);
                        float giro = roRuido(q) * 0.65 + roRuido(q * 2.7 + u_tempo * 0.05) * 0.35;
                        cor = mix(cor, vec3(0.30, 0.074, 0.018) * (0.45 + giro * 1.1), temp * smoothstep(0.2, 0.75, giro + 0.2));
                    }
                    ambiente = mix(ambiente, ambiente * mix(0.12, 1.0, dia), 1.0 - u_limbo * 0.5);
                    ambiente += vec3(0.012, 0.014, 0.024);
                    sol *= dia;
                }
                float aoSol = luzDoSol(n);
                luz = ambiente + sol * max(dot(n, u_sol), 0.0) * aoSol;
                for (int i = 0; i < 4; i++) {
                    vec3 l = u_lampPos[i] - vRel; float d = length(l);
                    luz += u_lampCor[i] * (max(dot(n, l / max(d, 0.001)), 0.0) * 0.8 + 0.2) / (1.0 + d * d * 0.045);
                }
                if (u_farol > 0.0) {
                    vec3 l = -vRel + u_lampPos[0]; float d = length(l); l /= max(d, 0.001);
                    float cone = smoothstep(0.55, 0.9, dot(-l, u_farolDir));
                    luz += vec3(1.0, 0.75, 0.40) * u_farol * max(dot(n, l), 0.0) * cone * 7.0 / (6.0 + d * d * 0.22);
                }
                vec3 c = cor * luz;
                if (u_estilo == 0) {
                    vec3 h = normalize(u_sol + v);
                    c += u_solCor * pow(max(dot(n, h), 0.0), 24.0) * 0.045 * aoSol;
                }
                // Luz de contorno: separa o astronauta do chao mesmo de costas para o sol.
                c += (ambiente * 0.9 + sol * 0.22) * pow(1.0 - max(dot(n, v), 0.0), 3.0) * u_contorno;
                if (u_estilo != 1) c += cor * vCor.a * u_brilho;
                if (u_estilo == 1) {
                    vec3 radial = normalize(vRel - u_centroMarte);
                    float borda = pow(1.0 - max(dot(v, radial), 0.0), 2.4);
                    c = mix(c, vec3(0.34, 0.095, 0.047) * dia, borda * u_limbo * 0.85);
                }
                c = mix(c, u_nevoaCor, 1.0 - exp(-dist * u_nevoaDens));
                gl_FragColor = vec4(tons(c), 1.0);
            }
            """;

    private static final String INTERIOR_V = """
            #version 120
            attribute vec3 a_pos; attribute vec3 a_nor; attribute vec4 a_cor;
            uniform mat4 u_projVista; uniform mat4 u_modelo;
            varying vec3 vP; varying vec3 vN; varying vec4 vCor;
            void main() { vP = a_pos; vN = a_nor; vCor = a_cor; gl_Position = u_projVista * u_modelo * vec4(a_pos, 1.0); }
            """;

    private static final String INTERIOR_F = """
            #version 120
            varying vec3 vP; varying vec3 vN; varying vec4 vCor;
            uniform float u_tempo; uniform vec3 u_fora; uniform float u_solFora; uniform float u_exposicao;
            """ + RUIDO + SAIDA + """
            vec3 lampada(vec3 n, vec3 pos, vec3 cor) {
                vec3 l = pos - vP; float d = length(l);
                return cor * (max(dot(n, l / max(d, 0.001)), 0.0) * 0.8 + 0.2) / (1.0 + d * d * 0.24);
            }
            void main() {
                vec3 n = normalize(vN);
                vec3 luz = vec3(0.10, 0.12, 0.17);
                luz += lampada(n, vec3(0.0, 3.0, -5.8), vec3(0.45, 0.85, 1.30));
                luz += lampada(n, vec3(0.0, 3.1, -2.2), vec3(1.55, 1.22, 0.88));
                luz += lampada(n, vec3(0.0, 3.1, 2.0), vec3(1.55, 1.22, 0.88));
                luz += lampada(n, vec3(0.0, 2.4, 5.2), vec3(0.45, 1.05, 0.75));
                luz += lampada(n, vec3(-2.05, 1.8, -1.0), vec3(0.15, 0.55, 0.80));
                luz += vec3(1.0, 0.82, 0.62) * max(dot(n, u_fora), 0.0) * u_solFora;
                float sombra = 0.62 + 0.38 * smoothstep(0.0, 0.75, vP.y + abs(n.y));
                float gasto = 0.86 + roRuido(vP * 3.2) * 0.2 + roRuido(vP * 14.0) * 0.1;
                vec3 c = vCor.rgb * luz * sombra * gasto;
                c += vCor.rgb * vCor.a * (0.88 + 0.12 * sin(u_tempo * 3.0 + vP.z * 2.0 + vP.x * 5.0));
                gl_FragColor = vec4(tons(c), 1.0);
            }
            """;

    private static final String CEU_V = """
            #version 120
            attribute vec3 a_pos; varying vec2 vTela;
            void main() { vTela = a_pos.xy; gl_Position = vec4(a_pos.xy, 0.0, 1.0); }
            """;

    private static final String CEU_F = """
            #version 120
            varying vec2 vTela;
            uniform vec3 u_frente; uniform vec3 u_direita; uniform vec3 u_topo; uniform vec2 u_abertura;
            uniform vec3 u_sol; uniform vec3 u_cima; uniform vec3 u_camMarte; uniform float u_atm; uniform float u_dia;
            uniform float u_po; uniform float u_raio; uniform vec3 u_horizonte; uniform vec3 u_alto; uniform float u_exposicao;
            uniform float u_tempo; uniform vec3 u_tempDir; uniform float u_aspecto;
            """ + RUIDO + SAIDA + """
            void main() {
                vec3 d = normalize(u_frente + u_direita * vTela.x * u_abertura.x + u_topo * vTela.y * u_abertura.y);
                float s = max(dot(d, u_sol), 0.0);
                vec3 espaco = mix(vec3(0.0010, 0.0030, 0.0085), vec3(0.0060, 0.021, 0.050), smoothstep(-0.6, 0.5, d.y + d.x * 0.35));
                espaco += vec3(0.006, 0.030, 0.080) * pow(s, 6.0) + vec3(0.04, 0.17, 0.46) * pow(s, 70.0);
                // Estrelas sorteadas por celula de direcao.
                vec3 p = d * 190.0; vec3 celula = floor(p);
                float h = roHash(celula);
                float estrela = 0.0;
                if (h > 0.975) estrela = smoothstep(0.30, 0.05, length(fract(p) - 0.5)) * (0.25 + (h - 0.975) * 40.0);
                // Atmosfera de Marte vista de fora e nuvens de poeira no limbo.
                float t = max(-dot(u_camMarte, d), 0.0);
                vec3 q = u_camMarte + d * t;
                float alt = length(q) - 4000.0;
                float faixa = smoothstep(-110.0, 20.0, alt) * exp(-max(alt, 0.0) / 150.0);
                float lado = smoothstep(-0.3, 0.45, dot(normalize(q), u_sol));
                vec3 halo = mix(vec3(0.60, 0.11, 0.025), vec3(0.033, 0.18, 1.0), smoothstep(10.0, 240.0, alt));
                halo += vec3(0.05, 0.26, 1.0) * pow(s, 10.0) * 1.4;
                espaco += halo * faixa * (0.04 + lado) * (1.0 - u_atm) * 0.7;
                espaco += vec3(estrela);
                // Sol com o risco horizontal da imagem de referencia.
                float frenteSol = dot(u_sol, u_frente);
                float disco = smoothstep(0.99955, 0.99985, s);
                float forte = (1.0 - u_atm * 0.93) * (1.0 - u_po);
                espaco += (vec3(8.0) * disco + vec3(0.75, 0.88, 1.0) * pow(s, 900.0) * 1.6 + vec3(0.05, 0.20, 0.75) * pow(s, 28.0) * 0.5) * forte;
                if (frenteSol > 0.15) {
                    vec2 sTela = vec2(dot(u_sol, u_direita), dot(u_sol, u_topo)) / frenteSol / u_abertura;
                    vec2 r = (vTela - sTela) * vec2(u_aspecto, 1.0);
                    float risco = exp(-abs(r.y) * 150.0) * exp(-abs(r.x) * 1.5) + exp(-abs(r.y) * 420.0) * exp(-abs(r.x) * 0.7);
                    espaco += vec3(0.10, 0.36, 1.0) * risco * forte * smoothstep(0.15, 0.5, frenteSol);
                }
                float el = dot(d, u_cima);
                vec3 marte = mix(u_horizonte, u_alto, pow(clamp(el, 0.0, 1.0), 0.55));
                float limpo = 1.0 - u_po * 0.93;
                marte += vec3(0.033, 0.15, 0.70) * (pow(s, 24.0) * 0.6 + pow(s, 320.0) * 1.8) * mix(0.25, 1.0, u_dia) * limpo;
                marte += vec3(1.0, 0.90, 0.78) * smoothstep(0.99962, 0.99982, s) * 5.0 * limpo * u_dia;
                float nuvem = roRuido(d * 7.0 + vec3(u_tempo * 0.004, 0.0, 0.0)) * 0.6 + roRuido(d * vec3(9.0, 30.0, 9.0)) * 0.4;
                marte = mix(marte, u_horizonte * 1.25, smoothstep(0.55, 0.85, nuvem) * smoothstep(0.02, 0.3, el) * 0.35 * (1.0 - u_po));
                marte += vec3(0.30, 0.38, 1.0) * u_raio * (0.25 + 0.75 * pow(max(dot(d, normalize(u_cima * 0.2 - u_sol)), 0.0), 8.0));
                float noite = (1.0 - u_dia) * (1.0 - u_po);
                marte += vec3(estrela) * noite * smoothstep(0.0, 0.25, el);
                gl_FragColor = vec4(tons(mix(espaco, marte, u_atm)), 1.0);
            }
            """;

    private static final String LUZ_V = """
            #version 120
            attribute vec3 a_pos; attribute vec3 a_forma; attribute vec4 a_cor;
            uniform mat4 u_projVista; varying vec3 vForma; varying vec4 vCor;
            void main() { vForma = a_forma; vCor = a_cor; gl_Position = u_projVista * vec4(a_pos, 1.0); }
            """;

    /* forma.z: 0 brilho redondo, 1 rastro de motor, 2 poeira macia, 3 anel, 4 traco fino, 5 sprite. */
    private static final String LUZ_F = """
            #version 120
            varying vec3 vForma; varying vec4 vCor;
            uniform sampler2D u_sprites;
            void main() {
                float d = length(vForma.xy);
                vec3 cor = vCor.rgb; float a;
                if (vForma.z < 0.5) { a = pow(max(1.0 - d, 0.0), 2.2); }
                else if (vForma.z < 1.5) {
                    float lado = abs(vForma.x);
                    float fim = pow(clamp(1.0 - vForma.y, 0.0, 1.0), 1.3);
                    cor = vCor.rgb * pow(max(1.0 - lado, 0.0), 1.6) * 0.65 + vec3(0.55, 0.85, 1.0) * pow(max(1.0 - lado, 0.0), 6.0);
                    a = fim;
                } else if (vForma.z < 2.5) { a = smoothstep(1.0, 0.1, d); }
                else if (vForma.z < 3.5) { a = smoothstep(0.16, 0.0, abs(d - 0.82)); }
                else if (vForma.z < 4.5) { a = max(1.0 - abs(vForma.x), 0.0) * (1.0 - clamp(vForma.y, 0.0, 1.0) * 0.85); }
                else { vec4 t = texture2D(u_sprites, vForma.xy); cor = vCor.rgb * t.rgb; a = t.a; }
                gl_FragColor = vec4(cor, a * vCor.a);
            }
            """;

    private static final String TELA_V = """
            #version 120
            attribute vec3 a_pos; varying vec2 vUv;
            void main() { vUv = a_pos.xy * 0.5 + 0.5; gl_Position = vec4(a_pos.xy, 0.0, 1.0); }
            """;

    private static final String CLARO_F = """
            #version 120
            varying vec2 vUv; uniform sampler2D u_imagem; uniform vec2 u_passo;
            void main() {
                vec3 c = vec3(0.0);
                for (int i = -1; i <= 1; i += 2) for (int j = -1; j <= 1; j += 2)
                    c += texture2D(u_imagem, vUv + u_passo * vec2(float(i), float(j))).rgb * 0.25;
                float l = max(c.r, max(c.g, c.b));
                gl_FragColor = vec4(c * smoothstep(0.78, 1.0, l), 1.0);
            }
            """;

    private static final String BORRAO_F = """
            #version 120
            varying vec2 vUv; uniform sampler2D u_imagem; uniform vec2 u_passo;
            void main() {
                vec3 c = texture2D(u_imagem, vUv).rgb * 0.227;
                c += (texture2D(u_imagem, vUv + u_passo * 1.38).rgb + texture2D(u_imagem, vUv - u_passo * 1.38).rgb) * 0.316;
                c += (texture2D(u_imagem, vUv + u_passo * 3.23).rgb + texture2D(u_imagem, vUv - u_passo * 3.23).rgb) * 0.070;
                gl_FragColor = vec4(c, 1.0);
            }
            """;

    private static final String FINAL_F = """
            #version 120
            varying vec2 vUv; uniform sampler2D u_imagem; uniform sampler2D u_brilho;
            uniform float u_forca; uniform float u_tempo; uniform float u_po; uniform vec3 u_poeira; uniform float u_frio;
            uniform float u_dano; uniform float u_escuro; uniform float u_alto; uniform vec2 u_passo;
            """ + RUIDO + """
            float claro(vec3 c) { return dot(c, vec3(0.299, 0.587, 0.114)); }
            // FXAA reduzido: mistura ao longo da borda onde o contraste e grande.
            vec3 semSerrilhado(vec2 p) {
                vec3 meio = texture2D(u_imagem, p).rgb;
                float nw = claro(texture2D(u_imagem, p + u_passo * vec2(-1.0, -1.0)).rgb);
                float ne = claro(texture2D(u_imagem, p + u_passo * vec2(1.0, -1.0)).rgb);
                float sw = claro(texture2D(u_imagem, p + u_passo * vec2(-1.0, 1.0)).rgb);
                float se = claro(texture2D(u_imagem, p + u_passo * vec2(1.0, 1.0)).rgb);
                float m = claro(meio);
                float menor = min(m, min(min(nw, ne), min(sw, se)));
                float maior = max(m, max(max(nw, ne), max(sw, se)));
                if (maior - menor < max(0.04, maior * 0.12)) return meio;
                vec2 d = vec2(-((nw + ne) - (sw + se)), (nw + sw) - (ne + se));
                float reduz = max((nw + ne + sw + se) * 0.03125, 0.0078125);
                d = clamp(d / (min(abs(d.x), abs(d.y)) + reduz), -8.0, 8.0) * u_passo;
                vec3 a = 0.5 * (texture2D(u_imagem, p - d / 6.0).rgb + texture2D(u_imagem, p + d / 6.0).rgb);
                vec3 b = a * 0.5 + 0.25 * (texture2D(u_imagem, p - d * 0.5).rgb + texture2D(u_imagem, p + d * 0.5).rgb);
                float lb = claro(b);
                return lb < menor || lb > maior ? a : b;
            }
            void main() {
                vec3 c = (u_alto > 0.5 ? semSerrilhado(vUv) : texture2D(u_imagem, vUv).rgb)
                    + texture2D(u_brilho, vUv).rgb * u_forca;
                if (u_alto > 0.5) c = clamp((mix(vec3(claro(c)), c, 1.08) - 0.5) * 1.04 + 0.5, 0.0, 1.0);
                float borda = smoothstep(0.28, 0.9, length(vUv - 0.5));
                if (u_po > 0.01) {
                    vec2 p = vUv * vec2(2.6, 5.5) + vec2(-u_tempo * 1.15, sin(u_tempo * 0.4) * 0.3);
                    float m = roRuido(vec3(p, 0.0)) * 0.55 + roRuido(vec3(p * 2.3 - u_tempo * 0.7, 3.0)) * 0.3
                        + roRuido(vec3(p * 5.1 - u_tempo * 1.9, 7.0)) * 0.15;
                    c = mix(c, mix(u_poeira * 0.6, vec3(0.16, 0.07, 0.035), borda),
                        u_po * (smoothstep(0.38, 0.85, m) * 0.26 + borda * 0.34));
                }
                c = mix(c, vec3(0.72, 0.87, 1.0), u_frio * borda * (0.45 + 0.4 * roRuido(vec3(vUv * 38.0, 1.0))));
                c = mix(c, vec3(0.75, 0.05, 0.02), u_dano * borda);
                c *= 1.0 - borda * 0.22;
                c *= 1.0 - u_escuro;
                gl_FragColor = vec4(c, 1.0);
            }
            """;

    /* Astronauta: cada vertice segue ate quatro ossos; cada osso e uma matriz de tres linhas. */
    private static final String PERSONAGEM_V = """
            #version 120
            attribute vec3 a_pos; attribute vec3 a_nor; attribute vec2 a_uv; attribute vec4 a_osso; attribute vec4 a_peso;
            uniform mat4 u_projVista; uniform mat4 u_modelo; uniform vec4 u_ossos[45];
            varying vec3 vRel; varying vec3 vN; varying vec4 vCor; varying vec3 vLocal; varying vec2 vUv;
            void main() {
                vec4 x = vec4(0.0), y = vec4(0.0), z = vec4(0.0);
                for (int i = 0; i < 4; i++) {
                    int b = int(a_osso[i] + 0.5) * 3;
                    x += u_ossos[b] * a_peso[i]; y += u_ossos[b + 1] * a_peso[i]; z += u_ossos[b + 2] * a_peso[i];
                }
                vec4 p = vec4(a_pos, 1.0);
                vec3 posado = vec3(dot(x, p), dot(y, p), dot(z, p));
                vec3 normal = vec3(dot(x.xyz, a_nor), dot(y.xyz, a_nor), dot(z.xyz, a_nor));
                vec4 w = u_modelo * vec4(posado, 1.0);
                vRel = w.xyz; vN = (u_modelo * vec4(normal, 0.0)).xyz; vCor = vec4(0.0); vLocal = a_pos; vUv = a_uv;
                gl_Position = u_projVista * w;
            }
            """;

    private static final String HOLOGRAMA_V = """
            #version 120
            attribute vec3 a_pos; attribute vec3 a_bar;
            uniform mat4 u_projVista; uniform mat4 u_modelo; varying vec3 vBar; varying vec3 vLocal; varying float vPerto;
            void main() {
                vec4 w = u_modelo * vec4(a_pos, 1.0);
                vBar = a_bar; vLocal = a_pos; vPerto = length(w.xyz); gl_Position = u_projVista * w;
            }
            """;

    /* Arestas acesas, faces quase transparentes e linhas de varredura. No celular o AdaptadorDeSombreador
       liga a extensao que o fwidth pede. */
    private static final String HOLOGRAMA_F = """
            #version 120
            varying vec3 vBar; varying vec3 vLocal; varying float vPerto;
            uniform vec3 u_cor; uniform float u_tempo; uniform float u_forca; uniform float u_linhas;
            void main() {
                vec3 largura = fwidth(vBar) * 1.3;
                vec3 a = smoothstep(vec3(0.0), largura, vBar);
                float borda = 1.0 - min(min(a.x, a.y), a.z);
                float linhas = u_linhas > 0.0 ? 0.72 + 0.28 * sin(vLocal.y * u_linhas - u_tempo * 6.0) : 1.0;
                float varre = smoothstep(0.9, 1.0, sin(vLocal.y * 5.0 - u_tempo * 2.1));
                float pisca = 0.93 + 0.07 * sin(u_tempo * 31.0) * sin(u_tempo * 7.3);
                float alfa = (0.09 + borda * 0.66 + varre * 0.16) * linhas * pisca * u_forca;
                // Abaixo do limite do brilho nas faces, para a cor nao estourar em branco nas paredes claras.
                vec3 cor = pow(u_cor, vec3(0.4545)) * (0.62 + borda * 0.34);
                // Quase some quando a camera encosta, para nao tapar a visao.
                gl_FragColor = vec4(cor, clamp(alfa, 0.0, 0.92) * smoothstep(0.9, 2.6, vPerto));
            }
            """;

    public static ShaderProgram holograma() {
        return compilar("holograma", HOLOGRAMA_V, HOLOGRAMA_F);
    }

    private static final String SOMBRA_V = """
            #version 120
            attribute vec3 a_pos;
            uniform mat4 u_projVista; uniform mat4 u_modelo;
            void main() { gl_Position = u_projVista * u_modelo * vec4(a_pos, 1.0); }
            """;

    private static final String SOMBRA_PERSONAGEM_V = """
            #version 120
            attribute vec3 a_pos; attribute vec4 a_osso; attribute vec4 a_peso;
            uniform mat4 u_projVista; uniform mat4 u_modelo; uniform vec4 u_ossos[45];
            void main() {
                vec4 x = vec4(0.0), y = vec4(0.0), z = vec4(0.0);
                for (int i = 0; i < 4; i++) {
                    int b = int(a_osso[i] + 0.5) * 3;
                    x += u_ossos[b] * a_peso[i]; y += u_ossos[b + 1] * a_peso[i]; z += u_ossos[b + 2] * a_peso[i];
                }
                vec4 p = vec4(a_pos, 1.0);
                gl_Position = u_projVista * u_modelo * vec4(dot(x, p), dot(y, p), dot(z, p), 1.0);
            }
            """;

    /* A distancia ao sol repartida nos quatro canais da imagem. */
    private static final String SOMBRA_F = """
            #version 120
            void main() {
                vec4 c = fract(gl_FragCoord.z * vec4(1.0, 255.0, 65025.0, 16581375.0));
                gl_FragColor = c - c.yzww * vec4(1.0 / 255.0, 1.0 / 255.0, 1.0 / 255.0, 0.0);
            }
            """;

    public static ShaderProgram sombra() {
        return compilar("sombra", SOMBRA_V, SOMBRA_F);
    }

    public static ShaderProgram sombraDePersonagem() {
        return compilar("sombraDePersonagem", SOMBRA_PERSONAGEM_V, SOMBRA_F);
    }

    public static ShaderProgram solido() {
        return compilar("solido", SOLIDO_V, SOLIDO_F);
    }

    /** A mesma luz dos objetos, com a textura do traje no lugar da cor por vertice. */
    public static ShaderProgram personagem() {
        String fragmento = SOLIDO_F
                .replace("#version 120", "#version 120\nuniform sampler2D u_pele; uniform vec3 u_traje; "
                        + "uniform float u_pintar; varying vec2 vUv;")
                .replace("vec3 cor = vCor.rgb;", """
                        vec4 tinta = texture2D(u_pele, vUv);
                        vec3 cor = pow(tinta.rgb, vec3(2.2));
                        // A transparencia da textura marca o tecido, que recebe a cor do tripulante.
                        float claridade = dot(cor, vec3(0.299, 0.587, 0.114));
                        cor = mix(cor, u_traje * clamp(claridade / 0.22, 0.0, 1.8), tinta.a * u_pintar);
                        """);
        return compilar("personagem", PERSONAGEM_V, fragmento);
    }

    public static ShaderProgram interior() {
        return compilar("interior", INTERIOR_V, INTERIOR_F);
    }

    public static ShaderProgram ceu() {
        return compilar("ceu", CEU_V, CEU_F);
    }

    public static ShaderProgram luz() {
        return compilar("luz", LUZ_V, LUZ_F);
    }

    public static ShaderProgram claro() {
        return compilar("claro", TELA_V, CLARO_F);
    }

    public static ShaderProgram borrao() {
        return compilar("borrao", TELA_V, BORRAO_F);
    }

    public static ShaderProgram composicao() {
        return compilar("composicao", TELA_V, FINAL_F);
    }

    private static ShaderProgram compilar(String nome, String vertice, String fragmento) {
        ShaderProgram.pedantic = false;
        if (Gdx.app.getType() == Application.ApplicationType.Android) {
            vertice = AdaptadorDeSombreador.paraCelular(vertice);
            fragmento = AdaptadorDeSombreador.paraCelular(fragmento);
        }
        ShaderProgram p = new ShaderProgram(vertice, fragmento);
        if (!p.isCompiled()) {
            throw new IllegalStateException("Sombreador " + nome + " nao compilou:\n" + p.getLog());
        }
        return p;
    }
}

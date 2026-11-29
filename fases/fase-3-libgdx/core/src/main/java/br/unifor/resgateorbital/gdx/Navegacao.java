package br.unifor.resgateorbital.gdx;

/** Em que tela o jogador está. Sem desenho, para ser testada sem janela. */
public final class Navegacao {
    public enum Tela { MENU, NAVE, TUTORIAL }

    private Tela atual = Tela.MENU;
    private Tela anterior = Tela.MENU;

    public Tela atual() {
        return atual;
    }

    public void abrir(Tela nova) {
        if (nova != atual) {
            anterior = atual;
            atual = nova;
        }
    }

    /** Volta para a tela de onde veio; no menu não faz nada. */
    public void voltar() {
        if (atual != Tela.MENU) {
            atual = anterior == atual ? Tela.MENU : anterior;
            anterior = Tela.MENU;
        }
    }
}

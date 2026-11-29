package br.unifor.resgateorbital.domain.historia;

import java.util.Map;

/** Onde o progresso fica guardado. A implementacao de verdade usa as preferencias da libGDX. */
public interface ProgressoRepository {
    Map<String, String> carregar();

    void salvar(Map<String, String> dados);
}

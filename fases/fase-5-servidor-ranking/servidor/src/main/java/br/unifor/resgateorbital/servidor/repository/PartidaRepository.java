package br.unifor.resgateorbital.servidor.repository;

import br.unifor.resgateorbital.servidor.dominio.Dificuldade;
import br.unifor.resgateorbital.servidor.dominio.Local;
import br.unifor.resgateorbital.servidor.dominio.Partida;
import br.unifor.resgateorbital.servidor.dominio.TipoMissao;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PartidaRepository extends JpaRepository<Partida, Long> {

    List<Partida> findByUsuarioUsuarioOrderByRegistradaEmDescIdDesc(String usuario);

    @Query("""
            SELECT p FROM Partida p
            JOIN FETCH p.usuario
            WHERE (:dificuldade IS NULL OR p.dificuldade = :dificuldade)
              AND (:local IS NULL OR p.local = :local)
              AND (:tipoMissao IS NULL OR p.tipoMissao = :tipoMissao)
            ORDER BY p.pontuacao DESC, p.registradaEm ASC, p.id ASC
            """)
    List<Partida> buscarRanking(
            @Param("dificuldade") Dificuldade dificuldade,
            @Param("local") Local local,
            @Param("tipoMissao") TipoMissao tipoMissao,
            Pageable pageable
    );
}

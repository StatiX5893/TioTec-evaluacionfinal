package cl.tiotec.evaluations;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {
    boolean existsByIdentificadorMovil(UUID identificador);
    List<Evaluation> findByIdentificadorMovilIsNotNullOrderByFechaMovilDesc();

    @Transactional
    @Modifying
    @Query("update Evaluation e set e.alias = :alias, e.device = :device where e.identificadorMovil = :id")
    int actualizarNombres(@Param("id") UUID id, @Param("alias") String alias, @Param("device") String device);

    @Transactional
    @Modifying
    @Query("delete from Evaluation e where e.identificadorMovil = :id")
    void eliminarMovil(@Param("id") UUID id);
}

package cl.tiotec.evaluations;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {
    boolean existsByIdentificadorMovil(UUID identificador);
    List<Evaluation> findByIdentificadorMovilIsNotNullOrderByFechaMovilDesc();
}

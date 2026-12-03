package cl.tiotec.evaluations;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class EvaluationNotFoundException extends RuntimeException {
    public EvaluationNotFoundException(Long id) { super("Evaluación no encontrada: " + id); }
}

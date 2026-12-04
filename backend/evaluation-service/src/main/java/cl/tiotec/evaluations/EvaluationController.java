package cl.tiotec.evaluations;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/evaluations")
public class EvaluationController {
    private final EvaluationService service;
    public EvaluationController(EvaluationService service) { this.service = service; }

    @GetMapping public List<Evaluation> list() { return service.list(); }
    @PostMapping public Evaluation create(@RequestBody EvaluationRequest body) { return service.create(body); }
    @PutMapping("/{id}") public Evaluation update(@PathVariable Long id, @RequestBody EvaluationRequest body) { return service.update(id, body); }
    @DeleteMapping("/{id}") public void delete(@PathVariable Long id) { service.delete(id); }

    @GetMapping("/mobile")
    public List<MobileEvaluation> listarMoviles() {
        return service.listarMoviles();
    }

    @PutMapping("/mobile/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void guardarMovil(@PathVariable("id") UUID id, @RequestBody MobileEvaluation evaluacion) {
        service.guardarMovil(id, evaluacion);
    }

    @DeleteMapping("/mobile/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarMovil(@PathVariable("id") UUID id) {
        service.eliminarMovil(id);
    }
}

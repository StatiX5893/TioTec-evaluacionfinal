package cl.tiotec.evaluations;

import java.util.List;
import java.util.UUID;

public record MobileEvaluation(UUID id, long fecha, String alias, String dispositivo, List<Boolean> respuestas) { }

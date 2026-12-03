package cl.tiotec.evaluations;

import java.util.List;

public record EvaluationRequest(String alias, String device, List<Boolean> answers,
                                int activeMeasures, String recommendations) { }

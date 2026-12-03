package cl.tiotec.evaluations;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.UUID;

@Entity
public class Evaluation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String alias;
    private String device;
    @Column(length = 30)
    private String answers;
    private int activeMeasures;
    @Column(length = 2000)
    private String recommendations;
    private LocalDateTime createdAt;
    @Column(unique = true)
    private UUID identificadorMovil;
    private Long fechaMovil;

    protected Evaluation() { }
    public Evaluation(String alias, String device, String answers, int activeMeasures, String recommendations) {
        this.alias = alias;
        this.device = device;
        this.answers = answers;
        this.activeMeasures = activeMeasures;
        this.recommendations = recommendations;
        this.createdAt = LocalDateTime.now();
    }
    public Long getId() { return id; }
    public String getAlias() { return alias; }
    public String getDevice() { return device; }
    public String getAnswers() { return answers; }
    public int getActiveMeasures() { return activeMeasures; }
    public String getRecommendations() { return recommendations; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    void vincularEvaluacionMovil(UUID id, long fecha) {
        this.identificadorMovil = id;
        this.fechaMovil = fecha;
    }

    MobileEvaluation paraAplicacion() {
        return new MobileEvaluation(identificadorMovil, fechaMovil, alias, device,
                Arrays.stream(answers.split(",")).map(Boolean::valueOf).toList());
    }
    public void update(String alias, String device, String answers, int score, String recommendations) {
        this.alias = alias;
        this.device = device;
        this.answers = answers;
        this.activeMeasures = score;
        this.recommendations = recommendations;
    }
}

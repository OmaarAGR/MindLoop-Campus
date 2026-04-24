package com.mindloop.campus.service;

import com.mindloop.campus.dto.AiAnalysisResponse;
import com.mindloop.campus.dto.CreateDailyCheckRequest;
import com.mindloop.campus.entity.DailyCheck;
import com.mindloop.campus.entity.RiskFactor;
import com.mindloop.campus.enums.RiskLevel;
import com.mindloop.campus.repository.RiskFactorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class RiskAnalysisService {

    private final RiskFactorRepository riskFactorRepository;

    public RiskAnalysisService(RiskFactorRepository riskFactorRepository) {
        this.riskFactorRepository = riskFactorRepository;
    }

    @Transactional
    public Set<RiskFactor> detectRiskFactors(CreateDailyCheckRequest request) {
        Set<RiskFactor> factors = new HashSet<>();

        if (request.stressLevel() >= 4) {
            factors.add(findOrCreate("Estrés alto", "Nivel de estrés igual o superior a 4."));
        }
        if (request.sleepQuality() <= 2) {
            factors.add(findOrCreate("Sueño bajo", "Calidad del sueño igual o inferior a 2."));
        }
        if (request.isolationLevel() >= 4) {
            factors.add(findOrCreate("Aislamiento", "Sensación de aislamiento alta."));
        }
        if (request.energyLevel() <= 2) {
            factors.add(findOrCreate("Baja energía", "Nivel de energía igual o inferior a 2."));
        }
        if (request.academicPressure() >= 4) {
            factors.add(findOrCreate("Presión académica", "Carga académica percibida como alta."));
        }
        if (request.moodScore() <= 2) {
            factors.add(findOrCreate("Bajo estado de ánimo", "Estado de ánimo igual o inferior a 2."));
        }
        if (containsWarningText(request.freeText())) {
            factors.add(findOrCreate("Señal emocional en texto", "El texto libre contiene expresiones de alerta emocional."));
        }

        return factors;
    }

    public AiAnalysisResponse analyzeDailyCheck(CreateDailyCheckRequest request) {
        int score = 0;
        if (request.stressLevel() >= 4) score += 2;
        if (request.sleepQuality() <= 2) score += 2;
        if (request.moodScore() <= 2) score += 2;
        if (request.energyLevel() <= 2) score += 1;
        if (request.isolationLevel() >= 4) score += 2;
        if (request.academicPressure() >= 4) score += 1;
        if (containsWarningText(request.freeText())) score += 3;

        RiskLevel riskLevel = switch (score) {
            case 0, 1, 2 -> RiskLevel.BAJO;
            case 3, 4, 5 -> RiskLevel.MEDIO;
            case 6, 7, 8 -> RiskLevel.ALTO;
            default -> RiskLevel.CRITICO;
        };

        List<String> factors = detectFactorNames(request);
        String justification = "Clasificación preventiva basada en estrés, sueño, ánimo, aislamiento, presión académica y texto libre.";
        String recommendations = recommendationsFor(riskLevel, factors);
        String microActions = microActionsFor(riskLevel, factors);

        return new AiAnalysisResponse(
                riskLevel.name(),
                factors,
                justification,
                recommendations,
                microActions,
                riskLevel == RiskLevel.MEDIO || riskLevel == RiskLevel.ALTO || riskLevel == RiskLevel.CRITICO
        );
    }

    public RiskAnalysisResult analyzeWeekly(List<DailyCheck> checks) {
        double avgStress = checks.stream().mapToInt(DailyCheck::getStressLevel).average().orElse(0);
        double avgMood = checks.stream().mapToInt(DailyCheck::getMoodScore).average().orElse(0);
        long criticalDays = checks.stream().filter(this::isCriticalDay).count();
        long highStressDays = checks.stream().filter(check -> check.getStressLevel() >= 4).count();
        long lowSleepDays = checks.stream().filter(check -> check.getSleepQuality() <= 2).count();
        long isolationDays = checks.stream().filter(check -> check.getIsolationLevel() >= 4).count();
        long warningTextDays = checks.stream().filter(check -> containsWarningText(check.getFreeText())).count();

        RiskLevel riskLevel;
        if (criticalDays >= 5 || warningTextDays >= 2 || avgStress >= 4.4) {
            riskLevel = RiskLevel.CRITICO;
        } else if ((highStressDays >= 3 && lowSleepDays >= 3) || isolationDays >= 3 || avgStress >= 3.8) {
            riskLevel = RiskLevel.ALTO;
        } else if (criticalDays >= 2 || avgStress >= 3.0 || avgMood <= 3.0) {
            riskLevel = RiskLevel.MEDIO;
        } else {
            riskLevel = RiskLevel.BAJO;
        }

        List<String> factors = predominantFactors(checks);
        String justification = "Durante la semana se analizaron " + checks.size()
                + " registros. Promedio de estrés: " + round(avgStress)
                + ", promedio de ánimo: " + round(avgMood)
                + ", días críticos: " + criticalDays + ".";

        return new RiskAnalysisResult(
                riskLevel,
                BigDecimal.valueOf(avgStress).setScale(2, RoundingMode.HALF_UP),
                BigDecimal.valueOf(avgMood).setScale(2, RoundingMode.HALF_UP),
                factors,
                justification,
                recommendationsFor(riskLevel, factors),
                microActionsFor(riskLevel, factors),
                riskLevel == RiskLevel.MEDIO || riskLevel == RiskLevel.ALTO || riskLevel == RiskLevel.CRITICO
        );
    }

    private RiskFactor findOrCreate(String name, String description) {
        return riskFactorRepository.findByName(name)
                .orElseGet(() -> riskFactorRepository.save(new RiskFactor(name, description)));
    }

    private boolean isCriticalDay(DailyCheck check) {
        return check.getStressLevel() >= 4
                || check.getMoodScore() <= 2
                || check.getSleepQuality() <= 2
                || check.getIsolationLevel() >= 4;
    }

    private List<String> predominantFactors(List<DailyCheck> checks) {
        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put("Estrés alto", checks.stream().filter(c -> c.getStressLevel() >= 4).count());
        counts.put("Sueño bajo", checks.stream().filter(c -> c.getSleepQuality() <= 2).count());
        counts.put("Aislamiento", checks.stream().filter(c -> c.getIsolationLevel() >= 4).count());
        counts.put("Baja energía", checks.stream().filter(c -> c.getEnergyLevel() <= 2).count());
        counts.put("Presión académica", checks.stream().filter(c -> c.getAcademicPressure() >= 4).count());
        counts.put("Bajo estado de ánimo", checks.stream().filter(c -> c.getMoodScore() <= 2).count());
        counts.put("Señal emocional en texto", checks.stream().filter(c -> containsWarningText(c.getFreeText())).count());

        return counts.entrySet().stream()
                .filter(entry -> entry.getValue() > 0)
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .toList();
    }

    private List<String> detectFactorNames(CreateDailyCheckRequest request) {
        List<String> factors = new ArrayList<>();
        if (request.stressLevel() >= 4) factors.add("Estrés alto");
        if (request.sleepQuality() <= 2) factors.add("Sueño bajo");
        if (request.isolationLevel() >= 4) factors.add("Aislamiento");
        if (request.energyLevel() <= 2) factors.add("Baja energía");
        if (request.academicPressure() >= 4) factors.add("Presión académica");
        if (request.moodScore() <= 2) factors.add("Bajo estado de ánimo");
        if (containsWarningText(request.freeText())) factors.add("Señal emocional en texto");
        return factors;
    }

    private boolean containsWarningText(String text) {
        if (text == null || text.isBlank()) {
            return false;
        }
        String normalized = text.toLowerCase(Locale.ROOT);
        return normalized.contains("no puedo más")
                || normalized.contains("no puedo mas")
                || normalized.contains("agotado")
                || normalized.contains("agotada")
                || normalized.contains("solo")
                || normalized.contains("sola")
                || normalized.contains("no quiero hablar")
                || normalized.contains("presionado")
                || normalized.contains("presionada")
                || normalized.contains("no dormí")
                || normalized.contains("no dormi")
                || normalized.contains("perder el semestre")
                || normalized.contains("ansiedad")
                || normalized.contains("miedo");
    }

    private String recommendationsFor(RiskLevel riskLevel, List<String> factors) {
        return switch (riskLevel) {
            case BAJO -> "Mantener hábitos de autocuidado, registrar el pulso diario y revisar recursos preventivos.";
            case MEDIO -> "Organizar la carga académica, mejorar sueño, realizar pausas activas y revisar recursos de apoyo.";
            case ALTO -> "Priorizar seguimiento por bienestar, reducir carga inmediata y sugerir contacto con un profesional de apoyo.";
            case CRITICO -> "Generar alerta urgente para revisión profesional. La plataforma no diagnostica ni reemplaza atención especializada.";
        };
    }

    private String microActionsFor(RiskLevel riskLevel, List<String> factors) {
        StringBuilder plan = new StringBuilder();
        plan.append("Ruta de cuidado de 7 días: ");
        if (factors.contains("Sueño bajo")) {
            plan.append("dormir mínimo 7 horas durante 3 días; ");
        }
        if (factors.contains("Estrés alto") || factors.contains("Presión académica")) {
            plan.append("bloquear 2 espacios de descanso y crear una lista de tareas priorizadas; ");
        }
        if (factors.contains("Aislamiento")) {
            plan.append("hablar con una persona de confianza o solicitar orientación de bienestar; ");
        }
        if (factors.contains("Baja energía")) {
            plan.append("hacer una pausa activa diaria de 10 minutos; ");
        }
        if (riskLevel == RiskLevel.ALTO || riskLevel == RiskLevel.CRITICO) {
            plan.append("programar revisión con un profesional de bienestar; ");
        }
        if (plan.toString().equals("Ruta de cuidado de 7 días: ")) {
            plan.append("mantener registro diario, tomar pausas cortas y revisar un recurso preventivo.");
        }
        return plan.toString().trim();
    }

    private String round(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).toString();
    }
}

package com.stagecraft.intelligence.service;

import com.stagecraft.intelligence.common.Audited;
import com.stagecraft.intelligence.common.NotFoundException;
import com.stagecraft.intelligence.domain.entity.ProductionBudget;
import com.stagecraft.intelligence.domain.entity.ShowProduction;
import com.stagecraft.intelligence.domain.enums.DomainEnums.BudgetStatus;
import com.stagecraft.intelligence.repository.ProductionBudgetRepository;
import com.stagecraft.intelligence.repository.ShowProductionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BudgetService {

    private final ProductionBudgetRepository budgetRepository;
    private final ShowProductionRepository productionRepository;

    @Transactional(readOnly = true)
    public List<ProductionBudget> list(UUID productionId) {
        if (productionId == null) {
            return budgetRepository.findAllByOrderByCreatedAtDesc();
        }
        return budgetRepository.findByProductionIdOrderByRevisionDesc(productionId);
    }

    @Transactional(readOnly = true)
    public ProductionBudget get(UUID id) {
        return budgetRepository.findById(id).orElseThrow(() -> NotFoundException.of("Budget", id));
    }

    @Transactional
    @Audited(action = "CREATE_BUDGET", entityType = "ProductionBudget")
    public ProductionBudget create(ProductionBudget budget) {
        budget.setId(null);
        productionRepository.findById(budget.getProductionId())
                .orElseThrow(() -> NotFoundException.of("Production", budget.getProductionId()));
        if (budget.getRevision() == null || budget.getRevision() < 1) {
            budget.setRevision(1);
        }
        return budgetRepository.save(budget);
    }

    @Transactional
    @Audited(action = "UPDATE_BUDGET", entityType = "ProductionBudget")
    public ProductionBudget update(UUID id, ProductionBudget payload) {
        ProductionBudget budget = get(id);
        budget.setName(payload.getName());
        budget.setCurrency(payload.getCurrency());
        budget.setPlannedEquipment(payload.getPlannedEquipment());
        budget.setPlannedCrew(payload.getPlannedCrew());
        budget.setPlannedVendor(payload.getPlannedVendor());
        budget.setPlannedOther(payload.getPlannedOther());
        budget.setActualEquipment(payload.getActualEquipment());
        budget.setActualCrew(payload.getActualCrew());
        budget.setActualVendor(payload.getActualVendor());
        budget.setActualOther(payload.getActualOther());
        budget.setContingencyPercent(payload.getContingencyPercent());
        budget.setNotes(payload.getNotes());
        budget.setStatus(payload.getStatus());
        budget.setVendorBreakdownJson(payload.getVendorBreakdownJson());
        return budgetRepository.save(budget);
    }

    @Transactional
    @Audited(action = "CREATE_BUDGET_REVISION", entityType = "ProductionBudget")
    public ProductionBudget createRevision(UUID id, String revisedBy) {
        ProductionBudget source = get(id);
        ProductionBudget revision = new ProductionBudget();
        revision.setProductionId(source.getProductionId());
        revision.setName(source.getName());
        revision.setRevision(source.getRevision() + 1);
        revision.setStatus(BudgetStatus.REVISED);
        revision.setCurrency(source.getCurrency());
        revision.setPlannedEquipment(source.getPlannedEquipment());
        revision.setPlannedCrew(source.getPlannedCrew());
        revision.setPlannedVendor(source.getPlannedVendor());
        revision.setPlannedOther(source.getPlannedOther());
        revision.setActualEquipment(source.getActualEquipment());
        revision.setActualCrew(source.getActualCrew());
        revision.setActualVendor(source.getActualVendor());
        revision.setActualOther(source.getActualOther());
        revision.setContingencyPercent(source.getContingencyPercent());
        revision.setNotes(source.getNotes());
        revision.setVendorBreakdownJson(source.getVendorBreakdownJson());
        revision.setRevisedBy(revisedBy);
        return budgetRepository.save(revision);
    }

    @Transactional
    @Audited(action = "DELETE_BUDGET", entityType = "ProductionBudget")
    public void delete(UUID id) {
        budgetRepository.delete(get(id));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> analysis(UUID id) {
        ProductionBudget budget = get(id);
        ShowProduction production = productionRepository.findById(budget.getProductionId()).orElse(null);

        BigDecimal plannedEquipment = nz(budget.getPlannedEquipment());
        BigDecimal plannedCrew = nz(budget.getPlannedCrew());
        BigDecimal plannedVendor = nz(budget.getPlannedVendor());
        BigDecimal plannedOther = nz(budget.getPlannedOther());
        BigDecimal plannedBase = plannedEquipment.add(plannedCrew).add(plannedVendor).add(plannedOther);
        BigDecimal contingencyRate = BigDecimal.valueOf(
                budget.getContingencyPercent() == null ? 0 : budget.getContingencyPercent() / 100.0);
        BigDecimal contingency = plannedBase.multiply(contingencyRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal plannedTotal = plannedBase.add(contingency);

        BigDecimal actualEquipment = nz(budget.getActualEquipment());
        BigDecimal actualCrew = nz(budget.getActualCrew());
        BigDecimal actualVendor = nz(budget.getActualVendor());
        BigDecimal actualOther = nz(budget.getActualOther());
        BigDecimal actualTotal = actualEquipment.add(actualCrew).add(actualVendor).add(actualOther);

        double progress = timelineProgress(production);
        BigDecimal plannedToDate = plannedTotal.multiply(BigDecimal.valueOf(progress)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal remainingPlanned = plannedTotal.subtract(plannedToDate).max(BigDecimal.ZERO);
        BigDecimal forecast = actualTotal.add(remainingPlanned).setScale(2, RoundingMode.HALF_UP);
        BigDecimal variance = plannedTotal.subtract(forecast).setScale(2, RoundingMode.HALF_UP);
        BigDecimal burnRate = plannedToDate.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : actualTotal.divide(plannedToDate, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                .setScale(1, RoundingMode.HALF_UP);

        BigDecimal contractValue = production == null ? BigDecimal.ZERO : nz(production.getContractValue());
        BigDecimal margin = contractValue.subtract(forecast).setScale(2, RoundingMode.HALF_UP);
        BigDecimal marginPercent = contractValue.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : margin.divide(contractValue, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                .setScale(1, RoundingMode.HALF_UP);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("budgetId", budget.getId());
        result.put("productionId", budget.getProductionId());
        result.put("productionName", production == null ? null : production.getName());
        result.put("budgetName", budget.getName());
        result.put("version", budget.getRevision());
        result.put("status", budget.getStatus());
        result.put("currency", budget.getCurrency());
        result.put("contingencyPercent", budget.getContingencyPercent());
        result.put("planned", Map.of(
                "equipment", plannedEquipment,
                "crew", plannedCrew,
                "vendor", plannedVendor,
                "other", plannedOther,
                "base", plannedBase,
                "contingency", contingency,
                "total", plannedTotal));
        result.put("actual", Map.of(
                "equipment", actualEquipment,
                "crew", actualCrew,
                "vendor", actualVendor,
                "other", actualOther,
                "total", actualTotal));
        result.put("forecast", Map.of(
                "progressPercent", Math.round(progress * 1000) / 10.0,
                "plannedToDate", plannedToDate,
                "forecastTotal", forecast,
                "variance", variance,
                "burnRatePercent", burnRate,
                "overrunRisk", variance.compareTo(BigDecimal.ZERO) < 0 ? "HIGH"
                        : burnRate.compareTo(BigDecimal.valueOf(110)) > 0 ? "MEDIUM" : "LOW"));
        result.put("profitability", Map.of(
                "contractValue", contractValue,
                "margin", margin,
                "marginPercent", marginPercent));
        if (production != null) {
            result.put("production", Map.of(
                    "startDate", production.getStartDate() == null ? "" : production.getStartDate().toString(),
                    "endDate", production.getEndDate() == null ? "" : production.getEndDate().toString(),
                    "status", production.getStatus().name()));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> portfolio() {
        List<ProductionBudget> all = budgetRepository.findAllByOrderByCreatedAtDesc();
        Map<UUID, ProductionBudget> latest = new LinkedHashMap<>();
        for (ProductionBudget budget : all) {
            ProductionBudget existing = latest.get(budget.getProductionId());
            if (existing == null || existing.getRevision() < budget.getRevision()) {
                latest.put(budget.getProductionId(), budget);
            }
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (ProductionBudget budget : latest.values()) {
            Map<String, Object> analysis = analysis(budget.getId());
            result.add(analysis);
        }
        return result;
    }

    private BigDecimal nz(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private double timelineProgress(ShowProduction production) {
        if (production == null || production.getStartDate() == null || production.getEndDate() == null) {
            return 0.5;
        }
        LocalDate today = LocalDate.now();
        LocalDate start = production.getStartDate();
        LocalDate end = production.getEndDate();
        if (today.isBefore(start)) {
            return 0.0;
        }
        if (!today.isBefore(end)) {
            return 1.0;
        }
        long total = Math.max(1, ChronoUnit.DAYS.between(start, end));
        long elapsed = ChronoUnit.DAYS.between(start, today);
        return Math.max(0, Math.min(1, (double) elapsed / total));
    }
}

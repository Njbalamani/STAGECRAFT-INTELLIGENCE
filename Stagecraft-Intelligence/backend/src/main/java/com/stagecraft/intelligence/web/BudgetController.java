package com.stagecraft.intelligence.web;

import com.stagecraft.intelligence.domain.entity.ProductionBudget;
import com.stagecraft.intelligence.security.JwtPrincipal;
import com.stagecraft.intelligence.service.BudgetService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Tag(name = "Budgets and Analytics")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    @GetMapping("/budgets")
    public List<ProductionBudget> list(@RequestParam(required = false) UUID productionId) {
        return budgetService.list(productionId);
    }

    @GetMapping("/budgets/{id}")
    public ProductionBudget get(@PathVariable UUID id) {
        return budgetService.get(id);
    }

    @PostMapping("/budgets")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','FINANCE')")
    public ProductionBudget create(@RequestBody ProductionBudget budget) {
        return budgetService.create(budget);
    }

    @PutMapping("/budgets/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','FINANCE')")
    public ProductionBudget update(@PathVariable UUID id, @RequestBody ProductionBudget budget) {
        return budgetService.update(id, budget);
    }

    @PostMapping("/budgets/{id}/revisions")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','FINANCE')")
    public ProductionBudget revise(@PathVariable UUID id, @AuthenticationPrincipal JwtPrincipal principal) {
        return budgetService.createRevision(id, principal.email());
    }

    @DeleteMapping("/budgets/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','FINANCE')")
    public void delete(@PathVariable UUID id) {
        budgetService.delete(id);
    }

    @GetMapping("/budgets/{id}/analysis")
    public Map<String, Object> analysis(@PathVariable UUID id) {
        return budgetService.analysis(id);
    }

    @GetMapping("/analytics/portfolio")
    public List<Map<String, Object>> portfolio() {
        return budgetService.portfolio();
    }
}

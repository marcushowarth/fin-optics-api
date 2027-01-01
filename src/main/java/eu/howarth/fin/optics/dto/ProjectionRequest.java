package eu.howarth.fin.optics.dto;

import eu.howarth.fin.optics.dto.item.FinancialItemDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record ProjectionRequest(
        @NotBlank String from,
        @NotBlank String to,
        @NotBlank String base,
        BigDecimal startingCash,
        @NotNull List<FinancialItemDto> items,
        List<ScenarioDefinition> scenarios
) {}

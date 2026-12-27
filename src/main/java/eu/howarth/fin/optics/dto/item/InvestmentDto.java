package eu.howarth.fin.optics.dto.item;

import java.math.BigDecimal;
import java.util.List;

public record InvestmentDto(
        String name,
        String description,
        String start,
        BigDecimal startValue,
        BigDecimal annualGrowthRate,
        String contributionStart,
        BigDecimal monthlyContribution,
        BigDecimal contributionGrowthRate,
        String contributionEnd,
        String drawdownStart,
        BigDecimal monthlyDrawdown,
        BigDecimal drawdownGrowthRate,
        List<InvestmentChangeDto> changes
) implements FinancialItemDto {}

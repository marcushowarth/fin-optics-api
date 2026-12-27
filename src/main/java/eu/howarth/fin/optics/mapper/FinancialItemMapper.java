package eu.howarth.fin.optics.mapper;

import eu.howarth.fin.optics.dto.item.*;
import eu.howarth.fin.planning.*;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

public class FinancialItemMapper {

    public static FinancialItem toModel(FinancialItemDto dto) {
        return switch (dto) {
            case AssetDto a -> new Asset(
                    a.name(), a.description(),
                    YearMonth.parse(a.start()),
                    a.startValue(), a.annualGrowthRate(),
                    Optional.ofNullable(a.saleDate()).map(YearMonth::parse));

            case InvestmentDto i -> new Investment(
                    i.name(), i.description(),
                    YearMonth.parse(i.start()),
                    i.startValue(), i.annualGrowthRate(),
                    Optional.ofNullable(i.contributionStart()).map(YearMonth::parse),
                    Optional.ofNullable(i.monthlyContribution()),
                    Optional.ofNullable(i.contributionGrowthRate()).orElse(BigDecimal.ZERO),
                    Optional.ofNullable(i.contributionEnd()).map(YearMonth::parse),
                    Optional.ofNullable(i.drawdownStart()).map(YearMonth::parse),
                    Optional.ofNullable(i.monthlyDrawdown()),
                    Optional.ofNullable(i.drawdownGrowthRate()).orElse(BigDecimal.ZERO),
                    Optional.ofNullable(i.changes()).orElse(List.of()).stream()
                            .map(FinancialItemMapper::toChange)
                            .toList());

            case IncomeDto i -> new Income(
                    i.name(), i.description(),
                    YearMonth.parse(i.start()),
                    Optional.ofNullable(i.end()).map(YearMonth::parse),
                    i.monthlyAmount(), i.annualGrowthRate());

            case ExpenditureDto e -> new Expenditure(
                    e.name(), e.description(),
                    YearMonth.parse(e.start()),
                    Optional.ofNullable(e.end()).map(YearMonth::parse),
                    e.monthlyAmount(),
                    Optional.ofNullable(e.annualGrowthRate()).orElse(BigDecimal.ZERO));

            case LiabilityDto l -> new Liability(
                    l.name(), l.description(),
                    YearMonth.parse(l.start()),
                    l.balance(), l.annualInterestRate(), l.monthlyRepayment());

            case FinancialEventDto e -> new FinancialEvent(
                    e.name(), e.description(),
                    YearMonth.parse(e.date()), e.amount());
        };
    }

    private static InvestmentChange toChange(InvestmentChangeDto dto) {
        return switch (dto) {
            case InvestmentChangeDto.SaleDto s -> new InvestmentChange.Sale(
                    YearMonth.parse(s.date()),
                    Optional.ofNullable(s.amount()),
                    Optional.ofNullable(s.percent()),
                    Optional.ofNullable(s.target()));
            case InvestmentChangeDto.DrawdownDto d -> new InvestmentChange.DrawdownChange(
                    YearMonth.parse(d.date()), d.monthlyDrawdown());
        };
    }
}

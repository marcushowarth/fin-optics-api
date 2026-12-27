package eu.howarth.fin.optics.dto.item;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.math.BigDecimal;

/** A dated change to an investment, as sent by the UI. */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "kind")
@JsonSubTypes({
        @JsonSubTypes.Type(value = InvestmentChangeDto.SaleDto.class,     name = "sale"),
        @JsonSubTypes.Type(value = InvestmentChangeDto.DrawdownDto.class, name = "drawdown")
})
public sealed interface InvestmentChangeDto {

    /** Exactly one of amount and percent; target is the name of another investment, absent for cash. */
    record SaleDto(String date, BigDecimal amount, BigDecimal percent, String target) implements InvestmentChangeDto {}

    record DrawdownDto(String date, BigDecimal monthlyDrawdown) implements InvestmentChangeDto {}
}

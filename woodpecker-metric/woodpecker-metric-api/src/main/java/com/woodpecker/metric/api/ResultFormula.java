package com.woodpecker.metric.api;

import com.woodpecker.spi.SPI;

import java.math.BigDecimal;

@SPI
public interface ResultFormula {

    String getName();

    String getZhName();

    default String getNameByLanguage(boolean isEn) {
        return isEn ? getName() : getZhName();
    }

    BigDecimal getResult(BigDecimal actualValue, BigDecimal expectedValue);

    BigDecimal getScore(BigDecimal actualValue, BigDecimal expectedValue, boolean isSuccess, MetricDirectionType direction);

    String getResultFormat(boolean isEn);

    String getSymbol();

    ResultFormulaType getType();
}

package com.PedroA10.WebScraping.model;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;

public class Product {
    private static final Logger log = LoggerFactory.getLogger(Product.class);
    private String description;
    private String dataValues;
    private BigDecimal cashValue;
    private BigDecimal termValue;
    private int installments;

    public Product(String description, String dataValues) {
        super();
        this.description = description;
        this.dataValues = dataValues;
        this.installments = getInstallments(dataValues);
        this.cashValue = getCashValue();
        this.termValue = getTermValue();
    }

    public int getInstallments() {
        return installments;
    }

    public int getInstallments(String dataValues) {
        if (dataValues != null && dataValues.indexOf("até ") > 0) {
            try {
                return Integer.parseInt(dataValues.substring(dataValues.indexOf("até ") + 4, dataValues.indexOf("x de")));
            } catch (NumberFormatException e) {
                log.error("Erro ao extrair número de parcelas de: {}", dataValues, e);
            }
        }
        return 0;
    }

    public void setInstallments(int installments) {
        this.installments = installments;
    }

    public BigDecimal getTermValue() {
        if (this.installments == 0) {
            return BigDecimal.ZERO;
        }

        if (dataValues != null && !dataValues.isEmpty()) {
            try {
                String termValueString = dataValues.substring(dataValues.lastIndexOf("$") + 2, dataValues.lastIndexOf(",") + 3)
                        .replaceAll("\\.", "").replaceAll(",", ".");
                return new BigDecimal(termValueString).multiply(new BigDecimal(this.installments));
            } catch (Exception e) {
                log.error("Erro ao calcular valor total do parcelamento em: {}", dataValues, e);
            }
        }

        return BigDecimal.ZERO;
    }

    public void setTermValue(BigDecimal termValue) {
        this.termValue = termValue;
    }

    public BigDecimal getCashValue() {
        if (dataValues == null || dataValues.isEmpty()) {
            log.error("DataValues está vazio ou nulo!");
            return BigDecimal.ZERO;
        }

        int start = dataValues.indexOf("$");
        if (start == -1) {
            log.error("Símbolo de preço '$' não encontrado em: {}", dataValues);
            return BigDecimal.ZERO;
        }

        int end = dataValues.indexOf("\n");
        if (end == -1) {
            log.error("Quebra de linha '\\n' não encontrada em: {}", dataValues);
            return BigDecimal.ZERO;
        }

        String valueString = dataValues.substring(start + 1, end).replaceAll("[^\\d,]", "");
        if (valueString.isEmpty()) {
            log.error("Valor extraído vazio em: {}", dataValues);
            return BigDecimal.ZERO;
        }

        if (valueString.contains(",")) {
            valueString = valueString.replace(",", ".");
        }

        try {
            return new BigDecimal(valueString);
        } catch (NumberFormatException e) {
            log.error("Erro ao converter valor para BigDecimal: {}", valueString, e);
            return BigDecimal.ZERO;  // Protege contra erros de conversão
        }
    }

    public void setCashValue(BigDecimal cashValue) {
        this.cashValue = cashValue;
    }

    public String getDataValues() {
        return dataValues;
    }

    public void setDataValues(String dataValues) {
        this.dataValues = dataValues;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "Product{" +
                "description='" + description + '\'' +
                ", dataValues='" + dataValues + '\'' +
                ", cashValue=" + cashValue +
                ", termValue=" + termValue +
                ", installments=" + installments +
                '}';
    }
}

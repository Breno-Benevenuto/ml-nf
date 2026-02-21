package com.bb.ml_nf_automation.domain.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IssueNoteDTO {
    private String cnpj;
    private String clientName;
    private String serviceDescription;
    private BigDecimal Amount;
}

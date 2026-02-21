package com.bb.ml_nf_automation.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SqsWebhookMessageDTO {
    private Object headers;
    private String payload;
    private String receivedAt;
}

package com.bb.ml_nf_automation.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MlWebHookDTO {
    private String resource;
    private long user_id;
    private String topic;
    private String application_id;
    private int attempts;
    private LocalDateTime sent;
    private LocalDateTime received;
}

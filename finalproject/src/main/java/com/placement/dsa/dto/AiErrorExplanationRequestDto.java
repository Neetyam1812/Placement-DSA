package com.placement.dsa.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiErrorExplanationRequestDto {
    private Long problemId;
    private String language;
    private String code;
    private String errorMessage;
}

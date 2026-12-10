package com.placement.dsa.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiErrorExplanationDto {
    private String whatHappened;
    private String whyDidItHappen;
    private String whereIsTheProblem;
    private String howToFix;
    private String conceptToRevise;
    private String providerName;
    private boolean fallbackMode;
}

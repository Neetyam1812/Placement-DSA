package com.placement.dsa.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiReviewRequestDto {
    private Long problemId;
    private String code;
    @Builder.Default
    private String language = "Java";
}

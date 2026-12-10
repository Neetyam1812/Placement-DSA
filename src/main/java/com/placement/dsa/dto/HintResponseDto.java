package com.placement.dsa.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HintResponseDto {
    private Long id;
    private Long problemId;
    private Integer hintNumber;
    private Integer hintLevel;
    private String hintType;
    private String content;
    private Integer unlockedCount;
    private Integer totalHints;
    private boolean success;
    private String message;
}

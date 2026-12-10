package com.placement.dsa.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaperSectionDto {
    private String heading;
    private String content;
    private Integer sectionOrder;
}

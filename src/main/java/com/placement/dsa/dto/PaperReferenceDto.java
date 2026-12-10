package com.placement.dsa.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaperReferenceDto {
    private String title;
    private String author;
    private String year;
    private String url;
    private String citationText;
}

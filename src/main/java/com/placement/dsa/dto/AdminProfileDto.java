package com.placement.dsa.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminProfileDto {

    @NotBlank(message = "Full Name is required.")
    @Size(min = 2, max = 100, message = "Full Name must be between 2 and 100 characters.")
    private String fullName;

    @Size(max = 120, message = "Designation must be at most 120 characters.")
    private String designation;

    @Size(max = 500, message = "Bio must be at most 500 characters.")
    private String bio;
}

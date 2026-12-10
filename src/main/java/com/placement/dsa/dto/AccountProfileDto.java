package com.placement.dsa.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountProfileDto {

    @NotBlank(message = "Full Name is required.")
    @Size(min = 2, max = 100, message = "Full Name must be between 2 and 100 characters.")
    private String fullName;

    @Size(max = 150, message = "College / University must be at most 150 characters.")
    private String college;

    @Size(max = 100, message = "Degree / Branch must be at most 100 characters.")
    private String degree;

    @Min(value = 2000, message = "Graduation year must be 2000 or later.")
    @Max(value = 2040, message = "Graduation year must be 2040 or earlier.")
    private Integer graduationYear;

    @Size(max = 100, message = "Target Role must be at most 100 characters.")
    private String targetRole;

    @Size(max = 500, message = "Bio must be at most 500 characters.")
    private String bio;

    @Size(max = 255, message = "GitHub URL must be at most 255 characters.")
    @Pattern(regexp = "^\\s*$|^https?://.*", message = "GitHub URL must start with http:// or https://.")
    private String githubUrl;

    @Size(max = 255, message = "LinkedIn URL must be at most 255 characters.")
    @Pattern(regexp = "^\\s*$|^https?://.*", message = "LinkedIn URL must start with http:// or https://.")
    private String linkedinUrl;
}

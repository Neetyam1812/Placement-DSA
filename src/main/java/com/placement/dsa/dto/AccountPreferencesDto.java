package com.placement.dsa.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountPreferencesDto {

    @NotBlank(message = "Preferred programming language is required.")
    @Pattern(regexp = "^(Java|Python|C\\+\\+|C)$", message = "Select a valid programming language (Java, Python, C++, or C).")
    @Builder.Default
    private String preferredLanguage = "Java";

    @NotNull(message = "Daily problem goal is required.")
    @Min(value = 1, message = "Daily problem goal must be at least 1.")
    @Max(value = 20, message = "Daily problem goal cannot exceed 20.")
    @Builder.Default
    private Integer dailyProblemGoal = 2;

    @NotBlank(message = "Default difficulty is required.")
    @Pattern(regexp = "^(Easy|Medium|Hard)$", message = "Select Easy, Medium, or Hard difficulty.")
    @Builder.Default
    private String defaultDifficulty = "Medium";

    @Builder.Default
    private boolean emailNotifications = true;

    @Builder.Default
    private boolean portfolioPublic = true;
}

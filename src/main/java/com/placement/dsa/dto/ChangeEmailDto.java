package com.placement.dsa.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChangeEmailDto {

    @NotBlank(message = "New email address is required.")
    @Email(message = "Please provide a valid email address.")
    @Size(max = 150, message = "Email address must be at most 150 characters.")
    private String newEmail;

    @NotBlank(message = "Current password is required to change your email.")
    private String currentPassword;
}

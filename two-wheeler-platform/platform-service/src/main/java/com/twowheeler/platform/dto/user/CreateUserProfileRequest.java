package com.twowheeler.platform.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateUserProfileRequest {

    @NotBlank(message = "Cognito sub is required")
    private String cognitoSub;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\+91[0-9]{10}$", message = "Phone number must be in format +91XXXXXXXXXX")
    private String phoneNumber;

    private String email;

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 255, message = "Full name must be between 2 and 255 characters")
    private String fullName;

    @NotBlank(message = "Role is required")
    @Pattern(regexp = "^(customer|garage_staff|tow_driver|platform_admin)$",
             message = "Role must be one of: customer, garage_staff, tow_driver, platform_admin")
    private String role;
}

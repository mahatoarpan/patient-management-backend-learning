package com.pm.patientservice.dto;

import com.pm.patientservice.utils.requestValidators.Create;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class PatientRequestDTO {
    
    @NotBlank(groups = {Create.class}, message = "Name is required")
    @Size(max = 100, message = "Name cannot exceed 100 characters")
    private String name;
    
    @NotBlank(groups = {Create.class}, message = "Email is required")
    @Email(message = "Email should be valid")
    @Size(message = "Email cannot exceed 255 characters")
    private String email;
    
    @NotBlank(groups = {Create.class}, message = "Address is required")
    private String address;
    
    @NotBlank(groups = {Create.class}, message = "Date of Birth is required")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Date of Birth must be in the format YYYY-MM-DD")
    private String dateOfBirth;
    
    @NotBlank(groups = {Create.class}, message = "Registration Date is required")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Registration Date must be in the format YYYY-MM-DD")
    private String registrationDate;
    
}

package gr.aueb.cf.eduapp.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Builder;

@Builder
public record PersonalInfoUpdateDTO(

        @NotEmpty
        @Pattern(regexp = "\\d{11}")
        String amka,

        @NotEmpty
        String identityNumber,

        @NotEmpty
        String placeOfBirth,

        @NotEmpty
        String municipalityOfRegistration
) {}

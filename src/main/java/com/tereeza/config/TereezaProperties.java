package com.tereeza.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "tereeza")
public record TereezaProperties(
        @Valid Security security,
        @Valid Storage storage,
        @Valid @DefaultValue Limits limits,
        Dev dev) {

    public record Security(
            @NotBlank @Size(min = 32) String jwtSecret,
            @NotBlank @Size(min = 32) String codePepper,
            @DefaultValue("60") @Min(5) @Max(1440) int tokenMinutes,
            @DefaultValue("true") boolean cookieSecure,
            @DefaultValue("5") @Min(1) int maxFailedLogins,
            @DefaultValue("15") @Min(1) int lockMinutes) {
    }

    public record Storage(
            @NotBlank String photoDir,
            @DefaultValue("5242880") @Min(1) long maxPhotoBytes,
            @DefaultValue("3") @Min(1) @Max(3) int maxPhotosPerReport) {
    }

    public record Limits(
            @DefaultValue("5") @Min(1) int reportsPerActorPerHour,
            @DefaultValue("60") @Min(1) int reportsPerIpPerHour,
            @DefaultValue("60") @Min(1) int lookupsPerIpPerHour,
            @DefaultValue("30") @Min(1) int loginsPerIpPerHour,
            @DefaultValue("50") @Min(1) int repeatRadiusMetres,
            @DefaultValue("7") @Min(1) int repeatWindowDays,
            @DefaultValue("100") @Min(1) int afterPhotoRadiusMetres,
            @DefaultValue("24") @Min(1) int urgentEscalationHours,
            @DefaultValue("72") @Min(1) int normalEscalationHours) {
    }

    public record Dev(String seedPassword) {
    }
}

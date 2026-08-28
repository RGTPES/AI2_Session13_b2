package com.rikkeiexpress.session13b2.dto;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Value
@Builder(access = AccessLevel.PRIVATE)
public class LogIncidentDTO {

    private static final Pattern TRACKING_CODE_PATTERN = Pattern.compile("RK-\\d{4}-\\d{3}");
    private static final Pattern RAW_CUSTOMER_PATTERN = Pattern.compile(
            "^\\s*(.+?)\\s*\\(\\s*(\\d{10,11})\\s*\\)\\s*$"
    );

    LocalDateTime timestamp;
    String serviceName;
    String hubCode;
    String trackingCode;
    String maskedCustomer;
    String errorMessage;

    public static LogIncidentDTO fromRaw(
            LocalDateTime timestamp,
            String serviceName,
            String hubCode,
            String trackingCode,
            String rawCustomer,
            String errorMessage
    ) {
        validateTrackingCode(trackingCode);
        return LogIncidentDTO.builder()
                .timestamp(timestamp)
                .serviceName(requireText(serviceName, "serviceName"))
                .hubCode(requireText(hubCode, "hubCode"))
                .trackingCode(trackingCode)
                .maskedCustomer(maskCustomer(rawCustomer))
                .errorMessage(requireText(errorMessage, "errorMessage"))
                .build();
    }

    public static void validateTrackingCode(String trackingCode) {
        if (trackingCode == null || !TRACKING_CODE_PATTERN.matcher(trackingCode).matches()) {
            throw new IllegalArgumentException(
                    "Invalid tracking code. Expected format RK-yyyy-nnn"
            );
        }
    }

    public static String maskCustomer(String rawCustomer) {
        if (rawCustomer == null) {
            throw new IllegalArgumentException("Customer must not be null");
        }

        Matcher matcher = RAW_CUSTOMER_PATTERN.matcher(rawCustomer);
        if (!matcher.matches()) {
            throw new IllegalArgumentException(
                    "Customer must have format: Full Name (10 or 11 digit phone)"
            );
        }

        String maskedName = maskName(matcher.group(1));
        String maskedPhone = maskPhone(matcher.group(2));
        return maskedName + " (" + maskedPhone + ")";
    }

    private static String maskName(String fullName) {
        List<String> nameParts = Arrays.stream(fullName.strip().split("\\s+"))
                .filter(part -> !part.isBlank())
                .toList();
        if (nameParts.isEmpty()) {
            throw new IllegalArgumentException("Customer name must not be blank");
        }

        String firstName = abbreviate(nameParts.get(0));
        if (nameParts.size() == 1) {
            return firstName;
        }
        return firstName + " " + abbreviate(nameParts.get(nameParts.size() - 1));
    }

    private static String abbreviate(String namePart) {
        int firstCodePoint = namePart.codePointAt(0);
        return new String(Character.toChars(firstCodePoint)) + "***";
    }

    private static String maskPhone(String phone) {
        int hiddenDigitCount = phone.length() - 6;
        return phone.substring(0, 3)
                + "*".repeat(hiddenDigitCount)
                + phone.substring(phone.length() - 3);
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value.strip();
    }
}

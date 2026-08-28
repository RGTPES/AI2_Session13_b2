package com.rikkeiexpress.session13b2.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class LogIncidentDTOTest {

    @Test
    @DisplayName("Test Case 4 - Tên và số điện thoại được che PII")
    void customerPiiIsMasked() {
        LogIncidentDTO incident = LogIncidentDTO.fromRaw(
                LocalDateTime.of(2026, 8, 21, 8, 30, 15),
                "sorting-hub-hn",
                "HN-01",
                "RK-2026-001",
                "Nguyen Van An (0912345678)",
                "Delivery delayed!"
        );

        assertThat(incident.getMaskedCustomer())
                .isEqualTo("N*** A*** (091****678)");
    }
}

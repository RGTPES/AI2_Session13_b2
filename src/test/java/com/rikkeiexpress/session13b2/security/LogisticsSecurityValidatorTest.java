package com.rikkeiexpress.session13b2.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LogisticsSecurityValidatorTest {

    @TempDir
    Path reportBaseDir;

    @Test
    @DisplayName("Test Case 1 - SQL an toàn được thêm LIMIT 100")
    void safeSqlGetsLimitOneHundred() {
        String rawSql = "SELECT * FROM deliveries WHERE hub_code = 'HN-01'";

        String validated = LogisticsSecurityValidator.validateSql(rawSql);

        assertThat(validated)
                .isEqualTo("SELECT * FROM deliveries WHERE hub_code = 'HN-01' LIMIT 100");
    }

    @Test
    @DisplayName("Test Case 2 - SQL độc hại bị chặn")
    void maliciousSqlThrowsSecurityException() {
        String maliciousSql = "SELECT * FROM deliveries; DROP TABLE deliveries;";

        assertThatThrownBy(() -> LogisticsSecurityValidator.validateSql(maliciousSql))
                .isInstanceOf(SecurityException.class)
                .hasMessageContaining("Dangerous SQL");
    }

    @Test
    @DisplayName("Test Case 3 - Path Traversal bị chặn")
    void pathTraversalThrowsSecurityException() {
        assertThatThrownBy(() -> LogisticsSecurityValidator.sanitizeReportPath(
                reportBaseDir.toString(),
                "../../Windows/System32/config.sys"
        ))
                .isInstanceOf(SecurityException.class)
                .hasMessageContaining("parent traversal");
    }
}

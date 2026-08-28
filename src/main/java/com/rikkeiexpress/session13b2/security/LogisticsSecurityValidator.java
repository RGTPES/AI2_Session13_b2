package com.rikkeiexpress.session13b2.security;

import lombok.experimental.UtilityClass;

import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.StreamSupport;

@UtilityClass
public class LogisticsSecurityValidator {

    private static final int MAX_ROWS = 100;

    private static final Pattern SELECT_PREFIX = Pattern.compile(
            "^\\s*SELECT\\b",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern DANGEROUS_SQL = Pattern.compile(
            "(?:\\b(?:DROP|DELETE|UPDATE|INSERT|ALTER|TRUNCATE)\\b|--|;)",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern LIMIT_CLAUSE = Pattern.compile(
            "\\bLIMIT\\s+(\\d+)\\b",
            Pattern.CASE_INSENSITIVE
    );

    public static String validateSql(String rawSql) {
        if (rawSql == null || rawSql.isBlank()) {
            throw new SecurityException("SQL must not be blank");
        }

        String sql = rawSql.strip();
        if (!SELECT_PREFIX.matcher(sql).find()) {
            throw new SecurityException("Only SELECT statements are allowed");
        }
        if (DANGEROUS_SQL.matcher(sql).find()) {
            throw new SecurityException("Dangerous SQL keyword or delimiter detected");
        }

        Matcher limitMatcher = LIMIT_CLAUSE.matcher(sql);
        if (!limitMatcher.find()) {
            return sql + " LIMIT " + MAX_ROWS;
        }

        int requestedLimit;
        try {
            requestedLimit = Integer.parseInt(limitMatcher.group(1));
        }
        catch (NumberFormatException exception) {
            throw new SecurityException("Invalid LIMIT value", exception);
        }

        if (requestedLimit > MAX_ROWS) {
            return sql.substring(0, limitMatcher.start(1))
                    + MAX_ROWS
                    + sql.substring(limitMatcher.end(1));
        }
        return sql;
    }

    public static Path sanitizeReportPath(String baseDir, String userFileName) {
        if (baseDir == null || baseDir.isBlank()
                || userFileName == null || userFileName.isBlank()) {
            throw new SecurityException("Base directory and file name must not be blank");
        }

        try {
            Path safeBase = Paths.get(baseDir).toAbsolutePath().normalize();
            Path userPath = Paths.get(userFileName);

            boolean containsParentTraversal = StreamSupport.stream(userPath.spliterator(), false)
                    .anyMatch(segment -> "..".equals(segment.toString()));
            // getRoot() also rejects Windows drive-relative input such as C:secret.txt.
            if (userPath.isAbsolute() || userPath.getRoot() != null || containsParentTraversal) {
                throw new SecurityException("Absolute paths and parent traversal are forbidden");
            }

            Path resolvedPath = safeBase.resolve(userPath).normalize();
            if (!resolvedPath.startsWith(safeBase)) {
                throw new SecurityException("Report path escapes the configured base directory");
            }
            return resolvedPath;
        }
        catch (InvalidPathException exception) {
            throw new SecurityException("Invalid report path", exception);
        }
    }
}

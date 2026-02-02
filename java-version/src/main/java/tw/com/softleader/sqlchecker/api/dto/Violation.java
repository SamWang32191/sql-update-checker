package tw.com.softleader.sqlchecker.api.dto;

public record Violation(int line, int column, String sql, String message) {}

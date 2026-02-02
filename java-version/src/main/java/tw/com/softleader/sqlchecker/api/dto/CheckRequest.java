package tw.com.softleader.sqlchecker.api.dto;

public record CheckRequest(String sql, String filename, String dialect) {}

package tw.com.softleader.sqlchecker.api.dto;

import java.util.List;

public record CheckResult(String file, boolean passed, List<Violation> violations) {}

package tw.com.softleader.sqlchecker.checker;

import java.util.regex.Pattern;

final class WhitelistMatcher {

  private static final Pattern IGNORE_PATTERN =
      Pattern.compile("--\\s*UPDATE_CHECKER\\s*:\\s*ignore", Pattern.CASE_INSENSITIVE);

  boolean isIgnored(String sql, int updateLine1Based) {
    if (updateLine1Based <= 0) {
      return false;
    }

    String[] lines = sql.split("\\n", -1);
    int updateIndex = updateLine1Based - 1;
    if (updateIndex >= lines.length) {
      return false;
    }

    int start = Math.max(0, updateIndex - 5);
    for (int i = start; i <= updateIndex; i++) {
      if (IGNORE_PATTERN.matcher(lines[i]).find()) {
        return true;
      }
    }

    return false;
  }
}

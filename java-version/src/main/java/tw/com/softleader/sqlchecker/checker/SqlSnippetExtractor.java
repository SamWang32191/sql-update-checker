package tw.com.softleader.sqlchecker.checker;

final class SqlSnippetExtractor {

  static String extract(String sql, int startOffset, int endOffsetExclusive) {
    int safeStart = clamp(startOffset, 0, sql.length());
    int safeEnd = clamp(endOffsetExclusive, safeStart, sql.length());

    String snippet = sql.substring(safeStart, safeEnd).trim();
    if (snippet.length() <= 100) {
      return snippet;
    }
    return snippet.substring(0, 100) + "...";
  }

  private static int clamp(int value, int minInclusive, int maxInclusive) {
    return Math.max(minInclusive, Math.min(value, maxInclusive));
  }
}

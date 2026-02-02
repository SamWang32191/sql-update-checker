package tw.com.softleader.sqlchecker.checker;

import java.util.ArrayList;
import java.util.List;

final class UpdateCandidateScanner {

  List<UpdateCandidate> scan(String sql) {
    List<UpdateCandidate> candidates = new ArrayList<>();

    int i = 0;
    while (i < sql.length()) {
      ScanResult found = findNextUpdate(sql, i);
      if (found == null) {
        break;
      }

      int start = found.updateOffset;
      int end = findStatementEnd(sql, found.resumeOffset);
      candidates.add(new UpdateCandidate(start, end));
      i = end;
    }

    return candidates;
  }

  private ScanResult findNextUpdate(String sql, int startOffset) {
    int i = startOffset;
    while (i < sql.length()) {
      int next = skipNonCode(sql, i);
      if (next != i) {
        i = next;
        continue;
      }

      if (looksLikeUpdateKeyword(sql, i)) {
        return new ScanResult(i, i + 6);
      }

      i++;
    }
    return null;
  }

  private int findStatementEnd(String sql, int startOffset) {
    int i = startOffset;
    while (i < sql.length()) {
      int next = skipNonCode(sql, i);
      if (next != i) {
        i = next;
        continue;
      }

      if (sql.charAt(i) == ';') {
        return i;
      }
      i++;
    }
    return sql.length();
  }

  private int skipNonCode(String sql, int i) {
    if (startsLineComment(sql, i)) {
      return skipLineComment(sql, i + 2);
    }
    if (startsBlockComment(sql, i)) {
      return skipBlockComment(sql, i + 2);
    }
    if (sql.charAt(i) == '\'') {
      return skipSingleQuoted(sql, i + 1);
    }
    if (sql.charAt(i) == '"') {
      return skipDoubleQuoted(sql, i + 1);
    }
    if (startsOracleQQuote(sql, i)) {
      return skipOracleQQuote(sql, i);
    }
    if (sql.charAt(i) == '$') {
      int next = trySkipDollarQuote(sql, i);
      if (next != i) {
        return next;
      }
    }
    return i;
  }

  private static boolean looksLikeUpdateKeyword(String sql, int offset) {
    if (offset + 6 > sql.length()) {
      return false;
    }

    char before = offset > 0 ? sql.charAt(offset - 1) : '\0';
    char after = offset + 6 < sql.length() ? sql.charAt(offset + 6) : '\0';
    if (isIdentChar(before) || isIdentChar(after)) {
      return false;
    }

    return equalsIgnoreCase(sql, offset, "update");
  }

  private static boolean equalsIgnoreCase(String sql, int offset, String keyword) {
    for (int k = 0; k < keyword.length(); k++) {
      char a = Character.toLowerCase(sql.charAt(offset + k));
      char b = keyword.charAt(k);
      if (a != b) {
        return false;
      }
    }
    return true;
  }

  private static boolean isIdentChar(char c) {
    return Character.isLetterOrDigit(c) || c == '_';
  }

  private static boolean startsLineComment(String sql, int i) {
    return i + 1 < sql.length() && sql.charAt(i) == '-' && sql.charAt(i + 1) == '-';
  }

  private static int skipLineComment(String sql, int i) {
    while (i < sql.length() && sql.charAt(i) != '\n') {
      i++;
    }
    return i;
  }

  private static boolean startsBlockComment(String sql, int i) {
    return i + 1 < sql.length() && sql.charAt(i) == '/' && sql.charAt(i + 1) == '*';
  }

  private static int skipBlockComment(String sql, int i) {
    while (i + 1 < sql.length()) {
      if (sql.charAt(i) == '*' && sql.charAt(i + 1) == '/') {
        return i + 2;
      }
      i++;
    }
    return sql.length();
  }

  private static int skipSingleQuoted(String sql, int i) {
    while (i < sql.length()) {
      if (sql.charAt(i) == '\'' && (i + 1 >= sql.length() || sql.charAt(i + 1) != '\'')) {
        return i + 1;
      }
      if (sql.charAt(i) == '\'' && i + 1 < sql.length() && sql.charAt(i + 1) == '\'') {
        i += 2;
        continue;
      }
      i++;
    }
    return sql.length();
  }

  private static int skipDoubleQuoted(String sql, int i) {
    while (i < sql.length()) {
      if (sql.charAt(i) == '"' && (i + 1 >= sql.length() || sql.charAt(i + 1) != '"')) {
        return i + 1;
      }
      if (sql.charAt(i) == '"' && i + 1 < sql.length() && sql.charAt(i + 1) == '"') {
        i += 2;
        continue;
      }
      i++;
    }
    return sql.length();
  }

  private static boolean startsOracleQQuote(String sql, int i) {
    if (i + 2 >= sql.length()) {
      return false;
    }
    char c0 = sql.charAt(i);
    char c1 = sql.charAt(i + 1);
    char c2 = sql.charAt(i + 2);
    return (c0 == 'q' || c0 == 'Q') && c1 == '\'' && c2 != '\0';
  }

  private static int skipOracleQQuote(String sql, int i) {
    int start = i;
    if (start + 3 >= sql.length()) {
      return sql.length();
    }
    char opener = sql.charAt(start + 2);
    char closer = oracleQQuoteCloser(opener);

    int j = start + 3;
    while (j + 1 < sql.length()) {
      if (sql.charAt(j) == closer && sql.charAt(j + 1) == '\'') {
        return j + 2;
      }
      j++;
    }
    return sql.length();
  }

  private static char oracleQQuoteCloser(char opener) {
    return switch (opener) {
      case '[' -> ']';
      case '(' -> ')';
      case '{' -> '}';
      case '<' -> '>';
      default -> opener;
    };
  }

  private static int trySkipDollarQuote(String sql, int i) {
    int second = sql.indexOf('$', i + 1);
    if (second < 0) {
      return i;
    }
    String tag = sql.substring(i, second + 1);
    if (!isDollarQuoteTag(tag)) {
      return i;
    }
    int end = sql.indexOf(tag, second + 1);
    if (end < 0) {
      return sql.length();
    }
    return end + tag.length();
  }

  private static boolean isDollarQuoteTag(String tag) {
    if (tag.length() < 2 || tag.charAt(0) != '$' || tag.charAt(tag.length() - 1) != '$') {
      return false;
    }
    for (int i = 1; i < tag.length() - 1; i++) {
      char c = tag.charAt(i);
      if (!Character.isLetterOrDigit(c) && c != '_') {
        return false;
      }
    }
    return true;
  }

  record UpdateCandidate(int startOffset, int endOffsetExclusive) {}

  private record ScanResult(int updateOffset, int resumeOffset) {}
}

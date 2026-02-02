package tw.com.softleader.sqlchecker.checker;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.update.Update;
import org.springframework.stereotype.Service;
import tw.com.softleader.sqlchecker.api.dto.CheckResult;
import tw.com.softleader.sqlchecker.api.dto.Violation;

@Service
public class SqlUpdateCheckerService {

  private static final String NO_WHERE_MESSAGE =
      "UPDATE statement without WHERE clause - this will update all rows!";
  private static final String PARSE_FAILED_MESSAGE =
      "Failed to parse UPDATE statement; treat as unsafe";

  private final UpdateCandidateScanner scanner = new UpdateCandidateScanner();
  private final WhitelistMatcher whitelistMatcher = new WhitelistMatcher();

  public CheckResult check(String filename, String sql) {
    List<Violation> violations = findViolations(sql);
    return new CheckResult(filename, violations.isEmpty(), violations);
  }

  private List<Violation> findViolations(String sql) {
    LineIndex lineIndex = LineIndex.fromText(sql);
    Map<Integer, Violation> dedupedByLine = new TreeMap<>();

    for (UpdateCandidateScanner.UpdateCandidate c : scanner.scan(sql)) {
      Violation v = toViolationIfUnsafe(sql, lineIndex, c);
      if (v != null) {
        dedupedByLine.putIfAbsent(v.line(), v);
      }
    }

    return List.copyOf(dedupedByLine.values());
  }

  private Violation toViolationIfUnsafe(
      String sql, LineIndex lineIndex, UpdateCandidateScanner.UpdateCandidate candidate) {
    LineIndex.Position pos = lineIndex.lineColumnAt(candidate.startOffset());
    if (whitelistMatcher.isIgnored(sql, pos.line())) {
      return null;
    }

    String statement =
        sql.substring(
                candidate.startOffset(), Math.min(candidate.endOffsetExclusive(), sql.length()))
            .trim();
    ParseDecision decision = classifyUpdate(statement);
    if (decision == ParseDecision.SAFE) {
      return null;
    }

    String snippet =
        SqlSnippetExtractor.extract(sql, candidate.startOffset(), candidate.endOffsetExclusive());
    return new Violation(pos.line(), pos.column(), snippet, decision.message);
  }

  private ParseDecision classifyUpdate(String updateSnippet) {
    try {
      Statement stmt = CCJSqlParserUtil.parse(updateSnippet);
      if (stmt instanceof Update u) {
        return u.getWhere() == null ? ParseDecision.UNSAFE_NO_WHERE : ParseDecision.SAFE;
      }
      return ParseDecision.SAFE;
    } catch (JSQLParserException e) {
      return ParseDecision.UNSAFE_PARSE_FAILED;
    }
  }

  private enum ParseDecision {
    SAFE(null),
    UNSAFE_NO_WHERE(NO_WHERE_MESSAGE),
    UNSAFE_PARSE_FAILED(PARSE_FAILED_MESSAGE);

    private final String message;

    ParseDecision(String message) {
      this.message = message;
    }
  }
}

package tw.com.softleader.sqlchecker.checker;

import java.util.List;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class UpdateCandidateScannerTest {

  private final UpdateCandidateScanner scanner = new UpdateCandidateScanner();

  @Test
  void ignores_update_in_line_comment_and_string() {
    String sql = "-- UPDATE t SET a=1;\nSELECT 'UPDATE t SET a=1;';\nUPDATE t SET a=1;";
    List<UpdateCandidateScanner.UpdateCandidate> c = scanner.scan(sql);

    Assertions.assertThat(c).hasSize(1);
    String snippet =
        SqlSnippetExtractor.extract(
            sql, c.getFirst().startOffset(), c.getFirst().endOffsetExclusive());
    Assertions.assertThat(snippet).isEqualTo("UPDATE t SET a=1");
  }

  @Test
  void ignores_update_inside_oracle_q_quote() {
    String sql = "SELECT q'[UPDATE t SET a=1;]' FROM dual;\nUPDATE t SET a=1;";
    List<UpdateCandidateScanner.UpdateCandidate> c = scanner.scan(sql);

    Assertions.assertThat(c).hasSize(1);
    String snippet =
        SqlSnippetExtractor.extract(
            sql, c.getFirst().startOffset(), c.getFirst().endOffsetExclusive());
    Assertions.assertThat(snippet).isEqualTo("UPDATE t SET a=1");
  }

  @Test
  void ignores_update_inside_postgres_dollar_quote() {
    String sql = "DO $$ BEGIN UPDATE t SET a=1; END; $$;\nUPDATE t SET a=1;";
    List<UpdateCandidateScanner.UpdateCandidate> c = scanner.scan(sql);

    Assertions.assertThat(c).hasSize(1);
    String snippet =
        SqlSnippetExtractor.extract(
            sql, c.getFirst().startOffset(), c.getFirst().endOffsetExclusive());
    Assertions.assertThat(snippet).isEqualTo("UPDATE t SET a=1");
  }
}

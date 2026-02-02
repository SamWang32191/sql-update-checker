package tw.com.softleader.sqlchecker.checker;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class SqlSnippetExtractorTest {

  @Test
  void trims_and_truncates_to_100_chars_plus_ellipsis() {
    String sql = "   UPDATE t SET a = 1 " + "x".repeat(200) + ";   ";
    String snippet = SqlSnippetExtractor.extract(sql, 0, sql.length());

    Assertions.assertThat(snippet).doesNotStartWith(" ");
    Assertions.assertThat(snippet.length()).isEqualTo(103);
    Assertions.assertThat(snippet).endsWith("...");
  }
}

package tw.com.softleader.sqlchecker.checker;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class WhitelistMatcherTest {

  private final WhitelistMatcher matcher = new WhitelistMatcher();

  @Test
  void matches_ignore_in_same_line() {
    String sql = "-- UPDATE_CHECKER: ignore\nUPDATE t SET a=1;";

    Assertions.assertThat(matcher.isIgnored(sql, 2)).isTrue();
  }

  @Test
  void matches_ignore_up_to_5_lines_above() {
    String sql = "-- UPDATE_CHECKER: ignore\n\n\n\n\nUPDATE t SET a=1;";

    Assertions.assertThat(matcher.isIgnored(sql, 6)).isTrue();
  }

  @Test
  void does_not_match_ignore_more_than_5_lines_above() {
    String sql = "-- UPDATE_CHECKER: ignore\n\n\n\n\n\nUPDATE t SET a=1;";

    Assertions.assertThat(matcher.isIgnored(sql, 7)).isFalse();
  }

  @Test
  void matches_case_insensitive_and_spacing() {
    String sql = "--update_checker :Ignore\nUPDATE t SET a=1;";

    Assertions.assertThat(matcher.isIgnored(sql, 2)).isTrue();
  }
}

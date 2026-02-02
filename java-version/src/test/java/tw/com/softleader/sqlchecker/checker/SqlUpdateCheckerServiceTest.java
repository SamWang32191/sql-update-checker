package tw.com.softleader.sqlchecker.checker;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import tw.com.softleader.sqlchecker.api.dto.CheckResult;

class SqlUpdateCheckerServiceTest {

  private final SqlUpdateCheckerService service = new SqlUpdateCheckerService();

  @Test
  void flags_update_without_where() {
    CheckResult result = service.check("x.sql", "UPDATE t SET a=1;");

    Assertions.assertThat(result.passed()).isFalse();
    Assertions.assertThat(result.violations()).hasSize(1);
    Assertions.assertThat(result.violations().getFirst().line()).isEqualTo(1);
    Assertions.assertThat(result.violations().getFirst().column()).isEqualTo(1);
    Assertions.assertThat(result.violations().getFirst().sql()).isEqualTo("UPDATE t SET a=1");
  }

  @Test
  void does_not_flag_update_with_where() {
    CheckResult result = service.check("x.sql", "UPDATE t SET a=1 WHERE id=1;");

    Assertions.assertThat(result.passed()).isTrue();
    Assertions.assertThat(result.violations()).isEmpty();
  }

  @Test
  void ignores_update_when_whitelisted_within_5_lines() {
    String sql = "-- UPDATE_CHECKER: ignore\nUPDATE t SET a=1;";
    CheckResult result = service.check("x.sql", sql);

    Assertions.assertThat(result.passed()).isTrue();
    Assertions.assertThat(result.violations()).isEmpty();
  }

  @Test
  void handles_oracle_plsql_block_and_preserves_line_column() {
    String sql = "BEGIN\n  UPDATE t SET a=1;\n  UPDATE t SET a=2 WHERE id=1;\nEND;\n/";
    CheckResult result = service.check("x.sql", sql);

    Assertions.assertThat(result.passed()).isFalse();
    Assertions.assertThat(result.violations()).hasSize(1);
    Assertions.assertThat(result.violations().getFirst().line()).isEqualTo(2);
    Assertions.assertThat(result.violations().getFirst().column()).isEqualTo(3);
  }

  @Test
  void dedupes_by_line() {
    String sql = "UPDATE t SET a=1; UPDATE t SET a=2;";
    CheckResult result = service.check("x.sql", sql);

    Assertions.assertThat(result.violations()).hasSize(1);
    Assertions.assertThat(result.violations().getFirst().column()).isEqualTo(1);
  }

  @Test
  void does_not_false_positive_when_update_is_long_but_has_where() {
    String sql =
        "UPDATE public.mod_policy_remark SET seq_no = 4 "
            + "WHERE code = 'ending' AND policy_id = (SELECT id FROM public.mod_policy WHERE endst_policy_no = '188825EME200007');";
    CheckResult result = service.check("x.sql", sql);

    Assertions.assertThat(result.passed()).isTrue();
    Assertions.assertThat(result.violations()).isEmpty();
  }
}

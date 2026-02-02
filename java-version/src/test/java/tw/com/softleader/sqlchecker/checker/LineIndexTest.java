package tw.com.softleader.sqlchecker.checker;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class LineIndexTest {

  @Test
  void line_column_are_1_based() {
    LineIndex idx = LineIndex.fromText("A\nBC\n");

    Assertions.assertThat(idx.lineColumnAt(0)).isEqualTo(new LineIndex.Position(1, 1));
    Assertions.assertThat(idx.lineColumnAt(1)).isEqualTo(new LineIndex.Position(1, 2));
    Assertions.assertThat(idx.lineColumnAt(2)).isEqualTo(new LineIndex.Position(2, 1));
    Assertions.assertThat(idx.lineColumnAt(3)).isEqualTo(new LineIndex.Position(2, 2));
    Assertions.assertThat(idx.lineColumnAt(4)).isEqualTo(new LineIndex.Position(2, 3));
    Assertions.assertThat(idx.lineColumnAt(5)).isEqualTo(new LineIndex.Position(3, 1));
  }
}

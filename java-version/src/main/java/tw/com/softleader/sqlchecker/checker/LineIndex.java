package tw.com.softleader.sqlchecker.checker;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

final class LineIndex {

  private final int[] lineStartOffsets;
  private final int textLength;

  private LineIndex(int[] lineStartOffsets, int textLength) {
    this.lineStartOffsets = lineStartOffsets;
    this.textLength = textLength;
  }

  static LineIndex fromText(String text) {
    List<Integer> starts = new ArrayList<>();
    starts.add(0);

    for (int i = 0; i < text.length(); i++) {
      if (text.charAt(i) == '\n') {
        starts.add(i + 1);
      }
    }

    int[] offsets = new int[starts.size()];
    for (int i = 0; i < starts.size(); i++) {
      offsets[i] = starts.get(i);
    }
    return new LineIndex(offsets, text.length());
  }

  Position lineColumnAt(int offset) {
    int safeOffset = Math.max(0, Math.min(offset, textLength));

    int idx = Arrays.binarySearch(lineStartOffsets, safeOffset);
    int lineIndex = idx >= 0 ? idx : (-idx - 2);
    int lineStart = lineStartOffsets[Math.max(0, lineIndex)];

    int lineNumber = Math.max(1, lineIndex + 1);
    int columnNumber = (safeOffset - lineStart) + 1;
    return new Position(lineNumber, columnNumber);
  }

  record Position(int line, int column) {}
}

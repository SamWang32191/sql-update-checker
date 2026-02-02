export class PositionMapper {
  getLineColumn(sql: string, position: number): { line: number; column: number } {
    if (position < 0 || position > sql.length) {
      return { line: 1, column: 1 };
    }
    
    const textBeforePosition = sql.substring(0, position);
    const lines = textBeforePosition.split('\n');
    
    return {
      line: lines.length,
      column: (lines[lines.length - 1] || '').length + 1
    };
  }
}

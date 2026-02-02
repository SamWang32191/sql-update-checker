import { Violation } from './types.js';
import { PositionMapper } from './position-mapper.js';

export class Analyzer {
  private positionMapper: PositionMapper;

  constructor() {
    this.positionMapper = new PositionMapper();
  }

  analyzeUpdateStatements(ast: any, sql: string, filename: string): Violation[] {
    const violations: Violation[] = [];
    
    if (!ast) return violations;
    
    const updatePositions = this.findUpdatePositions(sql);
    
    this.traverseAST(ast, sql, filename, violations, updatePositions);
    
    return violations;
  }

  private findUpdatePositions(sql: string): number[] {
    const positions: number[] = [];
    const lines = sql.split('\n');
    let charIndex = 0;
    
    for (let lineIndex = 0; lineIndex < lines.length; lineIndex++) {
      const line = lines[lineIndex];
      const updateMatch = line.match(/\bUPDATE\s/i);
      if (updateMatch) {
        positions.push(charIndex + line.indexOf(updateMatch[0]));
      }
      charIndex += line.length + 1; // +1 for newline
    }
    
    return positions;
  }

  private traverseAST(node: any, sql: string, filename: string, violations: Violation[], updatePositions: number[]): void {
    if (!node || typeof node !== 'object') return;
    
    let updateIndex = 0;
    
    const processNode = (n: any) => {
      if (!n || typeof n !== 'object') return;
      
      if (n.type === 'update') {
        const hasWhere = n.where && Object.keys(n.where).length > 0;
        
        if (!hasWhere && updateIndex < updatePositions.length) {
          const position = updatePositions[updateIndex];
          const location = this.positionMapper.getLineColumn(sql, position);
          const snippet = this.extractUpdateSnippet(sql, position);
          
          violations.push({
            file: filename,
            line: location.line,
            column: location.column,
            sql: snippet,
            message: 'UPDATE statement without WHERE clause - this will update all rows!'
          });
        }
        updateIndex++;
      }
      
      for (const key of Object.keys(n)) {
        const child = n[key];
        if (Array.isArray(child)) {
          for (const item of child) {
            processNode(item);
          }
        } else {
          processNode(child);
        }
      }
    };
    
    processNode(node);
  }

  private extractUpdateSnippet(sql: string, position: number): string {
    const endOfStatement = sql.indexOf(';', position);
    const endPos = endOfStatement > 0 ? endOfStatement : sql.length;
    let snippet = sql.substring(position, endPos).trim();
    
    if (snippet.length > 100) {
      snippet = snippet.substring(0, 100) + '...';
    }
    
    return snippet;
  }
}

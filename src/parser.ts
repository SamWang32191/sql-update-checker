import SQLParserModule from 'node-sql-parser';

export type ParseResult = {
  ast: any;
  error: string | null;
  statements: any[];
};

const { Parser } = SQLParserModule;

export class SQLParser {
  private parser: any;

  constructor() {
    this.parser = new Parser();
  }

  parseSQL(sql: string, filename: string): ParseResult {
    try {
      const ast = this.parser.astify(sql, { database: 'postgresql' });
      const statements = Array.isArray(ast) ? ast : [ast];
      return {
        ast,
        error: null,
        statements
      };
    } catch (error: any) {
      const errorMessage = error.message || 'Unknown parsing error';
      return {
        ast: null,
        error: `Parse error in ${filename}: ${errorMessage}`,
        statements: []
      };
    }
  }
}

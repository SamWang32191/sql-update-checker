export interface Violation {
  file: string;
  line: number;
  column: number;
  sql: string;
  message: string;
}

export interface Config {
  include: string[];
  exclude: string[];
  ignorePatterns: string[];
  json?: boolean;
}

export interface CheckResult {
  file: string;
  violations: Violation[];
  passed: boolean;
}

export interface ParseResult {
  ast: any;
  error: string | null;
  statements: any[];
}

export interface WhitelistConfig {
  ignorePatterns: string[];
  exclude: string[];
}

export interface WhitelistEntry {
  type: 'comment' | 'pattern' | 'file';
  line?: number;
  pattern?: string;
  file?: string;
}

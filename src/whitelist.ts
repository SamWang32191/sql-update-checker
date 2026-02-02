import * as fs from 'fs';
import { WhitelistConfig, WhitelistEntry, Violation } from './types.js';

export class Whitelist {
  private ignoreCommentPattern = /--\s*UPDATE_CHECKER\s*:\s*ignore/i;
  private entries: WhitelistEntry[] = [];
  private config: WhitelistConfig = {
    ignorePatterns: [],
    exclude: []
  };

  isIgnored(sql: string, line: number, updateLine: number): boolean {
    this.buildEntriesFromSQL(sql, updateLine);
    
    for (const entry of this.entries) {
      if (entry.type === 'comment') {
        if (entry.line !== undefined && entry.line === updateLine) {
          return true;
        }
      }
    }
    return false;
  }

  private buildEntriesFromSQL(sql: string, updateLine: number): void {
    const lines = sql.split('\n');
    const startLine = Math.max(0, updateLine - 5);
    
    for (let i = startLine; i <= updateLine; i++) {
      const lineContent = lines[i];
      if (lineContent && this.ignoreCommentPattern.test(lineContent)) {
        this.entries.push({
          type: 'comment',
          line: i + 1
        });
      }
    }
  }

  loadConfig(configPath?: string): WhitelistConfig {
    const defaultConfig: WhitelistConfig = {
      ignorePatterns: [],
      exclude: []
    };

    if (!configPath) {
      this.config = defaultConfig;
      return this.config;
    }

    try {
      const content = fs.readFileSync(configPath, 'utf-8');
      const YAML = require('yaml');
      const userConfig = YAML.parse(content);
      this.config = { ...defaultConfig, ...userConfig };
    } catch (error) {
      this.config = defaultConfig;
    }

    return this.config;
  }

  shouldSkipFile(filePath: string, whitelistConfig?: WhitelistConfig): boolean {
    const cfg = whitelistConfig || this.config;

    for (const pattern of cfg.exclude) {
      if (this.matchPattern(pattern, filePath)) {
        return true;
      }
    }
    return false;
  }

  private matchPattern(pattern: string, filePath: string): boolean {
    const normalizedPattern = pattern.replace(/\*\*/g, '{**}');
    const regexPattern = normalizedPattern
      .replace(/\*/g, '.*')
      .replace(/\?/g, '.');
    const regex = new RegExp(`^${regexPattern}$`);
    return regex.test(filePath);
  }

  matchPatternByContent(sql: string, updateLine: number): boolean {
    const lines = sql.split('\n');
    const contextStart = Math.max(0, updateLine - 10);
    const contextEnd = Math.min(lines.length, updateLine + 5);
    const context = lines.slice(contextStart, contextEnd).join(' ').toLowerCase();

    for (const pattern of this.config.ignorePatterns) {
      const lowerPattern = pattern.toLowerCase();
      if (context.includes(lowerPattern)) {
        return true;
      }
    }
    return false;
  }
}

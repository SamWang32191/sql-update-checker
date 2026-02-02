import express, { Request, Response } from 'express';
import path from 'path';
import { fileURLToPath } from 'url';
import { SQLParser } from './parser.js';
import { Analyzer } from './analyzer.js';
import { Whitelist } from './whitelist.js';
import { Violation, CheckResult } from './types.js';

const __dirname = path.dirname(fileURLToPath(import.meta.url));

const app = express();
const PORT = process.env.PORT || 3000;

// Middleware
app.use(express.json({ limit: '10mb' }));
app.use(express.urlencoded({ extended: true, limit: '10mb' }));
app.use(express.static(path.join(__dirname, '../public')));

// Initialize core modules
const parser = new SQLParser();
const analyzer = new Analyzer();
const whitelist = new Whitelist();

// Health check endpoint
app.get('/health', (_req: Request, res: Response) => {
  res.json({ status: 'ok', timestamp: new Date().toISOString() });
});

// Main API endpoint
app.post('/api/check', (req: Request, res: Response) => {
  try {
    const { sql, filename = 'input.sql' } = req.body;

    if (!sql || typeof sql !== 'string') {
      res.status(400).json({
        error: 'Missing or invalid SQL content',
        message: 'Please provide SQL content in the "sql" field'
      });
      return;
    }

    // Parse SQL
    const parseResult = parser.parseSQL(sql, filename);

    if (parseResult.error) {
      res.status(400).json({
        error: 'SQL Parse Error',
        message: parseResult.error,
        passed: false,
        violations: []
      });
      return;
    }

    // Analyze for UPDATE without WHERE
    const allViolations: Violation[] = [];
    const seenLines = new Set<number>();

    const stmtViolations = analyzer.analyzeUpdateStatements(
      parseResult.statements,
      sql,
      filename
    );

    for (const v of stmtViolations) {
      if (!seenLines.has(v.line) && !whitelist.isIgnored(sql, v.line, v.line)) {
        seenLines.add(v.line);
        allViolations.push(v);
      }
    }

    const result: CheckResult = {
      file: filename,
      violations: allViolations,
      passed: allViolations.length === 0
    };

    res.json(result);
  } catch (error: any) {
    console.error('Check error:', error);
    res.status(500).json({
      error: 'Internal Server Error',
      message: error.message || 'Unknown error occurred'
    });
  }
});

// Start server
app.listen(PORT, () => {
  console.log(`🚀 sql-update-checker server running on http://localhost:${PORT}`);
  console.log(`📋 Health check: http://localhost:${PORT}/health`);
  console.log(`🔍 API endpoint: POST http://localhost:${PORT}/api/check`);
});

export { app };

/**
 * A small, safe Python subset interpreter for the Code Lab.
 * Supports: variables, numbers, strings, lists, arithmetic, comparisons,
 * if/elif/else, while, for-in-range, functions with parameters and return,
 * comments and indentation. No imports, no files, no network — it cannot leave the page.
 */

const KEYWORDS = new Set([
  "if", "elif", "else", "while", "for", "in", "def", "return",
  "pass", "break", "continue", "and", "or", "not", "True", "False", "None",
]);

const TWO_CHAR = new Set(["**", "//", "==", "!=", "<=", ">="]);
const ONE_CHAR = new Set(["+", "-", "*", "/", "%", "=", "<", ">", "(", ")", "[", "]", ",", ":", ".", "{", "}"]);

class PyError extends Error {}

function tokenize(src) {
  const tokens = [];
  const lines = String(src).replace(/\r\n?/g, "\n").split("\n");
  const stack = [0];
  let pendingIndent = 0;

  for (let ln = 0; ln < lines.length; ln++) {
    let raw = lines[ln].replace(/\t/g, "    ");
    const trimmed = raw.trim();
    if (!trimmed || trimmed.startsWith("#")) continue;

    const indent = raw.length - raw.trimStart().length;
    if (indent > stack[stack.length - 1]) {
      stack.push(indent);
      pendingIndent += 1;
    } else {
      while (indent < stack[stack.length - 1]) {
        stack.pop();
        tokens.push({ type: "dedent" });
      }
      if (indent > stack[stack.length - 1]) throw new PyError(`IndentationError on line ${ln + 1}`);
    }
    while (pendingIndent > 0) {
      tokens.push({ type: "indent" });
      pendingIndent -= 1;
    }

    let i = indent;
    while (i < raw.length) {
      const ch = raw[i];
      if (ch === " ") { i += 1; continue; }
      if (ch === "#") break;

      if (ch === '"' || ch === "'") {
        const quote = ch;
        let j = i + 1;
        let value = "";
        while (j < raw.length && raw[j] !== quote) {
          if (raw[j] === "\\" && j + 1 < raw.length) {
            const next = raw[j + 1];
            value += next === "n" ? "\n" : next === "t" ? "\t" : next;
            j += 2;
            continue;
          }
          value += raw[j];
          j += 1;
        }
        if (j >= raw.length) throw new PyError(`SyntaxError: unterminated string on line ${ln + 1}`);
        tokens.push({ type: "string", value });
        i = j + 1;
        continue;
      }

      if (/[0-9]/.test(ch)) {
        let j = i;
        while (j < raw.length && /[0-9._]/.test(raw[j])) j += 1;
        const text = raw.slice(i, j).replace(/_/g, "");
        tokens.push({ type: "number", value: Number(text) });
        i = j;
        continue;
      }

      if (/[A-Za-z_]/.test(ch)) {
        let j = i;
        while (j < raw.length && /[A-Za-z0-9_]/.test(raw[j])) j += 1;
        const word = raw.slice(i, j);
        tokens.push(KEYWORDS.has(word) ? { type: "kw", value: word } : { type: "name", value: word });
        i = j;
        continue;
      }

      const two = raw.slice(i, i + 2);
      if (TWO_CHAR.has(two)) {
        tokens.push({ type: "op", value: two });
        i += 2;
        continue;
      }
      if (ONE_CHAR.has(ch)) {
        tokens.push({ type: "op", value: ch });
        i += 1;
        continue;
      }
      throw new PyError(`SyntaxError: unexpected character "${ch}" on line ${ln + 1}`);
    }
    tokens.push({ type: "newline" });
  }

  while (stack.length > 1) {
    stack.pop();
    tokens.push({ type: "dedent" });
  }
  tokens.push({ type: "eof" });
  return tokens;
}

function parse(tokens) {
  let pos = 0;
  const peek = () => tokens[pos];
  const next = () => tokens[pos++];
  const isKw = (v) => peek().type === "kw" && peek().value === v;
  const isOp = (v) => peek().type === "op" && peek().value === v;
  const expectOp = (v) => {
    if (!isOp(v)) throw new PyError(`SyntaxError: expected "${v}"`);
    return next();
  };
  const skipNewlines = () => {
    while (peek().type === "newline") next();
  };

  function parseBlock() {
    if (peek().type !== "newline") throw new PyError("SyntaxError: expected a new line after ':'");
    next();
    if (peek().type !== "indent") throw new PyError("IndentationError: expected an indented block");
    next();
    const body = [];
    while (peek().type !== "dedent" && peek().type !== "eof") {
      if (peek().type === "newline") { next(); continue; }
      body.push(parseStatement());
    }
    if (peek().type === "dedent") next();
    return body;
  }

  function parseStatement() {
    const t = peek();
    if (t.type === "kw") {
      if (t.value === "if") return parseIf();
      if (t.value === "while") {
        next();
        const cond = parseExpr();
        expectOp(":");
        return { type: "While", cond, body: parseBlock() };
      }
      if (t.value === "for") {
        next();
        const name = next();
        if (name.type !== "name") throw new PyError("SyntaxError: bad loop variable");
        if (!isKw("in")) throw new PyError("SyntaxError: expected 'in'");
        next();
        const iter = parseExpr();
        expectOp(":");
        return { type: "For", name: name.value, iter, body: parseBlock() };
      }
      if (t.value === "def") {
        next();
        const name = next();
        if (name.type !== "name") throw new PyError("SyntaxError: bad function name");
        expectOp("(");
        const params = [];
        while (!isOp(")")) {
          const p = next();
          if (p.type !== "name") throw new PyError("SyntaxError: bad parameter");
          params.push(p.value);
          if (isOp(",")) next();
        }
        expectOp(")");
        expectOp(":");
        return { type: "Def", name: name.value, params, body: parseBlock() };
      }
      if (t.value === "return") {
        next();
        const value = peek().type === "newline" ? null : parseExpr();
        return { type: "Return", value };
      }
      if (t.value === "pass") { next(); return { type: "Pass" }; }
      if (t.value === "break") { next(); return { type: "Break" }; }
      if (t.value === "continue") { next(); return { type: "Continue" }; }
    }

    const expr = parseExpr();
    if (isOp("=")) {
      next();
      const value = parseExpr();
      return { type: "Assign", target: expr, value };
    }
    return { type: "Expr", expr };
  }

  function parseIf() {
    next();
    const branches = [];
    let cond = parseExpr();
    expectOp(":");
    branches.push({ cond, body: parseBlock() });
    let elseBody = null;
    skipNewlines();
    while (isKw("elif")) {
      next();
      const c = parseExpr();
      expectOp(":");
      branches.push({ cond: c, body: parseBlock() });
      skipNewlines();
    }
    if (isKw("else")) {
      next();
      expectOp(":");
      elseBody = parseBlock();
    }
    return { type: "If", branches, elseBody };
  }

  function parseExpr() {
    return parseOr();
  }

  function parseOr() {
    let left = parseAnd();
    while (isKw("or")) {
      next();
      left = { type: "BoolOp", op: "or", left, right: parseAnd() };
    }
    return left;
  }

  function parseAnd() {
    let left = parseNot();
    while (isKw("and")) {
      next();
      left = { type: "BoolOp", op: "and", left, right: parseNot() };
    }
    return left;
  }

  function parseNot() {
    if (isKw("not")) {
      next();
      return { type: "Unary", op: "not", expr: parseNot() };
    }
    return parseComparison();
  }

  function parseComparison() {
    let left = parseAdditive();
    while (peek().type === "op" && ["==", "!=", "<", ">", "<=", ">="].includes(peek().value)) {
      const op = next().value;
      left = { type: "Compare", op, left, right: parseAdditive() };
    }
    return left;
  }

  function parseAdditive() {
    let left = parseMultiplicative();
    while (isOp("+") || isOp("-")) {
      const op = next().value;
      left = { type: "Bin", op, left, right: parseMultiplicative() };
    }
    return left;
  }

  function parseMultiplicative() {
    let left = parseUnary();
    while (isOp("*") || isOp("/") || isOp("//") || isOp("%")) {
      const op = next().value;
      left = { type: "Bin", op, left, right: parseUnary() };
    }
    return left;
  }

  function parseUnary() {
    if (isOp("-")) { next(); return { type: "Unary", op: "-", expr: parseUnary() }; }
    if (isOp("+")) { next(); return parseUnary(); }
    return parsePower();
  }

  function parsePower() {
    const base = parsePostfix();
    if (isOp("**")) {
      next();
      return { type: "Bin", op: "**", left: base, right: parseUnary() };
    }
    return base;
  }

  function parsePostfix() {
    let node = parsePrimary();
    for (;;) {
      if (isOp("(")) {
        next();
        const args = [];
        while (!isOp(")")) {
          args.push(parseExpr());
          if (isOp(",")) next();
        }
        expectOp(")");
        node = { type: "Call", callee: node, args };
      } else if (isOp("[")) {
        next();
        const index = parseExpr();
        expectOp("]");
        node = { type: "Index", object: node, index };
      } else if (isOp(".")) {
        next();
        const name = next();
        if (name.type !== "name") throw new PyError("SyntaxError: bad attribute");
        node = { type: "Attr", object: node, name: name.value };
      } else {
        return node;
      }
    }
  }

  function parsePrimary() {
    const t = next();
    if (t.type === "number") return { type: "Num", value: t.value };
    if (t.type === "string") return { type: "Str", value: t.value };
    if (t.type === "name") return { type: "Name", name: t.value };
    if (t.type === "kw") {
      if (t.value === "True") return { type: "Const", value: true };
      if (t.value === "False") return { type: "Const", value: false };
      if (t.value === "None") return { type: "Const", value: null };
    }
    if (t.type === "op" && t.value === "(") {
      const expr = parseExpr();
      expectOp(")");
      return expr;
    }
    if (t.type === "op" && t.value === "[") {
      const items = [];
      while (!isOp("]")) {
        items.push(parseExpr());
        if (isOp(",")) next();
      }
      expectOp("]");
      return { type: "List", items };
    }
    throw new PyError("SyntaxError: unexpected token");
  }

  const program = [];
  skipNewlines();
  while (peek().type !== "eof") {
    program.push(parseStatement());
    skipNewlines();
  }
  return program;
}

const RETURN = Symbol("return");
const BREAK = Symbol("break");
const CONTINUE = Symbol("continue");

class Env {
  constructor(parent = null) {
    this.vars = new Map();
    this.parent = parent;
  }
  get(name) {
    let env = this;
    while (env) {
      if (env.vars.has(name)) return env.vars.get(name);
      env = env.parent;
    }
    throw new PyError(`NameError: name '${name}' is not defined`);
  }
  set(name, value) {
    this.vars.set(name, value);
  }
}

const isPyList = (v) => Array.isArray(v);

function repr(value, nested = false) {
  if (value === null || value === undefined) return "None";
  if (typeof value === "boolean") return value ? "True" : "False";
  if (typeof value === "number") {
    return Number.isInteger(value) ? String(value) : String(Number(value.toFixed(6)));
  }
  if (typeof value === "string") return nested ? `'${value}'` : value;
  if (isPyList(value)) return `[${value.map((v) => repr(v, true)).join(", ")}]`;
  if (value && value.__pyfunc) return "<function>";
  return String(value);
}

function truthy(value) {
  if (value === null || value === undefined) return false;
  if (typeof value === "boolean") return value;
  if (typeof value === "number") return value !== 0;
  if (typeof value === "string") return value.length > 0;
  if (isPyList(value)) return value.length > 0;
  return true;
}

export function runPython(source, options = {}) {
  const maxSteps = options.maxSteps ?? 200000;
  let steps = 0;
  let output = "";

  const tick = () => {
    steps += 1;
    if (steps > maxSteps) throw new PyError("Your program ran for too long — check for an endless loop.");
  };

  const builtins = {
    print: (...args) => {
      output += args.map((a) => repr(a)).join(" ") + "\n";
      return null;
    },
    len: (v) => {
      if (typeof v === "string" || isPyList(v)) return v.length;
      throw new PyError("TypeError: object has no length");
    },
    range: (...args) => {
      const [start, stop, step] = args.length === 1 ? [0, args[0], 1] : [args[0], args[1], args[2] ?? 1];
      const out = [];
      if (step === 0) throw new PyError("ValueError: range() step must not be zero");
      if (step > 0) for (let i = start; i < stop; i += step) out.push(i);
      else for (let i = start; i > stop; i += step) out.push(i);
      if (out.length > 10000) throw new PyError("ValueError: range is too large");
      return out;
    },
    str: (v) => repr(v),
    int: (v) => Math.trunc(Number(v)),
    float: (v) => Number(v),
    abs: (v) => Math.abs(Number(v)),
    sum: (v) => (isPyList(v) ? v.reduce((a, b) => a + Number(b), 0) : 0),
    min: (...args) => Math.min(...(args.length === 1 && isPyList(args[0]) ? args[0] : args)),
    max: (...args) => Math.max(...(args.length === 1 && isPyList(args[0]) ? args[0] : args)),
    round: (v) => Math.round(Number(v)),
  };

  function evalExpr(node, env) {
    tick();
    switch (node.type) {
      case "Num":
      case "Str":
      case "Const":
        return node.value;
      case "Name": {
        if (envHas(env, node.name)) return env.get(node.name);
        if (Object.prototype.hasOwnProperty.call(builtins, node.name)) return { __builtin: node.name };
        throw new PyError(`NameError: name '${node.name}' is not defined`);
      }
      case "List":
        return node.items.map((item) => evalExpr(item, env));
      case "Unary": {
        if (node.op === "not") return !truthy(evalExpr(node.expr, env));
        return -Number(evalExpr(node.expr, env));
      }
      case "BoolOp": {
        const left = evalExpr(node.left, env);
        if (node.op === "and") return truthy(left) ? evalExpr(node.right, env) : left;
        return truthy(left) ? left : evalExpr(node.right, env);
      }
      case "Compare": {
        const l = evalExpr(node.left, env);
        const r = evalExpr(node.right, env);
        switch (node.op) {
          case "==": return l === r;
          case "!=": return l !== r;
          case "<": return l < r;
          case ">": return l > r;
          case "<=": return l <= r;
          case ">=": return l >= r;
          default: return false;
        }
      }
      case "Bin": {
        const l = evalExpr(node.left, env);
        const r = evalExpr(node.right, env);
        switch (node.op) {
          case "+":
            if (typeof l === "string" || typeof r === "string") return repr(l) + repr(r);
            if (isPyList(l) && isPyList(r)) return [...l, ...r];
            return Number(l) + Number(r);
          case "-": return Number(l) - Number(r);
          case "*":
            if (typeof l === "string" && typeof r === "number") return l.repeat(Math.max(0, r));
            return Number(l) * Number(r);
          case "/":
            if (Number(r) === 0) throw new PyError("ZeroDivisionError: division by zero");
            return Number(l) / Number(r);
          case "//": return Math.floor(Number(l) / Number(r));
          case "%": return Number(l) % Number(r);
          case "**": return Number(l) ** Number(r);
          default: throw new PyError(`SyntaxError: unknown operator ${node.op}`);
        }
      }
      case "Index": {
        const obj = evalExpr(node.object, env);
        const idx = Number(evalExpr(node.index, env));
        if (!isPyList(obj) && typeof obj !== "string") throw new PyError("TypeError: object is not subscriptable");
        const real = idx < 0 ? obj.length + idx : idx;
        if (real < 0 || real >= obj.length) throw new PyError("IndexError: list index out of range");
        return obj[real];
      }
      case "Attr": {
        const obj = evalExpr(node.object, env);
        return { __attr: node.name, target: obj };
      }
      case "Call": {
        const args = node.args.map((a) => evalExpr(a, env));
        const callee = evalExpr(node.callee, env);
        if (callee && callee.__builtin) {
          const fn = builtins[callee.__builtin];
          if (!fn) throw new PyError(`TypeError: '${callee.__builtin}' is not callable`);
          return fn(...args);
        }
        if (callee && callee.__attr) {
          const { target, __attr: name } = callee;
          if (isPyList(target) && name === "append") {
            target.push(args[0]);
            return null;
          }
          if (isPyList(target) && name === "pop") return target.pop();
          if (typeof target === "string" && name === "upper") return target.toUpperCase();
          if (typeof target === "string" && name === "lower") return target.toLowerCase();
          throw new PyError(`AttributeError: '${name}' is not supported`);
        }
        if (callee && callee.__pyfunc) {
          const local = new Env(callee.env);
          callee.params.forEach((p, i) => local.set(p, args[i] ?? null));
          try {
            execBlock(callee.body, local);
          } catch (signal) {
            if (signal && signal[RETURN] !== undefined) return signal.value;
            throw signal;
          }
          return null;
        }
        throw new PyError("TypeError: object is not callable");
      }
      default:
        throw new PyError("SyntaxError: unsupported expression");
    }
  }

  function envHas(env, name) {
    let e = env;
    while (e) {
      if (e.vars.has(name)) return true;
      e = e.parent;
    }
    return false;
  }

  function assign(target, value, env) {
    if (target.type === "Name") {
      env.set(target.name, value);
      return;
    }
    if (target.type === "Index") {
      const obj = evalExpr(target.object, env);
      const idx = Number(evalExpr(target.index, env));
      if (!isPyList(obj)) throw new PyError("TypeError: object does not support item assignment");
      obj[idx < 0 ? obj.length + idx : idx] = value;
      return;
    }
    throw new PyError("SyntaxError: invalid assignment target");
  }

  function execBlock(statements, env) {
    for (const stmt of statements) {
      execStatement(stmt, env);
    }
  }

  function execStatement(node, env) {
    tick();
    switch (node.type) {
      case "Expr":
        evalExpr(node.expr, env);
        return;
      case "Assign":
        assign(node.target, evalExpr(node.value, env), env);
        return;
      case "If": {
        for (const branch of node.branches) {
          if (truthy(evalExpr(branch.cond, env))) {
            execBlock(branch.body, env);
            return;
          }
        }
        if (node.elseBody) execBlock(node.elseBody, env);
        return;
      }
      case "While": {
        while (truthy(evalExpr(node.cond, env))) {
          tick();
          try {
            execBlock(node.body, env);
          } catch (signal) {
            if (signal === BREAK) break;
            if (signal === CONTINUE) continue;
            throw signal;
          }
        }
        return;
      }
      case "For": {
        const items = evalExpr(node.iter, env);
        if (!isPyList(items) && typeof items !== "string") throw new PyError("TypeError: object is not iterable");
        for (const item of items) {
          tick();
          env.set(node.name, item);
          try {
            execBlock(node.body, env);
          } catch (signal) {
            if (signal === BREAK) break;
            if (signal === CONTINUE) continue;
            throw signal;
          }
        }
        return;
      }
      case "Def":
        env.set(node.name, { __pyfunc: true, params: node.params, body: node.body, env });
        return;
      case "Return":
        throw { [RETURN]: true, value: node.value ? evalExpr(node.value, env) : null };
      case "Pass":
        return;
      case "Break":
        throw BREAK;
      case "Continue":
        throw CONTINUE;
      default:
        throw new PyError("SyntaxError: unsupported statement");
    }
  }

  try {
    const program = parse(tokenize(source));
    const globalEnv = new Env();
    execBlock(program, globalEnv);
    return { output, error: null };
  } catch (err) {
    if (err && err[RETURN] !== undefined) return { output, error: null };
    return { output, error: err?.message || "Something went wrong" };
  }
}

export function checkPython(source, expected) {
  const { output, error } = runPython(source);
  const clean = (s) => String(s ?? "").replace(/\r/g, "").replace(/\s+$/g, "").replace(/^\s+/g, "");
  return {
    output,
    error,
    passed: !error && clean(output) === clean(expected),
  };
}
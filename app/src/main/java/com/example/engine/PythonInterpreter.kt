package com.example.engine

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.truncate

data class PythonRunResult(
    val output: String,
    val error: String? = null
)

data class PythonCheckResult(
    val output: String,
    val error: String? = null,
    val passed: Boolean
)

/**
 * A small, safe Python subset interpreter for the Code Lab.
 * Supports: variables, numbers, strings, lists, arithmetic, comparisons,
 * if/elif/else, while, for-in-range, functions with parameters and return,
 * comments and indentation.
 */
object PythonInterpreter {
    private val KEYWORDS = setOf(
        "if", "elif", "else", "while", "for", "in", "def", "return",
        "pass", "break", "continue", "and", "or", "not", "True", "False", "None"
    )
    private val TWO_CHAR = setOf("**", "//", "==", "!=", "<=", ">=")
    private val ONE_CHAR = setOf('+', '-', '*', '/', '%', '=', '<', '>', '(', ')', '[', ']', ',', ':', '.', '{', '}')

    private class PyError(message: String) : RuntimeException(message)
    private class ReturnSignal(val value: Any?) : RuntimeException()
    private class BreakSignal : RuntimeException()
    private class ContinueSignal : RuntimeException()

    private sealed class Token {
        data class Kw(val value: String) : Token()
        data class Name(val value: String) : Token()
        data class Num(val value: Double, val isInt: Boolean) : Token()
        data class Str(val value: String) : Token()
        data class Op(val value: String) : Token()
        data object Indent : Token()
        data object Dedent : Token()
        data object Newline : Token()
        data object Eof : Token()
    }

    private sealed class Expr {
        data class Num(val value: Double) : Expr()
        data class Str(val value: String) : Expr()
        data class Const(val value: Any?) : Expr()
        data class Name(val name: String) : Expr()
        data class ListLit(val items: List<Expr>) : Expr()
        data class Unary(val op: String, val expr: Expr) : Expr()
        data class BoolOp(val op: String, val left: Expr, val right: Expr) : Expr()
        data class Compare(val op: String, val left: Expr, val right: Expr) : Expr()
        data class Bin(val op: String, val left: Expr, val right: Expr) : Expr()
        data class Index(val obj: Expr, val index: Expr) : Expr()
        data class Attr(val obj: Expr, val name: String) : Expr()
        data class Call(val callee: Expr, val args: List<Expr>) : Expr()
    }

    private sealed class Stmt {
        data class ExprStmt(val expr: Expr) : Stmt()
        data class Assign(val target: Expr, val value: Expr) : Stmt()
        data class IfBranch(val cond: Expr, val body: List<Stmt>)
        data class If(val branches: List<IfBranch>, val elseBody: List<Stmt>?) : Stmt()
        data class While(val cond: Expr, val body: List<Stmt>) : Stmt()
        data class For(val name: String, val iter: Expr, val body: List<Stmt>) : Stmt()
        data class Def(val name: String, val params: List<String>, val body: List<Stmt>) : Stmt()
        data class Return(val value: Expr?) : Stmt()
        data object Pass : Stmt()
        data object Break : Stmt()
        data object Continue : Stmt()
    }

    private class Env(val parent: Env? = null) {
        private val vars = HashMap<String, Any?>()

        fun has(name: String): Boolean {
            var cur: Env? = this
            while (cur != null) {
                if (cur.vars.containsKey(name)) return true
                cur = cur.parent
            }
            return false
        }

        fun get(name: String): Any? {
            var cur: Env? = this
            while (cur != null) {
                if (cur.vars.containsKey(name)) return cur.vars[name]
                cur = cur.parent
            }
            throw PyError("NameError: name '$name' is not defined")
        }

        fun set(name: String, value: Any?) {
            vars[name] = value
        }
    }

    private data class PyFunc(val params: List<String>, val body: List<Stmt>, val env: Env)
    private data class PyBuiltin(val name: String)
    private data class PyAttr(val target: Any?, val name: String)

    private fun tokenize(src: String): List<Token> {
        val tokens = mutableListOf<Token>()
        val lines = src.replace("\r\n", "\n").replace('\r', '\n').split('\n')
        val stack = ArrayDeque<Int>()
        stack.addLast(0)

        for (ln in lines.indices) {
            val raw = lines[ln].replace("\t", "    ")
            val trimmed = raw.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#")) continue

            val indent = raw.length - raw.trimStart().length
            if (indent > stack.last()) {
                stack.addLast(indent)
                tokens.add(Token.Indent)
            } else {
                while (indent < stack.last()) {
                    stack.removeLast()
                    tokens.add(Token.Dedent)
                }
                if (indent > stack.last()) throw PyError("IndentationError on line ${ln + 1}")
            }

            var i = indent
            while (i < raw.length) {
                val ch = raw[i]
                if (ch == ' ') {
                    i += 1
                    continue
                }
                if (ch == '#') break

                if (ch == '"' || ch == '\'') {
                    val quote = ch
                    var j = i + 1
                    val sb = StringBuilder()
                    while (j < raw.length && raw[j] != quote) {
                        if (raw[j] == '\\' && j + 1 < raw.length) {
                            when (val nxt = raw[j + 1]) {
                                'n' -> sb.append('\n')
                                't' -> sb.append('\t')
                                else -> sb.append(nxt)
                            }
                            j += 2
                            continue
                        }
                        sb.append(raw[j])
                        j += 1
                    }
                    if (j >= raw.length) throw PyError("SyntaxError: unterminated string on line ${ln + 1}")
                    tokens.add(Token.Str(sb.toString()))
                    i = j + 1
                    continue
                }

                if (ch.isDigit()) {
                    var j = i
                    while (j < raw.length && (raw[j].isDigit() || raw[j] == '.' || raw[j] == '_')) j += 1
                    val text = raw.substring(i, j).replace("_", "")
                    val num = text.toDoubleOrNull() ?: throw PyError("SyntaxError: invalid number on line ${ln + 1}")
                    tokens.add(Token.Num(num, !text.contains('.')))
                    i = j
                    continue
                }

                if (ch.isLetter() || ch == '_') {
                    var j = i
                    while (j < raw.length && (raw[j].isLetterOrDigit() || raw[j] == '_')) j += 1
                    val word = raw.substring(i, j)
                    tokens.add(if (word in KEYWORDS) Token.Kw(word) else Token.Name(word))
                    i = j
                    continue
                }

                if (i + 1 < raw.length) {
                    val two = raw.substring(i, i + 2)
                    if (two in TWO_CHAR) {
                        tokens.add(Token.Op(two))
                        i += 2
                        continue
                    }
                }
                if (ch in ONE_CHAR) {
                    tokens.add(Token.Op(ch.toString()))
                    i += 1
                    continue
                }
                throw PyError("SyntaxError: unexpected character \"$ch\" on line ${ln + 1}")
            }
            tokens.add(Token.Newline)
        }

        while (stack.size > 1) {
            stack.removeLast()
            tokens.add(Token.Dedent)
        }
        tokens.add(Token.Eof)
        return tokens
    }

    private class Parser(private val tokens: List<Token>) {
        private var pos = 0

        private fun peek(): Token = tokens.getOrElse(pos) { Token.Eof }
        private fun next(): Token = tokens.getOrElse(pos++) { Token.Eof }
        private fun isKw(v: String): Boolean = (peek() as? Token.Kw)?.value == v
        private fun isOp(v: String): Boolean = (peek() as? Token.Op)?.value == v
        private fun expectOp(v: String): Token {
            if (!isOp(v)) throw PyError("SyntaxError: expected \"$v\"")
            return next()
        }
        private fun skipNewlines() {
            while (peek() is Token.Newline) next()
        }

        fun parseProgram(): List<Stmt> {
            val program = mutableListOf<Stmt>()
            skipNewlines()
            while (peek() !is Token.Eof) {
                program.add(parseStatement())
                skipNewlines()
            }
            return program
        }

        private fun parseBlock(): List<Stmt> {
            if (peek() !is Token.Newline) throw PyError("SyntaxError: expected a new line after ':'")
            next()
            if (peek() !is Token.Indent) throw PyError("IndentationError: expected an indented block")
            next()
            val body = mutableListOf<Stmt>()
            while (peek() !is Token.Dedent && peek() !is Token.Eof) {
                if (peek() is Token.Newline) {
                    next()
                    continue
                }
                body.add(parseStatement())
            }
            if (peek() is Token.Dedent) next()
            return body
        }

        private fun parseStatement(): Stmt {
            val t = peek()
            if (t is Token.Kw) {
                when (t.value) {
                    "if" -> return parseIf()
                    "while" -> {
                        next()
                        val cond = parseExpr()
                        expectOp(":")
                        return Stmt.While(cond, parseBlock())
                    }
                    "for" -> {
                        next()
                        val name = next() as? Token.Name ?: throw PyError("SyntaxError: bad loop variable")
                        if (!isKw("in")) throw PyError("SyntaxError: expected 'in'")
                        next()
                        val iter = parseExpr()
                        expectOp(":")
                        return Stmt.For(name.value, iter, parseBlock())
                    }
                    "def" -> {
                        next()
                        val name = next() as? Token.Name ?: throw PyError("SyntaxError: bad function name")
                        expectOp("(")
                        val params = mutableListOf<String>()
                        while (!isOp(")")) {
                            val p = next() as? Token.Name ?: throw PyError("SyntaxError: bad parameter")
                            params.add(p.value)
                            if (isOp(",")) next()
                        }
                        expectOp(")")
                        expectOp(":")
                        return Stmt.Def(name.value, params, parseBlock())
                    }
                    "return" -> {
                        next()
                        val value = if (peek() is Token.Newline || peek() is Token.Eof) null else parseExpr()
                        return Stmt.Return(value)
                    }
                    "pass" -> { next(); return Stmt.Pass }
                    "break" -> { next(); return Stmt.Break }
                    "continue" -> { next(); return Stmt.Continue }
                }
            }
            val expr = parseExpr()
            if (isOp("=")) {
                next()
                val value = parseExpr()
                return Stmt.Assign(expr, value)
            }
            return Stmt.ExprStmt(expr)
        }

        private fun parseIf(): Stmt.If {
            next()
            val branches = mutableListOf<Stmt.IfBranch>()
            val cond = parseExpr()
            expectOp(":")
            branches.add(Stmt.IfBranch(cond, parseBlock()))
            var elseBody: List<Stmt>? = null
            skipNewlines()
            while (isKw("elif")) {
                next()
                val c = parseExpr()
                expectOp(":")
                branches.add(Stmt.IfBranch(c, parseBlock()))
                skipNewlines()
            }
            if (isKw("else")) {
                next()
                expectOp(":")
                elseBody = parseBlock()
            }
            return Stmt.If(branches, elseBody)
        }

        private fun parseExpr(): Expr = parseOr()

        private fun parseOr(): Expr {
            var left = parseAnd()
            while (isKw("or")) {
                next()
                left = Expr.BoolOp("or", left, parseAnd())
            }
            return left
        }

        private fun parseAnd(): Expr {
            var left = parseNot()
            while (isKw("and")) {
                next()
                left = Expr.BoolOp("and", left, parseNot())
            }
            return left
        }

        private fun parseNot(): Expr {
            if (isKw("not")) {
                next()
                return Expr.Unary("not", parseNot())
            }
            return parseComparison()
        }

        private fun parseComparison(): Expr {
            var left = parseAdditive()
            val ops = setOf("==", "!=", "<", ">", "<=", ">=")
            while (true) {
                val opTok = peek() as? Token.Op ?: break
                if (opTok.value !in ops) break
                next()
                left = Expr.Compare(opTok.value, left, parseAdditive())
            }
            return left
        }

        private fun parseAdditive(): Expr {
            var left = parseMultiplicative()
            while (isOp("+") || isOp("-")) {
                val op = (next() as Token.Op).value
                left = Expr.Bin(op, left, parseMultiplicative())
            }
            return left
        }

        private fun parseMultiplicative(): Expr {
            var left = parseUnary()
            while (isOp("*") || isOp("/") || isOp("//") || isOp("%")) {
                val op = (next() as Token.Op).value
                left = Expr.Bin(op, left, parseUnary())
            }
            return left
        }

        private fun parseUnary(): Expr {
            if (isOp("-")) {
                next()
                return Expr.Unary("-", parseUnary())
            }
            if (isOp("+")) {
                next()
                return parseUnary()
            }
            return parsePower()
        }

        private fun parsePower(): Expr {
            val base = parsePostfix()
            if (isOp("**")) {
                next()
                return Expr.Bin("**", base, parseUnary())
            }
            return base
        }

        private fun parsePostfix(): Expr {
            var node = parsePrimary()
            while (true) {
                when {
                    isOp("(") -> {
                        next()
                        val args = mutableListOf<Expr>()
                        while (!isOp(")")) {
                            args.add(parseExpr())
                            if (isOp(",")) next()
                        }
                        expectOp(")")
                        node = Expr.Call(node, args)
                    }
                    isOp("[") -> {
                        next()
                        val index = parseExpr()
                        expectOp("]")
                        node = Expr.Index(node, index)
                    }
                    isOp(".") -> {
                        next()
                        val attr = next() as? Token.Name ?: throw PyError("SyntaxError: bad attribute")
                        node = Expr.Attr(node, attr.value)
                    }
                    else -> return node
                }
            }
        }

        private fun parsePrimary(): Expr {
            return when (val t = next()) {
                is Token.Num -> Expr.Num(t.value)
                is Token.Str -> Expr.Str(t.value)
                is Token.Name -> Expr.Name(t.value)
                is Token.Kw -> when (t.value) {
                    "True" -> Expr.Const(true)
                    "False" -> Expr.Const(false)
                    "None" -> Expr.Const(null)
                    else -> throw PyError("SyntaxError: unexpected keyword '${t.value}'")
                }
                is Token.Op -> when (t.value) {
                    "(" -> {
                        val e = parseExpr()
                        expectOp(")")
                        e
                    }
                    "[" -> {
                        val items = mutableListOf<Expr>()
                        while (!isOp("]")) {
                            items.add(parseExpr())
                            if (isOp(",")) next()
                        }
                        expectOp("]")
                        Expr.ListLit(items)
                    }
                    else -> throw PyError("SyntaxError: unexpected token '${t.value}'")
                }
                else -> throw PyError("SyntaxError: unexpected token")
            }
        }
    }

    private fun repr(value: Any?, nested: Boolean = false): String {
        if (value == null) return "None"
        if (value is Boolean) return if (value) "True" else "False"
        if (value is Double) {
            return if (value % 1.0 == 0.0 && abs(value) < 1e15) {
                value.toLong().toString()
            } else {
                val formatted = String.format(java.util.Locale.US, "%.6f", value).trimEnd('0').trimEnd('.')
                formatted
            }
        }
        if (value is Int) return value.toString()
        if (value is Long) return value.toString()
        if (value is String) return if (nested) "'$value'" else value
        if (value is MutableList<*>) {
            return "[${value.joinToString(", ") { repr(it, nested = true) }}]"
        }
        if (value is PyFunc) return "<function>"
        return value.toString()
    }

    private fun toNum(value: Any?): Double = when (value) {
        is Double -> value
        is Int -> value.toDouble()
        is Long -> value.toDouble()
        is Boolean -> if (value) 1.0 else 0.0
        is String -> value.toDoubleOrNull() ?: throw PyError("TypeError: expected number")
        else -> throw PyError("TypeError: expected number")
    }

    private fun truthy(value: Any?): Boolean = when (value) {
        null -> false
        is Boolean -> value
        is Double -> value != 0.0
        is Int -> value != 0
        is String -> value.isNotEmpty()
        is List<*> -> value.isNotEmpty()
        else -> true
    }

    private fun pyEquals(l: Any?, r: Any?): Boolean {
        if (l is Number && r is Number) return l.toDouble() == r.toDouble()
        return l == r
    }

    private fun pyCompare(op: String, l: Any?, r: Any?): Boolean {
        if (op == "==") return pyEquals(l, r)
        if (op == "!=") return !pyEquals(l, r)
        if (l is String && r is String) {
            return when (op) {
                "<" -> l < r
                ">" -> l > r
                "<=" -> l <= r
                ">=" -> l >= r
                else -> false
            }
        }
        val ln = toNum(l)
        val rn = toNum(r)
        return when (op) {
            "<" -> ln < rn
            ">" -> ln > rn
            "<=" -> ln <= rn
            ">=" -> ln >= rn
            else -> false
        }
    }

    fun runPython(source: String, maxSteps: Int = 200_000): PythonRunResult {
        var steps = 0
        val out = StringBuilder()

        fun tick() {
            steps += 1
            if (steps > maxSteps) throw PyError("Your program ran for too long — check for an endless loop.")
        }

        val builtinNames = setOf("print", "len", "range", "str", "int", "float", "abs", "sum", "min", "max", "round")

        fun callBuiltin(name: String, args: List<Any?>): Any? = when (name) {
            "print" -> {
                out.append(args.joinToString(" ") { repr(it) }).append('\n')
                null
            }
            "len" -> {
                val v = args.firstOrNull()
                when (v) {
                    is String -> v.length.toDouble()
                    is List<*> -> v.size.toDouble()
                    else -> throw PyError("TypeError: object has no length")
                }
            }
            "range" -> {
                val start: Long
                val stop: Long
                val step: Long
                when (args.size) {
                    1 -> {
                        start = 0L
                        stop = toNum(args[0]).toLong()
                        step = 1L
                    }
                    2 -> {
                        start = toNum(args[0]).toLong()
                        stop = toNum(args[1]).toLong()
                        step = 1L
                    }
                    else -> {
                        start = toNum(args[0]).toLong()
                        stop = toNum(args[1]).toLong()
                        step = toNum(args[2]).toLong()
                    }
                }
                if (step == 0L) throw PyError("ValueError: range() step must not be zero")
                val list = mutableListOf<Any?>()
                if (step > 0) {
                    var i = start
                    while (i < stop) {
                        list.add(i.toDouble())
                        if (list.size > 10_000) throw PyError("ValueError: range is too large")
                        i += step
                    }
                } else {
                    var i = start
                    while (i > stop) {
                        list.add(i.toDouble())
                        if (list.size > 10_000) throw PyError("ValueError: range is too large")
                        i += step
                    }
                }
                list
            }
            "str" -> repr(args.firstOrNull())
            "int" -> truncate(toNum(args.firstOrNull()))
            "float" -> toNum(args.firstOrNull())
            "abs" -> abs(toNum(args.firstOrNull()))
            "sum" -> {
                val v = args.firstOrNull() as? List<*> ?: return 0.0
                v.sumOf { toNum(it) }
            }
            "min" -> {
                val seq = if (args.size == 1 && args[0] is List<*>) args[0] as List<*> else args
                seq.minOf { toNum(it) }
            }
            "max" -> {
                val seq = if (args.size == 1 && args[0] is List<*>) args[0] as List<*> else args
                seq.maxOf { toNum(it) }
            }
            "round" -> toNum(args.firstOrNull()).roundToLong().toDouble()
            else -> throw PyError("TypeError: '$name' is not callable")
        }

        lateinit var execBlock: (List<Stmt>, Env) -> Unit

        fun evalExpr(node: Expr, env: Env): Any? {
            tick()
            return when (node) {
                is Expr.Num -> node.value
                is Expr.Str -> node.value
                is Expr.Const -> node.value
                is Expr.Name -> when {
                    env.has(node.name) -> env.get(node.name)
                    node.name in builtinNames -> PyBuiltin(node.name)
                    else -> throw PyError("NameError: name '${node.name}' is not defined")
                }
                is Expr.ListLit -> node.items.map { evalExpr(it, env) }.toMutableList()
                is Expr.Unary -> if (node.op == "not") !truthy(evalExpr(node.expr, env)) else -toNum(evalExpr(node.expr, env))
                is Expr.BoolOp -> {
                    val left = evalExpr(node.left, env)
                    if (node.op == "and") {
                        if (truthy(left)) evalExpr(node.right, env) else left
                    } else {
                        if (truthy(left)) left else evalExpr(node.right, env)
                    }
                }
                is Expr.Compare -> pyCompare(node.op, evalExpr(node.left, env), evalExpr(node.right, env))
                is Expr.Bin -> {
                    val l = evalExpr(node.left, env)
                    val r = evalExpr(node.right, env)
                    when (node.op) {
                        "+" -> when {
                            l is String || r is String -> repr(l) + repr(r)
                            l is List<*> && r is List<*> -> (l + r).toMutableList()
                            else -> toNum(l) + toNum(r)
                        }
                        "-" -> toNum(l) - toNum(r)
                        "*" -> when {
                            l is String && r is Double -> l.repeat(r.toInt().coerceAtLeast(0))
                            else -> toNum(l) * toNum(r)
                        }
                        "/" -> {
                            val rn = toNum(r)
                            if (rn == 0.0) throw PyError("ZeroDivisionError: division by zero")
                            toNum(l) / rn
                        }
                        "//" -> {
                            val rn = toNum(r)
                            if (rn == 0.0) throw PyError("ZeroDivisionError: division by zero")
                            floor(toNum(l) / rn)
                        }
                        "%" -> toNum(l) % toNum(r)
                        "**" -> toNum(l).pow(toNum(r))
                        else -> throw PyError("SyntaxError: unknown operator ${node.op}")
                    }
                }
                is Expr.Index -> {
                    val obj = evalExpr(node.obj, env)
                    val idx = toNum(evalExpr(node.index, env)).toInt()
                    when (obj) {
                        is List<*> -> {
                            val real = if (idx < 0) obj.size + idx else idx
                            if (real < 0 || real >= obj.size) throw PyError("IndexError: list index out of range")
                            obj[real]
                        }
                        is String -> {
                            val real = if (idx < 0) obj.length + idx else idx
                            if (real < 0 || real >= obj.length) throw PyError("IndexError: string index out of range")
                            obj[real].toString()
                        }
                        else -> throw PyError("TypeError: object is not subscriptable")
                    }
                }
                is Expr.Attr -> PyAttr(evalExpr(node.obj, env), node.name)
                is Expr.Call -> {
                    val args = node.args.map { evalExpr(it, env) }
                    when (val callee = evalExpr(node.callee, env)) {
                        is PyBuiltin -> callBuiltin(callee.name, args)
                        is PyAttr -> {
                            val target = callee.target
                            when {
                                target is MutableList<*> && callee.name == "append" -> {
                                    @Suppress("UNCHECKED_CAST")
                                    (target as MutableList<Any?>).add(args.firstOrNull())
                                    null
                                }
                                target is MutableList<*> && callee.name == "pop" -> {
                                    if (target.isEmpty()) throw PyError("IndexError: pop from empty list")
                                    target.removeAt(target.lastIndex)
                                }
                                target is String && callee.name == "upper" -> target.uppercase()
                                target is String && callee.name == "lower" -> target.lowercase()
                                else -> throw PyError("AttributeError: '${callee.name}' is not supported")
                            }
                        }
                        is PyFunc -> {
                            val local = Env(callee.env)
                            callee.params.forEachIndexed { idx, p -> local.set(p, args.getOrNull(idx)) }
                            try {
                                execBlock(callee.body, local)
                            } catch (sig: ReturnSignal) {
                                return sig.value
                            }
                            null
                        }
                        else -> throw PyError("TypeError: object is not callable")
                    }
                }
            }
        }

        fun assign(target: Expr, value: Any?, env: Env) {
            when (target) {
                is Expr.Name -> env.set(target.name, value)
                is Expr.Index -> {
                    @Suppress("UNCHECKED_CAST")
                    val list = evalExpr(target.obj, env) as? MutableList<Any?>
                        ?: throw PyError("TypeError: object does not support item assignment")
                    val idx = toNum(evalExpr(target.index, env)).toInt()
                    val real = if (idx < 0) list.size + idx else idx
                    if (real < 0 || real >= list.size) throw PyError("IndexError: list assignment index out of range")
                    list[real] = value
                }
                else -> throw PyError("SyntaxError: invalid assignment target")
            }
        }

        fun execStatement(stmt: Stmt, env: Env) {
            tick()
            when (stmt) {
                is Stmt.ExprStmt -> evalExpr(stmt.expr, env)
                is Stmt.Assign -> assign(stmt.target, evalExpr(stmt.value, env), env)
                is Stmt.If -> {
                    for (branch in stmt.branches) {
                        if (truthy(evalExpr(branch.cond, env))) {
                            execBlock(branch.body, env)
                            return
                        }
                    }
                    stmt.elseBody?.let { execBlock(it, env) }
                }
                is Stmt.While -> {
                    while (truthy(evalExpr(stmt.cond, env))) {
                        tick()
                        try {
                            execBlock(stmt.body, env)
                        } catch (_: BreakSignal) {
                            break
                        } catch (_: ContinueSignal) {
                            continue
                        }
                    }
                }
                is Stmt.For -> {
                    val iterable = evalExpr(stmt.iter, env)
                    val items: List<Any?> = when (iterable) {
                        is List<*> -> iterable.toList()
                        is String -> iterable.map { it.toString() }
                        else -> throw PyError("TypeError: object is not iterable")
                    }
                    for (item in items) {
                        tick()
                        env.set(stmt.name, item)
                        try {
                            execBlock(stmt.body, env)
                        } catch (_: BreakSignal) {
                            break
                        } catch (_: ContinueSignal) {
                            continue
                        }
                    }
                }
                is Stmt.Def -> env.set(stmt.name, PyFunc(stmt.params, stmt.body, env))
                is Stmt.Return -> throw ReturnSignal(stmt.value?.let { evalExpr(it, env) })
                is Stmt.Pass -> Unit
                is Stmt.Break -> throw BreakSignal()
                is Stmt.Continue -> throw ContinueSignal()
            }
        }

        execBlock = { statements, env ->
            for (s in statements) execStatement(s, env)
        }

        return try {
            val program = Parser(tokenize(source)).parseProgram()
            val globalEnv = Env()
            execBlock(program, globalEnv)
            PythonRunResult(output = out.toString(), error = null)
        } catch (_: ReturnSignal) {
            PythonRunResult(output = out.toString(), error = null)
        } catch (err: PyError) {
            PythonRunResult(output = out.toString(), error = err.message ?: "SyntaxError")
        } catch (err: Throwable) {
            PythonRunResult(output = out.toString(), error = err.message ?: "Something went wrong")
        }
    }

    fun checkPython(source: String, expected: String): PythonCheckResult {
        val res = runPython(source)
        val clean: (String) -> String = { s -> s.replace("\r", "").trim() }
        val passed = res.error == null && clean(res.output) == clean(expected)
        return PythonCheckResult(output = res.output, error = res.error, passed = passed)
    }
}

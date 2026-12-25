package dev.toufikforyou.steppyfundamental.engine

internal sealed interface Expr
internal data class Literal(val value: Any?) : Expr
internal data class Name(val id: String) : Expr
internal data class ListExpr(val items: List<Expr>) : Expr
internal data class TupleExpr(val items: List<Expr>) : Expr
internal data class SetExpr(val items: List<Expr>) : Expr
internal data class DictExpr(val items: List<Pair<Expr, Expr>>) : Expr
internal data class Binary(val op: String, val left: Expr, val right: Expr) : Expr
internal data class Negate(val value: Expr) : Expr
internal data class Not(val value: Expr) : Expr
internal data class Logic(val and: Boolean, val left: Expr, val right: Expr) : Expr
internal data class Compare(val first: Expr, val rest: List<Pair<String, Expr>>) : Expr
internal data class Call(val target: Expr, val args: List<Expr>, val named: Map<String, Expr>) : Expr
internal data class Attribute(val target: Expr, val name: String) : Expr
internal data class Index(val target: Expr, val key: Expr) : Expr
internal data class Slice(val target: Expr, val from: Expr?, val to: Expr?, val step: Expr?) : Expr
internal data class Choice(val test: Expr, val yes: Expr, val no: Expr) : Expr
internal data class Comprehension(val item: Expr, val target: Expr, val source: Expr, val filter: Expr?) : Expr
internal data class Format(val parts: List<Expr>) : Expr

internal sealed interface Stmt { val line: Int }
internal data class ExprStmt(override val line: Int, val value: Expr) : Stmt
internal data class Assign(override val line: Int, val targets: List<Expr>, val value: Expr) : Stmt
internal data class Update(override val line: Int, val target: Expr, val op: String, val value: Expr) : Stmt
internal data class If(override val line: Int, val test: Expr, val body: List<Stmt>, val otherwise: List<Stmt>) : Stmt
internal data class While(override val line: Int, val test: Expr, val body: List<Stmt>) : Stmt
internal data class For(override val line: Int, val target: Expr, val source: Expr, val body: List<Stmt>) : Stmt
internal data class Define(override val line: Int, val name: String, val params: List<Pair<String, Expr?>>, val body: List<Stmt>) : Stmt
internal data class Return(override val line: Int, val value: Expr?) : Stmt
internal data class Break(override val line: Int) : Stmt
internal data class Continue(override val line: Int) : Stmt
internal data class Pass(override val line: Int) : Stmt

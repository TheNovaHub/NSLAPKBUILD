// =====================================================================
// GENERATED FILE — produced by nsl.codegen.NSLKotlinGenerator
// Do not edit by hand; regenerate from the NSL source instead.
//
// This file is self-contained. It embeds a small runtime support layer
// (dynamic arithmetic/comparison/truthiness/member-dispatch helpers)
// because NSL is dynamically typed and Kotlin is not — see the doc
// comment on NSLKotlinGenerator for exactly what each helper mirrors
// in the original NSLEvaluator (Interpreter.py).
// =====================================================================

package com.nslapkcompiler.generated.nslinputdemo.generated

// ---------------------------------------------------------------------
// NSL runtime support layer (dynamic-value semantics on top of Any?).
// Every helper below mirrors a specific piece of NSLEvaluator in
// Interpreter.py; see NSLKotlinGenerator.kt for the exact mapping.
// ---------------------------------------------------------------------

class NSLRuntimeException(message: String) : RuntimeException(message)

/** Backing store for every NSL VAR's current value, keyed by name.
 *  Every VarDeclNode/AssignNode writes into this in addition to its
 *  normal Kotlin `var` (see genStatement) specifically so a UI property
 *  value that references a variable by name (e.g. TEXT[welcome]) can be
 *  looked up here instead of emitted as a raw Kotlin identifier — see
 *  genUiPropertyValue for why a raw identifier reference is unsafe there. */
object NslVarRegistry {
    val values: MutableMap<String, Any?> = mutableMapOf()
}

/** Mirrors NSLEvaluator.get_var's "Variable topilmadi" error for a name
 *  with no VAR ever assigned it, rather than silently returning null. */
fun nslVar(name: String): Any? {
    if (!NslVarRegistry.values.containsKey(name)) {
        throw NSLRuntimeException("Variable topilmadi: $name")
    }
    return NslVarRegistry.values[name]
}

/** Implemented by every generated NSL class so member/method access can be
 *  dispatched by name at runtime (NSL values are dynamically typed; see
 *  nslMemberGet/nslMemberSet/nslMethodCall below). */
interface NslObject {
    fun nslGetField(name: String): Any?
    fun nslSetField(name: String, value: Any?)
    fun nslCallMethod(name: String, args: List<Any?>): Any?
}

/** Mirrors Python's `truthy()`: `bool(value)` semantics. */
fun nslTruthy(x: Any?): Boolean = when (x) {
    null -> false
    is Boolean -> x
    is Long -> x != 0L
    is Double -> x != 0.0
    is String -> x.isNotEmpty()
    is List<*> -> x.isNotEmpty()
    else -> true
}

/** Mirrors Python's `str()` formatting used by PRINT and string interpolation. */
fun nslStr(x: Any?): String = when (x) {
    null -> "None"
    is Boolean -> if (x) "True" else "False"
    is List<*> -> "[" + x.joinToString(", ") { nslRepr(it) } + "]"
    else -> x.toString()
}

private fun nslRepr(x: Any?): String = when (x) {
    is String -> "'" + x.replace("\\", "\\\\").replace("'", "\\'") + "'"
    else -> nslStr(x)
}

fun nslToDouble(x: Any?): Double = when (x) {
    is Long -> x.toDouble()
    is Int -> x.toDouble()
    is Double -> x
    is Boolean -> if (x) 1.0 else 0.0
    is String -> x.toDoubleOrNull() ?: throw NSLRuntimeException("Sonli qiymatga aylantirib bo'lmadi: $x")
    else -> throw NSLRuntimeException("Sonli qiymatga aylantirib bo'lmadi: $x")
}

fun nslToLong(x: Any?): Long = when (x) {
    is Long -> x
    is Int -> x.toLong()
    is Double -> x.toLong()
    is Boolean -> if (x) 1L else 0L
    is String -> x.toLongOrNull() ?: (x.toDoubleOrNull()?.toLong()
        ?: throw NSLRuntimeException("Butun songa aylantirib bo'lmadi: $x"))
    else -> throw NSLRuntimeException("Butun songa aylantirib bo'lmadi: $x")
}

/** Mirrors NSLEvaluator.eval_expr's BinaryOpNode "+" handling exactly:
 *  numeric + numeric adds; anything else stringifies both sides and
 *  concatenates (Python: `f"{l}{r}"` when not both int/float-and-not-bool). */
fun nslAdd(l: Any?, r: Any?): Any? {
    val bothNumeric = (l is Long || l is Double) && (r is Long || r is Double)
    return when {
        !bothNumeric -> nslStr(l) + nslStr(r)
        l is Long && r is Long -> l + r
        else -> nslToDouble(l) + nslToDouble(r)
    }
}

fun nslSub(l: Any?, r: Any?): Any? = if (l is Long && r is Long) l - r else nslToDouble(l) - nslToDouble(r)
fun nslMul(l: Any?, r: Any?): Any? = if (l is Long && r is Long) l * r else nslToDouble(l) * nslToDouble(r)
fun nslDiv(l: Any?, r: Any?): Any? = nslToDouble(l) / nslToDouble(r)
fun nslMod(l: Any?, r: Any?): Any? = if (l is Long && r is Long) l % r else nslToDouble(l) % nslToDouble(r)

fun nslEquals(l: Any?, r: Any?): Boolean = when {
    l == null || r == null -> l == r
    (l is Long || l is Double) && (r is Long || r is Double) -> nslToDouble(l) == nslToDouble(r)
    else -> l == r
}

fun nslCompare(l: Any?, r: Any?): Int = when {
    l is String && r is String -> l.compareTo(r)
    (l is Long || l is Double) && (r is Long || r is Double) -> nslToDouble(l).compareTo(nslToDouble(r))
    else -> throw NSLRuntimeException("Solishtirib bo'lmaydi: $l va $r")
}

fun nslNeg(x: Any?): Any? = when (x) {
    is Long -> -x
    is Double -> -x
    else -> -nslToDouble(x)
}
fun nslNot(x: Any?): Boolean = !nslTruthy(x)

/** Mirrors the IndexNode/IndexAssignNode read/write paths, including
 *  Python-style negative indices and the "assign at index == size"
 *  append behavior from NSLEvaluator.exec_stmt's IndexAssignNode branch. */
private fun nslResolveIndex(x: Any?, size: Int): Int {
    var i = nslToLong(x).toInt()
    if (i < 0) i += size
    return i
}

fun nslIndexGet(target: Any?, index: Any?): Any? = when (target) {
    is List<*> -> target[nslResolveIndex(index, target.size)]
    is String -> target[nslResolveIndex(index, target.length)].toString()
    else -> throw NSLRuntimeException("Faqat ARRAY yoki STRING indekslanadi")
}

fun nslIndexSet(target: Any?, index: Any?, value: Any?) {
    if (target !is MutableList<*>) throw NSLRuntimeException("Faqat ARRAY elementiga yozish mumkin")
    @Suppress("UNCHECKED_CAST")
    val list = target as MutableList<Any?>
    val i = nslToLong(index).toInt()
    if (i == list.size) list.add(value) else list[nslResolveIndex(index, list.size)] = value
}

/** Mirrors exec_stmt's ForNode iterable handling: STRING -> its
 *  characters, ARRAY -> itself, a number -> range(0, int(number)). */
fun nslForIterable(x: Any?): List<Any?> = when (x) {
    is String -> x.map { it.toString() }
    is List<*> -> x
    is Long -> (0 until x).map { it }
    is Double -> (0 until x.toLong()).map { it }
    else -> throw NSLRuntimeException("FOR faqat ARRAY, STRING yoki son ustida ishlaydi")
}

/** Mirrors eval_expr's MemberAccessNode handling: an NslObject's own
 *  field, or the "length" pseudo-property NSL exposes on ARRAY/STRING. */
fun nslMemberGet(obj: Any?, name: String): Any? = when {
    obj is NslObject -> obj.nslGetField(name)
    obj is List<*> && name == "length" -> obj.size.toLong()
    obj is String && name == "length" -> obj.length.toLong()
    else -> throw NSLRuntimeException("Xususiyat topilmadi: $name")
}

fun nslMemberSet(obj: Any?, name: String, value: Any?) {
    if (obj is NslObject) obj.nslSetField(name, value)
    else throw NSLRuntimeException("Faqat obyekt maydoniga yozish mumkin")
}

fun nslMethodCall(obj: Any?, name: String, args: List<Any?>): Any? = when {
    obj is NslObject -> obj.nslCallMethod(name, args)
    obj is List<*> -> nslArrayMethod(obj, name, args)
    else -> throw NSLRuntimeException("Metodni chaqirib bo'lmadi: $name")
}

/** Mirrors call_array_method exactly: push (extend), pop, length, join. */
fun nslArrayMethod(arr: List<*>, name: String, args: List<Any?>): Any? {
    @Suppress("UNCHECKED_CAST")
    val list = arr as? MutableList<Any?>
        ?: throw NSLRuntimeException("Array metodi mutable bo'lishi kerak: $name")
    return when (name) {
        "push" -> { list.addAll(args); list }
        "pop" -> if (list.isNotEmpty()) list.removeAt(list.size - 1) else null
        "length" -> list.size.toLong()
        "join" -> {
            val sep = if (args.isNotEmpty()) nslStr(args[0]) else ""
            list.joinToString(sep) { nslStr(it) }
        }
        else -> throw NSLRuntimeException("Array metodi topilmadi: $name")
    }
}

/** Mirrors call_function's built-in-name checks, in the same priority
 *  order (checked before any user-defined FUN of the same name). */
fun nslModelLoad(args: List<Any?>): Any? {
    println("[AI] Model yuklandi: " + nslStr(args.getOrNull(0) ?: ""))
    return null
}

fun nslRange(args: List<Any?>): List<Long> = when (args.size) {
    1 -> (0 until nslToLong(args[0])).toList()
    2 -> (nslToLong(args[0]) until nslToLong(args[1])).toList()
    3 -> {
        val start = nslToLong(args[0]); val stop = nslToLong(args[1]); val step = nslToLong(args[2])
        if (step == 0L) throw NSLRuntimeException("RANGE step 0 bo'lishi mumkin emas")
        val out = mutableListOf<Long>()
        var i = start
        if (step > 0) { while (i < stop) { out.add(i); i += step } }
        else { while (i > stop) { out.add(i); i += step } }
        out
    }
    else -> throw NSLRuntimeException("RANGE 1-3 argument qabul qiladi")
}

fun nslLen(args: List<Any?>): Long {
    if (args.isEmpty()) return 0L
    return when (val value = args[0]) {
        is List<*> -> value.size.toLong()
        is String -> value.length.toLong()
        else -> throw NSLRuntimeException("LEN faqat ARRAY yoki STRING uchun ishlaydi")
    }
}

fun nslInput(args: List<Any?>): String {
    if (args.size > 1) throw NSLRuntimeException("INPUT() ko'pi bilan 1 ta argument qabul qiladi")
    val prompt = args.getOrNull(0)
    if (prompt != null) {
        if (prompt !is String) throw NSLRuntimeException("INPUT() argumenti STRING bo'lishi kerak")
        print(prompt)
    }
    return readLine() ?: ""
}

/** IMPORTed NSL libraries and dotted pipe-operator targets ("lib.fn")
 *  resolve NSL library files at runtime in NSLEvaluator; that file-I/O
 *  resolution is out of scope here (see the ImportNode comment this
 *  generator emits), so a dotted call surfaces this clear, honest error
 *  instead of silently doing nothing or failing to compile. */
fun nslLibraryCall(name: String, args: List<Any?>): Any? {
    throw NSLRuntimeException(
        "Kutubxona chaqiruvlari qo'llab-quvvatlanmaydi (AST->Kotlin generatorida): $name"
    )
}

// ---------------------------------------------------------------------
// UI runtime (isolated on purpose — connect this to an Android layer
// later; nothing above or below this block depends on Android at all).
// Mirrors NSLEvaluator.eval_ui_widget's {kind, props, children} shape
// and the trigger_onclick / exec_update dispatch-by-id behavior.
// ---------------------------------------------------------------------

data class NslUiNode(
    val kind: String,
    val properties: MutableMap<String, Any?> = mutableMapOf(),
    val children: MutableList<NslUiNode> = mutableListOf(),
)

fun nslUi(
    kind: String,
    properties: MutableMap<String, Any?> = mutableMapOf(),
    children: MutableList<NslUiNode> = mutableListOf(),
): NslUiNode = NslUiNode(kind, properties, children)

object NslUiRegistry {
    val roots: MutableList<List<NslUiNode>> = mutableListOf()
    val onClickHandlers: MutableMap<String, () -> Unit> = mutableMapOf()
    val widgetsById: MutableMap<String, NslUiNode> = mutableMapOf()
    /** Optional per-id hook a UI host (e.g. a generated Activity's
     *  Android view bridge) can register to be notified when UPDATE
     *  changes a widget's properties, since widgetsById alone is a
     *  plain data map that no live View automatically observes. */
    val onUpdateHandlers: MutableMap<String, (Map<String, Any?>) -> Unit> = mutableMapOf()

    fun update(targetId: String, properties: Map<String, Any?>) {
        val widget = widgetsById[targetId]
        if (widget == null) {
            throw NSLRuntimeException("UPDATE topilmadi: '$targetId'")
        }
        widget.properties.putAll(properties)
        onUpdateHandlers[targetId]?.invoke(widget.properties)
    }

    fun click(targetId: String) {
        val handler = onClickHandlers[targetId]
            ?: throw NSLRuntimeException("ONCLICK topilmadi: '$targetId'")
        handler()
    }
}

fun main() {
    // NSL META: name=NslInputDemo, version=1.0
    // APP<NslInputDemo> begin (NSL executes an APP block's body inline
    // at this point, not deferred until RUN — see NSLEvaluator.exec_stmt)
    var userName: Any? = nslInput(listOf<Any?>("Ismingizni kiriting:"))
    NslVarRegistry.values["userName"] = userName
    var welcome: Any? = "Salom, ${nslStr(userName)}!"
    NslVarRegistry.values["welcome"] = welcome
    // (FUN askAgain hoisted to a top-level Kotlin declaration below)
    // (FUN showInfo hoisted to a top-level Kotlin declaration below)
    val nslUiRoot: List<NslUiNode> = listOf(nslUi("SCREEN", mutableMapOf<String, Any?>("SIZE" to listOf<Any?>(420L, 720L), "COLOR" to "#101827"), mutableListOf<NslUiNode>(nslUi("LABEL", mutableMapOf<String, Any?>("ID" to "titleText", "TEXT" to "NSL Input + UI Test", "POS" to listOf<Any?>(28L, 32L), "SIZE" to listOf<Any?>(364L, 48L), "COLOR" to "#F6C667"), mutableListOf<NslUiNode>()).also { nslUiNode -> (nslUiNode.properties["ID"] as? String)?.let { NslUiRegistry.widgetsById[it] = nslUiNode } }, nslUi("LABEL", mutableMapOf<String, Any?>("ID" to "welcomeText", "TEXT" to nslVar("welcome"), "POS" to listOf<Any?>(28L, 108L), "SIZE" to listOf<Any?>(364L, 72L), "COLOR" to "#F5F7FB"), mutableListOf<NslUiNode>()).also { nslUiNode -> (nslUiNode.properties["ID"] as? String)?.let { NslUiRegistry.widgetsById[it] = nslUiNode } }, nslUi("LABEL", mutableMapOf<String, Any?>("TEXT" to "Quyidagi tugmalar orqali interpreter hodisalarini sinang.", "POS" to listOf<Any?>(28L, 196L), "SIZE" to listOf<Any?>(364L, 44L), "COLOR" to "#A7B3C8"), mutableListOf<NslUiNode>()).also { nslUiNode -> (nslUiNode.properties["ID"] as? String)?.let { NslUiRegistry.widgetsById[it] = nslUiNode } }, nslUi("INPUT", mutableMapOf<String, Any?>("ID" to "nameField", "TEXT" to "Bu UI INPUT maydoni", "POS" to listOf<Any?>(28L, 270L), "SIZE" to listOf<Any?>(364L, 48L), "COLOR" to "#22304A"), mutableListOf<NslUiNode>()).also { nslUiNode -> (nslUiNode.properties["ID"] as? String)?.let { NslUiRegistry.widgetsById[it] = nslUiNode } }, nslUi("BUTTON", mutableMapOf<String, Any?>("ID" to "againButton", "TEXT" to "INPUT() ni yana chaqirish", "POS" to listOf<Any?>(28L, 350L), "SIZE" to listOf<Any?>(364L, 52L), "COLOR" to "#2F78FF", "CLICK" to "askAgain"), mutableListOf<NslUiNode>()).also { nslUiNode -> (nslUiNode.properties["ID"] as? String)?.let { NslUiRegistry.widgetsById[it] = nslUiNode } }, nslUi("BUTTON", mutableMapOf<String, Any?>("ID" to "infoButton", "TEXT" to "UI ni UPDATE bilan yangilash", "POS" to listOf<Any?>(28L, 420L), "SIZE" to listOf<Any?>(364L, 52L), "COLOR" to "#6D4AFF", "CLICK" to "showInfo"), mutableListOf<NslUiNode>()).also { nslUiNode -> (nslUiNode.properties["ID"] as? String)?.let { NslUiRegistry.widgetsById[it] = nslUiNode } }, nslUi("LABEL", mutableMapOf<String, Any?>("TEXT" to "RUN APP <NslInputDemo> ¡", "POS" to listOf<Any?>(28L, 530L), "SIZE" to listOf<Any?>(364L, 36L), "COLOR" to "#71809A"), mutableListOf<NslUiNode>()).also { nslUiNode -> (nslUiNode.properties["ID"] as? String)?.let { NslUiRegistry.widgetsById[it] = nslUiNode } })).also { nslUiNode -> (nslUiNode.properties["ID"] as? String)?.let { NslUiRegistry.widgetsById[it] = nslUiNode } })
    NslUiRegistry.roots.add(nslUiRoot)
    NslUiRegistry.onClickHandlers["againButton"] = fun() {
        println(nslStr("againButton bosildi"))
    }
    NslUiRegistry.onClickHandlers["infoButton"] = fun() {
        println(nslStr("infoButton bosildi"))
    }
    println(nslStr("Boshlang'ich input: ${nslStr(userName)}"))
    println(nslStr("UI tayyor. Ikkala BUTTON ham ishlaydi."))
    // APP<NslInputDemo> end
    // RUN APP<NslInputDemo> (a marker in NSL — see NSLEvaluator.exec_stmt's
    // RunAppNode branch, which only logs; the APP body already ran inline
    // where it was declared, so there is nothing further to invoke here)
    println("[RUN] NslInputDemo is running...")
}

// ---------------------------------------------------------------------
// Hoisted top-level declarations (see class doc comment: NSL FUN/CLASS
// declarations live in one flat namespace regardless of nesting, so
// they are generated as real Kotlin top-level declarations here).
// ---------------------------------------------------------------------

// Derived from NSL: FUN askAgain()
fun askAgain(): Any? {
    var nextName: Any? = nslInput(listOf<Any?>("Yangi ism kiriting:"))
    NslVarRegistry.values["nextName"] = nextName
    NslUiRegistry.update("welcomeText", mapOf<String, Any?>("TEXT" to "Salom, ${nslStr(nextName)}!", "COLOR" to "#8BE28B"))
    println(nslStr("Yangi qiymat: ${nslStr(nextName)}"))
    return null
}

// Derived from NSL: FUN showInfo()
fun showInfo(): Any? {
    println(nslStr("NSL UI tugmasi ishladi"))
    NslUiRegistry.update("welcomeText", mapOf<String, Any?>("TEXT" to "${nslStr(welcome)} — NSL bilan yaratildi", "COLOR" to "#F6C667"))
    return null
}

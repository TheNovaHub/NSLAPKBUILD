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

package com.nslapkcompiler.generated.nslapp.generated

// ---------------------------------------------------------------------
// NSL runtime support layer (dynamic-value semantics on top of Any?).
// Every helper below mirrors a specific piece of NSLEvaluator in
// Interpreter.py; see NSLKotlinGenerator.kt for the exact mapping.
// ---------------------------------------------------------------------

class NSLRuntimeException(message: String) : RuntimeException(message)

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

fun main() {
    println(nslStr("HELLO NSL APK COMPILER"))
}

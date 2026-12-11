// port-lint: source utils/StringUtils.rs
package io.github.kotlinmania.msal.common.utils.stringutils

import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len
import io.github.kotlinmania.tsruntime.*
import io.github.kotlinmania.tsruntime.AbortController
import io.github.kotlinmania.tsruntime.Buffer
import io.github.kotlinmania.tsruntime.Error
import io.github.kotlinmania.tsruntime.Headers
import io.github.kotlinmania.tsruntime.JSON
import io.github.kotlinmania.tsruntime.Math
import io.github.kotlinmania.tsruntime.Number
import io.github.kotlinmania.tsruntime.Object
import io.github.kotlinmania.tsruntime.Promise
import io.github.kotlinmania.tsruntime.URLSearchParams
import io.github.kotlinmania.tsruntime.Value
import io.github.kotlinmania.tsruntime.WeakMap
import io.github.kotlinmania.tsruntime.WeakSet

public open class StringUtils(
    public var tsMarker: Value,
) {
    public open fun clone(): StringUtils = StringUtils(tsMarker)

    override fun toString(): String = "StringUtils(tsMarker=$tsMarker)"

    public companion object {
        public fun newInstance(args: List<Value>): StringUtils = StringUtils(tsMarker = Value.Null)

        public fun new(args: List<Value>): Value {
            val instance = StringUtils.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }

        /**
         * * Check if stringified object is empty
         * * @param strObj
         */
        public fun isEmptyObj(strObj: Value): Value {
            if (isTrue(strObj)) {
                var tryRet15: Value = Value.Null
                var tryDidRet15: Boolean = false
                val tryResult =
                    tsTry(closure@{
                        var obj: Value = jsonParse(strObj)
                        tryRet15 = Value.from(isEqual(Value.Int(objectKeys(obj).len().toLong()), Value.Int(0L)))
                        tryDidRet15 = true
                        return@closure Value.Null
                    })
                if (tryResult != null) {}
                if (tryDidRet15) {
                    return tryRet15
                }
            }
            return Value.Bool(true)
        }

        public fun startsWith(strVal: Value, search: Value): Value = Value.from(isEqual(indexOf(strVal, search), Value.Int(0L)))

        public fun endsWith(strVal: Value, search: Value): Value =
            (run {
                val andL = Value.from(isGreaterThanOrEqual(Value.Int(strVal.len().toLong()), Value.Int(search.len().toLong())))
                if (isTrue(andL)) {
                    Value.from(isEqual(strVal.lastIndexOf(search), subtract(Value.Int(strVal.len().toLong()), Value.Int(search.len().toLong()))))
                } else {
                    andL
                }
            })

        /**
         * * Parses string into an object.
         * *
         * * @param query
         */
        public fun queryStringToObject(query: Value): Value {
            val obj: Value = Value.mapNew()
            val params: Value = split(query, Value.Str("&"))
            val decode: Value = Value.from({ s: Value -> decodeURIComponent(replaceStr(s, Value.Str("/\\+/g"), Value.Str(" "))) })
            params.forEach({ pair: Value ->
                if (isTrue(trim(pair))) {
                    val keyvalueVariable = split(pair, Value.Str("/=(.+)/g"))
                    val key: Value = getValue(keyvalueVariable, Value.Int(0L))
                    val value: Value = getValue(keyvalueVariable, Value.Int(1L))
                    // Split on the first occurence of the '=' character
                    if (isTrue(key) && isTrue(value)) {
                        addElementToObject(obj, decode(key), decode(value))
                    }
                }
            })
            return obj
        }

        /**
         * * Trims entries in an array.
         * *
         * * @param arr
         */
        public fun trimArrayEntries(arr: Value): Value = arr.map({ entry: Value -> trim(entry) })

        /**
         * * Removes empty strings from array
         * * @param arr
         */
        public fun removeEmptyStringsFromArray(arr: Value): Value {
            return arr.filter(
                closure1@{ entry: Value ->
                    return@closure1 Value.from(!!isTrue(entry))
                },
            )
        }

        /**
         * * Attempts to parse a string into JSON
         * * @param str
         */
        public fun jsonParseHelper(strVal: Value): Value {
            var tryRet16: Value = Value.Null
            var tryDidRet16: Boolean = false
            val tryResult =
                tsTry(closure2@{
                    tryRet16 = Value.from(jsonParse(strVal))
                    tryDidRet16 = true
                    return@closure2 Value.Null
                })
            if (tryResult != null) {
                return Value.Null
            }
            if (tryDidRet16) {
                return tryRet16
            }
            return Value.Null
        }
    }
}

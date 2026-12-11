// port-lint: source utils/UrlUtils.rs
package io.github.kotlinmania.msal.common.utils.urlutils

import io.github.kotlinmania.msal.common.error.clientautherror.createClientAuthError
import io.github.kotlinmania.msal.common.error.clientautherrorcodes.CLIENT_AUTH_ERROR_CODES_NS
import io.github.kotlinmania.msal.common.error.clientconfigurationerror.createClientConfigurationError
import io.github.kotlinmania.msal.common.error.clientconfigurationerrorcodes.CLIENT_CONFIGURATION_ERROR_CODES_NS
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.slice.asArray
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

/**
 * * Parses hash string from given string. Returns empty string if no hash symbol is found.
 * * @param hashString
 */
public fun stripLeadingHashOrQuery(responseString: Value): Value {
    if (isTrue((startsWith(responseString, Value.Str("#/"))))) {
        return responseString.substring(Value.Int(2L))
    } else if (isTrue((startsWith(responseString, Value.Str("#")))) || isTrue((startsWith(responseString, Value.Str("?"))))) {
        return responseString.substring(Value.Int(1L))
    }
    return responseString
}

/**
 * * Returns flat fragment or query parameters as an authorization response.
 * * Application routes and unrecognized responses return null.
 */
public fun getDeserializedResponse(responseString: Value): Value {
    // Check if given hash is empty
    if (!isTrue(responseString) || isLessThan(indexOf(responseString, Value.Str("=")), Value.Int(0L))) {
        return Value.Null
    }
    var tryRet17: Value = Value.Null
    var tryDidRet17: Boolean = false
    val tryResult =
        tsTry(closure@{
            // Strip the # or ? symbol if present
            var normalizedResponse: Value = stripLeadingHashOrQuery(responseString)
            //
            // Require a flat parameter name, not an application route.
            // Reject routes like #/dashboard?tab=orders&code=... and
            // #/dashboard/orders&state=..., where ?, /, or # appears before
            // the first = or &. These characters are allowed in parameter values.
            //
            if (!isTrue(Value.Str("/^[^=&?#/]+(?:=|&|\$)/").test(normalizedResponse))) {
                tryRet17 = Value.from(Value.Null)
                tryDidRet17 = true
                return@closure Value.Null
            }
            var deserializedHash: Value = Object.fromEntries(URLSearchParams.new(listOf(Value.from(normalizedResponse))))
            // Check for known response properties
            if (isTrue(getValue(deserializedHash, Value.Str("code"))) || isTrue(getValue(deserializedHash, Value.Str("ear_jwe"))) || isTrue(getValue(deserializedHash, Value.Str("error"))) || isTrue(getValue(deserializedHash, Value.Str("error_description"))) || isTrue(getValue(deserializedHash, Value.Str("state")))) {
                tryRet17 = Value.from(deserializedHash)
                tryDidRet17 = true
                return@closure Value.Null
            }
        })
    if (tryResult != null) {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("hashNotDeserialized")), Value.Str(""), Value.Null))
    }
    if (tryDidRet17) {
        return tryRet17
    }
    return Value.Null
}

/**
 * * Utility to create a URL from the params map
 */
public fun mapToQueryString(parameters: Value): Value {
    val queryParameterArray = Value.arrayNew()
    parameters.forEach({ value: Value, key: Value ->
        appendToArray(queryParameterArray, Value.strFrom(RustAllocString.from("$key=${encodeURIComponent(value)}")))
    })
    return join(queryParameterArray, Value.Str("&"))
}

/**
 * * Normalizes URLs for comparison per MDN & RFC 3986 standards:
 * * - Hash/fragment is removed
 * * - Scheme and host are lowercased (case-insensitive per spec)
 * * - Path and query parameters preserve original casing (case-sensitive per spec)
 * * - Percent-encoding in pathname is normalized (e.g., %27 and ' are treated equivalently)
 * * - Ensures pathname ends with /
 * * Throws a urlParseError if the provided URL is malformed and cannot be parsed.
 * * @param url - URL to normalize
 * * @param logger - Optional logger used to log parse failures
 * * @param correlationId - Optional correlationId associated with the log entry
 * * @returns Normalized URL string for comparison
 */
public fun normalizeUrlForComparison(url: Value, logger: Value, correlationId: Value): Value {
    if (!isTrue(url)) {
        return url
    }
    var urlWithoutHash: Value =
        ((split(url, Value.Str("#"))
            .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null)
    if (!isTrue(urlWithoutHash)) {
        return urlWithoutHash
    }
    var tryRet18: Value = Value.Null
    var tryDidRet18: Boolean = false
    val tryResult =
        tsTry(closure1@{
            var urlObj = Value.urlNew(listOf(Value.from(urlWithoutHash)))
            // Treat an empty query string (a bare trailing "?") as equivalent to no query
            if (!isTrue(getValue(urlObj, Value.Str("search")))) {
                setValue(urlObj, Value.Str("search"), Value.Str(""))
            }
            // Decode the pathname to normalize percent-encoding and ensure trailing slash
            var pathname: Value = Value.Null
            val tryResult =
                tsTry({
                    pathname = decodeURIComponent(getValue(urlObj, Value.Str("pathname")))
                })
            if (tryResult != null) {
                pathname = getValue(urlObj, Value.Str("pathname"))
            }
            if (!isTrue((endsWith(pathname, Value.Str("/"))))) {
                pathname = add(pathname, Value.Str("/"))
            }
            setValue(urlObj, Value.Str("pathname"), pathname)
            tryRet18 = Value.from(getValue(urlObj, Value.Str("href")))
            tryDidRet18 = true
            return@closure1 Value.Null
        })
    if (tryResult != null) {
        val tryErr = tryResult
        val e: Value = tryErr.clone()
        logger.error(Value.strFrom(RustAllocString.from("Failed to normalize URL for comparison: '$e'")), run {
            val orL = Value.from(correlationId)
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(Value.Str(""))
            }
        })
        jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("urlParseError")), run {
            val orL2 = Value.from(correlationId)
            if (isTrue(orL2)) {
                orL2
            } else {
                Value.from(Value.Str(""))
            }
        }))
    }
    if (tryDidRet18) {
        return tryRet18
    }
    return Value.Null
}

/**
 * * Validates that the provided value is a well-formed, parseable absolute URL.
 * * Throws a urlParseError if the value cannot be parsed by the URL API (e.g. the
 * * literal string "null", an empty string, or any malformed/relative URL). Use this
 * * to guard against persisting an invalid value (such as a redirect URL) to the cache.
 * * @param url - URL to validate
 * * @param logger - Optional logger used to log validation failures
 * * @param correlationId - Optional correlationId associated with the log entry
 */
public fun validateUrl(url: Value, logger: Value, correlationId: Value) {
    val tryResult =
        tsTry({
            Value.urlNew(listOf(Value.from(url)))
        })
    if (tryResult != null) {
        val tryErr = tryResult
        val e: Value = tryErr.clone()
        logger.error(Value.strFrom(RustAllocString.from("Failed to validate URL: '$e'")), run {
            val orL = Value.from(correlationId)
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(Value.Str(""))
            }
        })
        jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("urlParseError")), run {
            val orL2 = Value.from(correlationId)
            if (isTrue(orL2)) {
                orL2
            } else {
                Value.from(Value.Str(""))
            }
        }))
    }
}

public val URL_UTILS_NS: Value = Value.mapNew()

// port-lint: source request/AuthenticationHeaderParser.rs
package io.github.kotlinmania.msal.common.request.authenticationheaderparser

import io.github.kotlinmania.msal.common.error.clientconfigurationerror.createClientConfigurationError
import io.github.kotlinmania.msal.common.error.clientconfigurationerrorcodes.CLIENT_CONFIGURATION_ERROR_CODES_NS
import io.github.kotlinmania.msal.common.network.responseheaders.getResponseHeader
import io.github.kotlinmania.msal.common.network.responseheaders.normalizeResponseHeaders
import io.github.kotlinmania.msal.common.utils.constants.HEADER_NAMES
import io.github.kotlinmania.rustlang.core.clone.clone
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

public open class AuthenticationHeaderParser(
    public var headers: Value,
) {
    public open fun clone(): AuthenticationHeaderParser = AuthenticationHeaderParser(headers)

    override fun toString(): String = "AuthenticationHeaderParser(headers=$headers)"

    public open fun constructor(args: List<Value>) {
        val headers: Value = getArg(args, 0, Value.Null)
        this.headers = normalizeResponseHeaders(headers)
    }

    /**
     * * This method parses the SHR nonce value out of either the Authentication-Info or WWW-Authenticate authentication headers.
     * * @returns
     */
    public open fun getShrNonce(): Value {
        // Attempt to parse nonce from Authentication-Info
        val authenticationInfo: Value = getResponseHeader(this.headers, getValue(HEADER_NAMES, Value.Str("AuthenticationInfo")))
        if (isTrue(authenticationInfo)) {
            // Also support the legacy PoP-prefixed Authentication-Info form.
            val parameters: Value = this.parseChallenges(replaceStr(trim(authenticationInfo), Value.Str("/^PoP[ \\t]+/i"), Value.Str("")))
            for (parameter in iterValues((parameters))) {
                val nextNonce: Value = getHeaderParameter(parameter, Value.Str("nextnonce"))
                if (isTrue(nextNonce)) {
                    return nextNonce
                }
            }
            jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("invalidAuthenticationHeader")), Value.Str("")))
        }
        // Attempt to parse nonce from WWW-Authenticate
        val wwwAuthenticate: Value = getResponseHeader(this.headers, getValue(HEADER_NAMES, Value.Str("WWWAuthenticate")))
        if (isTrue(wwwAuthenticate)) {
            var isPopChallenge: Value = Value.Bool(false)
            for (parameter1 in iterValues((this.parseChallenges(wwwAuthenticate.clone())))) {
                var scheme: Value = run {
                    val orL = Value.from(getValue(Value.Str("/^[^ \\t=]+/").exec(parameter1), Value.Int(0L)))
                    if (isTrue(orL)) {
                        orL
                    } else {
                        Value.from(Value.Str(""))
                    }
                }
                val remainder: Value = trim(slice(parameter1, Value.Int(scheme.len().toLong()), Value.Null))
                var authParameter: Value = parameter1.clone()
                // A scheme starts a new challenge; whitespace before '=' does not.
                if (isTrue(scheme) && !isTrue((startsWith(remainder, Value.Str("="))))) {
                    isPopChallenge = Value.from(isEqual(toLowerCase(scheme), Value.Str("pop")))
                    authParameter = remainder
                }
                if (isPopChallenge.asBool() == true) {
                    val nonce: Value = getHeaderParameter(authParameter, Value.Str("nonce"))
                    if (isTrue(nonce)) {
                        return nonce
                    }
                }
            }
            jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("invalidAuthenticationHeader")), Value.Str("")))
        }
        jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("missingNonceAuthenticationHeader")), Value.Str("")))
    }

    /**
     * * Splits authentication parameters without splitting commas inside quoted strings.
     * * @param header
     * * @returns
     */
    public open fun parseChallenges(header: Value): Value {
        val parameters: Value = Value.arrayNew()
        var inQuotes: Value = Value.Bool(false)
        var start: Value = Value.Int(0L)
        run {
            var i: Value = Value.Int(0L)
            var forFirst0: Boolean = true
            while (run {
                if (!forFirst0) {
                    i = add((i), (Value.Int(1L)))
                }
                forFirst0 = false
                isLessThan(i, Value.Int(header.len().toLong()))
            }) {
                val character: Value = getValue(header, i)
                if (inQuotes.asBool() == true && isEqual(character, Value.Str("\\"))) {
                    i = add((i), (Value.Int(1L)))
                } else if (isEqual(character, Value.Str("\""))) {
                    inQuotes = Value.from(!isTrue(inQuotes))
                } else if (isEqual(character, Value.Str(",")) && !(inQuotes.asBool() == true)) {
                    parameters.push(trim(slice(header, start, i)))
                    start = add(i, Value.Int(1L))
                }
            }
        }
        if (!(inQuotes.asBool() == true)) {
            parameters.push(trim(slice(header, start, Value.Null)))
        }
        return Value.from(parameters)
    }

    public companion object {
        public fun newInstance(args: List<Value>): AuthenticationHeaderParser {
            val instance = AuthenticationHeaderParser(headers = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = AuthenticationHeaderParser.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "getShrNonce" -> Value.from(instance.getShrNonce())
                        "parseChallenges" -> Value.from(instance.parseChallenges(getValue(a, Value.Int(0L))))
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "headers" -> instance.headers.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "headers" -> {
                            instance.headers = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }
    }
}

/**
 * * Reads a named authentication parameter, removing only HTTP quoted-string syntax.
 * * @param parameter - A single authentication parameter.
 * * @param name - The parameter name to read.
 * * @returns The opaque parameter value, or undefined if the name does not match.
 */
public fun getHeaderParameter(parameter: Value, name: Value): Value {
    val separator: Value = indexOf(parameter, Value.Str("="))
    if (isEqual(separator, Value.Int(-1L)) || !isEqual(toLowerCase(trim(slice(parameter, Value.Int(0L), separator))), name)) {
        return Value.Null
    }
    val value: Value = trim(slice(parameter, add(separator, Value.Int(1L)), Value.Null))
    if (isTrue((startsWith(value, Value.Str("\"")))) && isTrue((endsWith(value, Value.Str("\""))))) {
        return replaceStr(slice(value, Value.Int(1L), Value.Int(-1L)), Value.Str("/\\\\(.)/g"), Value.Str("\$1"))
    }
    return value
}

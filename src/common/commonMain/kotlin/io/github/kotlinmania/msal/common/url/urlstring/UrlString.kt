// port-lint: source url/UrlString.rs
package io.github.kotlinmania.msal.common.url.urlstring

import io.github.kotlinmania.msal.common.error.clientconfigurationerror.createClientConfigurationError
import io.github.kotlinmania.msal.common.error.clientconfigurationerrorcodes.CLIENT_CONFIGURATION_ERROR_CODES_NS
import io.github.kotlinmania.msal.common.utils.constants.CONSTANTS_NS
import io.github.kotlinmania.msal.common.utils.stringutils.StringUtils
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.slice.asArray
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

// Matches ASCII controls, space, DEL, backslash, or the userinfo separator (@).
public val UNSAFE_AUTHORITY: Value = Value.Str("/[\\x00-\\x20\\x7f\\\\@]/")

public val DEFAULT_PORTS: Value =
    run {
        val m302 = Value.mapNew()
        setValue(m302, Value.Str("https:"), Value.from(Value.Str(":443")))
        setValue(m302, Value.Str("http:"), Value.from(Value.Str(":80")))
        m302
    }

public open class UrlString(
    internal var urlString: Value,
    public var correlationId: Value,
) {
    public open fun clone(): UrlString = UrlString(urlString, correlationId)

    override fun toString(): String = "UrlString(urlString=$urlString, correlationId=$correlationId)"

    public open fun constructor(args: List<Value>) {
        val url: Value = getArg(args, 0, Value.Null)
        val correlationId: Value = getArg(args, 1, Value.Null)
        this.urlString = url
        this.correlationId = correlationId
        if (!isTrue(this.urlString)) {
            jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("urlEmptyError")), correlationId))
        }
        if (!isTrue((contains(url, Value.Str("#"))))) {
            this.urlString = UrlString.canonicalizeUri(url)
        }
    }

    public open fun urlString(): Value = this.urlString

    /**
     * * Throws if urlString passed is not a valid authority URI string.
     */
    public open fun validateAsUri() {
        // Attempts to parse url for uri components
        var components: Value = Value.Null
        val tryResult =
            tsTry({
                components = this.getUrlComponents()
            })
        if (tryResult != null) {
            jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("urlParseError")), this.correlationId))
        }
        // Throw error if URI or path segments are not parseable.
        if (!isTrue(getValue(components, Value.Str("HostNameAndPort"))) || !isTrue(getValue(components, Value.Str("PathSegments")))) {
            jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("urlParseError")), this.correlationId))
        }
        // Throw error if uri is insecure.
        if (!isTrue(getValue(components, Value.Str("Protocol"))) || !isEqual(toLowerCase(getValue(components, Value.Str("Protocol"))), Value.Str("https:"))) {
            jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("authorityUriInsecure")), this.correlationId))
        }
    }

    /**
     * * Given a url like https://a:b/common/d?e=f#g, and a tenantId, returns https://a:b/tenantId/d
     * * @param href The url
     * * @param tenantId The tenant id to replace
     */
    public open fun replaceTenantPath(tenantId: Value): Value {
        val urlObject: Value = this.getUrlComponents()
        val pathArray: Value = getValue(urlObject, Value.Str("PathSegments"))
        if (
            isTrue(tenantId) && !isEqual(Value.Int(pathArray.len().toLong()), Value.Int(0L)) &&
                isTrue((isEqual(((pathArray
                    .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null), getValue(getValue(CONSTANTS_NS, Value.Str("AADAuthority")), Value.Str("COMMON"))) ||
                isEqual(((pathArray
                    .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null), getValue(getValue(CONSTANTS_NS, Value.Str("AADAuthority")), Value.Str("ORGANIZATIONS")))))
        ) {
            addElementToObject(pathArray, Value.Int(0L), tenantId.clone())
        }
        return UrlString.constructAuthorityUriFromObject(urlObject, this.correlationId)
    }

    /**
     * * Parses out the components from a url string.
     * * @returns An object with the various components. Please cache this value insted of calling this multiple times on the same url.
     */
    public open fun getUrlComponents(): Value {
        // https://gist.github.com/curtisz/11139b2cfcaef4a261e0
        val regEx: Value = RegExp(Value.Str("^(([^:/?#]+):)?(//([^/?#]*))?([^?#]*)(\\?([^#]*))?(#(.*))?"))
        // If url string does not match regEx, we throw an error
        val matchVal: Value = this.urlString().match(regEx)
        if (!isTrue(matchVal)) {
            jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("urlParseError")), this.correlationId))
        }
        // Url component object
        var urlComponents: Value = run {
            val m303 = Value.mapNew()
            setValue(m303, Value.Str("Protocol"), Value.from(getValue(matchVal, Value.Int(1L))))
            setValue(m303, Value.Str("HostNameAndPort"), Value.from(getValue(matchVal, Value.Int(4L))))
            setValue(m303, Value.Str("AbsolutePath"), Value.from(getValue(matchVal, Value.Int(5L))))
            setValue(m303, Value.Str("QueryString"), Value.from(getValue(matchVal, Value.Int(7L))))
            m303
        }
        var parsedUrl: Value = Value.Null
        val tryResult =
            tsTry({
                parsedUrl = Value.urlNew(listOf(Value.from(this.urlString())))
            })
        if (tryResult != null) {
            jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("urlParseError")), this.correlationId))
        }
        val host: Value = toLowerCase(getValue(urlComponents, Value.Str("HostNameAndPort")))
        val schemeAndAuthority: Value = Value.strFrom(RustAllocString.from((getValue(urlComponents, Value.Str("Protocol"))).toString() + "//" + host))
        val defaultPort: Value = coalesce(getValue(DEFAULT_PORTS, getValue(parsedUrl, Value.Str("protocol"))), Value.Str(""))
        //
        // Cross-check the original host; reparsing parsedUrl would hide parser differences.
        // URL has validated IPv6 syntax, so only bracketed hosts need a normalization comparison.
        //
        var hostMatches: Value = run {
            val orL = Value.from(isEqual(host, getValue(parsedUrl, Value.Str("host"))) || isEqual(host, Value.strFrom(RustAllocString.from((getValue(parsedUrl, Value.Str("host"))).toString() + defaultPort))))
            if (isTrue(orL)) {
                orL
            } else {
                Value.from((isTrue((startsWith(host, Value.Str("[")))) && isEqual(getValue(Value.urlNew(listOf(Value.from(Value.strFrom(RustAllocString.from((getValue(urlComponents, Value.Str("Protocol"))).toString() + "//" + host))))), Value.Str("host")), getValue(parsedUrl, Value.Str("host")))))
            }
        }
        // Check authority ambiguity without restricting resource paths, queries, or fragments.
        if (isTrue(UNSAFE_AUTHORITY.test(schemeAndAuthority)) || !isTrue(hostMatches)) {
            jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("urlParseError")), this.correlationId))
        }
        var pathSegments: Value = split(getValue(urlComponents, Value.Str("AbsolutePath")), Value.Str("/"))
        pathSegments = pathSegments.filter({ value: Value ->
            val andL = Value.from(value)
            if (isTrue(andL)) {
                Value.from(isGreaterThan(Value.Int(value.len().toLong()), Value.Int(0L)))
            } else {
                andL
            }
        })
        // remove empty elements
        setValue(urlComponents, Value.Str("PathSegments"), pathSegments)
        if (isTrue(getValue(urlComponents, Value.Str("QueryString"))) && isTrue((endsWith(getValue(urlComponents, Value.Str("QueryString")), Value.Str("/"))))) {
            setValue(urlComponents, Value.Str("QueryString"), getValue(urlComponents, Value.Str("QueryString")).substring(Value.Int(0L), subtract(Value.Int(getValue(urlComponents, Value.Str("QueryString")).len().toLong()), Value.Int(1L))))
        }
        return urlComponents
    }

    public companion object {
        public fun newInstance(args: List<Value>): UrlString {
            val instance = UrlString(urlString = Value.Null, correlationId = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = UrlString.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "validateAsUri" -> {
                            instance.validateAsUri()
                            Value.Null
                        }
                        "replaceTenantPath" -> Value.from(instance.replaceTenantPath(getValue(a, Value.Int(0L))))
                        "getUrlComponents" -> Value.from(instance.getUrlComponents())
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "urlString" -> Value.from(instance.urlString())
                        "_urlString" -> instance.urlString.clone()
                        "correlationId" -> instance.correlationId.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "_urlString" -> {
                            instance.urlString = v
                        }
                        "correlationId" -> {
                            instance.correlationId = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }

        /**
         * * Ensure urls are lower case and end with a / character.
         * * @param url
         */
        public fun canonicalizeUri(url: Value): Value {
            if (isTrue(url)) {
                var lowerCaseUrl: Value = toLowerCase(url)
                if (isTrue((endsWith(StringUtils, lowerCaseUrl)))) {
                    lowerCaseUrl = slice(lowerCaseUrl, Value.Int(0L), Value.Int(-1L))
                } else if (isTrue((endsWith(StringUtils, lowerCaseUrl)))) {
                    lowerCaseUrl = slice(lowerCaseUrl, Value.Int(0L), Value.Int(-2L))
                }
                if (!isTrue((endsWith(StringUtils, lowerCaseUrl)))) {
                    lowerCaseUrl = add(lowerCaseUrl, Value.Str("/"))
                }
                return lowerCaseUrl
            }
            return url
        }

        /**
         * * Given a url and a query string return the url with provided query string appended
         * * @param url
         * * @param queryString
         */
        public fun appendQueryString(url: Value, queryString: Value): Value {
            if (!isTrue(queryString)) {
                return url
            }
            return (if (isLessThan(indexOf(url, Value.Str("?")), Value.Int(0L))) {
                Value.strFrom(RustAllocString.from("$url?$queryString"))
            } else {
                Value.strFrom(RustAllocString.from("$url&$queryString"))
            })
        }

        /**
         * * Returns a url with the hash removed
         * * @param url
         */
        public fun removeHashFromUrl(url: Value): Value =
            UrlString.canonicalizeUri(
                ((split(url, Value.Str("#"))
                    .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null),
            )

        public fun getDomainFromUrl(url: Value, correlationId: Value): Value {
            val regEx: Value = RegExp(Value.Str("^([^:/?#]+://)?([^/?#]*)"))
            val matchVal: Value = url.match(regEx)
            if (!isTrue(matchVal)) {
                jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("urlParseError")), correlationId))
            }
            return getValue(matchVal, Value.Int(2L))
        }

        public fun getAbsoluteUrl(relativeUrl: Value, baseUrl: Value, correlationId: Value): Value {
            if (isEqual(getValue(relativeUrl, Value.Int(0L)), getValue(CONSTANTS_NS, Value.Str("FORWARD_SLASH")))) {
                val url = UrlString.new(listOf(Value.from(baseUrl), Value.from(correlationId)))
                val baseComponents: Value = invokeMethod((url), "getUrlComponents", listOf())
                return (add(add(add(getValue(baseComponents, Value.Str("Protocol")), Value.Str("//")), getValue(baseComponents, Value.Str("HostNameAndPort"))), relativeUrl))
            }
            return relativeUrl
        }

        public fun constructAuthorityUriFromObject(urlObject: Value, correlationId: Value): Value = Value.from(UrlString.new(listOf(Value.from(add(add(add(add(getValue(urlObject, Value.Str("Protocol")), Value.Str("//")), getValue(urlObject, Value.Str("HostNameAndPort"))), Value.Str("/")), join(getValue(urlObject, Value.Str("PathSegments")), Value.Str("/")))), Value.from(correlationId))))
    }
}

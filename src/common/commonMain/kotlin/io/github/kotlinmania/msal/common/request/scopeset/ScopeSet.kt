// port-lint: source request/ScopeSet.rs
package io.github.kotlinmania.msal.common.request.scopeset

import io.github.kotlinmania.msal.common.error.clientautherror.createClientAuthError
import io.github.kotlinmania.msal.common.error.clientautherrorcodes.CLIENT_AUTH_ERROR_CODES_NS
import io.github.kotlinmania.msal.common.error.clientconfigurationerror.createClientConfigurationError
import io.github.kotlinmania.msal.common.error.clientconfigurationerrorcodes.CLIENT_CONFIGURATION_ERROR_CODES_NS
import io.github.kotlinmania.msal.common.utils.constants.OFFLINE_ACCESS_SCOPE
import io.github.kotlinmania.msal.common.utils.constants.OIDC_DEFAULT_SCOPES
import io.github.kotlinmania.msal.common.utils.constants.OIDC_SCOPES
import io.github.kotlinmania.msal.common.utils.stringutils.StringUtils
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

public open class ScopeSet(
    public var scopes: Value,
    public var correlationId: Value,
) {
    public open fun clone(): ScopeSet = ScopeSet(scopes, correlationId)

    override fun toString(): String = "ScopeSet(scopes=$scopes, correlationId=$correlationId)"

    public open fun constructor(args: List<Value>) {
        val inputScopes: Value = getArg(args, 0, Value.Null)
        val correlationId: Value = getArg(args, 1, Value.Null)
        this.correlationId = correlationId
        // Filter empty string and null/undefined array items
        var scopeArr: Value =
            (if (isTrue(inputScopes)) {
                StringUtils.trimArrayEntries(Value.arrayFrom(listOf(Value.from(inputScopes))))
            } else {
                Value.arrayNew()
            })
        var filteredInput: Value =
            (if (isTrue(scopeArr)) {
                StringUtils.removeEmptyStringsFromArray(scopeArr)
            } else {
                Value.arrayNew()
            })
        // Check if scopes array has at least one member
        if (!isTrue(filteredInput) || !isTrue(Value.Int(filteredInput.len().toLong()))) {
            jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("emptyInputScopesError")), correlationId))
        }
        this.scopes = Value.from(Value.setNew())
        // Iterator in constructor not supported by IE11
        filteredInput.forEach({ scope: Value -> this.scopes.add(scope) })
    }

    /**
     * * Check if a given scope is present in this set of scopes.
     * * @param scope
     */
    public open fun containsScope(scope: Value): Value {
        val lowerCaseScopes: Value = split(this.printScopesLowerCase(), Value.Str(" "))
        val lowerCaseScopesSet = ScopeSet.new(listOf(Value.from(lowerCaseScopes), Value.from(this.correlationId)))
        return (if (isTrue(scope)) {
            getValue(lowerCaseScopesSet, Value.Str("scopes")).has(toLowerCase(scope))
        } else {
            Value.Bool(false)
        })
    }

    /**
     * * Check if a set of scopes is present in this set of scopes.
     * * @param scopeSet
     */
    public open fun containsScopeSet(scopeSet: Value): Value {
        if (!isTrue(scopeSet) || isLessThanOrEqual(getValue(getValue(scopeSet, Value.Str("scopes")), Value.Str("size")), Value.Int(0L))) {
            return Value.Bool(false)
        }
        return (run {
            val andL = Value.from(isGreaterThanOrEqual(getValue(this.scopes, Value.Str("size")), getValue(getValue(scopeSet, Value.Str("scopes")), Value.Str("size"))))
            if (isTrue(andL)) {
                Value.from(invokeMethod((scopeSet), "asArray", listOf()).every({ scope: Value -> this.containsScope(scope) }))
            } else {
                andL
            }
        })
    }

    /**
     * * Check if set of scopes contains only the defaults
     */
    public open fun containsOnlyOIDCScopes(): Value {
        var defaultScopeCount: Value = Value.Int(0L)
        OIDC_SCOPES.forEach({ defaultScope: Value ->
            if (isTrue(this.containsScope(defaultScope))) {
                defaultScopeCount = add(defaultScopeCount, Value.Int(1L))
            }
        })
        return Value.from(isEqual(getValue(this.scopes, Value.Str("size")), defaultScopeCount))
    }

    /**
     * * Appends single scope if passed
     * * @param newScope
     */
    public open fun appendScope(newScope: Value) {
        if (isTrue(newScope)) {
            this.scopes.add(trim(newScope))
        }
    }

    /**
     * * Appends multiple scopes if passed
     * * @param newScopes
     */
    public open fun appendScopes(newScopes: Value) {
        val tryResult =
            tsTry({
                newScopes.forEach({ newScope: Value -> this.appendScope(newScope) })
            })
        if (tryResult != null) {
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("cannotAppendScopeSet")), this.correlationId, Value.Null))
        }
    }

    /**
     * * Removes element from set of scopes.
     * * @param scope
     */
    public open fun removeScope(scope: Value) {
        if (!isTrue(scope)) {
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("cannotRemoveEmptyScope")), this.correlationId, Value.Null))
        }
        this.scopes.delete(trim(scope))
    }

    /**
     * * Removes default scopes from set of scopes
     * * Primarily used to prevent cache misses if the default scopes are not returned from the server
     */
    public open fun removeOIDCScopes() {
        OIDC_SCOPES.forEach({ defaultScope: Value ->
            this.scopes.delete(defaultScope)
        })
    }

    /**
     * * Combines an array of scopes with the current set of scopes.
     * * @param otherScopes
     */
    public open fun unionScopeSets(otherScopes: Value): Value {
        if (!isTrue(otherScopes)) {
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("emptyInputScopeSet")), this.correlationId, Value.Null))
        }
        val unionScopes = Value.setNew()
        // Iterator in constructor not supported in IE11
        getValue(otherScopes, Value.Str("scopes")).forEach({ scope: Value -> unionScopes.add(toLowerCase(scope)) })
        this.scopes.forEach({ scope: Value -> unionScopes.add(toLowerCase(scope)) })
        return unionScopes
    }

    /**
     * * Check if scopes intersect between this set and another.
     * * @param otherScopes
     */
    public open fun intersectingScopeSets(otherScopes: Value): Value {
        if (!isTrue(otherScopes)) {
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("emptyInputScopeSet")), this.correlationId, Value.Null))
        }
        // Do not allow OIDC scopes to be the only intersecting scopes
        if (!isTrue(invokeMethod((otherScopes), "containsOnlyOIDCScopes", listOf()))) {
            invokeMethod((otherScopes), "removeOIDCScopes", listOf())
        }
        val unionScopes: Value = this.unionScopeSets(otherScopes.clone())
        val sizeOtherScopes: Value = invokeMethod((otherScopes), "getScopeCount", listOf())
        val sizeThisScopes: Value = this.getScopeCount()
        val sizeUnionScopes: Value = getValue(unionScopes, Value.Str("size"))
        return Value.from(isLessThan(sizeUnionScopes, add(sizeThisScopes, sizeOtherScopes)))
    }

    /**
     * * Returns size of set of scopes.
     */
    public open fun getScopeCount(): Value = getValue(this.scopes, Value.Str("size"))

    /**
     * * Returns the scopes as an array of string values
     */
    public open fun asArray(): Value {
        val array: Value = Value.arrayNew()
        this.scopes.forEach({ value: Value -> appendToArray(array, value) })
        return array
    }

    /**
     * * Prints scopes into a space-delimited string
     */
    public open fun printScopes(): Value {
        if (isTrue(this.scopes)) {
            val scopeArr: Value = this.asArray()
            return join(scopeArr, Value.Str(" "))
        }
        return Value.Str("")
    }

    /**
     * * Prints scopes into a space-delimited lower-case string (used for caching)
     */
    public open fun printScopesLowerCase(): Value = toLowerCase(this.printScopes())

    public companion object {
        public fun newInstance(args: List<Value>): ScopeSet {
            val instance = ScopeSet(scopes = Value.Null, correlationId = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = ScopeSet.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "containsScope" -> Value.from(instance.containsScope(getValue(a, Value.Int(0L))))
                        "containsScopeSet" -> Value.from(instance.containsScopeSet(getValue(a, Value.Int(0L))))
                        "containsOnlyOIDCScopes" -> Value.from(instance.containsOnlyOIDCScopes())
                        "appendScope" -> {
                            instance.appendScope(getValue(a, Value.Int(0L)))
                            Value.Null
                        }
                        "appendScopes" -> {
                            instance.appendScopes(getValue(a, Value.Int(0L)))
                            Value.Null
                        }
                        "removeScope" -> {
                            instance.removeScope(getValue(a, Value.Int(0L)))
                            Value.Null
                        }
                        "removeOIDCScopes" -> {
                            instance.removeOIDCScopes()
                            Value.Null
                        }
                        "unionScopeSets" -> Value.from(instance.unionScopeSets(getValue(a, Value.Int(0L))))
                        "intersectingScopeSets" -> Value.from(instance.intersectingScopeSets(getValue(a, Value.Int(0L))))
                        "getScopeCount" -> Value.from(instance.getScopeCount())
                        "asArray" -> Value.from(instance.asArray())
                        "printScopes" -> Value.from(instance.printScopes())
                        "printScopesLowerCase" -> Value.from(instance.printScopesLowerCase())
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "scopes" -> instance.scopes.clone()
                        "correlationId" -> instance.correlationId.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "scopes" -> {
                            instance.scopes = v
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
         * * Factory method to create ScopeSet from space-delimited string
         * * @param inputScopeString
         * * @param appClientId
         * * @param scopesRequired
         */
        public fun fromString(inputScopeString: Value, correlationId: Value): Value {
            var scopeString: Value = run {
                val orL = Value.from(inputScopeString)
                if (isTrue(orL)) {
                    orL
                } else {
                    Value.from(Value.Str(""))
                }
            }
            val inputScopes: Value = split(scopeString, Value.Str(" "))
            return Value.from(ScopeSet.new(listOf(Value.from(inputScopes), Value.from(correlationId))))
        }

        /**
         * * Creates the set of scopes to search for in cache lookups
         * * @param inputScopeString
         * * @returns
         */
        public fun createSearchScopes(inputScopeString: Value, correlationId: Value): Value {
            // Handle empty scopes by using default OIDC scopes for cache lookup
            var scopesToUse: Value =
                (if (isTrue(inputScopeString) && isGreaterThan(Value.Int(inputScopeString.len().toLong()), Value.Int(0L))) {
                    inputScopeString.clone()
                } else {
                    Value.arrayFrom(listOf(Value.from(OIDC_DEFAULT_SCOPES)))
                })
            val scopeSet = ScopeSet.new(listOf(Value.from(scopesToUse), Value.from(correlationId)))
            if (!isTrue(invokeMethod((scopeSet), "containsOnlyOIDCScopes", listOf()))) {
                invokeMethod((scopeSet), "removeOIDCScopes", listOf())
            } else {
                invokeMethod((scopeSet), "removeScope", listOf(Value.from(OFFLINE_ACCESS_SCOPE)))
            }
            return scopeSet
        }
    }
}

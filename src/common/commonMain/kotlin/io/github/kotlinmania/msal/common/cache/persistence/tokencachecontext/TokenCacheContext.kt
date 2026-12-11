// port-lint: source cache/persistence/TokenCacheContext.rs
package io.github.kotlinmania.msal.common.cache.persistence.tokencachecontext

import io.github.kotlinmania.rustlang.core.clone.clone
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

public open class TokenCacheContext(
    public var hasChanged: Value,
    public var cache: Value,
) {
    public open fun clone(): TokenCacheContext = TokenCacheContext(hasChanged, cache)

    override fun toString(): String = "TokenCacheContext(hasChanged=$hasChanged, cache=$cache)"

    public open fun constructor(args: List<Value>) {
        val tokenCache: Value = getArg(args, 0, Value.Null)
        val hasChanged: Value = getArg(args, 1, Value.Null)
        this.cache = tokenCache
        this.hasChanged = hasChanged
    }

    /**
     * * boolean which indicates the changes in cache
     */
    public open fun cacheHasChanged(): Value = this.hasChanged

    /**
     * * function to retrieve the token cache
     */
    public open fun tokenCache(): Value = this.cache

    public companion object {
        public fun newInstance(args: List<Value>): TokenCacheContext {
            val instance = TokenCacheContext(hasChanged = Value.Null, cache = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = TokenCacheContext.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "cacheHasChanged" -> Value.from(instance.cacheHasChanged())
                        "tokenCache" -> Value.from(instance.tokenCache())
                        "hasChanged" -> instance.hasChanged.clone()
                        "cache" -> instance.cache.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "hasChanged" -> {
                            instance.hasChanged = v
                        }
                        "cache" -> {
                            instance.cache = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }
    }
}

// port-lint: source cache/interface/ICachePlugin.rs
package io.github.kotlinmania.msal.common.cache.iface.icacheplugin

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

public open class ICachePlugin(
    public var beforeCacheAccess: Value,
    public var afterCacheAccess: Value,
) {
    public open fun clone(): ICachePlugin = ICachePlugin(beforeCacheAccess, afterCacheAccess)

    override fun toString(): String = "ICachePlugin(beforeCacheAccess=$beforeCacheAccess, afterCacheAccess=$afterCacheAccess)"

    public companion object
}

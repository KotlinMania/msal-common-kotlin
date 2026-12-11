// port-lint: source cache/interface/ISerializableTokenCache.rs
package io.github.kotlinmania.msal.common.cache.iface.iserializabletokencache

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

//
// Copyright (c) Microsoft Corporation. All rights reserved.
// Licensed under the MIT License.
//
public open class ISerializableTokenCache(
    public var deserialize: Value,
    public var serialize: Value,
) {
    public open fun clone(): ISerializableTokenCache = ISerializableTokenCache(deserialize, serialize)

    override fun toString(): String = "ISerializableTokenCache(deserialize=$deserialize, serialize=$serialize)"

    public companion object
}

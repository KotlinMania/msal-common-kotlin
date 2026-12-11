// port-lint: source url/IUri.rs
package io.github.kotlinmania.msal.common.url.iuri

import io.github.kotlinmania.rustlang.alloc.alloc.Global
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.alloc.vec.Vec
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

/**
 * * Interface which describes URI components.
 */
public open class IUri internal constructor(
    public var protocol: RustAllocString,
    public var hostNameAndPort: RustAllocString,
    public var absolutePath: RustAllocString,
    public var search: RustAllocString,
    public var hash: RustAllocString,
    pathSegmentsCtorArg: Vec<RustAllocString, Global>,
    public var queryString: RustAllocString,
    public var tsData: Value,
) {
    public var pathSegments: Vec<RustAllocString, Global> = pathSegmentsCtorArg
        internal set

    public open fun clone(): IUri = IUri(protocol, hostNameAndPort, absolutePath, search, hash, pathSegments, queryString, tsData)

    override fun toString(): String = "IUri(protocol=$protocol, hostNameAndPort=$hostNameAndPort, absolutePath=$absolutePath, search=$search, hash=$hash, pathSegments=$pathSegments, queryString=$queryString, tsData=$tsData)"

    public companion object {
        public operator fun invoke(
            protocol: RustAllocString,
            hostNameAndPort: RustAllocString,
            absolutePath: RustAllocString,
            search: RustAllocString,
            hash: RustAllocString,
            pathSegments: Vec<RustAllocString, Global>,
            queryString: RustAllocString,
            tsData: Value,
        ): IUri = IUri(
            protocol = protocol,
            hostNameAndPort = hostNameAndPort,
            absolutePath = absolutePath,
            search = search,
            hash = hash,
            pathSegmentsCtorArg = pathSegments,
            queryString = queryString,
            tsData = tsData,
        )
    }
}

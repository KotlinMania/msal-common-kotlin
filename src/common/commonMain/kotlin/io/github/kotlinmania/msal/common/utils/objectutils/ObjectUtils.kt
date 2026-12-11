// port-lint: source utils/ObjectUtils.rs
package io.github.kotlinmania.msal.common.utils.objectutils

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

//
// Copyright (c) Microsoft Corporation. All rights reserved.
// Licensed under the MIT License.
//

/**
 * * Checks whether a value is a plain JSON-like object.
 * * Allows objects with null prototypes, but rejects arrays and object subclasses.
 */
public fun isPlainObject(value: Value): Value {
    if (
        !when (value) {
            is Value.Map -> true
            else -> false
        } || (value == Value.Null) || !isEqual(getValue(Object.prototype, Value.Str("toString")).call(value), Value.Str("[object Object]"))
    ) {
        return Value.Bool(false)
    }
    if ((Object.getPrototypeOf(value) == Value.Null)) {
        return Value.Bool(true)
    }
    var proto: Value = value.clone()
    while ((Object.getPrototypeOf(proto) != Value.Null)) {
        proto = Object.getPrototypeOf(proto)
    }
    return Value.from(isEqual(Object.getPrototypeOf(value), proto))
}

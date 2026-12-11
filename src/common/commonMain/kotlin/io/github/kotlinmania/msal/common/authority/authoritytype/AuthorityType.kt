// port-lint: source authority/AuthorityType.rs
package io.github.kotlinmania.msal.common.authority.authoritytype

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
 * * Authority types supported by MSAL.
 */
public val AUTHORITY_TYPE: Value =
    run {
        val m51 = Value.mapNew()
        setValue(m51, Value.Str("Default"), Value.from(Value.Int(0L)))
        setValue(m51, Value.Str("Adfs"), Value.from(Value.Int(1L)))
        setValue(m51, Value.Str("Ciam"), Value.from(Value.Int(3L)))
        m51
    }

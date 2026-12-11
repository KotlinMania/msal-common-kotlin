// port-lint: source account/CcsCredential.rs
package io.github.kotlinmania.msal.common.account.ccscredential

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
public typealias CcsCredential = Value

public val CCS_CREDENTIAL_TYPE: Value =
    run {
        val m14 = Value.mapNew()
        setValue(m14, Value.Str("HOME_ACCOUNT_ID"), Value.from(Value.Str("home_account_id")))
        setValue(m14, Value.Str("UPN"), Value.from(Value.Str("UPN")))
        m14
    }

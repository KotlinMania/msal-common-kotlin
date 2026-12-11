// port-lint: source account/ClientCredentials.rs
package io.github.kotlinmania.msal.common.account.clientcredentials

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
public typealias ClientAssertionConfig = Value

public typealias ClientAssertionCallback = Value

/**
 * * Client Assertion credential for Confidential Clients
 */
public typealias ClientAssertion = Value

/**
 * * Client Credentials set for Confidential Clients
 */
public typealias ClientCredentials = Value

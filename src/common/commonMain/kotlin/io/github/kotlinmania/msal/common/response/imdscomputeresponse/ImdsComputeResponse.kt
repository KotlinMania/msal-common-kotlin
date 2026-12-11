// port-lint: source response/ImdsComputeResponse.rs
package io.github.kotlinmania.msal.common.response.imdscomputeresponse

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
 * * Response body returned by the IMDS compute metadata endpoint
 * * (http://169.254.169.254/metadata/instance/compute). Only the `location`
 * * field is used for region auto-discovery. `location` is optional because the
 * * IMDS response can legitimately omit it or return `null`.
 */
public typealias ImdsComputeResponse = Value

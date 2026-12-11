// port-lint: source response/DeviceCodeResponse.rs
package io.github.kotlinmania.msal.common.response.devicecoderesponse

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
 * * DeviceCode returned by the security token service device code endpoint containing information necessary for device code flow.
 * * - userCode: code which user needs to provide when authenticating at the verification URI
 * * - deviceCode: code which should be included in the request for the access token
 * * - verificationUri: URI where user can authenticate
 * * - expiresIn: expiration time of the device code in seconds
 * * - interval: interval at which the STS should be polled at
 * * - message: message which should be displayed to the user
 */
public typealias DeviceCodeResponse = Value

public typealias ServerDeviceCodeResponse = Value

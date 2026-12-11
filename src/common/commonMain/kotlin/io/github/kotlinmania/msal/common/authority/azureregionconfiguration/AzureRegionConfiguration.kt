// port-lint: source authority/AzureRegionConfiguration.rs
package io.github.kotlinmania.msal.common.authority.azureregionconfiguration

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
// AzureRegionConfiguration
// - preferredAzureRegion       - Preferred azure region from the user
// - environmentRegionFunc      - Environment specific way of fetching the region from the environment
//
public typealias AzureRegionConfiguration = Value

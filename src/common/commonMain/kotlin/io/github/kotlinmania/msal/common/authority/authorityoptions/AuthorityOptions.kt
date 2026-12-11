// port-lint: source authority/AuthorityOptions.rs
package io.github.kotlinmania.msal.common.authority.authorityoptions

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

public typealias AuthorityOptions = Value

public typealias StaticAuthorityOptions = Value

public val AZURE_CLOUD_INSTANCE: Value =
    run {
        val m50 = Value.mapNew()
        setValue(m50, Value.Str("None"), Value.from(Value.Str("none")))
        setValue(m50, Value.Str("AzurePublic"), Value.from(Value.Str("https://login.microsoftonline.com")))
        setValue(m50, Value.Str("AzureChina"), Value.from(Value.Str("https://login.chinacloudapi.cn")))
        setValue(m50, Value.Str("AzureGermany"), Value.from(Value.Str("https://login.microsoftonline.de")))
        setValue(m50, Value.Str("AzureUsGovernment"), Value.from(Value.Str("https://login.microsoftonline.us")))
        m50
    }

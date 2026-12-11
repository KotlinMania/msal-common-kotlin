// port-lint: source authority/AuthorityMetadata.rs
package io.github.kotlinmania.msal.common.authority.authoritymetadata

import io.github.kotlinmania.msal.common.url.urlstring.UrlString
import io.github.kotlinmania.msal.common.utils.constants.AUTHORITY_METADATA_SOURCE
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len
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

public typealias RawMetadata = Value

// Build endpoint metadata dynamically to avoid string duplication
public val ENDPOINT_HOSTS: Value =
    Value.arrayFrom(listOf(Value.from(run {
        val m33 = Value.mapNew()
        setValue(m33, Value.Str("host"), Value.from(Value.Str("login.microsoftonline.com")))
        m33
    }), Value.from(run {
        val m34 = Value.mapNew()
        setValue(m34, Value.Str("host"), Value.from(Value.Str("login.partner.microsoftonline.cn")))
        m34
    }), Value.from(run {
        val m35 = Value.mapNew()
        setValue(m35, Value.Str("host"), Value.from(Value.Str("login.microsoftonline.us")))
        m35
    }), Value.from(run {
        val m36 = Value.mapNew()
        setValue(m36, Value.Str("host"), Value.from(Value.Str("login.sovcloud-identity.fr")))
        m36
    }), Value.from(run {
        val m37 = Value.mapNew()
        setValue(m37, Value.Str("host"), Value.from(Value.Str("login.sovcloud-identity.de")))
        m37
    }), Value.from(run {
        val m38 = Value.mapNew()
        setValue(m38, Value.Str("host"), Value.from(Value.Str("login.sovcloud-identity.sg")))
        m38
    })))

public fun buildOpenIdConfig(host: Value, issuerHost: Value): Value =
    run {
        val m39 = Value.mapNew()
        setValue(m39, Value.Str("token_endpoint"), Value.from(Value.strFrom(RustAllocString.from("https://$host/{tenantid}/oauth2/v2.0/token"))))
        setValue(m39, Value.Str("jwks_uri"), Value.from(Value.strFrom(RustAllocString.from("https://$host/{tenantid}/discovery/v2.0/keys"))))
        setValue(m39, Value.Str("issuer"), Value.from(Value.strFrom(RustAllocString.from("https://$issuerHost/{tenantid}/v2.0"))))
        setValue(m39, Value.Str("authorization_endpoint"), Value.from(Value.strFrom(RustAllocString.from("https://$host/{tenantid}/oauth2/v2.0/authorize"))))
        setValue(m39, Value.Str("end_session_endpoint"), Value.from(Value.strFrom(RustAllocString.from("https://$host/{tenantid}/oauth2/v2.0/logout"))))
        m39
    }

public val DYNAMIC_ENDPOINT_METADATA: Value =
    invokeMethod((ENDPOINT_HOSTS), "reduce", listOf(Value.from(closure@{ acc: Value, p1: Value ->
        var host: Value = getValue(p1, Value.Str("host"))
        var issuerHost: Value = getValue(p1, Value.Str("issuerHost"))
        addElementToObject(acc, host, buildOpenIdConfig(host, run {
            val orL1 = Value.from(issuerHost)
            if (isTrue(orL1)) {
                orL1
            } else {
                Value.from(host)
            }
        }))
        return@closure acc
    }), Value.from(Value.mapNew())))

public val RAW_METDATA_JSON: Value =
    run {
        val m40 = Value.mapNew()
        setValue(m40, Value.Str("endpointMetadata"), Value.from(DYNAMIC_ENDPOINT_METADATA.clone()))
        setValue(m40, Value.Str("instanceDiscoveryMetadata"), Value.from(run {
            val m41 = Value.mapNew()
            setValue(m41, Value.Str("tenant_discovery_endpoint"), Value.from(Value.Str("https://{canonicalAuthority}/v2.0/.well-known/openid-configuration")))
            setValue(m41, Value.Str("metadata"), Value.from(Value.arrayFrom(listOf(Value.from(run {
                val m42 = Value.mapNew()
                setValue(m42, Value.Str("preferred_network"), Value.from(Value.Str("login.microsoftonline.com")))
                setValue(m42, Value.Str("preferred_cache"), Value.from(Value.Str("login.windows.net")))
                setValue(m42, Value.Str("aliases"), Value.from(Value.arrayFrom(listOf(
                    Value.from(Value.Str("login.microsoftonline.com")),
                    Value.from(Value.Str("login.windows.net")),
                    Value.from(Value.Str("login.microsoft.com")),
                    Value.from(Value.Str("sts.windows.net")),
                ))))
                m42
            }), Value.from(run {
                val m43 = Value.mapNew()
                setValue(m43, Value.Str("preferred_network"), Value.from(Value.Str("login.partner.microsoftonline.cn")))
                setValue(m43, Value.Str("preferred_cache"), Value.from(Value.Str("login.partner.microsoftonline.cn")))
                setValue(m43, Value.Str("aliases"), Value.from(Value.arrayFrom(listOf(Value.from(Value.Str("login.partner.microsoftonline.cn")), Value.from(Value.Str("login.chinacloudapi.cn"))))))
                m43
            }), Value.from(run {
                val m44 = Value.mapNew()
                setValue(m44, Value.Str("preferred_network"), Value.from(Value.Str("login.microsoftonline.de")))
                setValue(m44, Value.Str("preferred_cache"), Value.from(Value.Str("login.microsoftonline.de")))
                setValue(m44, Value.Str("aliases"), Value.from(Value.arrayFrom(listOf(Value.from(Value.Str("login.microsoftonline.de"))))))
                m44
            }), Value.from(run {
                val m45 = Value.mapNew()
                setValue(m45, Value.Str("preferred_network"), Value.from(Value.Str("login.microsoftonline.us")))
                setValue(m45, Value.Str("preferred_cache"), Value.from(Value.Str("login.microsoftonline.us")))
                setValue(m45, Value.Str("aliases"), Value.from(Value.arrayFrom(listOf(Value.from(Value.Str("login.microsoftonline.us")), Value.from(Value.Str("login.usgovcloudapi.net"))))))
                m45
            }), Value.from(run {
                val m46 = Value.mapNew()
                setValue(m46, Value.Str("preferred_network"), Value.from(Value.Str("login-us.microsoftonline.com")))
                setValue(m46, Value.Str("preferred_cache"), Value.from(Value.Str("login-us.microsoftonline.com")))
                setValue(m46, Value.Str("aliases"), Value.from(Value.arrayFrom(listOf(Value.from(Value.Str("login-us.microsoftonline.com"))))))
                m46
            }), Value.from(run {
                val m47 = Value.mapNew()
                setValue(m47, Value.Str("preferred_network"), Value.from(Value.Str("login.sovcloud-identity.fr")))
                setValue(m47, Value.Str("preferred_cache"), Value.from(Value.Str("login.sovcloud-identity.fr")))
                setValue(m47, Value.Str("aliases"), Value.from(Value.arrayFrom(listOf(Value.from(Value.Str("login.sovcloud-identity.fr"))))))
                m47
            }), Value.from(run {
                val m48 = Value.mapNew()
                setValue(m48, Value.Str("preferred_network"), Value.from(Value.Str("login.sovcloud-identity.de")))
                setValue(m48, Value.Str("preferred_cache"), Value.from(Value.Str("login.sovcloud-identity.de")))
                setValue(m48, Value.Str("aliases"), Value.from(Value.arrayFrom(listOf(Value.from(Value.Str("login.sovcloud-identity.de"))))))
                m48
            }), Value.from(run {
                val m49 = Value.mapNew()
                setValue(m49, Value.Str("preferred_network"), Value.from(Value.Str("login.sovcloud-identity.sg")))
                setValue(m49, Value.Str("preferred_cache"), Value.from(Value.Str("login.sovcloud-identity.sg")))
                setValue(m49, Value.Str("aliases"), Value.from(Value.arrayFrom(listOf(Value.from(Value.Str("login.sovcloud-identity.sg"))))))
                m49
            })))))
            m41
        }))
        m40
    }

public val ENDPOINT_METADATA: Value = getValue(RAW_METDATA_JSON, Value.Str("endpointMetadata"))

public val INSTANCE_DISCOVERY_METADATA: Value = getValue(RAW_METDATA_JSON, Value.Str("instanceDiscoveryMetadata"))

public val INSTANCE_DISCOVERY_METADATA_ALIASES: Value = Value.setNew()

// top-level: getValue(&InstanceDiscoveryMetadata, &Value.Str("metadata".into())).forEach(|metadataEntry: Value| (
// getValue(&metadataEntry, &Value.Str("aliases".into())).forEach(|alias: Value| (
// InstanceDiscoveryMetadataAliases.add(alias);
// ));
// ))

/**
 * * Attempts to get an aliases array from the static authority metadata sources based on the canonical authority host
 * * @param staticAuthorityOptions
 * * @param logger
 * * @returns
 */
public fun getAliasesFromStaticSources(staticAuthorityOptions: Value, logger: Value, correlationId: Value): Value {
    var staticAliases: Value = Value.Null
    val canonicalAuthority: Value = getValue(staticAuthorityOptions, Value.Str("canonicalAuthority"))
    if (isTrue(canonicalAuthority)) {
        val authorityHost: Value = getValue(invokeMethod((UrlString.new(listOf(Value.from(canonicalAuthority), Value.from(correlationId)))), "getUrlComponents", listOf()), Value.Str("HostNameAndPort"))
        staticAliases = run {
            val orL = Value.from(isTrue(getAliasesFromMetadata(logger, correlationId, authorityHost, getValue(getValue(staticAuthorityOptions, Value.Str("cloudDiscoveryMetadata")), Value.Str("metadata")), getValue(AUTHORITY_METADATA_SOURCE, Value.Str("CONFIG")))) || isTrue(getAliasesFromMetadata(logger, correlationId, authorityHost, getValue(INSTANCE_DISCOVERY_METADATA, Value.Str("metadata")), getValue(AUTHORITY_METADATA_SOURCE, Value.Str("HARDCODED_VALUES")))))
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(getValue(staticAuthorityOptions, Value.Str("knownAuthorities")))
            }
        }
    }
    return run {
        val orL1 = Value.from(staticAliases)
        if (isTrue(orL1)) {
            orL1
        } else {
            Value.from(Value.arrayNew())
        }
    }
}

/**
 * * Returns aliases for from the raw cloud discovery metadata passed in
 * * @param authorityHost
 * * @param rawCloudDiscoveryMetadata
 * * @returns
 */
public fun getAliasesFromMetadata(logger: Value, correlationId: Value, authorityHost: Value, cloudDiscoveryMetadata: Value, source: Value): Value {
    logger.trace(Value.strFrom(RustAllocString.from("getAliasesFromMetadata called with source: '$source'")), correlationId)
    if (isTrue(authorityHost) && isTrue(cloudDiscoveryMetadata)) {
        val metadata: Value = getCloudDiscoveryMetadataFromNetworkResponse(cloudDiscoveryMetadata, authorityHost)
        if (isTrue(metadata)) {
            logger.trace(Value.strFrom(RustAllocString.from("getAliasesFromMetadata: found cloud discovery metadata in '$source', returning aliases")), correlationId)
            return getValue(metadata, Value.Str("aliases"))
        } else {
            logger.trace(Value.strFrom(RustAllocString.from("getAliasesFromMetadata: did not find cloud discovery metadata in '$source'")), correlationId)
        }
    }
    return Value.Null
}

/**
 * * Get cloud discovery metadata for common authorities
 */
public fun getCloudDiscoveryMetadataFromHardcodedValues(authorityHost: Value): Value {
    val metadata: Value = getCloudDiscoveryMetadataFromNetworkResponse(getValue(INSTANCE_DISCOVERY_METADATA, Value.Str("metadata")), authorityHost)
    return metadata
}

/**
 * * Searches instance discovery network response for the entry that contains the host in the aliases list
 * * @param response
 * * @param authority
 */
public fun getCloudDiscoveryMetadataFromNetworkResponse(response: Value, authorityHost: Value): Value {
    run {
        var i: Long = 0L
        var forFirst0: Boolean = true
        while (run {
            if (!forFirst0) {
                i += 1L
            }
            forFirst0 = false
            (i.toDouble()) < (Value.Int(response.len().toLong()).asF64() ?: Double.NaN)
        }) {
            val metadata: Value = getValue(response, Value.Int(i))
            if (isTrue((contains(getValue(metadata, Value.Str("aliases")), authorityHost)))) {
                return metadata
            }
        }
    }
    return Value.Null
}

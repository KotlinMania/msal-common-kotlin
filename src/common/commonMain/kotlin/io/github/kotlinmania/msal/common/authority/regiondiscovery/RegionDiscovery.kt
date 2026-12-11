// port-lint: source authority/RegionDiscovery.rs
package io.github.kotlinmania.msal.common.authority.regiondiscovery

import io.github.kotlinmania.msal.common.utils.constants.CONSTANTS_NS
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.slice.asArray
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

// Starts with an ASCII letter; remaining characters are ASCII letters, digits, or hyphens.
public val REGION_NAME_PATTERN: Value = Value.Str("/^[a-z][a-z0-9-]*\$/i")

// A region becomes a DNS label, limited to 63 octets by RFC 1035 section 2.3.4.
public val MAX_REGION_NAME_LENGTH: Value = Value.Int(63L)

/**
 * * Whether a region can safely be used as a single DNS label.
 */
public fun isValidRegion(region: Value): Value =
    Value.from((run {
        val andL =
            Value.from(when (region) {
                is Value.Str -> true
                else -> false
            } && isLessThanOrEqual(Value.Int(region.len().toLong()), MAX_REGION_NAME_LENGTH) && isTrue(REGION_NAME_PATTERN.test(region)))
        if (isTrue(andL)) {
            Value.from(!isTrue((endsWith(region, Value.Str("-")))))
        } else {
            andL
        }
    }))

public open class RegionDiscovery(
    public var networkInterface: Value,
    public var logger: Value,
    public var performanceClient: Value,
    public var correlationId: Value,
) {
    public open fun clone(): RegionDiscovery = RegionDiscovery(networkInterface, logger, performanceClient, correlationId)

    override fun toString(): String = "RegionDiscovery(networkInterface=$networkInterface, logger=$logger, performanceClient=$performanceClient, correlationId=$correlationId)"

    public open fun constructor(args: List<Value>) {
        val networkInterface: Value = getArg(args, 0, Value.Null)
        val logger: Value = getArg(args, 1, Value.Null)
        val performanceClient: Value = getArg(args, 2, Value.Null)
        val correlationId: Value = getArg(args, 3, Value.Null)
        this.networkInterface = networkInterface
        this.logger = logger
        this.performanceClient = performanceClient
        this.correlationId = correlationId
    }

    /**
     * * Detect the region from the application's environment.
     * *
     * * @returns Promise<string | null>
     */
    public open fun detectRegion(environmentRegion: Value, regionDiscoveryMetadata: Value): Value {
        // Initialize auto detected region with the region from the envrionment
        var autodetectedRegionName: Value = environmentRegion
        // Check if a region was detected from the environment, if not, attempt to get the region from IMDS
        if (!isTrue(autodetectedRegionName)) {
            val options: Value = getStaticField("RegionDiscovery", "IMDS_OPTIONS")
            var tryRet8: Value = Value.Null
            var tryDidRet8: Boolean = false
            val tryResult =
                tsTry(closure@{
                    var localIMDSVersionResponse: Value = this.getRegionFromIMDS(getValue(CONSTANTS_NS, Value.Str("IMDS_VERSION")), options.clone())
                    if (isEqual(getValue(localIMDSVersionResponse, Value.Str("status")), getValue(CONSTANTS_NS, Value.Str("HTTP_SUCCESS")))) {
                        autodetectedRegionName = getValue(getValue(localIMDSVersionResponse, Value.Str("body")), Value.Str("location"))
                        if (isTrue(autodetectedRegionName)) {
                            setValue(regionDiscoveryMetadata, Value.Str("region_source"), getValue(getValue(CONSTANTS_NS, Value.Str("RegionDiscoverySources")), Value.Str("IMDS")))
                        }
                    }
                    // If the response using the local IMDS version failed, try to fetch the current version of IMDS and retry.
                    if (isEqual(getValue(localIMDSVersionResponse, Value.Str("status")), getValue(CONSTANTS_NS, Value.Str("HTTP_BAD_REQUEST")))) {
                        val currentIMDSVersion: Value = this.getCurrentVersion(options.clone())
                        if (!isTrue(currentIMDSVersion)) {
                            setValue(regionDiscoveryMetadata, Value.Str("region_source"), getValue(getValue(CONSTANTS_NS, Value.Str("RegionDiscoverySources")), Value.Str("FAILED_AUTO_DETECTION")))
                            tryRet8 = Value.from(Value.Null)
                            tryDidRet8 = true
                            return@closure Value.Null
                        }
                        val currentIMDSVersionResponse: Value = this.getRegionFromIMDS(currentIMDSVersion.clone(), options.clone())
                        if (isEqual(getValue(currentIMDSVersionResponse, Value.Str("status")), getValue(CONSTANTS_NS, Value.Str("HTTP_SUCCESS")))) {
                            autodetectedRegionName = getValue(getValue(currentIMDSVersionResponse, Value.Str("body")), Value.Str("location"))
                            if (isTrue(autodetectedRegionName)) {
                                setValue(regionDiscoveryMetadata, Value.Str("region_source"), getValue(getValue(CONSTANTS_NS, Value.Str("RegionDiscoverySources")), Value.Str("IMDS")))
                            }
                        }
                    }
                })
            if (tryResult != null) {
                setValue(regionDiscoveryMetadata, Value.Str("region_source"), getValue(getValue(CONSTANTS_NS, Value.Str("RegionDiscoverySources")), Value.Str("FAILED_AUTO_DETECTION")))
                return Value.Null
            }
            if (tryDidRet8) {
                return tryRet8
            }
        } else {
            setValue(regionDiscoveryMetadata, Value.Str("region_source"), getValue(getValue(CONSTANTS_NS, Value.Str("RegionDiscoverySources")), Value.Str("ENVIRONMENT_VARIABLE")))
        }
        // Untrusted discovery values must be a single DNS label before becoming a host prefix.
        if (!isTrue(autodetectedRegionName) || !isTrue(isValidRegion(autodetectedRegionName))) {
            if (isTrue(autodetectedRegionName)) {
                this.logger.warning(Value.Str("Region discovery returned an invalid region. Using the global authority."), this.correlationId)
            }
            setValue(regionDiscoveryMetadata, Value.Str("region_source"), getValue(getValue(CONSTANTS_NS, Value.Str("RegionDiscoverySources")), Value.Str("FAILED_AUTO_DETECTION")))
            return Value.Null
        }
        return autodetectedRegionName
    }

    /**
     * * Make the call to the IMDS endpoint
     * *
     * * @param version
     * * @param options
     * * @returns Promise<NetworkResponse<ImdsComputeResponse>>
     */
    public open fun getRegionFromIMDS(version: Value, options: Value): Value = invokeMethod((this.networkInterface), "sendGetRequestAsync", listOf(Value.from(Value.strFrom(RustAllocString.from((getValue(CONSTANTS_NS, Value.Str("IMDS_ENDPOINT"))).toString() + "?api-version=" + version))), Value.from(options), Value.from(getValue(CONSTANTS_NS, Value.Str("IMDS_TIMEOUT")))))

    /**
     * * Get the most recent version of the IMDS endpoint available
     * *
     * * @returns Promise<string | null>
     */
    public open fun getCurrentVersion(options: Value): Value {
        var tryRet9: Value = Value.Null
        var tryDidRet9: Boolean = false
        val tryResult =
            tsTry(closure1@{
                var response: Value = invokeMethod((this.networkInterface), "sendGetRequestAsync", listOf(Value.from(Value.strFrom(RustAllocString.from((getValue(CONSTANTS_NS, Value.Str("IMDS_ENDPOINT"))).toString() + "?format=json"))), Value.from(options)))
                // When IMDS endpoint is called without the api version query param, bad request response comes back with latest version.
                if (
                    isEqual(getValue(response, Value.Str("status")), getValue(CONSTANTS_NS, Value.Str("HTTP_BAD_REQUEST"))) && isTrue(getValue(response, Value.Str("body"))) &&
                        isTrue(getValue(response, Value.Str("body"))
                            .asMap()
                            .andThen({ m -> m.get("newest-versions") })
                            .cloned()
                            .unwrapOr(Value.Null)) && isGreaterThan(Value.Int(getValue(getValue(response, Value.Str("body")), Value.Str("newest-versions")).len().toLong()), Value.Int(0L))
                ) {
                    tryRet9 = Value.from(((getValue(response, Value.Str("body"))
                        .asMap()
                        .andThen({ m -> m.get("newest-versions") })
                        .cloned()
                        .unwrapOr(Value.Null)
                        .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null))
                    tryDidRet9 = true
                    return@closure1 Value.Null
                }
                tryRet9 = Value.from(Value.Null)
                tryDidRet9 = true
                return@closure1 Value.Null
            })
        if (tryResult != null) {
            return Value.Null
        }
        if (tryDidRet9) {
            return tryRet9
        }
        return Value.Null
    }

    public companion object {
        public fun newInstance(args: List<Value>): RegionDiscovery {
            val instance = RegionDiscovery(networkInterface = Value.Null, logger = Value.Null, performanceClient = Value.Null, correlationId = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = RegionDiscovery.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "detectRegion" -> Value.from(instance.detectRegion(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "getRegionFromIMDS" -> Value.from(instance.getRegionFromIMDS(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "getCurrentVersion" -> Value.from(instance.getCurrentVersion(getValue(a, Value.Int(0L))))
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "networkInterface" -> instance.networkInterface.clone()
                        "logger" -> instance.logger.clone()
                        "performanceClient" -> instance.performanceClient.clone()
                        "correlationId" -> instance.correlationId.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "networkInterface" -> {
                            instance.networkInterface = v
                        }
                        "logger" -> {
                            instance.logger = v
                        }
                        "performanceClient" -> {
                            instance.performanceClient = v
                        }
                        "correlationId" -> {
                            instance.correlationId = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }
    }
}

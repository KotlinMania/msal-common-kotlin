// port-lint: source telemetry/server/ServerTelemetryManager.rs
package io.github.kotlinmania.msal.common.telemetry.server.servertelemetrymanager

import io.github.kotlinmania.msal.common.error.autherror.AuthError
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

public val SKU_GROUP_SEPARATOR: Value = Value.Str(",")

public val SKU_VALUE_SEPARATOR: Value = Value.Str("|")

public typealias SkuParams = Value

public fun makeExtraSkuString(params: Value): Value {
    val objDestr290: Value = params
    val skus: Value = getValue(objDestr290, Value.Str("skus"))
    getValue(objDestr290, Value.Str("libraryName"))
    getValue(objDestr290, Value.Str("libraryVersion"))
    getValue(objDestr290, Value.Str("extensionName"))
    getValue(objDestr290, Value.Str("extensionVersion"))
    val skuMap = Value.mapNew()
    var skuArr: Value = Value.arrayNew()
    if (isTrue(Value.Int(skus.len().toLong()))) {
        skuArr = split(skus, SKU_GROUP_SEPARATOR)
        // Ignore invalid input sku param
        if (isLessThan(Value.Int(skuArr.len().toLong()), Value.Int(4L))) {
            return skus
        }
    } else {
        skuArr = arrayFromIter(run {
            val m293 = Value.mapNew()
            setValue(m293, Value.Str("length"), Value.from(Value.Int(4L)))
            m293
        }).map({ SKU_VALUE_SEPARATOR })
    }
    skuMap.forEach({ value: Value, key: Value ->
        if (isEqual(Value.Int(value.len().toLong()), Value.Int(2L)) && isTrue(Value.Int(getValue(value, Value.Int(0L)).len().toLong())) && isTrue(Value.Int(getValue(value, Value.Int(1L)).len().toLong()))) {
            setSku(run {
                val m294 = Value.mapNew()
                setValue(m294, Value.Str("skuArr"), Value.from(skuArr.clone()))
                setValue(m294, Value.Str("index"), Value.from(key.clone()))
                setValue(m294, Value.Str("skuName"), Value.from(((value
                    .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null)))
                setValue(m294, Value.Str("skuVersion"), Value.from(((value
                    .asArray())?.let({ arr -> arr.get(1) }) ?: Value.Null)))
                m294
            })
        }
    })
    return join(skuArr, SKU_GROUP_SEPARATOR)
}

public fun setSku(params: Value) {
    val objDestr297: Value = params
    val skuArr: Value = getValue(objDestr297, Value.Str("skuArr"))
    val index: Value = getValue(objDestr297, Value.Str("index"))
    val skuName: Value = getValue(objDestr297, Value.Str("skuName"))
    val skuVersion: Value = getValue(objDestr297, Value.Str("skuVersion"))
    if (isGreaterThanOrEqual(index, Value.Int(skuArr.len().toLong()))) {
        return
    }
    addElementToObject(skuArr, index, join(Value.arrayFrom(listOf(Value.from(skuName), Value.from(skuVersion))), SKU_VALUE_SEPARATOR))
}

public open class ServerTelemetryManager(
    public var cacheManager: Value,
    public var apiId: Value,
    public var correlationId: Value,
    public var telemetryCacheKey: Value,
    public var wrapperSKU: Value,
    public var wrapperVer: Value,
    public var regionUsed: Value,
    public var regionSource: Value,
    public var regionOutcome: Value,
    @set:kotlin.jvm.JvmName("assignCacheOutcomeField") public var cacheOutcome: Value,
) {
    public open fun clone(): ServerTelemetryManager = ServerTelemetryManager(cacheManager, apiId, correlationId, telemetryCacheKey, wrapperSKU, wrapperVer, regionUsed, regionSource, regionOutcome, cacheOutcome)

    override fun toString(): String = "ServerTelemetryManager(cacheManager=$cacheManager, apiId=$apiId, correlationId=$correlationId, telemetryCacheKey=$telemetryCacheKey, wrapperSKU=$wrapperSKU, wrapperVer=$wrapperVer, regionUsed=$regionUsed, regionSource=$regionSource, regionOutcome=$regionOutcome, cacheOutcome=$cacheOutcome)"

    public open fun constructor(args: List<Value>) {
        val telemetryRequest: Value = getArg(args, 0, Value.Null)
        val cacheManager: Value = getArg(args, 1, Value.Null)
        this.cacheManager = cacheManager
        this.apiId = getValue(telemetryRequest, Value.Str("apiId"))
        this.correlationId = getValue(telemetryRequest, Value.Str("correlationId"))
        this.wrapperSKU = run {
            val orL = Value.from(getValue(telemetryRequest, Value.Str("wrapperSKU")))
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(Value.Str(""))
            }
        }
        this.wrapperVer = run {
            val orL1 = Value.from(getValue(telemetryRequest, Value.Str("wrapperVer")))
            if (isTrue(orL1)) {
                orL1
            } else {
                Value.from(Value.Str(""))
            }
        }
        this.telemetryCacheKey = add(add(getValue(CONSTANTS_NS, Value.Str("SERVER_TELEM_CACHE_KEY")), getValue(CONSTANTS_NS, Value.Str("CACHE_KEY_SEPARATOR"))), getValue(telemetryRequest, Value.Str("clientId")))
    }

    /**
     * * API to add MSER Telemetry to request
     */
    public open fun generateCurrentRequestHeaderValue(): Value {
        val request: Value = Value.strFrom(RustAllocString.from((this.apiId).toString() + (getValue(CONSTANTS_NS, Value.Str("SERVER_TELEM_VALUE_SEPARATOR"))) + (this.cacheOutcome)))
        val platformFieldsArr: Value = Value.arrayFrom(listOf(Value.from(this.wrapperSKU), Value.from(this.wrapperVer)))
        val nativeBrokerErrorCode: Value = this.getNativeBrokerErrorCode()
        if (isTrue(Value.Int(nativeBrokerErrorCode.len().toLong()))) {
            appendToArray(platformFieldsArr, Value.strFrom(RustAllocString.from("broker_error=$nativeBrokerErrorCode")))
        }
        val platformFields: Value = join(platformFieldsArr, getValue(CONSTANTS_NS, Value.Str("SERVER_TELEM_VALUE_SEPARATOR")))
        val regionDiscoveryFields: Value = this.getRegionDiscoveryFields()
        val requestWithRegionDiscoveryFields: Value = join(Value.arrayFrom(listOf(Value.from(request), Value.from(regionDiscoveryFields))), getValue(CONSTANTS_NS, Value.Str("SERVER_TELEM_VALUE_SEPARATOR")))
        return join(Value.arrayFrom(listOf(Value.from(getValue(CONSTANTS_NS, Value.Str("SERVER_TELEM_SCHEMA_VERSION"))), Value.from(requestWithRegionDiscoveryFields), Value.from(platformFields))), getValue(CONSTANTS_NS, Value.Str("SERVER_TELEM_CATEGORY_SEPARATOR")))
    }

    /**
     * * API to add MSER Telemetry for the last failed request
     */
    public open fun generateLastRequestHeaderValue(): Value {
        val lastRequests: Value = this.getLastRequests()
        val maxErrors: Value = ServerTelemetryManager.maxErrorsToSend(lastRequests)
        val failedRequests: Value = join(slice(getValue(lastRequests, Value.Str("failedRequests")), Value.Int(0L), multiply(Value.Int(2L), maxErrors)), getValue(CONSTANTS_NS, Value.Str("SERVER_TELEM_VALUE_SEPARATOR")))
        val errors: Value = join(slice(getValue(lastRequests, Value.Str("errors")), Value.Int(0L), maxErrors), getValue(CONSTANTS_NS, Value.Str("SERVER_TELEM_VALUE_SEPARATOR")))
        val errorCount: Value = Value.Int(getValue(lastRequests, Value.Str("errors")).len().toLong())
        // Indicate whether this header contains all data or partial data
        var overflow: Value =
            (if (isLessThan(maxErrors, errorCount)) {
                getValue(CONSTANTS_NS, Value.Str("SERVER_TELEM_OVERFLOW_TRUE"))
            } else {
                getValue(CONSTANTS_NS, Value.Str("SERVER_TELEM_OVERFLOW_FALSE"))
            })
        val platformFields: Value = join(Value.arrayFrom(listOf(Value.from(errorCount), Value.from(overflow))), getValue(CONSTANTS_NS, Value.Str("SERVER_TELEM_VALUE_SEPARATOR")))
        return join(Value.arrayFrom(listOf(
            Value.from(getValue(CONSTANTS_NS, Value.Str("SERVER_TELEM_SCHEMA_VERSION"))),
            Value.from(getValue(lastRequests, Value.Str("cacheHits"))),
            Value.from(failedRequests),
            Value.from(errors),
            Value.from(platformFields),
        )), getValue(CONSTANTS_NS, Value.Str("SERVER_TELEM_CATEGORY_SEPARATOR")))
    }

    /**
     * * API to cache token failures for MSER data capture
     * * @param error
     */
    public open fun cacheFailedRequest(error: Value) {
        val tryResult =
            tsTry({
                var lastRequests: Value = this.getLastRequests()
                if (isGreaterThanOrEqual(Value.Int(getValue(lastRequests, Value.Str("errors")).len().toLong()), getValue(CONSTANTS_NS, Value.Str("SERVER_TELEM_MAX_CACHED_ERRORS")))) {
                    // Remove a cached error to make room, first in first out
                    shift(getValue(lastRequests, Value.Str("failedRequests")).clone())
                    // apiId
                    shift(getValue(lastRequests, Value.Str("failedRequests")).clone())
                    // correlationId
                    shift(getValue(lastRequests, Value.Str("errors")).clone())
                }
                appendToArray(getValue(lastRequests, Value.Str("failedRequests")), this.apiId)
                if (isTrue(isInstance(error, Error)) && !!isTrue(error) && isTrue(Value.strFrom(RustAllocString.from("$error")))) {
                    if (isTrue(isInstance(error, AuthError))) {
                        if (isTrue(getValueK(error, "subError"))) {
                            appendToArray(getValue(lastRequests, Value.Str("errors")), getValueK(error, "subError"))
                        } else if (isTrue(getValueK(error, "errorCode"))) {
                            appendToArray(getValue(lastRequests, Value.Str("errors")), getValueK(error, "errorCode"))
                        } else {
                            appendToArray(getValue(lastRequests, Value.Str("errors")), Value.strFrom(RustAllocString.from("$error")))
                        }
                    } else {
                        appendToArray(getValue(lastRequests, Value.Str("errors")), Value.strFrom(RustAllocString.from("$error")))
                    }
                } else {
                    appendToArray(getValue(lastRequests, Value.Str("errors")), getValue(CONSTANTS_NS, Value.Str("SERVER_TELEM_UNKNOWN_ERROR")))
                }
                invokeMethod((this.cacheManager), "setServerTelemetry", listOf(Value.from(this.telemetryCacheKey), Value.from(lastRequests), Value.from(this.correlationId)))
            })
        if (tryResult != null) {}
        return
    }

    /**
     * * Update server telemetry cache entry by incrementing cache hit counter
     */
    public open fun incrementCacheHits(): Value {
        val lastRequests: Value = this.getLastRequests()
        setValue(lastRequests, Value.Str("cacheHits"), add(getValue(lastRequests, Value.Str("cacheHits")), (Value.Int(1L))))
        invokeMethod((this.cacheManager), "setServerTelemetry", listOf(Value.from(this.telemetryCacheKey), Value.from(lastRequests), Value.from(this.correlationId)))
        return getValue(lastRequests, Value.Str("cacheHits"))
    }

    /**
     * * Get the server telemetry entity from cache or initialize a new one
     */
    public open fun getLastRequests(): Value {
        var initialValue: Value = run {
            val m298 = Value.mapNew()
            setValue(m298, Value.Str("failedRequests"), Value.from(Value.arrayNew()))
            setValue(m298, Value.Str("errors"), Value.from(Value.arrayNew()))
            setValue(m298, Value.Str("cacheHits"), Value.from(Value.Int(0L)))
            m298
        }
        val lastRequests: Value = invokeMethod((this.cacheManager), "getServerTelemetry", listOf(Value.from(this.telemetryCacheKey), Value.from(this.correlationId)))
        return run {
            val orL = Value.from(lastRequests)
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(initialValue)
            }
        }
    }

    /**
     * * Remove server telemetry cache entry
     */
    public open fun clearTelemetryCache() {
        val lastRequests: Value = this.getLastRequests()
        val numErrorsFlushed: Value = ServerTelemetryManager.maxErrorsToSend(lastRequests)
        val errorCount: Value = Value.Int(getValue(lastRequests, Value.Str("errors")).len().toLong())
        if (isEqual(numErrorsFlushed, errorCount)) {
            // All errors were sent on last request, clear Telemetry cache
            invokeMethod((this.cacheManager), "removeItem", listOf(Value.from(this.telemetryCacheKey), Value.from(this.correlationId)))
        } else {
            // Partial data was flushed to server, construct a new telemetry cache item with errors that were not flushed
            var serverTelemEntity: Value = run {
                val m299 = Value.mapNew()
                setValue(m299, Value.Str("failedRequests"), Value.from(slice(getValue(lastRequests, Value.Str("failedRequests")), multiply(numErrorsFlushed, Value.Int(2L)), Value.Null)))
                setValue(m299, Value.Str("errors"), Value.from(slice(getValue(lastRequests, Value.Str("errors")), numErrorsFlushed, Value.Null)))
                setValue(m299, Value.Str("cacheHits"), Value.from(Value.Int(0L)))
                m299
            }
            invokeMethod((this.cacheManager), "setServerTelemetry", listOf(Value.from(this.telemetryCacheKey), Value.from(serverTelemEntity), Value.from(this.correlationId)))
        }
    }

    /**
     * * Get the region discovery fields
     * *
     * * @returns string
     */
    public open fun getRegionDiscoveryFields(): Value {
        val regionDiscoveryFields: Value = Value.arrayNew()
        regionDiscoveryFields.push(
            run {
                val orL = Value.from(this.regionUsed)
                if (isTrue(orL)) {
                    orL
                } else {
                    Value.from(Value.Str(""))
                }
            },
        )
        regionDiscoveryFields.push(
            run {
                val orL1 = Value.from(this.regionSource)
                if (isTrue(orL1)) {
                    orL1
                } else {
                    Value.from(Value.Str(""))
                }
            },
        )
        regionDiscoveryFields.push(
            run {
                val orL2 = Value.from(this.regionOutcome)
                if (isTrue(orL2)) {
                    orL2
                } else {
                    Value.from(Value.Str(""))
                }
            },
        )
        return join(regionDiscoveryFields, Value.Str(","))
    }

    /**
     * * Update the region discovery metadata
     * *
     * * @param regionDiscoveryMetadata
     * * @returns void
     */
    public open fun updateRegionDiscoveryMetadata(regionDiscoveryMetadata: Value) {
        this.regionUsed = getValue(regionDiscoveryMetadata, Value.Str("region_used"))
        this.regionSource = getValue(regionDiscoveryMetadata, Value.Str("region_source"))
        this.regionOutcome = getValue(regionDiscoveryMetadata, Value.Str("region_outcome"))
    }

    /**
     * * Set cache outcome
     */
    public open fun setCacheOutcome(cacheOutcome: Value) {
        this.cacheOutcome = cacheOutcome
    }

    public open fun setNativeBrokerErrorCode(errorCode: Value) {
        val lastRequests: Value = this.getLastRequests()
        setValue(lastRequests, Value.Str("nativeBrokerErrorCode"), errorCode)
        invokeMethod((this.cacheManager), "setServerTelemetry", listOf(Value.from(this.telemetryCacheKey), Value.from(lastRequests), Value.from(this.correlationId)))
    }

    public open fun getNativeBrokerErrorCode(): Value = getValue(this.getLastRequests(), Value.Str("nativeBrokerErrorCode"))

    public open fun clearNativeBrokerErrorCode() {
        val lastRequests: Value = this.getLastRequests()
        remove(lastRequests, Value.Str("nativeBrokerErrorCode"))
        invokeMethod((this.cacheManager), "setServerTelemetry", listOf(Value.from(this.telemetryCacheKey), Value.from(lastRequests), Value.from(this.correlationId)))
    }

    public companion object {
        public fun newInstance(args: List<Value>): ServerTelemetryManager {
            val instance = ServerTelemetryManager(cacheManager = Value.Null, apiId = Value.Null, correlationId = Value.Null, telemetryCacheKey = Value.Null, wrapperSKU = Value.Null, wrapperVer = Value.Null, regionUsed = Value.Null, regionSource = Value.Null, regionOutcome = Value.Null, cacheOutcome = getValue(getValue(CONSTANTS_NS, Value.Str("CacheOutcome")), Value.Str("NOT_APPLICABLE")))
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = ServerTelemetryManager.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "generateCurrentRequestHeaderValue" -> Value.from(instance.generateCurrentRequestHeaderValue())
                        "generateLastRequestHeaderValue" -> Value.from(instance.generateLastRequestHeaderValue())
                        "cacheFailedRequest" -> {
                            instance.cacheFailedRequest(getValue(a, Value.Int(0L)))
                            Value.Null
                        }
                        "incrementCacheHits" -> Value.from(instance.incrementCacheHits())
                        "getLastRequests" -> Value.from(instance.getLastRequests())
                        "clearTelemetryCache" -> {
                            instance.clearTelemetryCache()
                            Value.Null
                        }
                        "getRegionDiscoveryFields" -> Value.from(instance.getRegionDiscoveryFields())
                        "updateRegionDiscoveryMetadata" -> {
                            instance.updateRegionDiscoveryMetadata(getValue(a, Value.Int(0L)))
                            Value.Null
                        }
                        "setCacheOutcome" -> {
                            instance.setCacheOutcome(getValue(a, Value.Int(0L)))
                            Value.Null
                        }
                        "setNativeBrokerErrorCode" -> {
                            instance.setNativeBrokerErrorCode(getValue(a, Value.Int(0L)))
                            Value.Null
                        }
                        "getNativeBrokerErrorCode" -> Value.from(instance.getNativeBrokerErrorCode())
                        "clearNativeBrokerErrorCode" -> {
                            instance.clearNativeBrokerErrorCode()
                            Value.Null
                        }
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "cacheManager" -> instance.cacheManager.clone()
                        "apiId" -> instance.apiId.clone()
                        "correlationId" -> instance.correlationId.clone()
                        "telemetryCacheKey" -> instance.telemetryCacheKey.clone()
                        "wrapperSKU" -> instance.wrapperSKU.clone()
                        "wrapperVer" -> instance.wrapperVer.clone()
                        "regionUsed" -> instance.regionUsed.clone()
                        "regionSource" -> instance.regionSource.clone()
                        "regionOutcome" -> instance.regionOutcome.clone()
                        "cacheOutcome" -> instance.cacheOutcome.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "cacheManager" -> {
                            instance.cacheManager = v
                        }
                        "apiId" -> {
                            instance.apiId = v
                        }
                        "correlationId" -> {
                            instance.correlationId = v
                        }
                        "telemetryCacheKey" -> {
                            instance.telemetryCacheKey = v
                        }
                        "wrapperSKU" -> {
                            instance.wrapperSKU = v
                        }
                        "wrapperVer" -> {
                            instance.wrapperVer = v
                        }
                        "regionUsed" -> {
                            instance.regionUsed = v
                        }
                        "regionSource" -> {
                            instance.regionSource = v
                        }
                        "regionOutcome" -> {
                            instance.regionOutcome = v
                        }
                        "cacheOutcome" -> {
                            instance.cacheOutcome = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }

        /**
         * * Returns the maximum number of errors that can be flushed to the server in the next network request
         * * @param serverTelemetryEntity
         */
        public fun maxErrorsToSend(serverTelemetryEntity: Value): Value {
            var i: Value = Value.Null
            var maxErrors: Value = Value.Int(0L)
            var dataSize: Value = Value.Int(0L)
            val errorCount: Value = Value.Int(getValue(serverTelemetryEntity, Value.Str("errors")).len().toLong())
            run {
                i = Value.Int(0L)
                var forFirst0: Boolean = true
                while (run {
                    if (!forFirst0) {
                        i = add((i), (Value.Int(1L)))
                    }
                    forFirst0 = false
                    isLessThan(i, errorCount)
                }) {
                    // failedRequests parameter contains pairs of apiId and correlationId, multiply index by 2 to preserve pairs
                    var apiId: Value = run {
                        val orL = Value.from(getValue(getValue(serverTelemetryEntity, Value.Str("failedRequests")), multiply(Value.Int(2L), i)))
                        if (isTrue(orL)) {
                            orL
                        } else {
                            Value.from(Value.Str(""))
                        }
                    }
                    var correlationId: Value = run {
                        val orL1 = Value.from(getValue(getValue(serverTelemetryEntity, Value.Str("failedRequests")), add(multiply(Value.Int(2L), i), Value.Int(1L))))
                        if (isTrue(orL1)) {
                            orL1
                        } else {
                            Value.from(Value.Str(""))
                        }
                    }
                    var errorCode: Value = run {
                        val orL2 = Value.from(getValue(getValue(serverTelemetryEntity, Value.Str("errors")), i))
                        if (isTrue(orL2)) {
                            orL2
                        } else {
                            Value.from(Value.Str(""))
                        }
                    }
                    // Count number of characters that would be added to header, each character is 1 byte. Add 3 at the end to account for separators
                    dataSize = add(dataSize, add(add(add(Value.Int(Value.strFrom(RustAllocString.from("$apiId")).len().toLong()), Value.Int(Value.strFrom(RustAllocString.from("$correlationId")).len().toLong())), Value.Int(errorCode.len().toLong())), Value.Int(3L)))
                    if (isLessThan(dataSize, getValue(CONSTANTS_NS, Value.Str("SERVER_TELEM_MAX_LAST_HEADER_BYTES")))) {
                        // Adding this entry to the header would still keep header size below the limit
                        maxErrors = add(maxErrors, Value.Int(1L))
                    } else {
                        break
                    }
                }
            }
            return maxErrors
        }

        public fun makeExtraSkuString(params: Value): Value = io.github.kotlinmania.msal.common.telemetry.server.servertelemetrymanager.makeExtraSkuString(params)
    }
}

public open class StubServerTelemetryManager(
    public var superRef: Value,
) {
    public open fun clone(): StubServerTelemetryManager = StubServerTelemetryManager(superRef)

    override fun toString(): String = "StubServerTelemetryManager(superRef=$superRef)"

    public open fun constructor(args: List<Value>) {
        run {
            this.superRef = ServerTelemetryManager.new(listOf(Value.from(run {
                val m301 = Value.mapNew()
                setValue(m301, Value.Str("clientId"), Value.from(Value.Str("")))
                setValue(m301, Value.Str("apiId"), Value.from(Value.Int(0L)))
                setValue(m301, Value.Str("correlationId"), Value.from(Value.Str("")))
                setValue(m301, Value.Str("forceRefresh"), Value.from(Value.Bool(false)))
                m301
            }), Value.from(Value.mapNew())))
        }
    }

    public open fun generateCurrentRequestHeaderValue(): Value = Value.Str("")

    public open fun generateLastRequestHeaderValue(): Value = Value.Str("")

    public open fun cacheFailedRequest() {}

    public open fun incrementCacheHits(): Value = Value.Int(0L)

    public open fun clearTelemetryCache() {}

    public open fun getRegionDiscoveryFields(): Value = Value.Str("")

    public open fun updateRegionDiscoveryMetadata() {}

    public open fun setCacheOutcome() {}

    public open fun setNativeBrokerErrorCode() {}

    public open fun getNativeBrokerErrorCode(): Value = Value.Null

    public open fun clearNativeBrokerErrorCode() {}

    public companion object {
        public fun newInstance(args: List<Value>): StubServerTelemetryManager {
            val instance = StubServerTelemetryManager(superRef = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = StubServerTelemetryManager.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "generateCurrentRequestHeaderValue" -> Value.from(instance.generateCurrentRequestHeaderValue())
                        "generateLastRequestHeaderValue" -> Value.from(instance.generateLastRequestHeaderValue())
                        "cacheFailedRequest" -> {
                            instance.cacheFailedRequest()
                            Value.Null
                        }
                        "incrementCacheHits" -> Value.from(instance.incrementCacheHits())
                        "clearTelemetryCache" -> {
                            instance.clearTelemetryCache()
                            Value.Null
                        }
                        "getRegionDiscoveryFields" -> Value.from(instance.getRegionDiscoveryFields())
                        "updateRegionDiscoveryMetadata" -> {
                            instance.updateRegionDiscoveryMetadata()
                            Value.Null
                        }
                        "setCacheOutcome" -> {
                            instance.setCacheOutcome()
                            Value.Null
                        }
                        "setNativeBrokerErrorCode" -> {
                            instance.setNativeBrokerErrorCode()
                            Value.Null
                        }
                        "getNativeBrokerErrorCode" -> Value.from(instance.getNativeBrokerErrorCode())
                        "clearNativeBrokerErrorCode" -> {
                            instance.clearNativeBrokerErrorCode()
                            Value.Null
                        }
                        else -> invokeMethodArr(instance.superRef, m, a)
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        else -> getValue(instance.superRef, k)
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        else -> {
                            setValue(instance.superRef, k, v)
                        }
                    }
                }
            val obj = makeTsObject(instance.clone(), inv, get, set)
            setValue(instance.superRef, Value.Str("__self"), obj.clone())
            return obj
        }
    }
}

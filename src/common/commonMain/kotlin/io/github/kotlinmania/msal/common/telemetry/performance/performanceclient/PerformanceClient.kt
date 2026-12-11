// port-lint: source telemetry/performance/PerformanceClient.rs
package io.github.kotlinmania.msal.common.telemetry.performance.performanceclient

import io.github.kotlinmania.msal.common.error.autherror.AuthError
import io.github.kotlinmania.msal.common.error.cacheerror.CacheError
import io.github.kotlinmania.msal.common.error.interactionrequiredautherror.InteractionRequiredAuthError
import io.github.kotlinmania.msal.common.error.servererror.ServerError
import io.github.kotlinmania.msal.common.logger.logger.getAndFlushLogsFromCache
import io.github.kotlinmania.msal.common.telemetry.performance.performanceevent.EXT_FIELD_PREFIX
import io.github.kotlinmania.msal.common.telemetry.performance.performanceevent.INT_FIELDS
import io.github.kotlinmania.msal.common.telemetry.performance.performanceevent.PERFORMANCE_EVENT_STATUS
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

/**
 * * Starts context by adding payload to the stack
 * * @param event (PerformanceEvent)
 * * @param stack (?PerformanceEventStackedContext[]) stack
 */
public fun startContext(event: Value, stack: Value) {
    if (!isTrue(stack)) {
        return
    }
    appendToArray(stack, run {
        val m2651 = Value.mapNew()
        setValue(m2651, Value.Str("name"), Value.from(getValue(event, Value.Str("name"))))
        m2651
    })
}

/**
 * * Ends context by removing payload from the stack and returning parent or self, if stack is empty, payload
 * *
 * * @param event (PerformanceEvent)
 * * @param stack (?PerformanceEventStackedContext[]) stack
 * * @param error (?unknown) error
 */
public fun endContext(event: Value, stack: Value, error: Value): Value {
    if (!isTrue(Value.Int(stack.len().toLong()))) {
        return Value.Null
    }
    var peek: Value =
        Value.from(closure@{ stack1: Value ->
            return@closure (if (isTrue(Value.Int(stack1.len().toLong()))) {
                getValue(stack1, subtract(Value.Int(stack1.len().toLong()), Value.Int(1L)))
            } else {
                Value.Null
            })
        })
    val abbrEventName: Value = getValue(event, Value.Str("name"))
    val top: Value = peek(stack)
    if (!isEqual(getValue(top, Value.Str("name")), abbrEventName)) {
        return Value.Null
    }
    val current: Value = pop(stack.clone())
    if (!isTrue(current)) {
        return Value.Null
    }
    var errorCode: Value =
        (if (isTrue(isInstance(error, AuthError))) {
            getValueK(error, "errorCode")
        } else {
            (if (isTrue(isInstance(error, Error))) {
                getValue(error, Value.Str("name"))
            } else {
                Value.Null
            })
        })
    var subErr: Value =
        (if (isTrue(isInstance(error, AuthError))) {
            getValueK(error, "subError")
        } else {
            Value.Null
        })
    if (isTrue(errorCode) && !isEqual(getValue(current, Value.Str("childErr")), errorCode)) {
        setValue(current, Value.Str("err"), errorCode)
        if (isTrue(subErr)) {
            setValue(current, Value.Str("subErr"), subErr)
        }
    }
    remove(current, Value.Str("name"))
    remove(current, Value.Str("childErr"))
    var context: Value = run {
        val m266 = Value.mapNew()
        mergeObject(m266, (current))
        setValue(m266, Value.Str("dur"), Value.from(getValue(event, Value.Str("durationMs"))))
        m266
    }
    if (!isTrue(getValue(event, Value.Str("success")))) {
        setValue(context, Value.Str("fail"), Value.Int(1L))
    }
    val parent: Value = peek(stack)
    if (!isTrue(parent)) {
        return run {
            val m267 = Value.mapNew()
            setValue(m267, Value.from(abbrEventName), Value.from(context.clone()))
            m267
        }
    }
    if (isTrue(errorCode)) {
        setValue(parent, Value.Str("childErr"), errorCode)
    }
    var childName: Value = Value.Null
    if (!isTrue(getValue(parent, abbrEventName))) {
        childName = abbrEventName.clone()
    } else {
        val siblings: Value = Value.Int(objectKeys(parent).filter({ key: Value -> Value.Bool(startsWith(key, abbrEventName)) }).len().toLong())
        childName = Value.strFrom(RustAllocString.from("${abbrEventName}_${add(siblings, Value.Int(1L))}"))
    }
    addElementToObject(parent, childName, context.clone())
    return parent
}

/**
 * * Adds error name and stack trace to the telemetry event
 * * @param error (Error)
 * * @param logger (Logger)
 * * @param event (PerformanceEvent)
 * * @param stackMaxSize (number) max error stack size to capture
 */
public fun addError(error: Value, logger: Value, event: Value, stackMaxSize: Value) {
    var stackMaxSize1 = stackMaxSize
    if (isNull(stackMaxSize1)) {
        stackMaxSize1 = Value.from(Value.Int(5L))
    }
    if (!isTrue((isInstance(error, Error)))) {
        logger.trace(Value.Str("PerformanceClient.addErrorStack: Input error is not instance of Error"), getValue(event, Value.Str("correlationId")))
        return
    } else if (isTrue(isInstance(error, AuthError))) {
        setValue(event, Value.Str("errorCode"), getValueK(error, "errorCode"))
        setValue(event, Value.Str("subErrorCode"), getValueK(error, "subError"))
        if (!isTrue(getValue(event, Value.Str("serverErrorNo"))) && isTrue((isTrue(isInstance(error, ServerError)) || isTrue(isInstance(error, InteractionRequiredAuthError)))) && isTrue(getValue(error, Value.Str("errorNo")))) {
            setValue(event, Value.Str("serverErrorNo"), getValue(error, Value.Str("errorNo")))
        }
        return
    } else if (isTrue(isInstance(error, CacheError))) {
        setValue(event, Value.Str("errorCode"), getValueK(error, "errorCode"))
        return
    } else if (isTrue(Value.Int(getValue(event, Value.Str("errorStack")).len().toLong()))) {
        logger.trace(Value.Str("PerformanceClient.addErrorStack: Stack already exist"), getValue(event, Value.Str("correlationId")))
        return
    } else if (!isTrue(Value.Int(getValue(error, Value.Str("stack")).len().toLong()))) {
        logger.trace(Value.Str("PerformanceClient.addErrorStack: Input stack is empty"), getValue(event, Value.Str("correlationId")))
        return
    }
    if (isTrue(getValue(error, Value.Str("stack")))) {
        setValue(event, Value.Str("errorStack"), compactStack(getValue(error, Value.Str("stack")), stackMaxSize1))
    }
    setValue(event, Value.Str("errorName"), getValue(error, Value.Str("name")))
}

/**
 * * Compacts error stack into array by fetching N first entries
 * * @param stack (string) error stack
 * * @param stackMaxSize (number) max error stack size to capture
 * * @returns (string[])
 */
public fun compactStack(stack: Value, stackMaxSize: Value): Value {
    if (isLessThan(stackMaxSize, Value.Int(0L))) {
        return Value.arrayNew()
    }
    var stackArr: Value = run {
        val orL = Value.from(split(stack, Value.Str("\n")))
        if (isTrue(orL)) {
            orL
        } else {
            Value.from(Value.arrayNew())
        }
    }
    val res: Value = Value.arrayNew()
    // Check for a handful of known, common runtime errors and log them (with redaction where applicable).
    var firstLine: Value =
        ((stackArr
            .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null)
    if (isTrue((startsWith(firstLine, Value.Str("TypeError: Cannot read property")))) || isTrue((startsWith(firstLine, Value.Str("TypeError: Cannot read properties of")))) || isTrue((startsWith(firstLine, Value.Str("TypeError: Cannot set property")))) || isTrue((startsWith(firstLine, Value.Str("TypeError: Cannot set properties of")))) || isTrue((endsWith(firstLine, Value.Str("is not a function"))))) {
        // These types of errors are not at risk of leaking PII. They will indicate unavailable APIs
        res.push(compactStackLine(firstLine))
    } else if (isTrue((startsWith(firstLine, Value.Str("SyntaxError")))) || isTrue((startsWith(firstLine, Value.Str("TypeError"))))) {
        // Prevent unintentional leaking of arbitrary info by redacting contents between both single and double quotes
        res.push(compactStackLine(replaceStr(firstLine, Value.Str("/['].*[']|[\"].*[\"]/g"), Value.Str("<redacted>"))))
    }
    run {
        var ix: Long = 1L
        var forFirst0: Boolean = true
        while (run {
            if (!forFirst0) {
                ix += 1L
            }
            forFirst0 = false
            (ix.toDouble()) < (Value.Int(stackArr.len().toLong()).asF64() ?: Double.NaN)
        }) {
            if (isGreaterThanOrEqual(Value.Int(res.len().toLong()), stackMaxSize)) {
                break
            }
            val line: Value = getValue(stackArr, Value.Int(ix))
            res.push(compactStackLine(line))
        }
    }
    return Value.from(res)
}

/**
 * * Compacts error stack line by shortening file path
 * * Example: https://localhost/msal-common/src/authority/Authority.js:100:1 -> Authority.js:100:1
 * * @param line (string) stack line
 * * @returns (string)
 */
public fun compactStackLine(line: Value): Value {
    val filePathIx: Value = add(line.lastIndexOf(Value.Str(" ")), Value.Int(1L))
    if (isLessThan(filePathIx, Value.Int(1L))) {
        return line
    }
    val filePath: Value = line.substring(filePathIx)
    var fileNameIx: Value = filePath.lastIndexOf(Value.Str("/"))
    fileNameIx = (if (isLessThan(fileNameIx, Value.Int(0L))) {
        filePath.lastIndexOf(Value.Str("\\"))
    } else {
        fileNameIx.clone()
    })
    if (isGreaterThanOrEqual(fileNameIx, Value.Int(0L))) {
        return invokeMethod(((add(add(add(line.substring(Value.Int(0L), filePathIx), Value.Str("(")), filePath.substring(add(fileNameIx, Value.Int(1L)))), ((if (isEqual(filePath.charAt(subtract(Value.Int(filePath.len().toLong()), Value.Int(1L))), Value.Str(")"))) {
            Value.Str("")
        } else {
            Value.Str(")")
        }))))), "trimStart", listOf())
    }
    return invokeMethod((line), "trimStart", listOf())
}

public fun getAccountType(account: Value): Value {
    val idTokenClaims: Value = getValue(account, Value.Str("idTokenClaims"))
    if (isTrue(getValue(idTokenClaims, Value.Str("tfp"))) || isTrue(getValue(idTokenClaims, Value.Str("acr")))) {
        return Value.Str("B2C")
    }
    if (!isTrue(getValue(idTokenClaims, Value.Str("tid")))) {
        return Value.Null
    } else if (isEqual(getValue(idTokenClaims, Value.Str("tid")), Value.Str("9188040d-6c67-4c5b-b112-36a304b66dad"))) {
        return Value.Str("MSA")
    }
    return Value.Str("AAD")
}

public open class PerformanceClient(
    public var authority: Value,
    public var libraryName: Value,
    public var libraryVersion: Value,
    public var applicationTelemetry: Value,
    public var clientId: Value,
    public var logger: Value,
    public var callbacks: Value,
    public var globalFields: Value,
    public var eventsByCorrelationId: Value,
    public var intFields: Value,
    public var eventStack: Value,
    public var selfRef: Value,
) {
    public open fun clone(): PerformanceClient = PerformanceClient(authority, libraryName, libraryVersion, applicationTelemetry, clientId, logger, callbacks, globalFields, eventsByCorrelationId, intFields, eventStack, selfRef)

    override fun toString(): String = "PerformanceClient(authority=$authority, libraryName=$libraryName, libraryVersion=$libraryVersion, applicationTelemetry=$applicationTelemetry, clientId=$clientId, logger=$logger, callbacks=$callbacks, globalFields=$globalFields, eventsByCorrelationId=$eventsByCorrelationId, intFields=$intFields, eventStack=$eventStack, selfRef=$selfRef)"

    public open fun constructor(args: List<Value>) {
        val clientId: Value = getArg(args, 0, Value.Null)
        val authority: Value = getArg(args, 1, Value.Null)
        val logger: Value = getArg(args, 2, Value.Null)
        val libraryName: Value = getArg(args, 3, Value.Null)
        val libraryVersion: Value = getArg(args, 4, Value.Null)
        val applicationTelemetry: Value = getArg(args, 5, Value.Null)
        val intFields: Value = getArg(args, 6, Value.Null)
        this.authority = authority
        this.libraryName = libraryName
        this.libraryVersion = libraryVersion
        this.globalFields = Value.mapNew()
        this.applicationTelemetry = applicationTelemetry
        this.clientId = clientId
        this.logger = logger
        this.callbacks = Value.from(Value.mapNew())
        this.eventsByCorrelationId = Value.from(Value.mapNew())
        this.eventStack = Value.from(Value.mapNew())
        this.intFields = run {
            val orL = Value.from(intFields)
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(Value.setNew())
            }
        }
        for (item in iterValues((INT_FIELDS))) {
            this.intFields.add(item)
        }
    }

    public open fun generateId(): Value = invokeMethod(this.selfRef, "generateId", listOf())

    /**
     * * Starts measuring performance for a given operation. Returns a function that should be used to end the measurement.
     * *
     * * @param (PerformanceEvents) measureName
     * * @param (?string) [correlationId]
     * * @returns (InProgressPerformanceEvent)
     */
    public open fun startMeasurement(measureName: Value, correlationId: Value): Value {
        // Generate a Note correlation if the request does not provide one
        var eventCorrelationId: Value = run {
            val orL = Value.from(correlationId)
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(this.generateId())
            }
        }
        var inProgressEvent: Value = run {
            val m268 = Value.mapNew()
            setValue(m268, Value.Str("eventId"), Value.from(this.generateId()))
            setValue(m268, Value.Str("status"), Value.from(getValue(PERFORMANCE_EVENT_STATUS, Value.Str("InProgress"))))
            setValue(m268, Value.Str("authority"), Value.from(this.authority))
            setValue(m268, Value.Str("libraryName"), Value.from(this.libraryName))
            setValue(m268, Value.Str("libraryVersion"), Value.from(this.libraryVersion))
            setValue(m268, Value.Str("clientId"), Value.from(this.clientId))
            setValue(m268, Value.Str("name"), Value.from(measureName.clone()))
            setValue(m268, Value.Str("startTimeMs"), Value.from(Value.Int(dateNowMs())))
            setValue(m268, Value.Str("correlationId"), Value.from(eventCorrelationId.clone()))
            setValue(m268, Value.Str("appName"), Value.from(getValue(this.applicationTelemetry, Value.Str("appName"))))
            setValue(m268, Value.Str("appVersion"), Value.from(getValue(this.applicationTelemetry, Value.Str("appVersion"))))
            m268
        }
        // Store in progress events so they can be discarded if not ended properly
        this.cacheEventByCorrelationId(inProgressEvent.clone())
        startContext(inProgressEvent, this.eventStack.get(eventCorrelationId))
        return run {
            val m269 = Value.mapNew()
            setValue(m269, Value.Str("end"), Value.from(closure1@{ event: Value, error: Value, account: Value ->
                return@closure1 this.endMeasurement(run {
                    val m270 = Value.mapNew()
                    mergeObject(m270, (inProgressEvent))
                    mergeObject(m270, (event))
                    m270
                }, error, account)
            }))
            setValue(m269, Value.Str("discard"), Value.from(closure2@{
                return@closure2 this.discardMeasurements(getValue(inProgressEvent, Value.Str("correlationId")))
            }))
            setValue(m269, Value.Str("add"), Value.from(closure3@{ fields: Value ->
                return@closure3 this.addFields(fields, getValue(inProgressEvent, Value.Str("correlationId")))
            }))
            setValue(m269, Value.Str("increment"), Value.from(closure4@{ fields: Value ->
                return@closure4 this.incrementFields(fields, getValue(inProgressEvent, Value.Str("correlationId")))
            }))
            setValue(m269, Value.Str("event"), Value.from(inProgressEvent.clone()))
            m269
        }
    }

    /**
     * * Stops measuring the performance for an operation. Should only be called directly by PerformanceClient classes,
     * * as consumers should instead use the function returned by startMeasurement.
     * * Adds a new field named as "[event name]DurationMs" for sub-measurements, completes and emits an event
     * * otherwise.
     * *
     * * @param (PerformanceEvent) event
     * * @param (unknown) error
     * * @param (AccountInfo?) account
     * * @returns ((PerformanceEvent | null))
     */
    public open fun endMeasurement(event: Value, error: Value, account: Value): Value {
        val rootEvent: Value = this.eventsByCorrelationId.get(getValue(event, Value.Str("correlationId")))
        if (!isTrue(rootEvent)) {
            this.logger.trace(Value.strFrom(RustAllocString.from("PerformanceClient: Measurement not found for '" + (getValue(event, Value.Str("eventId"))) + "'")), getValue(event, Value.Str("correlationId")))
            return Value.Null
        }
        val isRoot: Value = Value.from(isEqual(getValue(event, Value.Str("eventId")), getValue(rootEvent, Value.Str("eventId"))))
        setValue(event, Value.Str("durationMs"), mathRound(run {
            val orL = Value.from(getValue(event, Value.Str("durationMs")))
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(this.getDurationMs(getValue(event, Value.Str("startTimeMs"))))
            }
        }))
        val context: Value = jsonStringify(endContext(event, this.eventStack.get(getValue(rootEvent, Value.Str("correlationId"))), error))
        if (isTrue(isRoot)) {
            this.discardMeasurements(getValue(rootEvent, Value.Str("correlationId")))
        } else {
            getValue(rootEvent, Value.Str("incompleteSubMeasurements")).delete(getValue(event, Value.Str("eventId")))
        }
        if (isTrue(error)) {
            addError(error, this.logger, rootEvent, Value.Null)
        }
        // Add sub-measurement attribute to root event's ext field.
        if (!isTrue(isRoot)) {
            setValue(rootEvent, Value.Str("ext"), run {
                val m272 = Value.mapNew()
                mergeObject(m272, (getValue(rootEvent, Value.Str("ext"))))
                mergeObject(m272, (getValue(event, Value.Str("ext"))))
                m272
            })
            addElementToObject(getValue(rootEvent, Value.Str("ext")), add(getValue(event, Value.Str("name")), Value.Str("DurationMs")), mathFloor(getValue(event, Value.Str("durationMs"))))
            return run {
                val m273 = Value.mapNew()
                mergeObject(m273, (rootEvent))
                m273
            }
        }
        if (isTrue(isRoot) && !isTrue(error) && isTrue((isTrue(getValue(rootEvent, Value.Str("errorCode"))) || isTrue(getValue(rootEvent, Value.Str("subErrorCode")))))) {
            this.logger.trace(Value.strFrom(RustAllocString.from("PerformanceClient: Remove error and sub-error codes for root event '" + (getValue(event, Value.Str("name"))) + "' as intermediate error was successfully handled")), getValue(event, Value.Str("correlationId")))
            setValue(rootEvent, Value.Str("errorCode"), Value.Null)
            setValue(rootEvent, Value.Str("subErrorCode"), Value.Null)
        }
        var finalEvent: Value = run {
            val m274 = Value.mapNew()
            mergeObject(m274, (rootEvent))
            mergeObject(m274, (event))
            m274
        }
        var incompleteSubsCount: Value = Value.Int(0L)
        // Incomplete sub-measurements are discarded. They are likely an instrumentation bug that should be fixed.
        getValue(finalEvent, Value.Str("incompleteSubMeasurements")).forEach({ subMeasurement: Value ->
            this.logger.trace(Value.strFrom(RustAllocString.from("PerformanceClient: Incomplete submeasurement '" + (getValue(subMeasurement, Value.Str("name"))) + "' found for '" + (getValue(event, Value.Str("name"))) + "'")), getValue(finalEvent, Value.Str("correlationId")))
            incompleteSubsCount = add((incompleteSubsCount), (Value.Int(1L)))
        })
        setValue(finalEvent, Value.Str("incompleteSubMeasurements"), Value.Null)
        val logs: Value = getAndFlushLogsFromCache(getValue(event, Value.Str("correlationId")))
        // Format logs: [millis1,hash1;millis2,hash2;...]
        val formattedLogs: Value = join(logs.map({ logMessage: Value -> Value.strFrom(RustAllocString.from((getValue(logMessage, Value.Str("milliseconds"))).toString() + "," + (getValue(logMessage, Value.Str("hash"))))) }), Value.Str(";"))
        finalEvent = run {
            val m277 = Value.mapNew()
            mergeObject(m277, (finalEvent))
            setValue(m277, Value.Str("status"), Value.from(getValue(PERFORMANCE_EVENT_STATUS, Value.Str("Completed"))))
            setValue(m277, Value.Str("incompleteSubsCount"), Value.from(incompleteSubsCount.clone()))
            setValue(m277, Value.Str("context"), Value.from(context.clone()))
            setValue(m277, Value.Str("logs"), Value.from(formattedLogs.clone()))
            mergeObject(m277, (this.globalFields))
            m277
        }
        if (isTrue(account)) {
            setValue(finalEvent, Value.Str("accountType"), getAccountType(account))
            setValue(finalEvent, Value.Str("dataBoundary"), getValue(account, Value.Str("dataBoundary")))
        }
        this.truncateIntegralFields(finalEvent.clone())
        this.emitEvents(Value.arrayFrom(listOf(Value.from(finalEvent))), getValue(event, Value.Str("correlationId")))
        return finalEvent
    }

    /**
     * * Saves extra information to be emitted when the measurements are flushed
     * * @param fields
     * * @param correlationId
     */
    public open fun addFields(fields: Value, correlationId: Value) {
        val event: Value = this.eventsByCorrelationId.get(correlationId)
        if (isTrue(event)) {
            val staticFields: Value = Value.mapNew()
            val dynamicFields: Value = Value.mapNew()
            for (key in iterKeys((fields))) {
                if (isTrue((startsWith(key, EXT_FIELD_PREFIX)))) {
                    val dynamicKey: Value = slice(key, Value.Int(EXT_FIELD_PREFIX.len().toLong()), Value.Null)
                    val value: Value = getValue(fields, key)
                    if (
                        when (value) {
                            is Value.Str -> true
                            else -> false
                        } ||
                        when (value) {
                            is Value.Int -> true
                            is Value.Float -> true
                            else -> false
                        }
                    ) {
                        addElementToObject(dynamicFields, dynamicKey, value.clone())
                    }
                } else {
                    addElementToObject(staticFields, key, getValue(fields, key))
                }
            }
            var updatedEvent: Value = run {
                val m278 = Value.mapNew()
                mergeObject(m278, (event))
                mergeObject(m278, (staticFields))
                m278
            }
            if (isTrue(Value.Int(objectKeys(dynamicFields).len().toLong()))) {
                setValue(updatedEvent, Value.Str("ext"), run {
                    val m279 = Value.mapNew()
                    mergeObject(m279, (getValue(updatedEvent, Value.Str("ext"))))
                    mergeObject(m279, (dynamicFields))
                    m279
                })
            }
            this.eventsByCorrelationId.set(correlationId, updatedEvent)
        } else {
            this.logger.trace(Value.Str("PerformanceClient: Event not found for"), correlationId)
        }
    }

    /**
     * * Saves fields to be emitted on every event measured by this client.
     * * Unlike addFields, these are not scoped to a single correlationId and persist for the
     * * scope of the client (e.g. previousLibraryVersion for upgrade/downgrade telemetry).
     * * @param fields
     */
    public open fun addGlobalFields(fields: Value) {
        this.globalFields = run {
            val m280 = Value.mapNew()
            mergeObject(m280, (this.globalFields))
            mergeObject(m280, (fields))
            m280
        }
    }

    /**
     * * Increment counters to be emitted when the measurements are flushed
     * * @param fields (string[])
     * * @param correlationId (string) correlation identifier
     */
    public open fun incrementFields(fields: Value, correlationId: Value) {
        val event: Value = this.eventsByCorrelationId.get(correlationId)
        if (isTrue(event)) {
            for (counter in iterKeys((fields))) {
                if (isTrue((startsWith(counter, EXT_FIELD_PREFIX)))) {
                    setValue(event, Value.Str("ext"), run {
                        val orL = Value.from(getValue(event, Value.Str("ext")))
                        if (isTrue(orL)) {
                            orL
                        } else {
                            Value.from(Value.mapNew())
                        }
                    })
                    // Route to ext sub-object
                    val dynamicKey: Value = slice(counter, Value.Int(EXT_FIELD_PREFIX.len().toLong()), Value.Null)
                    val currentValue: Value = getValue(getValue(event, Value.Str("ext")), dynamicKey)
                    if ((currentValue == Value.Null)) {
                        addElementToObject(getValue(event, Value.Str("ext")), dynamicKey, Value.Int(0L))
                    } else if (isTrue(isNaN(toJsNumber(currentValue)))) {
                        return
                    }
                    run {
                        val beTmp =
                            add((run {
                                val orL1 = Value.from(toJsNumber(getValue(getValue(event, Value.Str("ext")), dynamicKey)))
                                if (isTrue(orL1)) {
                                    orL1
                                } else {
                                    Value.from(Value.Int(0L))
                                }
                            }), (coalesce(getValue(fields, counter), Value.Int(0L))))
                        addElementToObject(getValue(event, Value.Str("ext")), dynamicKey, beTmp)
                    }
                } else {
                    // eslint-disable custom-msal/no-dynamic-telemetry-fields -- internal dispatching of static fields by name
                    if (!isTrue(event.hasOwnProperty(counter))) {
                        addElementToObject(event, counter, Value.Int(0L))
                    } else if (isTrue(isNaN(toJsNumber(getValue(event, counter))))) {
                        return
                    }
                    setValue(event, counter, add(getValue(event, counter), (getValue(fields, counter))))
                }
            }
        } else {
            this.logger.trace(Value.Str("PerformanceClient: Event not found for"), correlationId)
        }
    }

    /**
     * * Upserts event into event cache.
     * * First key is the correlation id, second key is the event id.
     * * Allows for events to be grouped by correlation id,
     * * and to easily allow for properties on them to be updated.
     * *
     * * @private
     * * @param (PerformanceEvent) event
     */
    public open fun cacheEventByCorrelationId(event: Value) {
        val rootEvent: Value = this.eventsByCorrelationId.get(getValue(event, Value.Str("correlationId")))
        if (isTrue(rootEvent)) {
            setValue(rootEvent, Value.Str("incompleteSubMeasurements"), run {
                val orL = Value.from(getValue(rootEvent, Value.Str("incompleteSubMeasurements")))
                if (isTrue(orL)) {
                    orL
                } else {
                    Value.from(Value.mapNew())
                }
            })
            getValue(rootEvent, Value.Str("incompleteSubMeasurements")).set(getValue(event, Value.Str("eventId")), run {
                val m281 = Value.mapNew()
                setValue(m281, Value.Str("name"), Value.from(getValue(event, Value.Str("name"))))
                setValue(m281, Value.Str("startTimeMs"), Value.from(getValue(event, Value.Str("startTimeMs"))))
                m281
            })
        } else {
            this.eventsByCorrelationId.set(getValue(event, Value.Str("correlationId")), run {
                val m284 = Value.mapNew()
                mergeObject(m284, (event))
                m284
            })
            this.eventStack.set(getValue(event, Value.Str("correlationId")), Value.arrayNew())
        }
    }

    /**
     * * Removes measurements and aux data for a given correlation id.
     * *
     * * @param (string) correlationId
     */
    public open fun discardMeasurements(correlationId: Value) {
        this.eventsByCorrelationId.delete(correlationId)
        this.eventStack.delete(correlationId)
    }

    /**
     * * Registers a callback function to receive performance events.
     * *
     * * @param (PerformanceCallbackFunction) callback
     * * @returns (string)
     */
    public open fun addPerformanceCallback(callback: Value): Value {
        for (item in iterValues((this.callbacks))) {
            val id: Value = getValue(item, Value.Int(0L))
            val cb: Value = getValue(item, Value.Int(1L))
            if (isEqual(Value.strFrom(RustAllocString.from("$cb")), Value.strFrom(RustAllocString.from("$callback")))) {
                this.logger.warning(Value.strFrom(RustAllocString.from("PerformanceClient: Performance callback is already registered with id: $id")), Value.Str(""))
                return id
            }
        }
        val callbackId: Value = this.generateId()
        this.callbacks.set(callbackId, callback)
        this.logger.verbose(Value.strFrom(RustAllocString.from("PerformanceClient: Performance callback registered with id: '$callbackId'")), Value.Str(""))
        return callbackId
    }

    /**
     * * Removes a callback registered with addPerformanceCallback.
     * *
     * * @param (string) callbackId
     * * @returns (boolean)
     */
    public open fun removePerformanceCallback(callbackId: Value): Value {
        val result: Value = this.callbacks.delete(callbackId)
        if (result.asBool() == true) {
            this.logger.verbose(Value.strFrom(RustAllocString.from("PerformanceClient: Performance callback '$callbackId' removed.")), Value.Str(""))
        } else {
            this.logger.verbose(Value.strFrom(RustAllocString.from("PerformanceClient: Performance callback '$callbackId' not removed.")), Value.Str(""))
        }
        return result
    }

    /**
     * * Emits events to all registered callbacks.
     * *
     * * @param (PerformanceEvent[]) events
     * * @param (?string) [correlationId]
     */
    public open fun emitEvents(events: Value, correlationId: Value) {
        this.logger.verbose(Value.Str("PerformanceClient: Emitting performance events"), correlationId)
        this.callbacks.forEach({ callback: Value, callbackId: Value ->
            this.logger.trace(Value.strFrom(RustAllocString.from("PerformanceClient: Emitting event to callback '$callbackId'")), correlationId)
            invokeMethod((callback), "apply", listOf(Value.from(Value.Null), Value.from(Value.arrayFrom(listOf(Value.from(events))))))
        })
    }

    /**
     * * Enforce truncation of integral fields in performance event.
     * * @param (PerformanceEvent) event performance event to update.
     */
    public open fun truncateIntegralFields(event: Value) {
        this.intFields.forEach({ key: Value ->
            // eslint-disable custom-msal/no-dynamic-telemetry-fields -- internal truncation of known integer fields
            if (
                isTrue(inOp(key, event)) &&
                    when (getValue(event, key)) {
                        is Value.Int -> true
                        is Value.Float -> true
                        else -> false
                    }
            ) {
                run {
                    val beTmp = mathFloor(getValue(event, key))
                    addElementToObject(event, key, beTmp)
                }
            }
        })
    }

    /**
     * * Returns event duration in milliseconds
     * * @param startTimeMs (number)
     * * @returns (number)
     */
    public open fun getDurationMs(startTimeMs: Value): Value {
        val durationMs: Value = subtract(Value.Int(dateNowMs()), startTimeMs)
        return (if (isLessThan(durationMs, Value.Int(0L))) {
            durationMs.clone()
        } else {
            Value.Int(0L)
        })
    }

    public companion object {
        public fun newInstance(args: List<Value>): PerformanceClient {
            val instance = PerformanceClient(authority = Value.Null, libraryName = Value.Null, libraryVersion = Value.Null, applicationTelemetry = Value.Null, clientId = Value.Null, logger = Value.Null, callbacks = Value.Null, globalFields = Value.Null, eventsByCorrelationId = Value.Null, intFields = Value.Null, eventStack = Value.Null, selfRef = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = PerformanceClient.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "generateId" -> Value.from(instance.generateId())
                        "startMeasurement" -> Value.from(instance.startMeasurement(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "endMeasurement" -> Value.from(instance.endMeasurement(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L))))
                        "addFields" -> {
                            instance.addFields(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)))
                            Value.Null
                        }
                        "addGlobalFields" -> {
                            instance.addGlobalFields(getValue(a, Value.Int(0L)))
                            Value.Null
                        }
                        "incrementFields" -> {
                            instance.incrementFields(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)))
                            Value.Null
                        }
                        "cacheEventByCorrelationId" -> {
                            instance.cacheEventByCorrelationId(getValue(a, Value.Int(0L)))
                            Value.Null
                        }
                        "discardMeasurements" -> {
                            instance.discardMeasurements(getValue(a, Value.Int(0L)))
                            Value.Null
                        }
                        "addPerformanceCallback" -> Value.from(instance.addPerformanceCallback(getValue(a, Value.Int(0L))))
                        "removePerformanceCallback" -> Value.from(instance.removePerformanceCallback(getValue(a, Value.Int(0L))))
                        "emitEvents" -> {
                            instance.emitEvents(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)))
                            Value.Null
                        }
                        "truncateIntegralFields" -> {
                            instance.truncateIntegralFields(getValue(a, Value.Int(0L)))
                            Value.Null
                        }
                        "getDurationMs" -> Value.from(instance.getDurationMs(getValue(a, Value.Int(0L))))
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "authority" -> instance.authority.clone()
                        "libraryName" -> instance.libraryName.clone()
                        "libraryVersion" -> instance.libraryVersion.clone()
                        "applicationTelemetry" -> instance.applicationTelemetry.clone()
                        "clientId" -> instance.clientId.clone()
                        "logger" -> instance.logger.clone()
                        "callbacks" -> instance.callbacks.clone()
                        "globalFields" -> instance.globalFields.clone()
                        "eventsByCorrelationId" -> instance.eventsByCorrelationId.clone()
                        "intFields" -> instance.intFields.clone()
                        "eventStack" -> instance.eventStack.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "authority" -> {
                            instance.authority = v
                        }
                        "libraryName" -> {
                            instance.libraryName = v
                        }
                        "libraryVersion" -> {
                            instance.libraryVersion = v
                        }
                        "applicationTelemetry" -> {
                            instance.applicationTelemetry = v
                        }
                        "clientId" -> {
                            instance.clientId = v
                        }
                        "logger" -> {
                            instance.logger = v
                        }
                        "callbacks" -> {
                            instance.callbacks = v
                        }
                        "globalFields" -> {
                            instance.globalFields = v
                        }
                        "eventsByCorrelationId" -> {
                            instance.eventsByCorrelationId = v
                        }
                        "intFields" -> {
                            instance.intFields = v
                        }
                        "eventStack" -> {
                            instance.eventStack = v
                        }
                        "__self" -> {
                            instance.selfRef = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }
    }
}

// port-lint: source logger/Logger.rs
package io.github.kotlinmania.msal.common.logger.logger

import io.github.kotlinmania.rustlang.alloc.alloc.Global
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.alloc.vec.Vec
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

/**
 * * Options for logger messages.
 */
public typealias LoggerMessageOptions = Value

public val LOG_LEVEL: Value =
    run {
        val m = Value.mapNew()
        setValue(m, Value.Str("Error"), Value.Int(0L))
        setValue(m, Value.Str("0"), Value.Str("Error"))
        setValue(m, Value.Str("Warning"), Value.Int(1L))
        setValue(m, Value.Str("1"), Value.Str("Warning"))
        setValue(m, Value.Str("Info"), Value.Int(2L))
        setValue(m, Value.Str("2"), Value.Str("Info"))
        setValue(m, Value.Str("Verbose"), Value.Int(3L))
        setValue(m, Value.Str("3"), Value.Str("Verbose"))
        setValue(m, Value.Str("Trace"), Value.Int(4L))
        setValue(m, Value.Str("4"), Value.Str("Trace"))
        m
    }

/**
 * * Callback to send the messages to.
 */
public open class ILoggerCallback(
    public var tsData: Value,
) {
    public open fun clone(): ILoggerCallback = ILoggerCallback(tsData)

    override fun toString(): String = "ILoggerCallback(tsData=$tsData)"

    public companion object
}

/**
 * * Represents a single logged message with metadata
 */
public open class LoggedMessage(
    public var hash: RustAllocString,
    public var level: Value,
    public var containsPii: Boolean,
    public var milliseconds: Double,
) {
    public open fun clone(): LoggedMessage = LoggedMessage(hash, level, containsPii, milliseconds)

    override fun toString(): String = "LoggedMessage(hash=$hash, level=$level, containsPii=$containsPii, milliseconds=$milliseconds)"

    public companion object
}

/**
 * * LRU cache node for correlation ID management
 */
public open class CorrelationLogData internal constructor(
    logsCtorArg: Vec<LoggedMessage, Global>,
    public var firstEventTime: Double,
    public var tsData: Value,
) {
    public var logs: Vec<LoggedMessage, Global> = logsCtorArg
        internal set

    public open fun clone(): CorrelationLogData = CorrelationLogData(logs, firstEventTime, tsData)

    override fun toString(): String = "CorrelationLogData(logs=$logs, firstEventTime=$firstEventTime, tsData=$tsData)"

    public companion object {
        public operator fun invoke(
            logs: Vec<LoggedMessage, Global>,
            firstEventTime: Double,
            tsData: Value,
        ): CorrelationLogData = CorrelationLogData(
            logsCtorArg = logs,
            firstEventTime = firstEventTime,
            tsData = tsData,
        )
    }
}

// Shared cache state for better minification - using Map's insertion order for LRU
public val CACHE_CAPACITY: Value = Value.Int(50L)

public val MAX_LOGS_PER_CORRELATION: Value = Value.Int(500L)

public val CORRELATION_CACHE: Value = Value.mapNew()

/**
 * * Mark correlation ID as recently used by moving it to end of Map
 * * @param correlationId
 * * @param (CorrelationLogData) data
 */
public fun markAsRecentlyUsed(correlationId: Value, data: Value) {
    CORRELATION_CACHE.delete(correlationId)
    CORRELATION_CACHE.set(correlationId, data)
}

/**
 * * Add log message to cache for specific correlation ID
 * * @param correlationId
 * * @param (LoggedMessage) loggedMessage
 */
public fun addLogToCache(correlationId: Value, loggedMessage: Value) {
    val currentTime: Value = Value.Int(dateNowMs())
    var data: Value = CORRELATION_CACHE.get(correlationId)
    if (isTrue(data)) {
        // Mark as recently used
        markAsRecentlyUsed(correlationId, data)
    } else {
        // Create new entry
        data = run {
            val m156 = Value.mapNew()
            setValue(m156, Value.Str("logs"), Value.from(Value.arrayNew()))
            setValue(m156, Value.Str("firstEventTime"), Value.from(currentTime.clone()))
            m156
        }
        CORRELATION_CACHE.set(correlationId, data)
        // Remove LRU (first entry) if capacity exceeded
        if (isGreaterThan(getValue(CORRELATION_CACHE, Value.Str("size")), CACHE_CAPACITY)) {
            val firstKey: Value = getValue(CORRELATION_CACHE.keys().next(), Value.Str("value"))
            if ((firstKey != Value.Null)) {
                CORRELATION_CACHE.delete(firstKey)
            }
        }
    }
    // Add log to the data, maintaining max logs per correlation
    appendToArray(getValue(data, Value.Str("logs")), run {
        val m1591 = Value.mapNew()
        mergeObject(m1591, (loggedMessage))
        setValue(m1591, Value.Str("milliseconds"), Value.from(subtract(currentTime, getValue(data, Value.Str("firstEventTime")))))
        m1591
    })
    if (isGreaterThan(Value.Int(getValue(data, Value.Str("logs")).len().toLong()), MAX_LOGS_PER_CORRELATION)) {
        shift(getValue(data, Value.Str("logs")).clone())
        // Remove oldest log
    }
}

/**
 * * Get all logs for specific correlation ID
 * * @param correlationId
 */
public fun getLogsFromCache(correlationId: Value): Value {
    val data: Value = CORRELATION_CACHE.get(correlationId)
    if (isTrue(data)) {
        markAsRecentlyUsed(correlationId, data)
        return Value.arrayFrom(listOf(Value.from(getValue(data, Value.Str("logs")))))
    }
    return Value.arrayNew()
}

/**
 * * Get logs for correlation ID and flush them from cache
 * * Attaches logs with empty correlation id to the requested correlation logs
 * * @param correlationId
 */
public fun getAndFlushLogsFromCache(correlationId: Value): Value {
    val res: Value = Value.arrayNew()
    for (id in iterValues((Value.arrayFrom(listOf(Value.from(Value.Str("")), Value.from(correlationId)))))) {
        val data: Value = CORRELATION_CACHE.get(id)
        appendToArray(res, (coalesce(getValue(data, Value.Str("logs")), Value.arrayNew())))
        CORRELATION_CACHE.delete(id)
        // Remove the correlation ID completely from cache
    }
    return res
}

/**
 * * Get all correlation IDs that have logs
 */
public fun getCachedCorrelationIds(): Value = arrayFromIter(CORRELATION_CACHE.keys())

/**
 * * Extracts the leading minification hash from a log message, if present.
 * *
 * * Minified messages are produced by the logger-minify rollup plugin and are
 * * either a bare 6-character alphanumeric hash, or that hash followed by a space
 * * and runtime variables appended for local (console) logging, e.g.
 * * "abc123 user-1 popup". Only the leading hash is returned so that telemetry
 * * never captures the appended variables. Returns null when the message is not
 * * a minified message.
 */
public fun getMessageHash(strVal: Value): Value {
    if (isLessThan(Value.Int(strVal.len().toLong()), Value.Int(6L))) {
        return Value.Null
    }
    //
    // If the message is longer than the hash, the hash must be delimited by a
    // space (the separator the plugin inserts before appended variables).
    //
    if (isGreaterThan(Value.Int(strVal.len().toLong()), Value.Int(6L)) && !isEqual(getValue(strVal, Value.Int(6L)), Value.Str(" "))) {
        return Value.Null
    }
    run {
        var i: Long = 0L
        var forFirst0: Boolean = true
        while (run {
            if (!forFirst0) {
                i += 1L
            }
            forFirst0 = false
            (i.toDouble()) < (Value.Int(6L).asF64() ?: Double.NaN)
        }) {
            val char: Value = getValue(strVal, Value.Int(i))
            var isAlphaNumeric: Value = run {
                val orL = Value.from(isTrue((isGreaterThanOrEqual(char, Value.Str("a")) && isLessThanOrEqual(char, Value.Str("z")))) || isTrue((isGreaterThanOrEqual(char, Value.Str("A")) && isLessThanOrEqual(char, Value.Str("Z")))))
                if (isTrue(orL)) {
                    orL
                } else {
                    Value.from((isGreaterThanOrEqual(char, Value.Str("0")) && isLessThanOrEqual(char, Value.Str("9"))))
                }
            }
            if (!isTrue(isAlphaNumeric)) {
                return Value.Null
            }
        }
    }
    return strVal.substring(Value.Int(0L), Value.Int(6L))
}

public open class Logger(
    public var level: Value,
    public var piiLoggingEnabled: Value,
    public var localCallback: Value,
    public var packageName: Value,
    public var packageVersion: Value,
) {
    override fun toString(): String = "Logger(level=$level, piiLoggingEnabled=$piiLoggingEnabled, localCallback=$localCallback, packageName=$packageName, packageVersion=$packageVersion)"

    public open fun constructor(args: List<Value>) {
        val loggerOptions: Value = getArg(args, 0, Value.Null)
        val packageName: Value = getArg(args, 1, Value.Null)
        val packageVersion: Value = getArg(args, 2, Value.Null)
        var defaultLoggerCallback: Value =
            Value.from(closure@{
                return@closure
            })
        var setLoggerOptions: Value = run {
            val orL = Value.from(loggerOptions)
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(Logger.createDefaultLoggerOptions())
            }
        }
        this.localCallback = run {
            val orL1 = Value.from(getValue(setLoggerOptions, Value.Str("loggerCallback")))
            if (isTrue(orL1)) {
                orL1
            } else {
                Value.from(defaultLoggerCallback)
            }
        }
        this.piiLoggingEnabled = run {
            val orL2 = Value.from(getValue(setLoggerOptions, Value.Str("piiLoggingEnabled")))
            if (isTrue(orL2)) {
                orL2
            } else {
                Value.from(Value.Bool(false))
            }
        }
        this.level = (if (
            when (getValue(setLoggerOptions, Value.Str("logLevel"))) {
                is Value.Int -> true
                is Value.Float -> true
                else -> false
            }
        ) {
            getValue(setLoggerOptions, Value.Str("logLevel"))
        } else {
            getValue(LOG_LEVEL, Value.Str("Info"))
        })
        this.packageName = run {
            val orL3 = Value.from(packageName)
            if (isTrue(orL3)) {
                orL3
            } else {
                Value.from(Value.Str(""))
            }
        }
        this.packageVersion = run {
            val orL4 = Value.from(packageVersion)
            if (isTrue(orL4)) {
                orL4
            } else {
                Value.from(Value.Str(""))
            }
        }
    }

    /**
     * * Create new Logger with existing configurations.
     */
    public open fun clone(packageName: Value, packageVersion: Value): Value =
        Value.from(Logger.new(listOf(Value.from(run {
            val m161 = Value.mapNew()
            setValue(m161, Value.Str("loggerCallback"), Value.from(this.localCallback))
            setValue(m161, Value.Str("piiLoggingEnabled"), Value.from(this.piiLoggingEnabled))
            setValue(m161, Value.Str("logLevel"), Value.from(this.level))
            m161
        }), Value.from(packageName), Value.from(packageVersion))))

    /**
     * * Log message with required options.
     */
    public open fun logMessage(logMessage: Value, options: Value) {
        val correlationId: Value = getValue(options, Value.Str("correlationId"))
        val messageHash: Value = getMessageHash(logMessage)
        if (isTrue(messageHash)) {
            var loggedMessage: Value = run {
                val m162 = Value.mapNew()
                setValue(m162, Value.Str("hash"), Value.from(messageHash.clone()))
                setValue(m162, Value.Str("level"), Value.from(getValue(options, Value.Str("logLevel"))))
                setValue(m162, Value.Str("containsPii"), Value.from(run {
                    val orL = Value.from(getValue(options, Value.Str("containsPii")))
                    if (isTrue(orL)) {
                        orL
                    } else {
                        Value.from(Value.Bool(false))
                    }
                }))
                setValue(m162, Value.Str("milliseconds"), Value.from(Value.Int(0L)))
                m162
            }
            addLogToCache(correlationId, loggedMessage)
        }
        if (isGreaterThan(getValue(options, Value.Str("logLevel")), this.level) || isTrue((!isTrue(this.piiLoggingEnabled) && isTrue(getValue(options, Value.Str("containsPii")))))) {
            return
        }
        val timestamp: Value = Value.dateNew(listOf()).toUTCString()
        // Add correlationId to logs if set, correlationId provided on log messages take precedence
        val logHeader: Value = Value.strFrom(RustAllocString.from("[$timestamp] : [$correlationId]"))
        val log: Value = Value.strFrom(RustAllocString.from((logHeader).toString() + " : " + (this.packageName) + "@" + (this.packageVersion) + " : " + (getValue(LOG_LEVEL, getValue(options, Value.Str("logLevel")))) + " - " + logMessage))
        this.executeCallback(getValue(options, Value.Str("logLevel")), log, run {
            val orL1 = Value.from(getValue(options, Value.Str("containsPii")))
            if (isTrue(orL1)) {
                orL1
            } else {
                Value.from(Value.Bool(false))
            }
        })
    }

    /**
     * * Execute callback with message.
     */
    public open fun executeCallback(level: Value, message: Value, containsPii: Value) {
        if (isTrue(this.localCallback)) {
            this.localCallback(level, message, containsPii)
        }
    }

    /**
     * * Logs error messages.
     */
    public open fun error(message: Value, correlationId: Value) {
        this.logMessage(message, run {
            val m163 = Value.mapNew()
            setValue(m163, Value.Str("logLevel"), Value.from(getValue(LOG_LEVEL, Value.Str("Error"))))
            setValue(m163, Value.Str("containsPii"), Value.from(Value.Bool(false)))
            setValue(m163, Value.Str("correlationId"), Value.from(correlationId.clone()))
            m163
        })
    }

    /**
     * * Logs error messages with PII.
     */
    public open fun errorPii(message: Value, correlationId: Value) {
        this.logMessage(message, run {
            val m166 = Value.mapNew()
            setValue(m166, Value.Str("logLevel"), Value.from(getValue(LOG_LEVEL, Value.Str("Error"))))
            setValue(m166, Value.Str("containsPii"), Value.from(Value.Bool(true)))
            setValue(m166, Value.Str("correlationId"), Value.from(correlationId.clone()))
            m166
        })
    }

    /**
     * * Logs warning messages.
     */
    public open fun warning(message: Value, correlationId: Value) {
        this.logMessage(message, run {
            val m169 = Value.mapNew()
            setValue(m169, Value.Str("logLevel"), Value.from(getValue(LOG_LEVEL, Value.Str("Warning"))))
            setValue(m169, Value.Str("containsPii"), Value.from(Value.Bool(false)))
            setValue(m169, Value.Str("correlationId"), Value.from(correlationId.clone()))
            m169
        })
    }

    /**
     * * Logs warning messages with PII.
     */
    public open fun warningPii(message: Value, correlationId: Value) {
        this.logMessage(message, run {
            val m172 = Value.mapNew()
            setValue(m172, Value.Str("logLevel"), Value.from(getValue(LOG_LEVEL, Value.Str("Warning"))))
            setValue(m172, Value.Str("containsPii"), Value.from(Value.Bool(true)))
            setValue(m172, Value.Str("correlationId"), Value.from(correlationId.clone()))
            m172
        })
    }

    /**
     * * Logs info messages.
     */
    public open fun info(message: Value, correlationId: Value) {
        this.logMessage(message, run {
            val m175 = Value.mapNew()
            setValue(m175, Value.Str("logLevel"), Value.from(getValue(LOG_LEVEL, Value.Str("Info"))))
            setValue(m175, Value.Str("containsPii"), Value.from(Value.Bool(false)))
            setValue(m175, Value.Str("correlationId"), Value.from(correlationId.clone()))
            m175
        })
    }

    /**
     * * Logs info messages with PII.
     */
    public open fun infoPii(message: Value, correlationId: Value) {
        this.logMessage(message, run {
            val m178 = Value.mapNew()
            setValue(m178, Value.Str("logLevel"), Value.from(getValue(LOG_LEVEL, Value.Str("Info"))))
            setValue(m178, Value.Str("containsPii"), Value.from(Value.Bool(true)))
            setValue(m178, Value.Str("correlationId"), Value.from(correlationId.clone()))
            m178
        })
    }

    /**
     * * Logs verbose messages.
     */
    public open fun verbose(message: Value, correlationId: Value) {
        this.logMessage(message, run {
            val m181 = Value.mapNew()
            setValue(m181, Value.Str("logLevel"), Value.from(getValue(LOG_LEVEL, Value.Str("Verbose"))))
            setValue(m181, Value.Str("containsPii"), Value.from(Value.Bool(false)))
            setValue(m181, Value.Str("correlationId"), Value.from(correlationId.clone()))
            m181
        })
    }

    /**
     * * Logs verbose messages with PII.
     */
    public open fun verbosePii(message: Value, correlationId: Value) {
        this.logMessage(message, run {
            val m184 = Value.mapNew()
            setValue(m184, Value.Str("logLevel"), Value.from(getValue(LOG_LEVEL, Value.Str("Verbose"))))
            setValue(m184, Value.Str("containsPii"), Value.from(Value.Bool(true)))
            setValue(m184, Value.Str("correlationId"), Value.from(correlationId.clone()))
            m184
        })
    }

    /**
     * * Logs trace messages.
     */
    public open fun trace(message: Value, correlationId: Value) {
        this.logMessage(message, run {
            val m187 = Value.mapNew()
            setValue(m187, Value.Str("logLevel"), Value.from(getValue(LOG_LEVEL, Value.Str("Trace"))))
            setValue(m187, Value.Str("containsPii"), Value.from(Value.Bool(false)))
            setValue(m187, Value.Str("correlationId"), Value.from(correlationId.clone()))
            m187
        })
    }

    /**
     * * Logs trace messages with PII.
     */
    public open fun tracePii(message: Value, correlationId: Value) {
        this.logMessage(message, run {
            val m190 = Value.mapNew()
            setValue(m190, Value.Str("logLevel"), Value.from(getValue(LOG_LEVEL, Value.Str("Trace"))))
            setValue(m190, Value.Str("containsPii"), Value.from(Value.Bool(true)))
            setValue(m190, Value.Str("correlationId"), Value.from(correlationId.clone()))
            m190
        })
    }

    /**
     * * Returns whether PII Logging is enabled or not.
     */
    public open fun isPiiLoggingEnabled(): Value =
        run {
            val orL = Value.from(this.piiLoggingEnabled)
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(Value.Bool(false))
            }
        }

    public companion object {
        public fun newInstance(args: List<Value>): Logger {
            val instance = Logger(level = getValue(LOG_LEVEL, Value.Str("Info")), piiLoggingEnabled = Value.Null, localCallback = Value.Null, packageName = Value.Null, packageVersion = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = Logger.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "clone" -> Value.from(instance.clone(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "logMessage" -> {
                            instance.logMessage(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)))
                            Value.Null
                        }
                        "executeCallback" -> {
                            instance.executeCallback(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L)))
                            Value.Null
                        }
                        "error" -> {
                            instance.error(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)))
                            Value.Null
                        }
                        "errorPii" -> {
                            instance.errorPii(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)))
                            Value.Null
                        }
                        "warning" -> {
                            instance.warning(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)))
                            Value.Null
                        }
                        "warningPii" -> {
                            instance.warningPii(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)))
                            Value.Null
                        }
                        "info" -> {
                            instance.info(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)))
                            Value.Null
                        }
                        "infoPii" -> {
                            instance.infoPii(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)))
                            Value.Null
                        }
                        "verbose" -> {
                            instance.verbose(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)))
                            Value.Null
                        }
                        "verbosePii" -> {
                            instance.verbosePii(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)))
                            Value.Null
                        }
                        "trace" -> {
                            instance.trace(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)))
                            Value.Null
                        }
                        "tracePii" -> {
                            instance.tracePii(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)))
                            Value.Null
                        }
                        "isPiiLoggingEnabled" -> Value.from(instance.isPiiLoggingEnabled())
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "level" -> instance.level.clone()
                        "piiLoggingEnabled" -> instance.piiLoggingEnabled.clone()
                        "localCallback" -> instance.localCallback.clone()
                        "packageName" -> instance.packageName.clone()
                        "packageVersion" -> instance.packageVersion.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "level" -> {
                            instance.level = v
                        }
                        "piiLoggingEnabled" -> {
                            instance.piiLoggingEnabled = v
                        }
                        "localCallback" -> {
                            instance.localCallback = v
                        }
                        "packageName" -> {
                            instance.packageName = v
                        }
                        "packageVersion" -> {
                            instance.packageVersion = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }

        public fun createDefaultLoggerOptions(): Value =
            run {
                val m160 = Value.mapNew()
                setValue(m160, Value.Str("loggerCallback"), Value.from({}))
                setValue(m160, Value.Str("piiLoggingEnabled"), Value.from(Value.Bool(false)))
                setValue(m160, Value.Str("logLevel"), Value.from(getValue(LOG_LEVEL, Value.Str("Info"))))
                m160
            }
    }
}

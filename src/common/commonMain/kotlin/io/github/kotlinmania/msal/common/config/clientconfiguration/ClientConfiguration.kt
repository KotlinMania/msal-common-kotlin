// port-lint: source config/ClientConfiguration.rs
package io.github.kotlinmania.msal.common.config.clientconfiguration

import io.github.kotlinmania.msal.common.authority.authorityoptions.AZURE_CLOUD_INSTANCE
import io.github.kotlinmania.msal.common.authority.protocolmode.PROTOCOL_MODE
import io.github.kotlinmania.msal.common.cache.cachemanager.DefaultStorageClass
import io.github.kotlinmania.msal.common.crypto.icrypto.DEFAULT_CRYPTO_IMPLEMENTATION
import io.github.kotlinmania.msal.common.crypto.itokenbindingkeymanager.DEFAULT_TOKEN_BINDING_KEY_MANAGER
import io.github.kotlinmania.msal.common.logger.logger.LOG_LEVEL
import io.github.kotlinmania.msal.common.logger.logger.Logger
import io.github.kotlinmania.msal.common.packagemetadata.NAME
import io.github.kotlinmania.msal.common.packagemetadata.VERSION
import io.github.kotlinmania.msal.common.telemetry.performance.stubperformanceclient.StubPerformanceClient
import io.github.kotlinmania.msal.common.utils.constants.DEFAULT_COMMON_TENANT
import io.github.kotlinmania.msal.common.utils.constants.DEFAULT_TOKEN_RENEWAL_OFFSET_SEC
import io.github.kotlinmania.msal.common.utils.constants.SKU
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.clone.clone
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
 * * Use the configuration object to configure MSAL Modules and initialize the base interfaces for MSAL.
 * *
 * * This object allows you to configure important elements of MSAL functionality:
 * * - authOptions                - Authentication for application
 * * - cryptoInterface            - Implementation of crypto functions
 * * - tokenBindingKeyManager     - Implementation of token-binding key lifecycle functions
 * * - dpopNonceProvider          - Resource-server DPoP nonce provider
 * * - libraryInfo                - Library metadata
 * * - telemetry                  - Telemetry options and data
 * * - loggerOptions              - Logging for application
 * * - networkInterface           - Network implementation
 * * - storageInterface           - Storage implementation
 * * - systemOptions              - Additional library options
 * * - clientCredentials          - Credentials options for confidential clients
 * * @internal
 */
public typealias ClientConfiguration = Value

/**
 * * @internal
 */
public typealias CommonClientConfiguration = Value

/**
 * * Use this to configure the auth options in the ClientConfiguration object
 * *
 * * - clientId                    - Client ID of your app registered with our Application registration portal : https://portal.azure.com/#blade/MicrosoftAadIam/ActiveDirectoryMenuBlade/RegisteredAppsPreview in Microsoft Identity Platform
 * * - authority                   - You can configure a specific authority, defaults to " " or "https://login.microsoftonline.com/common"
 * * - knownAuthorities            - An array of URIs that are known to be valid. Used in B2C scenarios.
 * * - cloudDiscoveryMetadata      - A string containing the cloud discovery response. Used in AAD scenarios.
 * * - clientCapabilities          - Array of capabilities which will be added to the claims.accessToken.xmsCc request property on every network request.
 * * - instanceAware               - A flag of whether the STS will send back additional parameters to specify where the tokens should be retrieved from.
 * * - redirectUri                 - The redirect URI where authentication responses can be received by your application. It must exactly match one of the redirect URIs registered in the Azure portal.
 * * - isMcp                       - A flag of whether the application is an MCP application, which requires a resource parameter to be sent in token requests.
 * * @internal
 */
public typealias AuthOptions = Value

/**
 * * Use this to configure token renewal info in the Configuration object
 * *
 * * - tokenRenewalOffsetSeconds    - Sets the window of offset needed to renew the token before expiry
 * * - protocolMode                - Enum that represents the protocol that msal follows. Used for configuring proper endpoints.
 */
public typealias SystemOptions = Value

/**
 * *  Use this to configure the logging that MSAL does, by configuring logger options in the Configuration object
 * *
 * * - loggerCallback                - Callback for logger
 * * - piiLoggingEnabled             - Sets whether pii logging is enabled
 * * - logLevel                      - Sets the level at which logging happens
 * * - correlationId                 - Sets the correlationId printed by the logger
 */
public typealias LoggerOptions = Value

/**
 * * Library-specific options
 */
public typealias LibraryInfo = Value

/**
 * * AzureCloudInstance specific options
 * *
 * * - azureCloudInstance             - string enum providing short notation for soverign and public cloud authorities
 * * - tenant                         - provision to provide the tenant info
 */
public typealias AzureCloudOptions = Value

public typealias TelemetryOptions = Value

/**
 * * Telemetry information sent on request
 * * - appName: Unique string name of an application
 * * - appVersion: Version of the application using MSAL
 */
public typealias ApplicationTelemetry = Value

public val DEFAULT_SYSTEM_OPTIONS: Value =
    run {
        val m113 = Value.mapNew()
        setValue(m113, Value.Str("tokenRenewalOffsetSeconds"), Value.from(DEFAULT_TOKEN_RENEWAL_OFFSET_SEC.clone()))
        setValue(m113, Value.Str("preventCorsPreflight"), Value.from(Value.Bool(false)))
        m113
    }

public val DEFAULT_LOGGER_IMPLEMENTATION: Value =
    run {
        val m114 = Value.mapNew()
        setValue(m114, Value.Str("loggerCallback"), Value.from({}))
        setValue(m114, Value.Str("piiLoggingEnabled"), Value.from(Value.Bool(false)))
        setValue(m114, Value.Str("logLevel"), Value.from(getValue(LOG_LEVEL, Value.Str("Info"))))
        setValue(m114, Value.Str("correlationId"), Value.from(Value.Str("")))
        m114
    }

public val DEFAULT_NETWORK_IMPLEMENTATION: Value =
    run {
        val m115 = Value.mapNew()
        setValue(m115, Value.Str("sendGetRequestAsync"), Value.Null)
        setValue(m115, Value.Str("sendPostRequestAsync"), Value.Null)
        m115
    }

public val DEFAULT_LIBRARY_INFO: Value =
    run {
        val m116 = Value.mapNew()
        setValue(m116, Value.Str("sku"), Value.from(SKU.clone()))
        setValue(m116, Value.Str("version"), Value.from(VERSION.clone()))
        setValue(m116, Value.Str("cpu"), Value.from(Value.Str("")))
        setValue(m116, Value.Str("os"), Value.from(Value.Str("")))
        m116
    }

public val DEFAULT_CLIENT_CREDENTIALS: Value =
    run {
        val m117 = Value.mapNew()
        setValue(m117, Value.Str("clientSecret"), Value.from(Value.Str("")))
        setValue(m117, Value.Str("clientAssertion"), Value.from(Value.Null))
        m117
    }

public val DEFAULT_AZURE_CLOUD_OPTIONS: Value =
    run {
        val m118 = Value.mapNew()
        setValue(m118, Value.Str("azureCloudInstance"), Value.from(getValue(AZURE_CLOUD_INSTANCE, Value.Str("None"))))
        setValue(m118, Value.Str("tenant"), Value.from(Value.strFrom(RustAllocString.from("$DEFAULT_COMMON_TENANT"))))
        m118
    }

public val DEFAULT_TELEMETRY_OPTIONS: Value =
    run {
        val m119 = Value.mapNew()
        setValue(m119, Value.Str("application"), Value.from(run {
            val m120 = Value.mapNew()
            setValue(m120, Value.Str("appName"), Value.from(Value.Str("")))
            setValue(m120, Value.Str("appVersion"), Value.from(Value.Str("")))
            m120
        }))
        m119
    }

/**
 * * Function that sets the default options when not explicitly configured from app developer
 * *
 * * @param Configuration
 * *
 * * @returns Configuration
 * * @internal
 */
public fun buildClientConfiguration(param0: Value): Value {
    val userAuthOptions: Value = getValue(param0, Value.Str("authOptions"))
    val userSystemOptions: Value = getValue(param0, Value.Str("systemOptions"))
    val userLoggerOption: Value = getValue(param0, Value.Str("loggerOptions"))
    val storageImplementation: Value = getValue(param0, Value.Str("storageInterface"))
    val networkImplementation: Value = getValue(param0, Value.Str("networkInterface"))
    val cryptoImplementation: Value = getValue(param0, Value.Str("cryptoInterface"))
    val tokenBindingKeyManager: Value = getValue(param0, Value.Str("tokenBindingKeyManager"))
    val dpopNonceProvider: Value = getValue(param0, Value.Str("dpopNonceProvider"))
    val clientCredentials: Value = getValue(param0, Value.Str("clientCredentials"))
    val libraryInfo: Value = getValue(param0, Value.Str("libraryInfo"))
    val telemetry: Value = getValue(param0, Value.Str("telemetry"))
    val serverTelemetryManager: Value = getValue(param0, Value.Str("serverTelemetryManager"))
    val persistencePlugin: Value = getValue(param0, Value.Str("persistencePlugin"))
    val serializableCache: Value = getValue(param0, Value.Str("serializableCache"))
    var loggerOptions: Value = run {
        val m121 = Value.mapNew()
        mergeObject(m121, (DEFAULT_LOGGER_IMPLEMENTATION))
        mergeObject(m121, (userLoggerOption))
        m121
    }
    var resolvedTokenBindingKeyManager: Value = run {
        val orL = Value.from(tokenBindingKeyManager)
        if (isTrue(orL)) {
            orL
        } else {
            Value.from(DEFAULT_TOKEN_BINDING_KEY_MANAGER)
        }
    }
    return run {
        val m122 = Value.mapNew()
        setValue(m122, Value.Str("authOptions"), Value.from(buildAuthOptions(userAuthOptions)))
        setValue(m122, Value.Str("systemOptions"), Value.from(run {
            val m123 = Value.mapNew()
            mergeObject(m123, (DEFAULT_SYSTEM_OPTIONS))
            mergeObject(m123, (userSystemOptions))
            m123
        }))
        setValue(m122, Value.Str("loggerOptions"), Value.from(loggerOptions.clone()))
        setValue(m122, Value.Str("storageInterface"), Value.from(run {
            val orL1 = Value.from(storageImplementation)
            if (isTrue(orL1)) {
                orL1
            } else {
                Value.from(DefaultStorageClass.new(listOf(
                    Value.from(getValue(userAuthOptions, Value.Str("clientId"))),
                    Value.from(DEFAULT_CRYPTO_IMPLEMENTATION),
                    Value.from(Logger.new(listOf(Value.from(loggerOptions), Value.from(NAME), Value.from(VERSION)))),
                    Value.from(StubPerformanceClient.new(listOf())),
                    Value.from(Value.Null),
                    Value.from(resolvedTokenBindingKeyManager),
                )))
            }
        }))
        setValue(m122, Value.Str("networkInterface"), Value.from(run {
            val orL2 = Value.from(networkImplementation)
            if (isTrue(orL2)) {
                orL2
            } else {
                Value.from(DEFAULT_NETWORK_IMPLEMENTATION)
            }
        }))
        setValue(m122, Value.Str("cryptoInterface"), Value.from(run {
            val orL3 = Value.from(cryptoImplementation)
            if (isTrue(orL3)) {
                orL3
            } else {
                Value.from(DEFAULT_CRYPTO_IMPLEMENTATION)
            }
        }))
        setValue(m122, Value.Str("tokenBindingKeyManager"), Value.from(resolvedTokenBindingKeyManager.clone()))
        setValue(m122, Value.Str("dpopNonceProvider"), Value.from(dpopNonceProvider.clone()))
        setValue(m122, Value.Str("clientCredentials"), Value.from(run {
            val orL4 = Value.from(clientCredentials)
            if (isTrue(orL4)) {
                orL4
            } else {
                Value.from(DEFAULT_CLIENT_CREDENTIALS)
            }
        }))
        setValue(m122, Value.Str("libraryInfo"), Value.from(run {
            val m124 = Value.mapNew()
            mergeObject(m124, (DEFAULT_LIBRARY_INFO))
            mergeObject(m124, (libraryInfo))
            m124
        }))
        setValue(m122, Value.Str("telemetry"), Value.from(run {
            val m125 = Value.mapNew()
            mergeObject(m125, (DEFAULT_TELEMETRY_OPTIONS))
            mergeObject(m125, (telemetry))
            m125
        }))
        setValue(m122, Value.Str("serverTelemetryManager"), Value.from(run {
            val orL5 = Value.from(serverTelemetryManager)
            if (isTrue(orL5)) {
                orL5
            } else {
                Value.from(Value.Null)
            }
        }))
        setValue(m122, Value.Str("persistencePlugin"), Value.from(run {
            val orL6 = Value.from(persistencePlugin)
            if (isTrue(orL6)) {
                orL6
            } else {
                Value.from(Value.Null)
            }
        }))
        setValue(m122, Value.Str("serializableCache"), Value.from(run {
            val orL7 = Value.from(serializableCache)
            if (isTrue(orL7)) {
                orL7
            } else {
                Value.from(Value.Null)
            }
        }))
        m122
    }
}

/**
 * * Construct authoptions from the client and platform passed values
 * * @param authOptions
 */
public fun buildAuthOptions(authOptions: Value): Value =
    run {
        val m126 = Value.mapNew()
        setValue(m126, Value.Str("clientCapabilities"), Value.from(Value.arrayNew()))
        setValue(m126, Value.Str("azureCloudOptions"), Value.from(DEFAULT_AZURE_CLOUD_OPTIONS.clone()))
        setValue(m126, Value.Str("instanceAware"), Value.from(Value.Bool(false)))
        setValue(m126, Value.Str("isMcp"), Value.from(Value.Bool(false)))
        mergeObject(m126, (authOptions))
        m126
    }

/**
 * * Returns true if config has protocolMode set to ProtocolMode.OIDC, false otherwise
 * * @param ClientConfiguration
 */
public fun isOidcProtocolMode(config: Value): Value = Value.from((isEqual(getValue(getValue(getValue(getValue(config, Value.Str("authOptions")), Value.Str("authority")), Value.Str("options")), Value.Str("protocolMode")), getValue(PROTOCOL_MODE, Value.Str("OIDC")))))

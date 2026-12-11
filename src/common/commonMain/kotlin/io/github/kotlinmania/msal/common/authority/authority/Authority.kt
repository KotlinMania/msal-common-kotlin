// port-lint: source authority/Authority.rs
package io.github.kotlinmania.msal.common.authority.authority

import io.github.kotlinmania.msal.common.authority.authoritymetadata.ENDPOINT_METADATA
import io.github.kotlinmania.msal.common.authority.authoritymetadata.INSTANCE_DISCOVERY_METADATA_ALIASES
import io.github.kotlinmania.msal.common.authority.authoritymetadata.getCloudDiscoveryMetadataFromHardcodedValues
import io.github.kotlinmania.msal.common.authority.authoritymetadata.getCloudDiscoveryMetadataFromNetworkResponse
import io.github.kotlinmania.msal.common.authority.authorityoptions.AZURE_CLOUD_INSTANCE
import io.github.kotlinmania.msal.common.authority.authoritytype.AUTHORITY_TYPE
import io.github.kotlinmania.msal.common.authority.cloudinstancediscoveryerrorresponse.isCloudInstanceDiscoveryErrorResponse
import io.github.kotlinmania.msal.common.authority.cloudinstancediscoveryresponse.isCloudInstanceDiscoveryResponse
import io.github.kotlinmania.msal.common.authority.openidconfigresponse.isOpenIdConfigResponse
import io.github.kotlinmania.msal.common.authority.protocolmode.PROTOCOL_MODE
import io.github.kotlinmania.msal.common.authority.regiondiscovery.RegionDiscovery
import io.github.kotlinmania.msal.common.authority.regiondiscovery.isValidRegion
import io.github.kotlinmania.msal.common.cache.utils.cachehelpers.generateAuthorityMetadataExpiresAt
import io.github.kotlinmania.msal.common.cache.utils.cachehelpers.isAuthorityMetadataExpired
import io.github.kotlinmania.msal.common.cache.utils.cachehelpers.updateAuthorityEndpointMetadata
import io.github.kotlinmania.msal.common.cache.utils.cachehelpers.updateCloudDiscoveryMetadata
import io.github.kotlinmania.msal.common.error.autherror.AuthError
import io.github.kotlinmania.msal.common.error.clientautherror.createClientAuthError
import io.github.kotlinmania.msal.common.error.clientautherrorcodes.CLIENT_AUTH_ERROR_CODES_NS
import io.github.kotlinmania.msal.common.error.clientconfigurationerror.createClientConfigurationError
import io.github.kotlinmania.msal.common.error.clientconfigurationerrorcodes.CLIENT_CONFIGURATION_ERROR_CODES_NS
import io.github.kotlinmania.msal.common.url.urlstring.UrlString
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

public open class Authority(
    internal var canonicalAuthority: Value,
    internal var canonicalAuthorityUrlComponents: Value,
    public var networkInterface: Value,
    public var cacheManager: Value,
    public var authorityOptions: Value,
    public var metadata: Value,
    public var regionDiscovery: Value,
    public var regionDiscoveryMetadata: Value,
    public var logger: Value,
    public var performanceClient: Value,
    public var correlationId: Value,
    public var managedIdentity: Value,
) {
    public open fun clone(): Authority = Authority(canonicalAuthority, canonicalAuthorityUrlComponents, networkInterface, cacheManager, authorityOptions, metadata, regionDiscovery, regionDiscoveryMetadata, logger, performanceClient, correlationId, managedIdentity)

    override fun toString(): String = "Authority(canonicalAuthority=$canonicalAuthority, canonicalAuthorityUrlComponents=$canonicalAuthorityUrlComponents, networkInterface=$networkInterface, cacheManager=$cacheManager, authorityOptions=$authorityOptions, metadata=$metadata, regionDiscovery=$regionDiscovery, regionDiscoveryMetadata=$regionDiscoveryMetadata, logger=$logger, performanceClient=$performanceClient, correlationId=$correlationId, managedIdentity=$managedIdentity)"

    public open fun constructor(args: List<Value>) {
        val authority: Value = getArg(args, 0, Value.Null)
        val networkInterface: Value = getArg(args, 1, Value.Null)
        val cacheManager: Value = getArg(args, 2, Value.Null)
        val authorityOptions: Value = getArg(args, 3, Value.Null)
        val logger: Value = getArg(args, 4, Value.Null)
        val correlationId: Value = getArg(args, 5, Value.Null)
        val performanceClient: Value = getArg(args, 6, Value.Null)
        val managedIdentity: Value = getArg(args, 7, Value.Null)
        this.canonicalAuthority = authority
        invokeMethod((this.canonicalAuthority), "validateAsUri", listOf())
        this.networkInterface = networkInterface
        this.cacheManager = cacheManager
        this.authorityOptions = authorityOptions
        this.regionDiscoveryMetadata = run {
            val m16 = Value.mapNew()
            setValue(m16, Value.Str("region_used"), Value.from(Value.Null))
            setValue(m16, Value.Str("region_source"), Value.from(Value.Null))
            setValue(m16, Value.Str("region_outcome"), Value.from(Value.Null))
            m16
        }
        this.logger = logger
        this.performanceClient = performanceClient
        this.correlationId = correlationId
        this.managedIdentity = run {
            val orL = Value.from(managedIdentity)
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(Value.Bool(false))
            }
        }
        this.regionDiscovery = Value.from(RegionDiscovery.new(listOf(Value.from(networkInterface), Value.from(this.logger), Value.from(this.performanceClient), Value.from(this.correlationId))))
    }

    /**
     * * Get (@link AuthorityType:type)
     * * @param authorityUri (@link IUri)
     * * @private
     */
    public open fun getAuthorityType(authorityUri: Value): Value {
        // CIAM auth url pattern is being standardized as: <tenant>.ciamlogin.com
        if (isTrue((endsWith(getValue(authorityUri, Value.Str("HostNameAndPort")), getValue(CONSTANTS_NS, Value.Str("CIAM_AUTH_URL")))))) {
            return getValue(AUTHORITY_TYPE, Value.Str("Ciam"))
        }
        val pathSegments: Value = getValue(authorityUri, Value.Str("PathSegments"))
        if (isTrue(Value.Int(pathSegments.len().toLong()))) {
            run {
                val matchVal = (toLowerCase(((pathSegments
                .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null)))
                when {
                    matchVal == (getValue(CONSTANTS_NS, Value.Str("ADFS"))) -> {
                        return getValue(AUTHORITY_TYPE, Value.Str("Adfs"))
                    }
                    else -> {}
                }
            }
        }
        return getValue(AUTHORITY_TYPE, Value.Str("Default"))
    }

    // See above for AuthorityType
    public open fun authorityType(): Value = this.getAuthorityType(this.canonicalAuthorityUrlComponents())

    /**
     * * ProtocolMode enum representing the way endpoints are constructed.
     */
    public open fun protocolMode(): Value = getValue(this.authorityOptions, Value.Str("protocolMode"))

    /**
     * * Returns authorityOptions which can be used to reinstantiate a new authority instance
     */
    public open fun options(): Value = this.authorityOptions

    /**
     * * A URL that is the authority set by the developer
     */
    public open fun canonicalAuthority(): Value = getValue(this.canonicalAuthority, Value.Str("urlString"))

    /**
     * * Get authority components.
     */
    public open fun canonicalAuthorityUrlComponents(): Value {
        if (!isTrue(this.canonicalAuthorityUrlComponents)) {
            this.canonicalAuthorityUrlComponents = invokeMethod((this.canonicalAuthority), "getUrlComponents", listOf())
        }
        return this.canonicalAuthorityUrlComponents
    }

    /**
     * * Get hostname and port i.e. login.microsoftonline.com
     */
    public open fun hostnameAndPort(): Value = toLowerCase(getValue(this.canonicalAuthorityUrlComponents(), Value.Str("HostNameAndPort")))

    /**
     * * Get tenant for authority.
     */
    public open fun tenant(): Value =
        ((getValue(this
            .canonicalAuthorityUrlComponents(), Value.Str("PathSegments"))
            .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null)

    /**
     * * OAuth /authorize endpoint for requests
     */
    public open fun authorizationEndpoint(): Value {
        if (this.discoveryComplete().asBool() == true) {
            return this.replacePath(getValue(this.metadata, Value.Str("authorization_endpoint")))
        } else {
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("endpointResolutionError")), this.correlationId, Value.Null))
        }
        return Value.Null
    }

    /**
     * * OAuth /token endpoint for requests
     */
    public open fun tokenEndpoint(): Value {
        if (this.discoveryComplete().asBool() == true) {
            return this.replacePath(getValue(this.metadata, Value.Str("token_endpoint")))
        } else {
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("endpointResolutionError")), this.correlationId, Value.Null))
        }
        return Value.Null
    }

    public open fun deviceCodeEndpoint(): Value {
        if (this.discoveryComplete().asBool() == true) {
            return this.replacePath(replaceStr(getValue(this.metadata, Value.Str("token_endpoint")), Value.Str("/token"), Value.Str("/devicecode")))
        } else {
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("endpointResolutionError")), this.correlationId, Value.Null))
        }
        return Value.Null
    }

    /**
     * * OAuth logout endpoint for requests
     */
    public open fun endSessionEndpoint(): Value {
        if (this.discoveryComplete().asBool() == true) {
            // ROPC policies may not have endSessionEndpoint set
            if (!isTrue(getValue(this.metadata, Value.Str("end_session_endpoint")))) {
                jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("endSessionEndpointNotSupported")), this.correlationId, Value.Null))
            }
            return this.replacePath(getValue(this.metadata, Value.Str("end_session_endpoint")))
        } else {
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("endpointResolutionError")), this.correlationId, Value.Null))
        }
        return Value.Null
    }

    /**
     * * OAuth issuer for requests
     */
    public open fun selfSignedJwtAudience(): Value {
        if (this.discoveryComplete().asBool() == true) {
            return this.replacePath(getValue(this.metadata, Value.Str("issuer")))
        } else {
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("endpointResolutionError")), this.correlationId, Value.Null))
        }
        return Value.Null
    }

    /**
     * * JwksUri for token signing keys
     */
    public open fun jwksUri(): Value {
        if (this.discoveryComplete().asBool() == true) {
            return this.replacePath(getValue(this.metadata, Value.Str("jwks_uri")))
        } else {
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("endpointResolutionError")), this.correlationId, Value.Null))
        }
        return Value.Null
    }

    /**
     * * Returns a flag indicating that tenant name can be replaced in authority (@link IUri)
     * * @param authorityUri (@link IUri)
     * * @private
     */
    public open fun canReplaceTenant(authorityUri: Value): Value =
        Value.from((run {
            val andL =
                Value.from(isEqual(Value.Int(getValue(authorityUri, Value.Str("PathSegments")).len().toLong()), Value.Int(1L)) &&
                    !isTrue(getStaticField("Authority", "reservedTenantDomains").has(
                        ((getValue(authorityUri, Value.Str("PathSegments"))
                            .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null),
                    )) && isEqual(this.getAuthorityType(authorityUri.clone()), getValue(AUTHORITY_TYPE, Value.Str("Default"))))
            if (isTrue(andL)) {
                Value.from(!isEqual(this.protocolMode(), getValue(PROTOCOL_MODE, Value.Str("OIDC"))))
            } else {
                andL
            }
        }))

    /**
     * * Replaces tenant in url path with current tenant. Defaults to common.
     * * @param urlString
     */
    public open fun replaceTenant(urlString: Value): Value = replaceStr(urlString, Value.Str("/{tenant}|{tenantid}/g"), this.tenant())

    /**
     * * Replaces path such as tenant or policy with the current tenant or policy.
     * * @param urlString
     */
    public open fun replacePath(urlString: Value): Value {
        var endpoint: Value = urlString
        val cachedAuthorityUrl = UrlString.new(listOf(Value.from(getValue(this.metadata, Value.Str("canonical_authority"))), Value.from(this.correlationId)))
        val cachedAuthorityUrlComponents: Value = invokeMethod((cachedAuthorityUrl), "getUrlComponents", listOf())
        val cachedAuthorityParts: Value = getValue(cachedAuthorityUrlComponents, Value.Str("PathSegments"))
        val currentAuthorityParts: Value = getValue(this.canonicalAuthorityUrlComponents(), Value.Str("PathSegments"))
        currentAuthorityParts.forEach({ currentPart: Value, index: Value ->
            var cachedPart: Value = getValue(cachedAuthorityParts, index)
            if (isEqual(index, Value.Int(0L)) && this.canReplaceTenant(cachedAuthorityUrlComponents.clone()).asBool() == true) {
                var tenantId: Value =
                    ((getValue(invokeMethod((UrlString.new(listOf(Value.from(getValue(this.metadata, Value.Str("authorization_endpoint"))), Value.from(this.correlationId)))), "getUrlComponents", listOf()), Value.Str("PathSegments"))
                        .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null)
                if (!isEqual(cachedPart, tenantId)) {
                    this.logger.verbose(Value.strFrom(RustAllocString.from("Replacing tenant domain name '$cachedPart' with id '$tenantId'")), this.correlationId)
                    cachedPart = tenantId
                }
            }
            if (!isEqual(currentPart, cachedPart)) {
                endpoint = replaceStr(endpoint, Value.strFrom(RustAllocString.from("/$cachedPart/")), Value.strFrom(RustAllocString.from("/$currentPart/")))
            }
        })
        return this.replaceTenant(endpoint.clone())
    }

    /**
     * * The default open id configuration endpoint for any canonical authority.
     */
    public open fun defaultOpenIdConfigurationEndpoint(): Value {
        val canonicalAuthorityHost: Value = this.hostnameAndPort()
        if (isTrue((endsWith(this.canonicalAuthority(), Value.Str("v2.0/")))) || isEqual(this.authorityType(), getValue(AUTHORITY_TYPE, Value.Str("Adfs"))) || isTrue((isEqual(this.protocolMode(), getValue(PROTOCOL_MODE, Value.Str("OIDC"))) && !isTrue(this.isAliasOfKnownMicrosoftAuthority(canonicalAuthorityHost))))) {
            return Value.strFrom(RustAllocString.from("${this.canonicalAuthority()}.well-known/openid-configuration"))
        }
        return Value.strFrom(RustAllocString.from("${this.canonicalAuthority()}v2.0/.well-known/openid-configuration"))
    }

    /**
     * * Boolean that returns whether or not tenant discovery has been completed.
     */
    public open fun discoveryComplete(): Value = Value.from(!!isTrue(this.metadata))

    /**
     * * Perform endpoint discovery to discover aliases, preferredCache, preferredNetwork
     * * and the /authorize, /token and logout endpoints.
     */
    public open fun resolveEndpointsAsync() {
        val metadataEntity: Value = this.getCurrentMetadataEntity()
        val cloudDiscoverySource: Value = this.updateCloudDiscoveryMetadata(metadataEntity.clone())
        this.canonicalAuthority = replaceStr(this.canonicalAuthority(), this.hostnameAndPort(), getValue(metadataEntity, Value.Str("preferred_network")))
        val endpointSource: Value = this.updateEndpointMetadata(metadataEntity.clone())
        this.updateCachedMetadata(metadataEntity, cloudDiscoverySource.clone(), run {
            val m17 = Value.mapNew()
            setValue(m17, Value.Str("source"), Value.from(endpointSource.clone()))
            m17
        })
        this.performanceClient.addFields(run {
            val m18 = Value.mapNew()
            setValue(m18, Value.Str("cloudDiscoverySource"), Value.from(cloudDiscoverySource.clone()))
            setValue(m18, Value.Str("authorityEndpointSource"), Value.from(endpointSource.clone()))
            m18
        }, this.correlationId)
    }

    /**
     * * Returns metadata entity from cache if it exists, otherwise returns a new metadata entity built
     * * from the configured canonical authority
     * * @returns
     */
    public open fun getCurrentMetadataEntity(): Value {
        var metadataEntity: Value = invokeMethod((this.cacheManager), "getAuthorityMetadataByAlias", listOf(Value.from(this.hostnameAndPort()), Value.from(this.correlationId)))
        if (!isTrue(metadataEntity)) {
            metadataEntity = run {
                val m22 = Value.mapNew()
                setValue(m22, Value.Str("aliases"), Value.from(Value.arrayNew()))
                setValue(m22, Value.Str("preferred_cache"), Value.from(this.hostnameAndPort()))
                setValue(m22, Value.Str("preferred_network"), Value.from(this.hostnameAndPort()))
                setValue(m22, Value.Str("canonical_authority"), Value.from(this.canonicalAuthority()))
                setValue(m22, Value.Str("authorization_endpoint"), Value.from(Value.Str("")))
                setValue(m22, Value.Str("token_endpoint"), Value.from(Value.Str("")))
                setValue(m22, Value.Str("end_session_endpoint"), Value.from(Value.Str("")))
                setValue(m22, Value.Str("issuer"), Value.from(Value.Str("")))
                setValue(m22, Value.Str("aliasesFromNetwork"), Value.from(Value.Bool(false)))
                setValue(m22, Value.Str("endpointsFromNetwork"), Value.from(Value.Bool(false)))
                setValue(m22, Value.Str("expiresAt"), Value.from(generateAuthorityMetadataExpiresAt()))
                setValue(m22, Value.Str("jwks_uri"), Value.from(Value.Str("")))
                m22
            }
        }
        return metadataEntity
    }

    /**
     * * Updates cached metadata based on metadata source and sets the instance's metadata
     * * property to the same value
     * * @param metadataEntity
     * * @param cloudDiscoverySource
     * * @param endpointMetadataResult
     */
    public open fun updateCachedMetadata(metadataEntity: Value, cloudDiscoverySource: Value, endpointMetadataResult: Value) {
        if (!isEqual(cloudDiscoverySource, getValue(getValue(CONSTANTS_NS, Value.Str("AuthorityMetadataSource")), Value.Str("CACHE"))) && !isEqual(getValue(endpointMetadataResult, Value.Str("source")), getValue(getValue(CONSTANTS_NS, Value.Str("AuthorityMetadataSource")), Value.Str("CACHE")))) {
            // Reset the expiration time unless both values came from a successful cache lookup
            setValue(metadataEntity, Value.Str("expiresAt"), generateAuthorityMetadataExpiresAt())
            setValue(metadataEntity, Value.Str("canonical_authority"), this.canonicalAuthority())
        }
        val cacheKey: Value = invokeMethod((this.cacheManager), "generateAuthorityMetadataCacheKey", listOf(Value.from(getValue(metadataEntity, Value.Str("preferred_cache"))), Value.from(this.correlationId)))
        invokeMethod((this.cacheManager), "setAuthorityMetadata", listOf(Value.from(cacheKey), Value.from(metadataEntity), Value.from(this.correlationId)))
        this.metadata = metadataEntity
    }

    /**
     * * Update AuthorityMetadataEntity with new endpoints and return where the information came from
     * * @param metadataEntity
     */
    public open fun updateEndpointMetadata(metadataEntity: Value): Value {
        val localMetadata: Value = this.updateEndpointMetadataFromLocalSources(metadataEntity.clone())
        // Further update may be required for hardcoded metadata if regional metadata is preferred
        if (isTrue(localMetadata)) {
            if (isEqual(getValue(localMetadata, Value.Str("source")), getValue(getValue(CONSTANTS_NS, Value.Str("AuthorityMetadataSource")), Value.Str("HARDCODED_VALUES")))) {
                // If the user prefers to use an azure region replace the global endpoints with regional information.
                if (isTrue(getValue(getValue(this.authorityOptions, Value.Str("azureRegionConfiguration")), Value.Str("azureRegion")))) {
                    if (isTrue(getValue(localMetadata, Value.Str("metadata")))) {
                        val hardcodedMetadata: Value = this.updateMetadataWithRegionalInformation(getValue(localMetadata, Value.Str("metadata")))
                        updateAuthorityEndpointMetadata(metadataEntity, hardcodedMetadata, Value.Bool(false))
                        setValue(metadataEntity, Value.Str("canonical_authority"), this.canonicalAuthority())
                    }
                }
            }
            return getValue(localMetadata, Value.Str("source"))
        }
        // Get metadata from network if local sources aren't available
        var metadata: Value = this.getEndpointMetadataFromNetwork()
        if (isTrue(metadata)) {
            // Validate the issuer returned by the OIDC discovery document.
            this.validateIssuer(getValue(metadata, Value.Str("issuer")))
            // If the user prefers to use an azure region replace the global endpoints with regional information.
            if (isTrue(getValue(getValue(this.authorityOptions, Value.Str("azureRegionConfiguration")), Value.Str("azureRegion")))) {
                metadata = this.updateMetadataWithRegionalInformation(metadata.clone())
            }
            updateAuthorityEndpointMetadata(metadataEntity, metadata, Value.Bool(true))
            return getValue(getValue(CONSTANTS_NS, Value.Str("AuthorityMetadataSource")), Value.Str("NETWORK"))
        } else {
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("openIdConfigError")), this.defaultOpenIdConfigurationEndpoint(), this.correlationId))
        }
        return Value.Null
    }

    /**
     * * Updates endpoint metadata from local sources and returns where the information was retrieved from and the metadata config
     * * response if the source is hardcoded metadata
     * * @param metadataEntity
     * * @returns
     */
    public open fun updateEndpointMetadataFromLocalSources(metadataEntity: Value): Value {
        this.logger.verbose(Value.Str("Attempting to get endpoint metadata from authority configuration"), this.correlationId)
        val configMetadata: Value = this.getEndpointMetadataFromConfig()
        if (isTrue(configMetadata)) {
            this.logger.verbose(Value.Str("Found endpoint metadata in authority configuration"), this.correlationId)
            updateAuthorityEndpointMetadata(metadataEntity, configMetadata, Value.Bool(false))
            return run {
                val m23 = Value.mapNew()
                setValue(m23, Value.Str("source"), Value.from(getValue(getValue(CONSTANTS_NS, Value.Str("AuthorityMetadataSource")), Value.Str("CONFIG"))))
                m23
            }
        }
        this.logger.verbose(Value.Str("Did not find endpoint metadata in the config... Attempting to get endpoint metadata from the hardcoded values."), this.correlationId)
        val hardcodedMetadata: Value = this.getEndpointMetadataFromHardcodedValues()
        if (isTrue(hardcodedMetadata)) {
            updateAuthorityEndpointMetadata(metadataEntity, hardcodedMetadata, Value.Bool(false))
            return run {
                val m24 = Value.mapNew()
                setValue(m24, Value.Str("source"), Value.from(getValue(getValue(CONSTANTS_NS, Value.Str("AuthorityMetadataSource")), Value.Str("HARDCODED_VALUES"))))
                setValue(m24, Value.Str("metadata"), Value.from(hardcodedMetadata.clone()))
                m24
            }
        } else {
            this.logger.verbose(Value.Str("Did not find endpoint metadata in hardcoded values... Attempting to get endpoint metadata from the network metadata cache."), this.correlationId)
        }
        // Check cached metadata entity expiration status
        val metadataEntityExpired: Value = isAuthorityMetadataExpired(metadataEntity)
        if (this.isAuthoritySameType(metadataEntity.clone()).asBool() == true && isTrue(getValue(metadataEntity, Value.Str("endpointsFromNetwork"))) && !isTrue(metadataEntityExpired)) {
            // No need to update
            this.logger.verbose(Value.Str("Found endpoint metadata in the cache."), Value.Str(""))
            return run {
                val m25 = Value.mapNew()
                setValue(m25, Value.Str("source"), Value.from(getValue(getValue(CONSTANTS_NS, Value.Str("AuthorityMetadataSource")), Value.Str("CACHE"))))
                m25
            }
        } else if (isTrue(metadataEntityExpired)) {
            this.logger.verbose(Value.Str("The metadata entity is expired."), Value.Str(""))
        }
        return Value.Null
    }

    /**
     * * Compares the number of url components after the domain to determine if the cached
     * * authority metadata can be used for the requested authority. Protects against same domain different
     * * authority such as login.microsoftonline.com/tenant and login.microsoftonline.com/tfp/tenant/policy
     * * @param metadataEntity
     */
    public open fun isAuthoritySameType(metadataEntity: Value): Value {
        val cachedAuthorityUrl = UrlString.new(listOf(Value.from(getValue(metadataEntity, Value.Str("canonical_authority"))), Value.from(this.correlationId)))
        val cachedParts: Value = getValue(invokeMethod((cachedAuthorityUrl), "getUrlComponents", listOf()), Value.Str("PathSegments"))
        return Value.from((isEqual(Value.Int(cachedParts.len().toLong()), Value.Int(getValue(this.canonicalAuthorityUrlComponents(), Value.Str("PathSegments")).len().toLong()))))
    }

    /**
     * * Parse authorityMetadata config option
     */
    public open fun getEndpointMetadataFromConfig(): Value {
        if (isTrue(getValue(this.authorityOptions, Value.Str("authorityMetadata")))) {
            var tryRet3: Value = Value.Null
            var tryDidRet3: Boolean = false
            val tryResult =
                tsTry(closure@{
                    tryRet3 = Value.from(jsonParse(getValue(this.authorityOptions, Value.Str("authorityMetadata"))))
                    tryDidRet3 = true
                    return@closure Value.Null
                })
            if (tryResult != null) {
                jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("invalidAuthorityMetadata")), this.correlationId))
            }
            if (tryDidRet3) {
                return tryRet3
            }
        }
        return Value.Null
    }

    /**
     * * Gets OAuth endpoints from the given OpenID configuration endpoint.
     * *
     * * @param hasHardcodedMetadata boolean
     */
    public open fun getEndpointMetadataFromNetwork(): Value {
        val options: Value = Value.mapNew()
        //
        // Note: Add a timeout if the authority exists in our library's
        // hardcoded list of metadata
        //
        val openIdConfigurationEndpoint: Value = this.defaultOpenIdConfigurationEndpoint()
        this.logger.verbose(Value.strFrom(RustAllocString.from("Authority.getEndpointMetadataFromNetwork: attempting to retrieve OAuth endpoints from '$openIdConfigurationEndpoint'")), this.correlationId)
        var tryRet4: Value = Value.Null
        var tryDidRet4: Boolean = false
        val tryResult =
            tsTry(closure1@{
                var response: Value = invokeMethod((this.networkInterface), "sendGetRequestAsync", listOf(Value.from(openIdConfigurationEndpoint), Value.from(options)))
                var isValidResponse: Value = isOpenIdConfigResponse(getValue(response, Value.Str("body")))
                if (isTrue(isValidResponse)) {
                    tryRet4 = Value.from(getValue(response, Value.Str("body")))
                    tryDidRet4 = true
                    return@closure1 Value.Null
                } else {
                    this.logger.verbose(Value.Str("Authority.getEndpointMetadataFromNetwork: could not parse response as OpenID configuration"), this.correlationId)
                    tryRet4 = Value.from(Value.Null)
                    tryDidRet4 = true
                    return@closure1 Value.Null
                }
            })
        if (tryResult != null) {
            val tryErr = tryResult
            val e: Value = tryErr.clone()
            this.logger.verbose(Value.strFrom(RustAllocString.from("Authority.getEndpointMetadataFromNetwork: '$e'")), this.correlationId)
            return Value.Null
        }
        if (tryDidRet4) {
            return tryRet4
        }
        return Value.Null
    }

    /**
     * * Get OAuth endpoints for common authorities.
     */
    public open fun getEndpointMetadataFromHardcodedValues(): Value {
        if (isTrue(inOp(this.hostnameAndPort(), ENDPOINT_METADATA))) {
            return getValue(ENDPOINT_METADATA, this.hostnameAndPort())
        }
        return Value.Null
    }

    /**
     * * Update the retrieved metadata with regional information.
     * * User selected Azure region will be used if configured.
     */
    public open fun updateMetadataWithRegionalInformation(metadata: Value): Value {
        val userConfiguredAzureRegion: Value = getValue(getValue(this.authorityOptions, Value.Str("azureRegionConfiguration")), Value.Str("azureRegion"))
        if (isTrue(userConfiguredAzureRegion)) {
            if (!isEqual(userConfiguredAzureRegion, getValue(CONSTANTS_NS, Value.Str("AZURE_REGION_AUTO_DISCOVER_FLAG")))) {
                setValue(this.regionDiscoveryMetadata, Value.Str("region_outcome"), getValue(getValue(CONSTANTS_NS, Value.Str("RegionDiscoveryOutcomes")), Value.Str("CONFIGURED_NO_AUTO_DETECTION")))
                setValue(this.regionDiscoveryMetadata, Value.Str("region_used"), userConfiguredAzureRegion)
                return Authority.replaceWithRegionalInformation(metadata, userConfiguredAzureRegion, this.correlationId)
            }
            val autodetectedRegionName: Value = invokeMethod((this.regionDiscovery), "detectRegion", listOf(Value.from(getValue(getValue(this.authorityOptions, Value.Str("azureRegionConfiguration")), Value.Str("environmentRegion"))), Value.from(this.regionDiscoveryMetadata)))
            if (isTrue(autodetectedRegionName)) {
                setValue(this.regionDiscoveryMetadata, Value.Str("region_outcome"), getValue(getValue(CONSTANTS_NS, Value.Str("RegionDiscoveryOutcomes")), Value.Str("AUTO_DETECTION_REQUESTED_SUCCESSFUL")))
                setValue(this.regionDiscoveryMetadata, Value.Str("region_used"), autodetectedRegionName)
                return Authority.replaceWithRegionalInformation(metadata, autodetectedRegionName, this.correlationId)
            }
            setValue(this.regionDiscoveryMetadata, Value.Str("region_outcome"), getValue(getValue(CONSTANTS_NS, Value.Str("RegionDiscoveryOutcomes")), Value.Str("AUTO_DETECTION_REQUESTED_FAILED")))
        }
        return metadata
    }

    /**
     * * Updates the AuthorityMetadataEntity with new aliases, preferredNetwork and preferredCache
     * * and returns where the information was retrieved from
     * * @param metadataEntity
     * * @returns AuthorityMetadataSource
     */
    public open fun updateCloudDiscoveryMetadata(metadataEntity: Value): Value {
        val localMetadataSource: Value = this.updateCloudDiscoveryMetadataFromLocalSources(metadataEntity.clone())
        if (isTrue(localMetadataSource)) {
            return localMetadataSource
        }
        // Fallback to network as metadata source
        val metadata: Value = this.getCloudDiscoveryMetadataFromNetwork()
        if (isTrue(metadata)) {
            io.github.kotlinmania.msal.common.cache.utils.cachehelpers.updateCloudDiscoveryMetadata(metadataEntity, metadata, Value.Bool(true))
            return getValue(getValue(CONSTANTS_NS, Value.Str("AuthorityMetadataSource")), Value.Str("NETWORK"))
        }
        jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("untrustedAuthority")), this.correlationId))
    }

    public open fun updateCloudDiscoveryMetadataFromLocalSources(metadataEntity: Value): Value {
        this.logger.verbose(Value.Str("Attempting to get cloud discovery metadata from authority configuration"), this.correlationId)
        this.logger.verbosePii(Value.strFrom(RustAllocString.from("Known Authorities: '" + (run {
            val orL = Value.from(getValue(this.authorityOptions, Value.Str("knownAuthorities")))
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(getValue(CONSTANTS_NS, Value.Str("NOT_APPLICABLE")))
            }
        }) + "'")), this.correlationId)
        this.logger.verbosePii(Value.strFrom(RustAllocString.from("Authority Metadata: '" + (run {
            val orL1 = Value.from(getValue(this.authorityOptions, Value.Str("authorityMetadata")))
            if (isTrue(orL1)) {
                orL1
            } else {
                Value.from(getValue(CONSTANTS_NS, Value.Str("NOT_APPLICABLE")))
            }
        }) + "'")), this.correlationId)
        this.logger.verbosePii(Value.strFrom(RustAllocString.from("Canonical Authority: '" + (run {
            val orL2 = Value.from(getValue(metadataEntity, Value.Str("canonical_authority")))
            if (isTrue(orL2)) {
                orL2
            } else {
                Value.from(getValue(CONSTANTS_NS, Value.Str("NOT_APPLICABLE")))
            }
        }) + "'")), this.correlationId)
        val metadata: Value = this.getCloudDiscoveryMetadataFromConfig()
        if (isTrue(metadata)) {
            this.logger.verbose(Value.Str("Found cloud discovery metadata in authority configuration"), this.correlationId)
            io.github.kotlinmania.msal.common.cache.utils.cachehelpers.updateCloudDiscoveryMetadata(metadataEntity, metadata, Value.Bool(false))
            return getValue(getValue(CONSTANTS_NS, Value.Str("AuthorityMetadataSource")), Value.Str("CONFIG"))
        }
        // If the cached metadata came from config but that config was not passed to this instance, we must go to hardcoded values
        this.logger.verbose(Value.Str("Did not find cloud discovery metadata in the config... Attempting to get cloud discovery metadata from the hardcoded values."), this.correlationId)
        val hardcodedMetadata: Value = getCloudDiscoveryMetadataFromHardcodedValues(this.hostnameAndPort())
        if (isTrue(hardcodedMetadata)) {
            this.logger.verbose(Value.Str("Found cloud discovery metadata from hardcoded values."), this.correlationId)
            io.github.kotlinmania.msal.common.cache.utils.cachehelpers.updateCloudDiscoveryMetadata(metadataEntity, hardcodedMetadata, Value.Bool(false))
            return getValue(getValue(CONSTANTS_NS, Value.Str("AuthorityMetadataSource")), Value.Str("HARDCODED_VALUES"))
        }
        this.logger.verbose(Value.Str("Did not find cloud discovery metadata in hardcoded values... Attempting to get cloud discovery metadata from the network metadata cache."), this.correlationId)
        val metadataEntityExpired: Value = isAuthorityMetadataExpired(metadataEntity)
        if (this.isAuthoritySameType(metadataEntity.clone()).asBool() == true && isTrue(getValue(metadataEntity, Value.Str("aliasesFromNetwork"))) && !isTrue(metadataEntityExpired)) {
            this.logger.verbose(Value.Str("Found cloud discovery metadata in the cache."), Value.Str(""))
            return getValue(getValue(CONSTANTS_NS, Value.Str("AuthorityMetadataSource")), Value.Str("CACHE"))
        } else if (isTrue(metadataEntityExpired)) {
            this.logger.verbose(Value.Str("The metadata entity is expired."), Value.Str(""))
        }
        return Value.Null
    }

    /**
     * * Parse cloudDiscoveryMetadata config or check knownAuthorities
     */
    public open fun getCloudDiscoveryMetadataFromConfig(): Value {
        // CIAM does not support cloud discovery metadata
        if (isEqual(this.authorityType(), getValue(AUTHORITY_TYPE, Value.Str("Ciam")))) {
            this.logger.verbose(Value.Str("CIAM authorities do not support cloud discovery metadata, generate the aliases from authority host."), this.correlationId)
            return Authority.createCloudDiscoveryMetadataFromHost(this.hostnameAndPort())
        }
        // Check if network response was provided in config
        if (isTrue(getValue(this.authorityOptions, Value.Str("cloudDiscoveryMetadata")))) {
            this.logger.verbose(Value.Str("The cloud discovery metadata has been provided as a network response, in the config."), this.correlationId)
            var tryRet5: Value = Value.Null
            var tryDidRet5: Boolean = false
            val tryResult =
                tsTry(closure2@{
                    this.logger.verbose(Value.Str("Attempting to parse the cloud discovery metadata."), this.correlationId)
                    var parsedResponse: Value = jsonParse(getValue(this.authorityOptions, Value.Str("cloudDiscoveryMetadata")))
                    var metadata: Value = getCloudDiscoveryMetadataFromNetworkResponse(getValue(parsedResponse, Value.Str("metadata")), this.hostnameAndPort())
                    this.logger.verbose(Value.Str("Parsed the cloud discovery metadata."), Value.Str(""))
                    if (isTrue(metadata)) {
                        this.logger.verbose(Value.Str("There is returnable metadata attached to the parsed cloud discovery metadata."), this.correlationId)
                        tryRet5 = Value.from(metadata)
                        tryDidRet5 = true
                        return@closure2 Value.Null
                    } else {
                        this.logger.verbose(Value.Str("There is no metadata attached to the parsed cloud discovery metadata."), this.correlationId)
                    }
                })
            if (tryResult != null) {
                this.logger.verbose(Value.Str("Unable to parse the cloud discovery metadata. Throwing Invalid Cloud Discovery Metadata Error."), this.correlationId)
                jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("invalidCloudDiscoveryMetadata")), this.correlationId))
            }
            if (tryDidRet5) {
                return tryRet5
            }
        }
        // If cloudDiscoveryMetadata is empty or does not contain the host, check knownAuthorities
        if (this.isInKnownAuthorities(this.hostnameAndPort()).asBool() == true) {
            this.logger.verbose(Value.Str("The host is included in knownAuthorities. Creating new cloud discovery metadata from the host."), this.correlationId)
            return Authority.createCloudDiscoveryMetadataFromHost(this.hostnameAndPort())
        }
        return Value.Null
    }

    /**
     * * Called to get metadata from network if CloudDiscoveryMetadata was not populated by config
     * *
     * * @param hasHardcodedMetadata boolean
     */
    public open fun getCloudDiscoveryMetadataFromNetwork(): Value {
        val instanceDiscoveryEndpoint: Value = Value.strFrom(RustAllocString.from((getValue(CONSTANTS_NS, Value.Str("AAD_INSTANCE_DISCOVERY_ENDPT"))).toString() + (this.canonicalAuthority()) + "oauth2/v2.0/authorize"))
        val options: Value = Value.mapNew()
        //
        // Note: Add a timeout if the authority exists in our library's
        // hardcoded list of metadata
        //
        var matchVal: Value = Value.Null
        var tryRet6: Value = Value.Null
        var tryDidRet6: Boolean = false
        val tryResult =
            tsTry(closure3@{
                var response: Value = invokeMethod((this.networkInterface), "sendGetRequestAsync", listOf(Value.from(instanceDiscoveryEndpoint), Value.from(options)))
                var typedResponseBody: Value = Value.Null
                var metadata: Value = Value.Null
                if (isTrue(isCloudInstanceDiscoveryResponse(getValue(response, Value.Str("body"))))) {
                    typedResponseBody = getValue(response, Value.Str("body"))
                    metadata = getValue(typedResponseBody, Value.Str("metadata"))
                    this.logger.verbosePii(Value.strFrom(RustAllocString.from("tenant_discovery_endpoint is: '" + (getValue(typedResponseBody, Value.Str("tenant_discovery_endpoint"))) + "'")), this.correlationId)
                } else if (isTrue(isCloudInstanceDiscoveryErrorResponse(getValue(response, Value.Str("body"))))) {
                    this.logger.warning(Value.strFrom(RustAllocString.from("A CloudInstanceDiscoveryErrorResponse was returned. The cloud instance discovery network request's status code is: '" + (getValue(response, Value.Str("status"))) + "'")), this.correlationId)
                    typedResponseBody = getValue(response, Value.Str("body"))
                    if (isEqual(getValue(typedResponseBody, Value.Str("error")), getValue(CONSTANTS_NS, Value.Str("INVALID_INSTANCE")))) {
                        this.logger.error(Value.Str("The CloudInstanceDiscoveryErrorResponse error is invalid_instance."), this.correlationId)
                        tryRet6 = Value.from(Value.Null)
                        tryDidRet6 = true
                        return@closure3 Value.Null
                    }
                    this.logger.warning(Value.strFrom(RustAllocString.from("The CloudInstanceDiscoveryErrorResponse error is '" + (getValue(typedResponseBody, Value.Str("error"))) + "'")), this.correlationId)
                    this.logger.warning(Value.strFrom(RustAllocString.from("The CloudInstanceDiscoveryErrorResponse error description is '" + (getValue(typedResponseBody, Value.Str("error_description"))) + "'")), this.correlationId)
                    this.logger.warning(Value.Str("Setting the value of the CloudInstanceDiscoveryMetadata (returned from the network, correlationId) to []"), this.correlationId)
                    metadata = Value.arrayNew()
                } else {
                    this.logger.error(Value.Str("AAD did not return a CloudInstanceDiscoveryResponse or CloudInstanceDiscoveryErrorResponse"), this.correlationId)
                    tryRet6 = Value.from(Value.Null)
                    tryDidRet6 = true
                    return@closure3 Value.Null
                }
                this.logger.verbose(Value.Str("Attempting to find a match between the developer's authority and the CloudInstanceDiscoveryMetadata returned from the network request."), this.correlationId)
                matchVal = getCloudDiscoveryMetadataFromNetworkResponse(metadata, this.hostnameAndPort())
            })
        if (tryResult != null) {
            val tryErr = tryResult
            val error: Value = tryErr.clone()
            if (isTrue(isInstance(error, AuthError))) {
                this.logger.error(Value.strFrom(RustAllocString.from("There was a network error while attempting to get the cloud discovery instance metadata.\nError: '" + (getValue(error, Value.Str("errorCode"))) + "'\nError Description: '" + (getValue(error, Value.Str("errorMessage"))) + "'")), this.correlationId)
            } else {
                val typedError: Value = error.clone()
                this.logger.error(Value.strFrom(RustAllocString.from("A non-MSALJS error was thrown while attempting to get the cloud instance discovery metadata.\nError: '" + (getValue(typedError, Value.Str("name"))) + "'\nError Description: '" + (getValue(typedError, Value.Str("message"))) + "'")), this.correlationId)
            }
            return Value.Null
        }
        if (tryDidRet6) {
            return tryRet6
        }
        // Custom Domain scenario, host is trusted because Instance Discovery call succeeded
        if (!isTrue(matchVal)) {
            this.logger.warning(Value.Str("The developer's authority was not found within the CloudInstanceDiscoveryMetadata returned from the network request."), this.correlationId)
            this.logger.verbose(Value.Str("Creating custom Authority for custom domain scenario."), this.correlationId)
            matchVal = Authority.createCloudDiscoveryMetadataFromHost(this.hostnameAndPort())
        }
        return matchVal
    }

    /**
     * * Helper function to determine if a host is included in the knownAuthorities config option.
     */
    public open fun isInKnownAuthorities(host: Value): Value {
        val normalizedHost: Value = toLowerCase(host)
        var matches: Value =
            getValue(this.authorityOptions, Value.Str("knownAuthorities")).filter(
                closure4@{ authority: Value ->
                    return@closure4 (run {
                        val andL = Value.from(authority)
                        if (isTrue(andL)) {
                            Value.from(isEqual(toLowerCase(UrlString.getDomainFromUrl(authority, this.correlationId)), normalizedHost))
                        } else {
                            andL
                        }
                    })
                },
            )
        return Value.from(isGreaterThan(Value.Int(matches.len().toLong()), Value.Int(0L)))
    }

    /**
     * * helper function to generate environment from authority object
     */
    public open fun getPreferredCache(): Value {
        if (isTrue(this.managedIdentity)) {
            return getValue(CONSTANTS_NS, Value.Str("DEFAULT_AUTHORITY_HOST"))
        } else if (this.discoveryComplete().asBool() == true) {
            return getValue(this.metadata, Value.Str("preferred_cache"))
        } else {
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("endpointResolutionError")), this.correlationId, Value.Null))
        }
        return Value.Null
    }

    /**
     * * Returns whether or not the provided host is an alias of this authority instance
     * * @param host
     */
    public open fun isAlias(host: Value): Value = Value.from(isGreaterThan(indexOf(getValue(this.metadata, Value.Str("aliases")), host), Value.Int(-1L)))

    /**
     * * Returns whether or not the provided host is an alias of a known Microsoft authority for purposes of endpoint discovery
     * * @param host
     */
    public open fun isAliasOfKnownMicrosoftAuthority(host: Value): Value = INSTANCE_DISCOVERY_METADATA_ALIASES.has(host)

    /**
     * * Validates the `issuer` returned by an OIDC discovery document against
     * * this authority, per
     * * https://openid.net/specs/openid-connect-discovery-1_0.html#ProviderConfigurationValidation
     * *
     * * The issuer is accepted when ANY of the following holds:
     * *  1. The issuer scheme + host + port match the authority's (path may
     * *     differ). Applies to all authorities.
     * *  2. The authority is a Microsoft cloud authority (public, sovereign,
     * *     or CIAM), the issuer is HTTPS, and the issuer host is in the known
     * *     Microsoft authority host set.
     * *  3. Same as (2), but the issuer host is a single-label regional variant
     * *     of a known Microsoft host (e.g. `westus.login.microsoftonline.com`).
     * *  4. Same as (2), but the issuer host matches the CIAM tenant pattern
     * *     `( tenant ).ciamlogin.com` with an optional `/ ( tenant )[.onmicrosoft.com][/ v2.0]`
     * *     path.
     * *  5. The issuer host is HTTPS and is explicitly listed in the
     * *     developer-configured `knownAuthorities`. This covers scenarios where
     * *     the OIDC discovery document returns an issuer host that differs from
     * *     the authority (e.g., a GUID-based issuer for a name-based CIAM authority).
     * *
     * * @param issuer The `issuer` value returned in the OIDC discovery document.
     * * @throws ClientConfigurationError("issuerValidationFailed") on failure.
     */
    public open fun validateIssuer(issuer: Value) {
        if (!isTrue(issuer)) {
            jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("issuerValidationFailed")), this.correlationId))
        }
        // Parse with the WHATWG URL API. URL normalizes scheme + host to lowercase per RFC 3986.
        var issuerUrl: Value = Value.Null
        val tryResult =
            tsTry({
                issuerUrl = Value.urlNew(listOf(Value.from(issuer)))
            })
        if (tryResult != null) {
            jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("issuerValidationFailed")), this.correlationId))
        }
        val issuerScheme: Value = getValue(issuerUrl, Value.Str("protocol"))
        val issuerHost: Value = getValue(issuerUrl, Value.Str("host"))
        var authorityScheme: Value =
            toLowerCase((run {
                val orL = Value.from(getValue(this.canonicalAuthorityUrlComponents(), Value.Str("Protocol")))
                if (isTrue(orL)) {
                    orL
                } else {
                    Value.from(Value.Str(""))
                }
            }))
        var authorityHost: Value =
            toLowerCase((run {
                val orL1 = Value.from(getValue(this.canonicalAuthorityUrlComponents(), Value.Str("HostNameAndPort")))
                if (isTrue(orL1)) {
                    orL1
                } else {
                    Value.from(Value.Str(""))
                }
            }))
        // Rule 1: Same scheme and host
        val matchesAuthorityOrigin: Value = this.matchesAuthorityOrigin(issuerScheme.clone(), issuerHost.clone(), authorityScheme, authorityHost.clone())
        // Rule 2: The issuer host is a well-known Microsoft authority host (HTTPS only)
        var matchesKnownMicrosoftHost: Value = run {
            val andL = Value.from(isEqual(issuerScheme, Value.Str("https:")))
            if (isTrue(andL)) {
                Value.from(this.isAliasOfKnownMicrosoftAuthority(issuerHost.clone()))
            } else {
                andL
            }
        }
        //
        // Rule 3: The issuer host is a regional variant ((region).(host)) of a well-known host
        // (HTTPS only). E.g. westus2.login.microsoft.com
        //
        var matchesRegionalMicrosoftHost: Value = run {
            val andL1 = Value.from(isEqual(issuerScheme, Value.Str("https:")))
            if (isTrue(andL1)) {
                Value.from(this.matchesRegionalMicrosoftHost(issuerHost.clone()))
            } else {
                andL1
            }
        }
        //
        // Rule 4: CIAM-specific validation. In a CIAM scenario the issuer is expected to
        // have "(tenant).ciamlogin.com" as the host, even when using a custom domain.
        //
        val matchesCiamTenantPattern: Value = this.matchesCiamTenantPattern(issuerUrl, authorityHost, getValue(this.canonicalAuthorityUrlComponents(), Value.Str("PathSegments")))
        //
        // Rule 5: The issuer host is explicitly listed in the developer-configured
        // knownAuthorities. This covers scenarios where the OIDC discovery document
        // returns an issuer with a different host than the authority
        // (e.g., a GUID-based issuer for a name-based authority).
        //
        var matchesKnownAuthority: Value = run {
            val andL2 = Value.from(isEqual(issuerScheme, Value.Str("https:")))
            if (isTrue(andL2)) {
                Value.from(this.isInKnownAuthorities(issuerHost))
            } else {
                andL2
            }
        }
        // Each rule is an independent boolean; the issuer is valid if ANY rule matches.
        if (matchesAuthorityOrigin.asBool() == true || isTrue(matchesKnownMicrosoftHost) || matchesRegionalMicrosoftHost.asBool() == true || matchesCiamTenantPattern.asBool() == true || isTrue(matchesKnownAuthority)) {
            return
        }
        jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("issuerValidationFailed")), this.correlationId))
    }

    /**
     * * Rule 1: The issuer scheme + host (and port) match the authority's. Path
     * * may differ. Applies to all authorities.
     */
    public open fun matchesAuthorityOrigin(issuerScheme: Value, issuerHost: Value, authorityScheme: Value, authorityHost: Value): Value =
        run {
            val andL = Value.from(isEqual(issuerScheme, authorityScheme))
            if (isTrue(andL)) {
                Value.from(isEqual(issuerHost, authorityHost))
            } else {
                andL
            }
        }

    /**
     * * Rule 3: The issuer host is a regional variant
     * * (`( region ).( host )`) of a known Microsoft authority host.
     * * E.g. `westus2.login.microsoft.com`.
     */
    public open fun matchesRegionalMicrosoftHost(issuerHost: Value): Value {
        val firstDot: Value = indexOf(issuerHost, Value.Str("."))
        if (isGreaterThan(firstDot, Value.Int(0L)) && isLessThan(firstDot, subtract(Value.Int(issuerHost.len().toLong()), Value.Int(1L)))) {
            val hostWithoutRegion: Value = issuerHost.substring(add(firstDot, Value.Int(1L)))
            return this.isAliasOfKnownMicrosoftAuthority(hostWithoutRegion)
        }
        return Value.Bool(false)
    }

    /**
     * * Rule 4: The issuer matches one of the well-known CIAM tenant patterns
     * * (`https:`).
     * *
     * * The bare tenant name is extracted from the authority's first path segment
     * * when available (stripping the `.onmicrosoft.com` suffix that
     * * `transformCIAMAuthority` adds), or otherwise from the leftmost label of
     * * the authority host (to support CIAM custom domain scenarios).
     * *
     * * Both `/ ( tenant )` and `/ ( tenant ).onmicrosoft.com` path forms are accepted
     * * because the OIDC issuer may use either form depending on the authority URL
     * * that was used to trigger discovery.
     */
    public open fun matchesCiamTenantPattern(issuerUrl: Value, authorityHost: Value, authorityPathSegments: Value): Value {
        //
        // authorityPathSegments[0] is the first path segment of the *authority
        // URL* after transformCIAMAuthority runs (e.g. "contoso.onmicrosoft.com").
        // Additional CIAM issuer path segments such as "/v2.0" are part of the
        // issuer string, not the authority URL's PathSegments.
        //
        var pathSegment: Value =
            ((authorityPathSegments
                .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null)
        //
        // Extract the bare tenant name: strip the .onmicrosoft.com suffix when
        // present (introduced by transformCIAMAuthority), or fall back to the
        // first label of the authority hostname for non-transformed/custom-domain
        // CIAM authorities.
        //
        var tenantName: Value =
            (if (isTrue(pathSegment)) {
                (if (isTrue((endsWith(pathSegment, getValue(CONSTANTS_NS, Value.Str("AAD_TENANT_DOMAIN_SUFFIX")))))) {
                    slice(pathSegment, Value.Int(0L), negate(Value.Int(getValue(CONSTANTS_NS, Value.Str("AAD_TENANT_DOMAIN_SUFFIX")).len().toLong())))
                } else {
                    pathSegment.clone()
                })
            } else {
                ((split(authorityHost, Value.Str("."))
                    .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null)
            })
        if (!isTrue(tenantName)) {
            return Value.Bool(false)
        }
        val ciamBaseURL: Value = Value.strFrom(RustAllocString.from("https://" + tenantName + (getValue(CONSTANTS_NS, Value.Str("CIAM_AUTH_URL")))))
        var validCiamPatterns: Value =
            Value.arrayFrom(listOf(
                Value.from(ciamBaseURL),
                Value.from(Value.strFrom(RustAllocString.from("$ciamBaseURL/$tenantName"))),
                Value.from(Value.strFrom(RustAllocString.from("$ciamBaseURL/$tenantName/v2.0"))),
                Value.from(Value.strFrom(RustAllocString.from((ciamBaseURL).toString() + "/" + tenantName + (getValue(CONSTANTS_NS, Value.Str("AAD_TENANT_DOMAIN_SUFFIX")))))),
                Value.from(Value.strFrom(RustAllocString.from((ciamBaseURL).toString() + "/" + tenantName + (getValue(CONSTANTS_NS, Value.Str("AAD_TENANT_DOMAIN_SUFFIX"))) + "/v2.0"))),
            ))
        //
        // Compose the canonical issuer string from URL components and strip any
        // trailing slashes from the path so it can be compared to the pattern set.
        //
        val issuerPath: Value = replaceStr(getValue(issuerUrl, Value.Str("pathname")), Value.Str("/\\/+\$/"), Value.Str(""))
        val normalizedIssuer: Value = Value.strFrom(RustAllocString.from((getValue(issuerUrl, Value.Str("protocol"))).toString() + "//" + (getValue(issuerUrl, Value.Str("host"))) + issuerPath))
        return validCiamPatterns.some({ pattern: Value -> isEqual(pattern, normalizedIssuer) })
    }

    public companion object {
        public fun newInstance(args: List<Value>): Authority {
            val instance = Authority(canonicalAuthority = Value.Null, canonicalAuthorityUrlComponents = Value.Null, networkInterface = Value.Null, cacheManager = Value.Null, authorityOptions = Value.Null, metadata = Value.Null, regionDiscovery = Value.Null, regionDiscoveryMetadata = Value.Null, logger = Value.Null, performanceClient = Value.Null, correlationId = Value.Null, managedIdentity = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = Authority.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "getAuthorityType" -> Value.from(instance.getAuthorityType(getValue(a, Value.Int(0L))))
                        "canReplaceTenant" -> Value.from(instance.canReplaceTenant(getValue(a, Value.Int(0L))))
                        "replaceTenant" -> Value.from(instance.replaceTenant(getValue(a, Value.Int(0L))))
                        "replacePath" -> Value.from(instance.replacePath(getValue(a, Value.Int(0L))))
                        "discoveryComplete" -> Value.from(instance.discoveryComplete())
                        "resolveEndpointsAsync" -> {
                            instance.resolveEndpointsAsync()
                            Value.Null
                        }
                        "getCurrentMetadataEntity" -> Value.from(instance.getCurrentMetadataEntity())
                        "updateCachedMetadata" -> {
                            instance.updateCachedMetadata(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L)))
                            Value.Null
                        }
                        "updateEndpointMetadata" -> Value.from(instance.updateEndpointMetadata(getValue(a, Value.Int(0L))))
                        "updateEndpointMetadataFromLocalSources" -> Value.from(instance.updateEndpointMetadataFromLocalSources(getValue(a, Value.Int(0L))))
                        "isAuthoritySameType" -> Value.from(instance.isAuthoritySameType(getValue(a, Value.Int(0L))))
                        "getEndpointMetadataFromConfig" -> Value.from(instance.getEndpointMetadataFromConfig())
                        "getEndpointMetadataFromNetwork" -> Value.from(instance.getEndpointMetadataFromNetwork())
                        "getEndpointMetadataFromHardcodedValues" -> Value.from(instance.getEndpointMetadataFromHardcodedValues())
                        "updateMetadataWithRegionalInformation" -> Value.from(instance.updateMetadataWithRegionalInformation(getValue(a, Value.Int(0L))))
                        "updateCloudDiscoveryMetadata" -> Value.from(instance.updateCloudDiscoveryMetadata(getValue(a, Value.Int(0L))))
                        "updateCloudDiscoveryMetadataFromLocalSources" -> Value.from(instance.updateCloudDiscoveryMetadataFromLocalSources(getValue(a, Value.Int(0L))))
                        "getCloudDiscoveryMetadataFromConfig" -> Value.from(instance.getCloudDiscoveryMetadataFromConfig())
                        "getCloudDiscoveryMetadataFromNetwork" -> Value.from(instance.getCloudDiscoveryMetadataFromNetwork())
                        "isInKnownAuthorities" -> Value.from(instance.isInKnownAuthorities(getValue(a, Value.Int(0L))))
                        "getPreferredCache" -> Value.from(instance.getPreferredCache())
                        "isAlias" -> Value.from(instance.isAlias(getValue(a, Value.Int(0L))))
                        "isAliasOfKnownMicrosoftAuthority" -> Value.from(instance.isAliasOfKnownMicrosoftAuthority(getValue(a, Value.Int(0L))))
                        "validateIssuer" -> {
                            instance.validateIssuer(getValue(a, Value.Int(0L)))
                            Value.Null
                        }
                        "matchesAuthorityOrigin" -> Value.from(instance.matchesAuthorityOrigin(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L)), getValue(a, Value.Int(3L))))
                        "matchesRegionalMicrosoftHost" -> Value.from(instance.matchesRegionalMicrosoftHost(getValue(a, Value.Int(0L))))
                        "matchesCiamTenantPattern" -> Value.from(instance.matchesCiamTenantPattern(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L))))
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "authorityType" -> Value.from(instance.authorityType())
                        "protocolMode" -> Value.from(instance.protocolMode())
                        "options" -> Value.from(instance.options())
                        "canonicalAuthority" -> Value.from(instance.canonicalAuthority())
                        "canonicalAuthorityUrlComponents" -> Value.from(instance.canonicalAuthorityUrlComponents())
                        "hostnameAndPort" -> Value.from(instance.hostnameAndPort())
                        "tenant" -> Value.from(instance.tenant())
                        "authorizationEndpoint" -> Value.from(instance.authorizationEndpoint())
                        "tokenEndpoint" -> Value.from(instance.tokenEndpoint())
                        "deviceCodeEndpoint" -> Value.from(instance.deviceCodeEndpoint())
                        "endSessionEndpoint" -> Value.from(instance.endSessionEndpoint())
                        "selfSignedJwtAudience" -> Value.from(instance.selfSignedJwtAudience())
                        "jwksUri" -> Value.from(instance.jwksUri())
                        "defaultOpenIdConfigurationEndpoint" -> Value.from(instance.defaultOpenIdConfigurationEndpoint())
                        "_canonicalAuthority" -> instance.canonicalAuthority.clone()
                        "_canonicalAuthorityUrlComponents" -> instance.canonicalAuthorityUrlComponents.clone()
                        "networkInterface" -> instance.networkInterface.clone()
                        "cacheManager" -> instance.cacheManager.clone()
                        "authorityOptions" -> instance.authorityOptions.clone()
                        "metadata" -> instance.metadata.clone()
                        "regionDiscovery" -> instance.regionDiscovery.clone()
                        "regionDiscoveryMetadata" -> instance.regionDiscoveryMetadata.clone()
                        "logger" -> instance.logger.clone()
                        "performanceClient" -> instance.performanceClient.clone()
                        "correlationId" -> instance.correlationId.clone()
                        "managedIdentity" -> instance.managedIdentity.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "_canonicalAuthority" -> {
                            instance.canonicalAuthority = v
                        }
                        "_canonicalAuthorityUrlComponents" -> {
                            instance.canonicalAuthorityUrlComponents = v
                        }
                        "networkInterface" -> {
                            instance.networkInterface = v
                        }
                        "cacheManager" -> {
                            instance.cacheManager = v
                        }
                        "authorityOptions" -> {
                            instance.authorityOptions = v
                        }
                        "metadata" -> {
                            instance.metadata = v
                        }
                        "regionDiscovery" -> {
                            instance.regionDiscovery = v
                        }
                        "regionDiscoveryMetadata" -> {
                            instance.regionDiscoveryMetadata = v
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
                        "managedIdentity" -> {
                            instance.managedIdentity = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }

        /**
         * * helper function to populate the authority based on azureCloudOptions
         * * @param authorityString
         * * @param azureCloudOptions
         */
        public fun generateAuthority(authorityString: Value, azureCloudOptions: Value): Value {
            var authorityAzureCloudInstance: Value = Value.Null
            if (isTrue(azureCloudOptions) && !isEqual(getValue(azureCloudOptions, Value.Str("azureCloudInstance")), getValue(AZURE_CLOUD_INSTANCE, Value.Str("None")))) {
                var tenant: Value =
                    (if (isTrue(getValue(azureCloudOptions, Value.Str("tenant")))) {
                        getValue(azureCloudOptions, Value.Str("tenant"))
                    } else {
                        getValue(CONSTANTS_NS, Value.Str("DEFAULT_COMMON_TENANT"))
                    })
                authorityAzureCloudInstance = Value.strFrom(RustAllocString.from((getValue(azureCloudOptions, Value.Str("azureCloudInstance"))).toString() + "/" + tenant + "/"))
            }
            return (if (isTrue(authorityAzureCloudInstance)) {
                authorityAzureCloudInstance.clone()
            } else {
                authorityString.clone()
            })
        }

        /**
         * * Creates cloud discovery metadata object from a given host
         * * @param host
         */
        public fun createCloudDiscoveryMetadataFromHost(host: Value): Value =
            run {
                val m26 = Value.mapNew()
                setValue(m26, Value.Str("preferred_network"), Value.from(host.clone()))
                setValue(m26, Value.Str("preferred_cache"), Value.from(host.clone()))
                setValue(m26, Value.Str("aliases"), Value.from(Value.arrayFrom(listOf(Value.from(host)))))
                m26
            }

        /**
         * * Checks whether the provided host is that of a public cloud authority
         * *
         * * @param authority string
         * * @returns bool
         */
        public fun isPublicCloudAuthority(host: Value): Value = Value.from(isGreaterThanOrEqual(indexOf(getValue(CONSTANTS_NS, Value.Str("KNOWN_PUBLIC_CLOUDS")), host), Value.Int(0L)))

        /**
         * * Rebuild the authority string with the region
         * *
         * * @param host string
         * * @param region string
         */
        public fun buildRegionalAuthorityString(host: Value, region: Value, correlationId: Value, queryString: Value): Value {
            if (!isTrue(isValidRegion(region))) {
                jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("urlParseError")), correlationId))
            }
            // Create and validate a Url string object with the initial authority string
            val authorityUrlInstance = UrlString.new(listOf(Value.from(host), Value.from(correlationId)))
            invokeMethod((authorityUrlInstance), "validateAsUri", listOf())
            val authorityUrlParts: Value = invokeMethod((authorityUrlInstance), "getUrlComponents", listOf())
            var hostNameAndPort: Value = Value.strFrom(RustAllocString.from((region).toString() + "." + (getValue(authorityUrlParts, Value.Str("HostNameAndPort")))))
            if (Authority.isPublicCloudAuthority(getValue(authorityUrlParts, Value.Str("HostNameAndPort"))).asBool() == true) {
                hostNameAndPort = Value.strFrom(RustAllocString.from((region).toString() + "." + (getValue(CONSTANTS_NS, Value.Str("REGIONAL_AUTH_PUBLIC_CLOUD_SUFFIX")))))
            }
            // Include the query string portion of the url
            var url: Value =
                getValue(UrlString.constructAuthorityUriFromObject(run {
                    val m29 = Value.mapNew()
                    mergeObject(m29, (authorityUrlParts))
                    setValue(m29, Value.Str("HostNameAndPort"), Value.from(hostNameAndPort.clone()))
                    m29
                }, correlationId), Value.Str("urlString"))
            // Add the query string if a query string was provided
            if (isTrue(queryString)) {
                return Value.strFrom(RustAllocString.from("$url?$queryString"))
            }
            return url
        }

        /**
         * * Replace the endpoints in the metadata object with their regional equivalents.
         * *
         * * @param metadata OpenIdConfigResponse
         * * @param azureRegion string
         */
        public fun replaceWithRegionalInformation(metadata: Value, azureRegion: Value, correlationId: Value): Value {
            var regionalMetadata: Value = run {
                val m31 = Value.mapNew()
                mergeObject(m31, (metadata))
                m31
            }
            setValue(regionalMetadata, Value.Str("authorization_endpoint"), Authority.buildRegionalAuthorityString(getValue(regionalMetadata, Value.Str("authorization_endpoint")), azureRegion, correlationId, Value.Null))
            setValue(regionalMetadata, Value.Str("token_endpoint"), Authority.buildRegionalAuthorityString(getValue(regionalMetadata, Value.Str("token_endpoint")), azureRegion, correlationId, Value.Null))
            if (isTrue(getValue(regionalMetadata, Value.Str("end_session_endpoint")))) {
                setValue(regionalMetadata, Value.Str("end_session_endpoint"), Authority.buildRegionalAuthorityString(getValue(regionalMetadata, Value.Str("end_session_endpoint")), azureRegion, correlationId, Value.Null))
            }
            return regionalMetadata
        }

        /**
         * * Transform CIAM_AUTHORIY as per the below rules:
         * * If no path segments found and it is a CIAM authority (hostname ends with .ciamlogin.com), then transform it
         * *
         * * NOTE: The transformation path should go away once STS supports CIAM with the format: `tenantIdorDomain.ciamlogin.com`
         * * `ciamlogin.com` can also change in the future and we should accommodate the same
         * *
         * * @param authority
         */
        public fun transformCIAMAuthority(authority: Value, correlationId: Value): Value {
            var ciamAuthority: Value = authority.clone()
            val authorityUrl = UrlString.new(listOf(Value.from(authority), Value.from(correlationId)))
            val authorityUrlComponents: Value = invokeMethod((authorityUrl), "getUrlComponents", listOf())
            // check if transformation is needed
            if (isEqual(Value.Int(getValue(authorityUrlComponents, Value.Str("PathSegments")).len().toLong()), Value.Int(0L)) && isTrue((endsWith(getValue(authorityUrlComponents, Value.Str("HostNameAndPort")), getValue(CONSTANTS_NS, Value.Str("CIAM_AUTH_URL")))))) {
                var tenantIdOrDomain: Value =
                    ((split(getValue(authorityUrlComponents, Value.Str("HostNameAndPort")), Value.Str("."))
                        .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null)
                ciamAuthority = Value.strFrom(RustAllocString.from((ciamAuthority).toString() + tenantIdOrDomain + (getValue(CONSTANTS_NS, Value.Str("AAD_TENANT_DOMAIN_SUFFIX")))))
            }
            return ciamAuthority
        }
    }
}

/**
 * * Extract tenantId from authority
 */
public fun getTenantFromAuthorityString(authority: Value, correlationId: Value): Value {
    val authorityUrl = UrlString.new(listOf(Value.from(authority), Value.from(correlationId)))
    val authorityUrlComponents: Value = invokeMethod((authorityUrl), "getUrlComponents", listOf())
    var tenantId: Value =
        toLowerCase(((slice(getValue(authorityUrlComponents, Value.Str("PathSegments")), Value.Int(-1L), Value.Null)
            .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null))
    run {
        val matchVal = (tenantId)
        when {
            matchVal == (getValue(getValue(CONSTANTS_NS, Value.Str("AADAuthority")), Value.Str("COMMON"))) -> {}
            matchVal == (getValue(getValue(CONSTANTS_NS, Value.Str("AADAuthority")), Value.Str("ORGANIZATIONS"))) -> {}
            matchVal == (getValue(getValue(CONSTANTS_NS, Value.Str("AADAuthority")), Value.Str("CONSUMERS"))) -> {
                return Value.Null
            }
            else -> {
                return tenantId
            }
        }
    }
    return Value.Null
}

public fun formatAuthorityUri(authorityUri: Value): Value =
    (if (isTrue((endsWith(authorityUri, getValue(CONSTANTS_NS, Value.Str("FORWARD_SLASH")))))) {
        authorityUri.clone()
    } else {
        Value.strFrom(RustAllocString.from((authorityUri).toString() + (getValue(CONSTANTS_NS, Value.Str("FORWARD_SLASH")))))
    })

public fun buildStaticAuthorityOptions(authOptions: Value): Value {
    val rawCloudDiscoveryMetadata: Value = getValue(authOptions, Value.Str("cloudDiscoveryMetadata"))
    var cloudDiscoveryMetadata: Value = Value.Null
    if (isTrue(rawCloudDiscoveryMetadata)) {
        val tryResult =
            tsTry({
                cloudDiscoveryMetadata = jsonParse(rawCloudDiscoveryMetadata)
            })
        if (tryResult != null) {
            jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("invalidCloudDiscoveryMetadata")), Value.Str("")))
        }
    }
    return run {
        val m32 = Value.mapNew()
        setValue(m32, Value.Str("canonicalAuthority"), Value.from((if (isTrue(getValue(authOptions, Value.Str("authority")))) {
            formatAuthorityUri(getValue(authOptions, Value.Str("authority")))
        } else {
            Value.Null
        })))
        setValue(m32, Value.Str("knownAuthorities"), Value.from(getValue(authOptions, Value.Str("knownAuthorities"))))
        setValue(m32, Value.Str("cloudDiscoveryMetadata"), Value.from(cloudDiscoveryMetadata.clone()))
        m32
    }
}

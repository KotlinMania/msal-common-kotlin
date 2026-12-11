// port-lint: source constants/AADServerParamKeys.rs
package io.github.kotlinmania.msal.common.constants.aadserverparamkeys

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

//
// Copyright (c) Microsoft Corporation. All rights reserved.
// Licensed under the MIT License.
//
public val CLIENT_ID: Value = Value.Str("client_id")

public val REDIRECT_URI: Value = Value.Str("redirect_uri")

public val RESPONSE_TYPE: Value = Value.Str("response_type")

public val RESPONSE_MODE: Value = Value.Str("response_mode")

public val GRANT_TYPE: Value = Value.Str("grant_type")

public val CLAIMS: Value = Value.Str("claims")

public val SCOPE: Value = Value.Str("scope")

public val ERROR: Value = Value.Str("error")

public val ERROR_DESCRIPTION: Value = Value.Str("error_description")

public val ACCESS_TOKEN: Value = Value.Str("access_token")

public val ID_TOKEN: Value = Value.Str("id_token")

public val REFRESH_TOKEN: Value = Value.Str("refresh_token")

public val EXPIRES_IN: Value = Value.Str("expires_in")

public val REFRESH_TOKEN_EXPIRES_IN: Value = Value.Str("refresh_token_expires_in")

public val STATE: Value = Value.Str("state")

public val NONCE: Value = Value.Str("nonce")

public val PROMPT: Value = Value.Str("prompt")

public val SESSION_STATE: Value = Value.Str("session_state")

public val CLIENT_INFO: Value = Value.Str("client_info")

public val CODE: Value = Value.Str("code")

public val CODE_CHALLENGE: Value = Value.Str("code_challenge")

public val CODE_CHALLENGE_METHOD: Value = Value.Str("code_challenge_method")

public val CODE_VERIFIER: Value = Value.Str("code_verifier")

public val CLIENT_REQUEST_ID: Value = Value.Str("client-request-id")

public val X_CLIENT_SKU: Value = Value.Str("x-client-SKU")

public val X_CLIENT_VER: Value = Value.Str("x-client-VER")

public val X_CLIENT_OS: Value = Value.Str("x-client-OS")

public val X_CLIENT_CPU: Value = Value.Str("x-client-CPU")

public val X_CLIENT_CURR_TELEM: Value = Value.Str("x-client-current-telemetry")

public val X_CLIENT_LAST_TELEM: Value = Value.Str("x-client-last-telemetry")

public val X_MS_LIB_CAPABILITY: Value = Value.Str("x-ms-lib-capability")

public val X_APP_NAME: Value = Value.Str("x-app-name")

public val X_APP_VER: Value = Value.Str("x-app-ver")

public val POST_LOGOUT_URI: Value = Value.Str("post_logout_redirect_uri")

public val ID_TOKEN_HINT: Value = Value.Str("id_token_hint")

public val DEVICE_CODE: Value = Value.Str("device_code")

public val CLIENT_SECRET: Value = Value.Str("client_secret")

public val CLIENT_ASSERTION: Value = Value.Str("client_assertion")

public val CLIENT_ASSERTION_TYPE: Value = Value.Str("client_assertion_type")

public val TOKEN_TYPE: Value = Value.Str("token_type")

public val REQ_CNF: Value = Value.Str("req_cnf")

public val DPOP_JKT: Value = Value.Str("dpop_jkt")

public val OBO_ASSERTION: Value = Value.Str("assertion")

public val REQUESTED_TOKEN_USE: Value = Value.Str("requested_token_use")

public val ON_BEHALF_OF: Value = Value.Str("on_behalf_of")

public val FOCI: Value = Value.Str("foci")

public val CCS_HEADER: Value = Value.Str("X-AnchorMailbox")

public val RETURN_SPA_CODE: Value = Value.Str("return_spa_code")

public val NATIVE_BROKER: Value = Value.Str("nativebroker")

public val LOGOUT_HINT: Value = Value.Str("logout_hint")

public val SID: Value = Value.Str("sid")

public val LOGIN_HINT: Value = Value.Str("login_hint")

public val DOMAIN_HINT: Value = Value.Str("domain_hint")

public val X_CLIENT_EXTRA_SKU: Value = Value.Str("x-client-xtra-sku")

public val BROKER_CLIENT_ID: Value = Value.Str("brk_client_id")

public val BROKER_REDIRECT_URI: Value = Value.Str("brk_redirect_uri")

public val INSTANCE_AWARE: Value = Value.Str("instance_aware")

public val EAR_JWK: Value = Value.Str("ear_jwk")

public val EAR_JWE_CRYPTO: Value = Value.Str("ear_jwe_crypto")

public val RESOURCE: Value = Value.Str("resource")

public val CLI_DATA: Value = Value.Str("clidata")

public val USER_FEDERATED_IDENTITY_CREDENTIAL: Value = Value.Str("user_federated_identity_credential")

public val USERNAME: Value = Value.Str("username")

public val USER_ID: Value = Value.Str("user_id")

public val FMI_PATH: Value = Value.Str("fmi_path")

public val ATTRIBUTE_TOKENS: Value = Value.Str("attribute_tokens")

/**
 * * Popup-origin-check-done. Signals to the STS that the client verified the
 * * popup cannot be reached by an untrusted window, so the
 * * Cross-Origin-Opener-Policy response header may be omitted.
 */
public val POPUP_ORIGIN_CHECK_DONE: Value = Value.Str("pocd")

public val AAD_SERVER_PARAM_KEYS_NS: Value =
    run {
        val m = Value.mapNew()
        setValue(m, Value.Str("CLIENT_ID"), Value.from(CLIENT_ID.clone()))
        setValue(m, Value.Str("REDIRECT_URI"), Value.from(REDIRECT_URI.clone()))
        setValue(m, Value.Str("RESPONSE_TYPE"), Value.from(RESPONSE_TYPE.clone()))
        setValue(m, Value.Str("RESPONSE_MODE"), Value.from(RESPONSE_MODE.clone()))
        setValue(m, Value.Str("GRANT_TYPE"), Value.from(GRANT_TYPE.clone()))
        setValue(m, Value.Str("CLAIMS"), Value.from(CLAIMS.clone()))
        setValue(m, Value.Str("SCOPE"), Value.from(SCOPE.clone()))
        setValue(m, Value.Str("ERROR"), Value.from(ERROR.clone()))
        setValue(m, Value.Str("ERROR_DESCRIPTION"), Value.from(ERROR_DESCRIPTION.clone()))
        setValue(m, Value.Str("ACCESS_TOKEN"), Value.from(ACCESS_TOKEN.clone()))
        setValue(m, Value.Str("ID_TOKEN"), Value.from(ID_TOKEN.clone()))
        setValue(m, Value.Str("REFRESH_TOKEN"), Value.from(REFRESH_TOKEN.clone()))
        setValue(m, Value.Str("EXPIRES_IN"), Value.from(EXPIRES_IN.clone()))
        setValue(m, Value.Str("REFRESH_TOKEN_EXPIRES_IN"), Value.from(REFRESH_TOKEN_EXPIRES_IN.clone()))
        setValue(m, Value.Str("STATE"), Value.from(STATE.clone()))
        setValue(m, Value.Str("NONCE"), Value.from(NONCE.clone()))
        setValue(m, Value.Str("PROMPT"), Value.from(PROMPT.clone()))
        setValue(m, Value.Str("SESSION_STATE"), Value.from(SESSION_STATE.clone()))
        setValue(m, Value.Str("CLIENT_INFO"), Value.from(CLIENT_INFO.clone()))
        setValue(m, Value.Str("CODE"), Value.from(CODE.clone()))
        setValue(m, Value.Str("CODE_CHALLENGE"), Value.from(CODE_CHALLENGE.clone()))
        setValue(m, Value.Str("CODE_CHALLENGE_METHOD"), Value.from(CODE_CHALLENGE_METHOD.clone()))
        setValue(m, Value.Str("CODE_VERIFIER"), Value.from(CODE_VERIFIER.clone()))
        setValue(m, Value.Str("CLIENT_REQUEST_ID"), Value.from(CLIENT_REQUEST_ID.clone()))
        setValue(m, Value.Str("X_CLIENT_SKU"), Value.from(X_CLIENT_SKU.clone()))
        setValue(m, Value.Str("X_CLIENT_VER"), Value.from(X_CLIENT_VER.clone()))
        setValue(m, Value.Str("X_CLIENT_OS"), Value.from(X_CLIENT_OS.clone()))
        setValue(m, Value.Str("X_CLIENT_CPU"), Value.from(X_CLIENT_CPU.clone()))
        setValue(m, Value.Str("X_CLIENT_CURR_TELEM"), Value.from(X_CLIENT_CURR_TELEM.clone()))
        setValue(m, Value.Str("X_CLIENT_LAST_TELEM"), Value.from(X_CLIENT_LAST_TELEM.clone()))
        setValue(m, Value.Str("X_MS_LIB_CAPABILITY"), Value.from(X_MS_LIB_CAPABILITY.clone()))
        setValue(m, Value.Str("X_APP_NAME"), Value.from(X_APP_NAME.clone()))
        setValue(m, Value.Str("X_APP_VER"), Value.from(X_APP_VER.clone()))
        setValue(m, Value.Str("POST_LOGOUT_URI"), Value.from(POST_LOGOUT_URI.clone()))
        setValue(m, Value.Str("ID_TOKEN_HINT"), Value.from(ID_TOKEN_HINT.clone()))
        setValue(m, Value.Str("DEVICE_CODE"), Value.from(DEVICE_CODE.clone()))
        setValue(m, Value.Str("CLIENT_SECRET"), Value.from(CLIENT_SECRET.clone()))
        setValue(m, Value.Str("CLIENT_ASSERTION"), Value.from(CLIENT_ASSERTION.clone()))
        setValue(m, Value.Str("CLIENT_ASSERTION_TYPE"), Value.from(CLIENT_ASSERTION_TYPE.clone()))
        setValue(m, Value.Str("TOKEN_TYPE"), Value.from(TOKEN_TYPE.clone()))
        setValue(m, Value.Str("REQ_CNF"), Value.from(REQ_CNF.clone()))
        setValue(m, Value.Str("DPOP_JKT"), Value.from(DPOP_JKT.clone()))
        setValue(m, Value.Str("OBO_ASSERTION"), Value.from(OBO_ASSERTION.clone()))
        setValue(m, Value.Str("REQUESTED_TOKEN_USE"), Value.from(REQUESTED_TOKEN_USE.clone()))
        setValue(m, Value.Str("ON_BEHALF_OF"), Value.from(ON_BEHALF_OF.clone()))
        setValue(m, Value.Str("FOCI"), Value.from(FOCI.clone()))
        setValue(m, Value.Str("CCS_HEADER"), Value.from(CCS_HEADER.clone()))
        setValue(m, Value.Str("RETURN_SPA_CODE"), Value.from(RETURN_SPA_CODE.clone()))
        setValue(m, Value.Str("NATIVE_BROKER"), Value.from(NATIVE_BROKER.clone()))
        setValue(m, Value.Str("LOGOUT_HINT"), Value.from(LOGOUT_HINT.clone()))
        setValue(m, Value.Str("SID"), Value.from(SID.clone()))
        setValue(m, Value.Str("LOGIN_HINT"), Value.from(LOGIN_HINT.clone()))
        setValue(m, Value.Str("DOMAIN_HINT"), Value.from(DOMAIN_HINT.clone()))
        setValue(m, Value.Str("X_CLIENT_EXTRA_SKU"), Value.from(X_CLIENT_EXTRA_SKU.clone()))
        setValue(m, Value.Str("BROKER_CLIENT_ID"), Value.from(BROKER_CLIENT_ID.clone()))
        setValue(m, Value.Str("BROKER_REDIRECT_URI"), Value.from(BROKER_REDIRECT_URI.clone()))
        setValue(m, Value.Str("INSTANCE_AWARE"), Value.from(INSTANCE_AWARE.clone()))
        setValue(m, Value.Str("EAR_JWK"), Value.from(EAR_JWK.clone()))
        setValue(m, Value.Str("EAR_JWE_CRYPTO"), Value.from(EAR_JWE_CRYPTO.clone()))
        setValue(m, Value.Str("RESOURCE"), Value.from(RESOURCE.clone()))
        setValue(m, Value.Str("CLI_DATA"), Value.from(CLI_DATA.clone()))
        setValue(m, Value.Str("USER_FEDERATED_IDENTITY_CREDENTIAL"), Value.from(USER_FEDERATED_IDENTITY_CREDENTIAL.clone()))
        setValue(m, Value.Str("USERNAME"), Value.from(USERNAME.clone()))
        setValue(m, Value.Str("USER_ID"), Value.from(USER_ID.clone()))
        setValue(m, Value.Str("FMI_PATH"), Value.from(FMI_PATH.clone()))
        setValue(m, Value.Str("ATTRIBUTE_TOKENS"), Value.from(ATTRIBUTE_TOKENS.clone()))
        setValue(m, Value.Str("POPUP_ORIGIN_CHECK_DONE"), Value.from(POPUP_ORIGIN_CHECK_DONE.clone()))
        m
    }

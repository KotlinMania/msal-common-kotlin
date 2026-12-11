package io.github.kotlinmania.msal.common

import io.github.kotlinmania.msal.common.crypto.dpopproofgenerator.normalizeHtm
import io.github.kotlinmania.msal.common.crypto.dpopproofgenerator.normalizeHtu
import io.github.kotlinmania.msal.common.url.urlstring.UrlString
import io.github.kotlinmania.msal.common.utils.stringutils.StringUtils
import io.github.kotlinmania.msal.common.utils.timeutils.isTokenExpired
import io.github.kotlinmania.msal.common.utils.timeutils.nowSeconds
import io.github.kotlinmania.msal.common.utils.urlutils.getDeserializedResponse
import io.github.kotlinmania.msal.common.utils.urlutils.mapToQueryString
import io.github.kotlinmania.msal.common.utils.urlutils.stripLeadingHashOrQuery
import io.github.kotlinmania.tsruntime.Value
import io.github.kotlinmania.tsruntime.getValue
import io.github.kotlinmania.tsruntime.invokeMethod
import io.github.kotlinmania.tsruntime.isTrue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MsalCommonBehaviorTest {
    @Test
    fun urlUtilsStripDeserializeAndQueryString() {
        assertEquals(
            "code=abc&state=123",
            stripLeadingHashOrQuery(Value.Str("#code=abc&state=123")).toJsString(),
        )
        assertEquals(
            "code=abc&state=123",
            stripLeadingHashOrQuery(Value.Str("?code=abc&state=123")).toJsString(),
        )
        val deserialized = getDeserializedResponse(Value.Str("#code=xyz&state=s1&session_state=ss"))
        assertEquals("xyz", getValue(deserialized, Value.Str("code")).toJsString())
        assertEquals("s1", getValue(deserialized, Value.Str("state")).toJsString())

        val params =
            Value.Map(
                linkedMapOf(
                    "client_id" to Value.Str("cid-1"),
                    "scope" to Value.Str("openid profile"),
                ),
            )
        val qs = mapToQueryString(params).toJsString()
        assertTrue(qs.contains("client_id=cid-1"), "Expected client_id in query string: $qs")
        assertTrue(qs.contains("scope=openid"), "Expected scope in query string: $qs")
    }

    @Test
    fun urlStringCanonicalization() {
        val url = UrlString.new(listOf(Value.Str("https://LOGIN.MicrosoftOnline.com/common")))
        val canonical = invokeMethod(url, "urlString", emptyList())
        assertEquals(
            "https://login.microsoftonline.com/common/",
            getValue(url, Value.Str("urlString")).toJsString(),
        )
        val parts = invokeMethod(url, "getUrlComponents", emptyList())
        assertEquals("https:", getValue(parts, Value.Str("Protocol")).toJsString())
        assertEquals("login.microsoftonline.com", getValue(parts, Value.Str("HostNameAndPort")).toJsString())
        assertTrue(canonical == Value.Null || canonical.toJsString().isNotEmpty())
    }

    @Test
    fun stringUtilsAndTimeUtilsBehavior() {
        assertTrue(isTrue(StringUtils.isEmptyObj(Value.Null)))
        assertTrue(isTrue(StringUtils.isEmptyObj(Value.Str("{}"))))
        assertFalse(isTrue(StringUtils.isEmptyObj(Value.Str("""{"a":1}"""))))

        val now = nowSeconds().toJsDouble()
        assertTrue(isTrue(isTokenExpired(Value.Str((now.toLong() - 600).toString()), Value.Int(300L))))
        assertFalse(isTrue(isTokenExpired(Value.Str((now.toLong() + 3600).toString()), Value.Int(300L))))
    }

    @Test
    fun dpopNormalization() {
        assertEquals("POST", normalizeHtm(Value.Str("post"), Value.Str("corr-1")).toJsString())
        assertEquals(
            "https://graph.microsoft.com/v1.0/me",
            normalizeHtu(Value.Str("https://GRAPH.Microsoft.com/v1.0/me?foo=bar#frag"), Value.Str("corr-1")).toJsString(),
        )
    }
}

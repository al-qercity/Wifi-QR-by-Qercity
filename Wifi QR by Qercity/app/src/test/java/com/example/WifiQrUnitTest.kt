package com.example

import androidx.compose.ui.graphics.Color
import com.example.export.QrExportHelper
import com.example.model.SecurityType
import com.example.qr.WifiQrEncoder
import com.example.ui.theme.DarkInk
import com.example.ui.theme.DefaultAccentColor
import com.example.ui.theme.PrimaryTextWhite
import com.example.ui.theme.SurfaceRaised
import com.example.ui.theme.colorToHex
import com.example.ui.theme.contrastInkFor
import com.example.ui.theme.contrastRatio
import com.example.ui.theme.readableAccentOnDark
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WifiQrUnitTest {

    @Test
    fun escapeWifiField_escapesAllSpecialCharactersWithoutDoubleEscaping() {
        val raw = """a\b;c,d:e"f"""
        val escaped = WifiQrEncoder.escapeWifiField(raw)
        assertEquals("""a\\b\;c\,d\:e\"f""", escaped)
    }

    @Test
    fun buildWifiPayload_wpaAndHiddenTrue_matchesSpec() {
        val payload = WifiQrEncoder.buildWifiPayload(
            ssid = "Home;Net",
            password = """p:a,s\s"1""",
            securityType = SecurityType.WPA_WPA2,
            isHidden = true,
        )
        assertEquals("""WIFI:T:WPA;S:Home\;Net;P:p\:a\,s\\s\"1;H:true;;""", payload)
    }

    @Test
    fun buildWifiPayload_wpa3UsesSae() {
        val payload = WifiQrEncoder.buildWifiPayload(
            ssid = "Office",
            password = "secret",
            securityType = SecurityType.WPA3,
            isHidden = false,
        )
        assertEquals("WIFI:T:SAE;S:Office;P:secret;H:false;;", payload)
    }

    @Test
    fun buildWifiPayload_wepUsesWep() {
        val payload = WifiQrEncoder.buildWifiPayload(
            ssid = "Legacy",
            password = "12345",
            securityType = SecurityType.WEP,
            isHidden = false,
        )
        assertEquals("WIFI:T:WEP;S:Legacy;P:12345;H:false;;", payload)
    }

    @Test
    fun buildWifiPayload_noneOmitsPasswordField() {
        val payload = WifiQrEncoder.buildWifiPayload(
            ssid = "CafeGuest",
            password = "should-be-ignored",
            securityType = SecurityType.NONE,
            isHidden = false,
        )
        assertEquals("WIFI:T:nopass;S:CafeGuest;H:false;;", payload)
        assertFalse(payload.contains(";P:"))
    }

    @Test
    fun contrastInkFor_selectsReadableForeground() {
        assertEquals(DarkInk, contrastInkFor(DefaultAccentColor))
        assertEquals(PrimaryTextWhite, contrastInkFor(Color(0xFF141840)))
        assertEquals(PrimaryTextWhite, contrastInkFor(Color.Black))
        assertEquals(DarkInk, contrastInkFor(Color.White))
    }

    @Test
    fun readableAccentOnDark_boostsVeryDarkColor() {
        val adjusted = readableAccentOnDark(Color(0xFF101014), SurfaceRaised)
        assertTrue(contrastRatio(adjusted, SurfaceRaised) >= 4.2)
    }

    @Test
    fun colorToHex_formatsUppercaseRgb() {
        assertEquals("#FFD600", colorToHex(DefaultAccentColor))
        assertEquals("#000000", colorToHex(Color.Black))
        assertEquals("#FFFFFF", colorToHex(Color.White))
    }

    @Test
    fun sanitizeFileName_handlesSymbolsAndBlanks() {
        assertEquals("My_Home_Wi-Fi", QrExportHelper.sanitizeFileName("My Home/Wi-Fi"))
        assertEquals("network", QrExportHelper.sanitizeFileName("///"))
    }
}

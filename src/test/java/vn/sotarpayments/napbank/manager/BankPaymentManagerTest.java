package vn.sotarpayments.napbank.manager;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BankPaymentManagerTest {

    @Test
    void normalizeZaloPayCookie_should_clean_and_preserve_cookie_pairs() {
        String raw = "Cookie: _ttp=abc; _clck=1%5E2; has_device_id=0; _ga=1; ; zalo_oauth=xyz; _ga=1; zlp_token=token ";

        String normalized = BankPaymentManager.normalizeZaloPayCookie(raw);

        assertEquals("_ttp=abc; _clck=1^2; has_device_id=0; _ga=1; zalo_oauth=xyz; zlp_token=token", normalized);
    }

    @Test
    void buildVietQrPayload_should_create_local_transfer_payload_with_crc() {
        String payload = BankPaymentManager.buildVietQrPayload(
                "970422", "123456789", 100000L, "KP12345", "Nguyễn Văn A");

        assertEquals("000201010212", payload.substring(0, 12));
        assertTrue(payload.contains("5303704"));
        assertTrue(payload.contains("5406100000"));
        assertTrue(payload.contains("5802VN"));
        assertTrue(payload.contains("5912NGUYEN VAN A"));
        assertEquals(String.format("%04X", crc16(payload.substring(0, payload.length() - 4))),
            payload.substring(payload.length() - 4));
    }

    @Test
    void buildVietQrPayload_should_reject_missing_transfer_details() {
        assertEquals("", BankPaymentManager.buildVietQrPayload("970422", "", 100000L, "KP123", "TEST"));
    }

    @Test
    void buildVietQrPayload_should_accept_sepay_bank_alias() {
        String payload = BankPaymentManager.buildVietQrPayload("MBBank", "123456789", 100000L, "KP12345", "TEST");

        assertFalse(payload.isBlank());
        assertTrue(payload.contains("06970422"));
    }

    @Test
    void buildMapQrContent_should_replace_payos_image_url_with_local_payload_when_details_exist() {
        String payload = BankPaymentManager.buildMapQrContent(
                "https://img.vietqr.io/image/970422-123456789-qr_only.png?amount=100000",
                "970422", "123456789", 100000L, "KP12345", "TEST ACCOUNT");

        assertTrue(payload.startsWith("000201"));
        assertFalse(payload.startsWith("https://"));
    }

    @Test
    void buildMapQrContent_should_parse_vietqr_url_when_payos_details_are_missing() {
        String payload = BankPaymentManager.buildMapQrContent(
                "https://img.vietqr.io/image/970422-123456789-qr_only.png?amount=100000&addInfo=KP12345&accountName=TEST%20ACCOUNT",
                "", "", 0L, "", "");

        assertTrue(payload.startsWith("000201"));
        assertTrue(payload.contains("5406100000"));
        assertTrue(payload.contains("KP12345"));
        assertFalse(payload.startsWith("https://"));
    }

    private int crc16(String value) {
        int crc = 0xFFFF;
        for (byte current : value.getBytes(java.nio.charset.StandardCharsets.US_ASCII)) {
            crc ^= (current & 0xFF) << 8;
            for (int bit = 0; bit < 8; bit++) {
                crc = (crc & 0x8000) != 0 ? (crc << 1) ^ 0x1021 : crc << 1;
                crc &= 0xFFFF;
            }
        }
        return crc;
    }
}

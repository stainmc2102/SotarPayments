package vn.sotarpayments.napbank.renderer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentRendererTest {

    @Test
    void normalizeVietQrUrl_should_convert_compact_image_to_qr_only_variant() {
        String url = "https://img.vietqr.io/image/970422-123456789-compact2.png?amount=100000&addInfo=hello";

        assertEquals(
                "https://img.vietqr.io/image/970422-123456789-qr_only.png?amount=100000&addInfo=hello",
                PaymentRenderer.normalizeVietQrUrl(url)
        );
    }

    @Test
    void isRemoteImageUrl_should_only_match_image_endpoints_not_checkout_links() {
        assertEquals(true, PaymentRenderer.isRemoteImageUrl(
                "https://img.vietqr.io/image/970422-123456789-qr_only.png?amount=100000"));
        assertEquals(false, PaymentRenderer.isRemoteImageUrl("https://payos.vn/web/checkout/123"));
    }
}

package cart.service.CartServiceApp.PaymentService.Enums;

public enum RazorpayWebhookEventType {
    PAYMENT_CAPTURED("payment.captured"),
    PAYMENT_FAILED("payment.failed"),
    ORDER_PAID("order.paid"),
    REFUND_CREATED("refund.created"),
    REFUND_PROCESSED("refund.processed"),
    REFUND_FAILED("refund.failed");

    private final String eventName;

    RazorpayWebhookEventType(String eventName) {
        this.eventName = eventName;
    }

    public String getEventName() {
        return eventName;
    }
}


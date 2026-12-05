package cart.service.CartServiceApp.PaymentService.Service;

import cart.service.CartServiceApp.PaymentService.DTO.*;
import cart.service.CartServiceApp.PaymentService.Enums.PaymentStatus;
import cart.service.CartServiceApp.PaymentService.Enums.RefundStatus;

import java.util.List;

public interface PaymentService {

    // Core Razorpay payment flows
    PaymentResponseDTO initiatePayment(Long userId, InitiatePaymentRequestDTO request);

    PaymentResponseDTO verifyPaymentMetadata(VerifyPaymentRequestDTO request);

    PaymentStatusUpdateDTO pollPaymentStatus(String orderId);

    void pollPendingPayments();

    // Payment queries
    PaymentResponseDTO getPaymentById(String paymentId);

    PaymentResponseDTO getPaymentByOrderId(String orderId);

    PaymentResponseDTO getPaymentByOrderNumber(String orderNumber);

    List<PaymentResponseDTO> getPaymentsByUserId(Long userId);

    List<PaymentResponseDTO> getPaymentsByStatus(PaymentStatus status);

    // Saved payment methods
    PaymentMethodDetailsResponseDTO savePaymentMethodDetails(Long userId, PaymentMethodDetailsRequestDTO request);

    List<PaymentMethodDetailsResponseDTO> getUserPaymentMethods(Long userId);

    PaymentMethodDetailsResponseDTO setDefaultPaymentMethod(Long userId, String methodDetailsId);

    void deletePaymentMethodDetails(Long userId, String methodDetailsId);

    // Transactions & status history
    List<PaymentTransactionDTO> getTransactionsByPaymentId(String paymentId);

    List<PaymentTransactionDTO> getTransactionsByOrderId(String orderId);

    List<PaymentTransactionDTO> getTransactionsByUserId(Long userId);

    PaymentTransactionDTO getTransactionByNumber(String transactionNumber);

    List<PaymentStatusHistoryDTO> getStatusHistoryByPaymentId(String paymentId);

    List<PaymentStatusHistoryDTO> getStatusHistoryByOrderId(String orderId);

    // Webhooks
    PaymentWebhookEventDTO handleRazorpayWebhook(String rawPayload, String razorpaySignature, String eventId);

    List<PaymentWebhookEventDTO> getWebhookEventsByOrderId(String orderId);

    List<PaymentWebhookEventDTO> getWebhookEventsByPaymentId(String paymentId);

    // Refunds
    RefundResponseDTO initiateRefund(Long userId, RefundRequestDTO request);

    RefundResponseDTO getRefundById(String refundId);

    List<RefundResponseDTO> getRefundsByPaymentId(String paymentId);

    List<RefundResponseDTO> getRefundsByOrderId(String orderId);

    List<RefundResponseDTO> getRefundsByUserId(Long userId);

    RefundResponseDTO updateRefundStatus(String refundId, RefundStatus status, String failureReason);
}


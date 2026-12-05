package cart.service.CartServiceApp.PaymentService.Mapper;

import cart.service.CartServiceApp.PaymentService.DTO.*;
import cart.service.CartServiceApp.PaymentService.Entity.*;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class PaymentMapper {

    public PaymentResponseDTO toPaymentResponseDTO(Payment payment, String razorpayKeyId) {
        if (payment == null) {
            return null;
        }
        return PaymentResponseDTO.builder()
                .id(payment.getId())
                .paymentNumber(payment.getPaymentNumber())
                .orderId(payment.getOrderId())
                .orderNumber(payment.getOrderNumber())
                .userId(payment.getUserId())
                .totalAmount(payment.getTotalAmount())
                .paidAmount(payment.getPaidAmount())
                .refundedAmount(payment.getRefundedAmount())
                .currency(payment.getCurrency())
                .paymentMethod(payment.getPaymentMethod())
                .paymentStatus(payment.getPaymentStatus())
                .gatewayName(payment.getGatewayName())
                .gatewayTransactionId(payment.getGatewayTransactionId())
                .gatewayOrderId(payment.getGatewayOrderId())
                .gatewayPaymentId(payment.getGatewayPaymentId())
                .gatewaySignature(payment.getGatewaySignature())
                .razorpayKeyId(razorpayKeyId)
                .failureReason(payment.getFailureReason())
                .paymentInitiatedAt(payment.getPaymentInitiatedAt())
                .paymentCompletedAt(payment.getPaymentCompletedAt())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }

    public List<PaymentResponseDTO> toPaymentResponseDTOList(List<Payment> payments, String razorpayKeyId) {
        if (payments == null || payments.isEmpty()) {
            return Collections.emptyList();
        }
        return payments.stream()
                .map(p -> toPaymentResponseDTO(p, razorpayKeyId))
                .toList();
    }

    public PaymentStatusUpdateDTO toPaymentStatusUpdateDTO(Payment payment, String orderStatus, String message) {
        if (payment == null) {
            return null;
        }
        return PaymentStatusUpdateDTO.builder()
                .paymentId(payment.getId())
                .orderId(payment.getOrderId())
                .orderNumber(payment.getOrderNumber())
                .gatewayOrderId(payment.getGatewayOrderId())
                .gatewayPaymentId(payment.getGatewayPaymentId())
                .paymentStatus(payment.getPaymentStatus())
                .orderStatus(orderStatus)
                .message(message)
                .updatedAt(payment.getUpdatedAt())
                .build();
    }

    public PaymentMethodDetails toPaymentMethodDetailsEntity(PaymentMethodDetailsRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        PaymentMethodDetails details = new PaymentMethodDetails();
        details.setUserId(dto.getUserId());
        details.setPaymentMethod(dto.getPaymentMethod());
        details.setProviderName(dto.getProviderName());
        details.setMaskedAccountNumber(dto.getMaskedAccountNumber());
        details.setMaskedCardNumber(dto.getMaskedCardNumber());
        details.setCardNetwork(dto.getCardNetwork());
        details.setUpiIdMasked(dto.getUpiIdMasked());
        details.setIsDefault(dto.getIsDefault());
        return details;
    }

    public PaymentMethodDetailsResponseDTO toPaymentMethodDetailsResponseDTO(PaymentMethodDetails entity) {
        if (entity == null) {
            return null;
        }
        return PaymentMethodDetailsResponseDTO.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .paymentMethod(entity.getPaymentMethod())
                .providerName(entity.getProviderName())
                .maskedAccountNumber(entity.getMaskedAccountNumber())
                .maskedCardNumber(entity.getMaskedCardNumber())
                .cardNetwork(entity.getCardNetwork())
                .upiIdMasked(entity.getUpiIdMasked())
                .isDefault(entity.getIsDefault())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public List<PaymentMethodDetailsResponseDTO> toPaymentMethodDetailsResponseDTOList(List<PaymentMethodDetails> list) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        return list.stream().map(this::toPaymentMethodDetailsResponseDTO).toList();
    }

    public PaymentStatusHistoryDTO toPaymentStatusHistoryDTO(PaymentStatusHistory entity) {
        if (entity == null) {
            return null;
        }
        return PaymentStatusHistoryDTO.builder()
                .id(entity.getId())
                .paymentId(entity.getPaymentId())
                .orderId(entity.getOrderId())
                .oldStatus(entity.getOldStatus())
                .newStatus(entity.getNewStatus())
                .remarks(entity.getRemarks())
                .source(entity.getSource())
                .changedAt(entity.getChangedAt())
                .build();
    }

    public List<PaymentStatusHistoryDTO> toPaymentStatusHistoryDTOList(List<PaymentStatusHistory> list) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        return list.stream().map(this::toPaymentStatusHistoryDTO).toList();
    }

    public PaymentTransactionDTO toPaymentTransactionDTO(PaymentTransaction entity) {
        if (entity == null) {
            return null;
        }
        return PaymentTransactionDTO.builder()
                .id(entity.getId())
                .paymentId(entity.getPaymentId())
                .orderId(entity.getOrderId())
                .userId(entity.getUserId())
                .transactionNumber(entity.getTransactionNumber())
                .paymentMethod(entity.getPaymentMethod())
                .transactionStatus(entity.getTransactionStatus())
                .amount(entity.getAmount())
                .currency(entity.getCurrency())
                .gatewayName(entity.getGatewayName())
                .gatewayTransactionId(entity.getGatewayTransactionId())
                .gatewayOrderId(entity.getGatewayOrderId())
                .gatewayPaymentId(entity.getGatewayPaymentId())
                .failureCode(entity.getFailureCode())
                .failureMessage(entity.getFailureMessage())
                .initiatedAt(entity.getInitiatedAt())
                .completedAt(entity.getCompletedAt())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    public List<PaymentTransactionDTO> toPaymentTransactionDTOList(List<PaymentTransaction> list) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        return list.stream().map(this::toPaymentTransactionDTO).toList();
    }

    public PaymentWebhookEventDTO toPaymentWebhookEventDTO(PaymentWebhookEvent entity) {
        if (entity == null) {
            return null;
        }
        return PaymentWebhookEventDTO.builder()
                .id(entity.getId())
                .gatewayEventId(entity.getGatewayEventId())
                .gatewayName(entity.getGatewayName())
                .paymentId(entity.getPaymentId())
                .orderId(entity.getOrderId())
                .eventType(entity.getEventType())
                .payload(entity.getPayload())
                .processed(entity.getProcessed())
                .processingError(entity.getProcessingError())
                .receivedAt(entity.getReceivedAt())
                .processedAt(entity.getProcessedAt())
                .build();
    }

    public List<PaymentWebhookEventDTO> toPaymentWebhookEventDTOList(List<PaymentWebhookEvent> list) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        return list.stream().map(this::toPaymentWebhookEventDTO).toList();
    }

    public RefundResponseDTO toRefundResponseDTO(Refund entity) {
        if (entity == null) {
            return null;
        }
        return RefundResponseDTO.builder()
                .id(entity.getId())
                .refundNumber(entity.getRefundNumber())
                .paymentId(entity.getPaymentId())
                .orderId(entity.getOrderId())
                .userId(entity.getUserId())
                .refundAmount(entity.getRefundAmount())
                .currency(entity.getCurrency())
                .refundStatus(entity.getRefundStatus())
                .refundReason(entity.getRefundReason())
                .gatewayName(entity.getGatewayName())
                .gatewayRefundId(entity.getGatewayRefundId())
                .gatewayTransactionId(entity.getGatewayTransactionId())
                .failureReason(entity.getFailureReason())
                .requestedAt(entity.getRequestedAt())
                .processedAt(entity.getProcessedAt())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public List<RefundResponseDTO> toRefundResponseDTOList(List<Refund> list) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        return list.stream().map(this::toRefundResponseDTO).toList();
    }
}


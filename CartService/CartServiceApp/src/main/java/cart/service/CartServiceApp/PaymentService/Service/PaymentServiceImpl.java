package cart.service.CartServiceApp.PaymentService.Service;

import cart.service.CartServiceApp.OrderService.DTO.OrderItemResponseDTO;
import cart.service.CartServiceApp.OrderService.DTO.OrderResponseDTO;
import cart.service.CartServiceApp.OrderService.DTO.UpdateOrderStatusRequestDTO;
import cart.service.CartServiceApp.OrderService.DTO.UpdatePaymentDetailsRequestDTO;
import cart.service.CartServiceApp.OrderService.Enums.OrderStatus;
import cart.service.CartServiceApp.OrderService.Enums.UpdatedByRole;
import cart.service.CartServiceApp.OrderService.Service.OrderService;
import cart.service.CartServiceApp.PaymentService.DTO.*;
import cart.service.CartServiceApp.PaymentService.Entity.*;
import cart.service.CartServiceApp.PaymentService.Enums.*;
import cart.service.CartServiceApp.PaymentService.Mapper.PaymentMapper;
import cart.service.CartServiceApp.PaymentService.Repository.*;
import cart.service.CartServiceApp.Service.CartService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private static final String PAYMENT_WS_TOPIC_PREFIX = "/topic/payment-status/";

    private final PaymentRepository paymentRepository;
    private final PaymentMethodDetailsRepository paymentMethodDetailsRepository;
    private final PaymentStatusHistoryRepository paymentStatusHistoryRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final PaymentWebhookEventRepository paymentWebhookEventRepository;
    private final RefundRepository refundRepository;
    private final PaymentMapper paymentMapper;
    private final RazorpayClientService razorpayClientService;
    private final OrderService orderService;
    private final CartService cartService;
    private final SimpMessagingTemplate messagingTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public PaymentResponseDTO initiatePayment(Long userId, InitiatePaymentRequestDTO request) {
        if (request == null || request.getOrderId() == null || request.getOrderId().isBlank()) {
            throw new IllegalArgumentException("orderId is required to initiate payment");
        }

        OrderResponseDTO order = orderService.getOrderById(request.getOrderId());
        if (paymentRepository.existsByOrderIdAndPaymentStatus(order.getId(), PaymentStatus.SUCCESS)) {
            throw new IllegalStateException("Order is already paid: " + order.getId());
        }

        Long effectiveUserId = userId != null ? userId : (request.getUserId() != null ? request.getUserId() : order.getUserId());
        String currency = request.getCurrency() != null ? request.getCurrency() : "INR";
        BigDecimal totalAmount = order.getFinalAmount() != null ? order.getFinalAmount() : order.getTotalAmount();

        String paymentNumber = generateUniquePaymentNumber();
        JsonNode razorpayOrder = razorpayClientService.createRazorpayOrder(totalAmount, currency, paymentNumber);
        String razorpayOrderId = razorpayOrder.path("id").asText();

        Instant now = Instant.now();
        Payment payment = new Payment();
        payment.setPaymentNumber(paymentNumber);
        payment.setOrderId(order.getId());
        payment.setOrderNumber(order.getOrderNumber());
        payment.setUserId(effectiveUserId);
        payment.setTotalAmount(totalAmount);
        payment.setPaidAmount(BigDecimal.ZERO);
        payment.setRefundedAmount(BigDecimal.ZERO);
        payment.setCurrency(currency);
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setPaymentStatus(PaymentStatus.INITIATED);
        payment.setGatewayName(PaymentGateway.RAZORPAY.name());
        payment.setGatewayOrderId(razorpayOrderId);
        payment.setPaymentInitiatedAt(now);
        payment.setCreatedAt(now);
        payment.setUpdatedAt(now);

        Payment savedPayment = paymentRepository.save(payment);

        recordTransaction(savedPayment, PaymentStatus.INITIATED, null, null, null);
        recordStatusHistory(savedPayment.getId(), savedPayment.getOrderId(),
                PaymentStatus.CREATED, PaymentStatus.INITIATED,
                "Razorpay order created: " + razorpayOrderId, PaymentHistorySource.SYSTEM);

        orderService.updatePaymentDetails(order.getId(), UpdatePaymentDetailsRequestDTO.builder()
                .paymentStatus(PaymentStatus.INITIATED)
                .paymentMethod(request.getPaymentMethod())
                .paymentId(savedPayment.getId())
                .build());

        publishPaymentStatusUpdate(savedPayment, order.getOrderStatus(), "Payment initiated with Razorpay");
        return paymentMapper.toPaymentResponseDTO(savedPayment, razorpayClientService.getKeyId());
    }

    @Override
    public PaymentResponseDTO verifyPaymentMetadata(VerifyPaymentRequestDTO request) {
        if (request == null || request.getRazorpayOrderId() == null || request.getRazorpayPaymentId() == null) {
            throw new IllegalArgumentException("razorpayOrderId and razorpayPaymentId are required");
        }

        Payment payment = paymentRepository.findByGatewayOrderId(request.getRazorpayOrderId())
                .orElseGet(() -> paymentRepository.findByOrderId(request.getOrderId())
                        .orElseThrow(() -> new RuntimeException("Payment not found for order")));

        if (payment.getPaymentStatus() == PaymentStatus.SUCCESS) {
            return paymentMapper.toPaymentResponseDTO(payment, razorpayClientService.getKeyId());
        }

        boolean signatureValid = razorpayClientService.verifyPaymentSignature(
                request.getRazorpayOrderId(),
                request.getRazorpayPaymentId(),
                request.getRazorpaySignature()
        );

        if (!signatureValid) {
            markPaymentFailed(payment, request.getRazorpayPaymentId(),
                    "SIGNATURE_MISMATCH", "Razorpay signature verification failed",
                    PaymentHistorySource.CLIENT_VERIFY);
            throw new SecurityException("Invalid Razorpay payment signature");
        }

        if (request.getPaymentMethod() != null) {
            payment.setPaymentMethod(request.getPaymentMethod());
        }
        payment.setGatewaySignature(request.getRazorpaySignature());

        Payment completed = markPaymentSucceeded(
                payment,
                request.getRazorpayPaymentId(),
                request.getRazorpayPaymentId(),
                PaymentHistorySource.CLIENT_VERIFY,
                "Razorpay metadata signature verified"
        );
        return paymentMapper.toPaymentResponseDTO(completed, razorpayClientService.getKeyId());
    }

    @Override
    public PaymentStatusUpdateDTO pollPaymentStatus(String orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found for orderId: " + orderId));

        if (isTerminalStatus(payment.getPaymentStatus())) {
            OrderResponseDTO order = orderService.getOrderById(orderId);
            PaymentStatusUpdateDTO update = paymentMapper.toPaymentStatusUpdateDTO(
                    payment, order.getOrderStatus(), "Payment status: " + payment.getPaymentStatus());
            messagingTemplate.convertAndSend(PAYMENT_WS_TOPIC_PREFIX + orderId, update);
            return update;
        }

        if (payment.getGatewayOrderId() != null && razorpayClientService.isConfigured()) {
            try {
                JsonNode paymentsResponse = razorpayClientService.fetchOrderPayments(payment.getGatewayOrderId());
                JsonNode items = paymentsResponse.path("items");
                if (items.isArray()) {
                    for (JsonNode item : items) {
                        String rzStatus = item.path("status").asText("");
                        String rzPaymentId = item.path("id").asText(null);
                        if ("captured".equalsIgnoreCase(rzStatus)) {
                            Payment completed = markPaymentSucceeded(
                                    payment,
                                    rzPaymentId,
                                    rzPaymentId,
                                    PaymentHistorySource.WEBSOCKET_POLL,
                                    "Payment captured via Razorpay polling"
                            );
                            OrderResponseDTO order = orderService.getOrderById(orderId);
                            return paymentMapper.toPaymentStatusUpdateDTO(
                                    completed, order.getOrderStatus(), "Payment captured");
                        } else if ("failed".equalsIgnoreCase(rzStatus)) {
                            String errorDesc = item.path("error_description").asText("Payment failed at Razorpay");
                            String errorCode = item.path("error_code").asText("RAZORPAY_FAILED");
                            Payment failed = markPaymentFailed(
                                    payment,
                                    rzPaymentId,
                                    errorCode,
                                    errorDesc,
                                    PaymentHistorySource.WEBSOCKET_POLL
                            );
                            OrderResponseDTO order = orderService.getOrderById(orderId);
                            return paymentMapper.toPaymentStatusUpdateDTO(
                                    failed, order.getOrderStatus(), errorDesc);
                        }
                    }
                }
            } catch (Exception ex) {
                log.warn("Error polling Razorpay for order {}: {}", orderId, ex.getMessage());
            }
        }

        OrderResponseDTO order = orderService.getOrderById(orderId);
        PaymentStatusUpdateDTO update = paymentMapper.toPaymentStatusUpdateDTO(
                payment, order.getOrderStatus(), "Payment still " + payment.getPaymentStatus());
        messagingTemplate.convertAndSend(PAYMENT_WS_TOPIC_PREFIX + orderId, update);
        return update;
    }

    @Scheduled(fixedDelay = 10000)
    @Override
    public void pollPendingPayments() {
        if (!razorpayClientService.isConfigured()) {
            return;
        }
        List<Payment> pendingPayments = paymentRepository.findByPaymentStatusIn(
                List.of(PaymentStatus.INITIATED, PaymentStatus.PENDING, PaymentStatus.PROCESSING)
        );
        for (Payment payment : pendingPayments) {
            if (payment.getOrderId() != null && payment.getGatewayOrderId() != null) {
                try {
                    pollPaymentStatus(payment.getOrderId());
                } catch (Exception ex) {
                    log.debug("Scheduled poll skipped for order {}: {}", payment.getOrderId(), ex.getMessage());
                }
            }
        }
    }

    @Override
    public PaymentResponseDTO getPaymentById(String paymentId) {
        return paymentMapper.toPaymentResponseDTO(findPaymentOrThrow(paymentId), razorpayClientService.getKeyId());
    }

    @Override
    public PaymentResponseDTO getPaymentByOrderId(String orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found for orderId: " + orderId));
        return paymentMapper.toPaymentResponseDTO(payment, razorpayClientService.getKeyId());
    }

    @Override
    public PaymentResponseDTO getPaymentByOrderNumber(String orderNumber) {
        Payment payment = paymentRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new RuntimeException("Payment not found for orderNumber: " + orderNumber));
        return paymentMapper.toPaymentResponseDTO(payment, razorpayClientService.getKeyId());
    }

    @Override
    public List<PaymentResponseDTO> getPaymentsByUserId(Long userId) {
        return paymentMapper.toPaymentResponseDTOList(
                paymentRepository.findByUserIdOrderByCreatedAtDesc(userId),
                razorpayClientService.getKeyId()
        );
    }

    @Override
    public List<PaymentResponseDTO> getPaymentsByStatus(PaymentStatus status) {
        return paymentMapper.toPaymentResponseDTOList(
                paymentRepository.findByPaymentStatus(status),
                razorpayClientService.getKeyId()
        );
    }

    @Override
    public PaymentMethodDetailsResponseDTO savePaymentMethodDetails(Long userId, PaymentMethodDetailsRequestDTO request) {
        PaymentMethodDetails entity = paymentMapper.toPaymentMethodDetailsEntity(request);
        Long effectiveUserId = userId != null ? userId : request.getUserId();
        entity.setUserId(effectiveUserId);

        if (Boolean.TRUE.equals(entity.getIsDefault())) {
            paymentMethodDetailsRepository.findByUserIdAndIsDefaultTrue(effectiveUserId)
                    .ifPresent(existing -> {
                        existing.setIsDefault(false);
                        existing.setUpdatedAt(Instant.now());
                        paymentMethodDetailsRepository.save(existing);
                    });
        }

        Instant now = Instant.now();
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return paymentMapper.toPaymentMethodDetailsResponseDTO(paymentMethodDetailsRepository.save(entity));
    }

    @Override
    public List<PaymentMethodDetailsResponseDTO> getUserPaymentMethods(Long userId) {
        return paymentMapper.toPaymentMethodDetailsResponseDTOList(
                paymentMethodDetailsRepository.findByUserIdOrderByCreatedAtDesc(userId)
        );
    }

    @Override
    public PaymentMethodDetailsResponseDTO setDefaultPaymentMethod(Long userId, String methodDetailsId) {
        PaymentMethodDetails target = paymentMethodDetailsRepository.findByIdAndUserId(methodDetailsId, userId)
                .orElseThrow(() -> new RuntimeException("Payment method not found"));

        paymentMethodDetailsRepository.findByUserIdAndIsDefaultTrue(userId)
                .ifPresent(existing -> {
                    existing.setIsDefault(false);
                    existing.setUpdatedAt(Instant.now());
                    paymentMethodDetailsRepository.save(existing);
                });

        target.setIsDefault(true);
        target.setUpdatedAt(Instant.now());
        return paymentMapper.toPaymentMethodDetailsResponseDTO(paymentMethodDetailsRepository.save(target));
    }

    @Override
    public void deletePaymentMethodDetails(Long userId, String methodDetailsId) {
        PaymentMethodDetails target = paymentMethodDetailsRepository.findByIdAndUserId(methodDetailsId, userId)
                .orElseThrow(() -> new RuntimeException("Payment method not found"));
        paymentMethodDetailsRepository.delete(target);
    }

    @Override
    public List<PaymentTransactionDTO> getTransactionsByPaymentId(String paymentId) {
        return paymentMapper.toPaymentTransactionDTOList(
                paymentTransactionRepository.findByPaymentIdOrderByCreatedAtDesc(paymentId)
        );
    }

    @Override
    public List<PaymentTransactionDTO> getTransactionsByOrderId(String orderId) {
        return paymentMapper.toPaymentTransactionDTOList(
                paymentTransactionRepository.findByOrderIdOrderByCreatedAtDesc(orderId)
        );
    }

    @Override
    public List<PaymentTransactionDTO> getTransactionsByUserId(Long userId) {
        return paymentMapper.toPaymentTransactionDTOList(
                paymentTransactionRepository.findByUserIdOrderByCreatedAtDesc(userId)
        );
    }

    @Override
    public PaymentTransactionDTO getTransactionByNumber(String transactionNumber) {
        PaymentTransaction tx = paymentTransactionRepository.findByTransactionNumber(transactionNumber)
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + transactionNumber));
        return paymentMapper.toPaymentTransactionDTO(tx);
    }

    @Override
    public List<PaymentStatusHistoryDTO> getStatusHistoryByPaymentId(String paymentId) {
        return paymentMapper.toPaymentStatusHistoryDTOList(
                paymentStatusHistoryRepository.findByPaymentIdOrderByChangedAtDesc(paymentId)
        );
    }

    @Override
    public List<PaymentStatusHistoryDTO> getStatusHistoryByOrderId(String orderId) {
        return paymentMapper.toPaymentStatusHistoryDTOList(
                paymentStatusHistoryRepository.findByOrderIdOrderByChangedAtDesc(orderId)
        );
    }

    @Override
    public PaymentWebhookEventDTO handleRazorpayWebhook(String rawPayload, String razorpaySignature, String eventId) {
        if (!razorpayClientService.verifyWebhookSignature(rawPayload, razorpaySignature)) {
            throw new SecurityException("Invalid Razorpay webhook signature");
        }

        if (eventId != null && paymentWebhookEventRepository.existsByGatewayEventId(eventId)) {
            return paymentMapper.toPaymentWebhookEventDTO(
                    paymentWebhookEventRepository.findByGatewayEventId(eventId).orElseThrow()
            );
        }

        Instant now = Instant.now();
        PaymentWebhookEvent webhookEvent = new PaymentWebhookEvent();
        webhookEvent.setGatewayEventId(eventId != null ? eventId : UUID.randomUUID().toString());
        webhookEvent.setGatewayName(PaymentGateway.RAZORPAY.name());
        webhookEvent.setPayload(rawPayload);
        webhookEvent.setProcessed(false);
        webhookEvent.setReceivedAt(now);

        try {
            JsonNode root = objectMapper.readTree(rawPayload);
            String eventType = root.path("event").asText("");
            webhookEvent.setEventType(eventType);

            JsonNode paymentEntity = root.path("payload").path("payment").path("entity");
            String rzOrderId = paymentEntity.path("order_id").asText(null);
            String rzPaymentId = paymentEntity.path("id").asText(null);

            if (rzOrderId != null) {
                paymentRepository.findByGatewayOrderId(rzOrderId).ifPresent(payment -> {
                    webhookEvent.setPaymentId(payment.getId());
                    webhookEvent.setOrderId(payment.getOrderId());

                    if ("payment.captured".equalsIgnoreCase(eventType) || "order.paid".equalsIgnoreCase(eventType)) {
                        markPaymentSucceeded(payment, rzPaymentId, rzPaymentId,
                                PaymentHistorySource.WEBHOOK, "Webhook event: " + eventType);
                    } else if ("payment.failed".equalsIgnoreCase(eventType)) {
                        String reason = paymentEntity.path("error_description").asText("Payment failed via webhook");
                        String code = paymentEntity.path("error_code").asText("WEBHOOK_FAILED");
                        markPaymentFailed(payment, rzPaymentId, code, reason, PaymentHistorySource.WEBHOOK);
                    }
                });
            }

            webhookEvent.setProcessed(true);
            webhookEvent.setProcessedAt(Instant.now());
        } catch (Exception ex) {
            webhookEvent.setProcessingError(ex.getMessage());
        }

        return paymentMapper.toPaymentWebhookEventDTO(paymentWebhookEventRepository.save(webhookEvent));
    }

    @Override
    public List<PaymentWebhookEventDTO> getWebhookEventsByOrderId(String orderId) {
        return paymentMapper.toPaymentWebhookEventDTOList(
                paymentWebhookEventRepository.findByOrderIdOrderByReceivedAtDesc(orderId)
        );
    }

    @Override
    public List<PaymentWebhookEventDTO> getWebhookEventsByPaymentId(String paymentId) {
        return paymentMapper.toPaymentWebhookEventDTOList(
                paymentWebhookEventRepository.findByPaymentIdOrderByReceivedAtDesc(paymentId)
        );
    }

    @Override
    public RefundResponseDTO initiateRefund(Long userId, RefundRequestDTO request) {
        Payment payment = request.getPaymentId() != null
                ? findPaymentOrThrow(request.getPaymentId())
                : paymentRepository.findByOrderId(request.getOrderId())
                .orElseThrow(() -> new RuntimeException("Payment not found for refund"));

        if (payment.getPaymentStatus() != PaymentStatus.SUCCESS && payment.getPaymentStatus() != PaymentStatus.PARTIALLY_REFUNDED) {
            throw new IllegalStateException("Refund only allowed for successful payments");
        }

        BigDecimal refundAmount = request.getRefundAmount() != null ? request.getRefundAmount() : payment.getPaidAmount();
        Instant now = Instant.now();

        Refund refund = new Refund();
        refund.setRefundNumber("REF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        refund.setPaymentId(payment.getId());
        refund.setOrderId(payment.getOrderId());
        refund.setUserId(userId != null ? userId : payment.getUserId());
        refund.setRefundAmount(refundAmount);
        refund.setCurrency(payment.getCurrency());
        refund.setRefundStatus(RefundStatus.REQUESTED);
        refund.setRefundReason(request.getRefundReason());
        refund.setGatewayName(PaymentGateway.RAZORPAY.name());
        refund.setRequestedAt(now);
        refund.setCreatedAt(now);
        refund.setUpdatedAt(now);

        if (payment.getGatewayPaymentId() != null && razorpayClientService.isConfigured()) {
            JsonNode rzRefund = razorpayClientService.createRefund(
                    payment.getGatewayPaymentId(), refundAmount, request.getRefundReason());
            refund.setGatewayRefundId(rzRefund.path("id").asText(null));
            refund.setRefundStatus(RefundStatus.PROCESSING);
        }

        Refund savedRefund = refundRepository.save(refund);

        PaymentStatus oldStatus = payment.getPaymentStatus();
        payment.setPaymentStatus(PaymentStatus.REFUND_PENDING);
        payment.setUpdatedAt(Instant.now());
        paymentRepository.save(payment);

        recordStatusHistory(payment.getId(), payment.getOrderId(), oldStatus,
                PaymentStatus.REFUND_PENDING, "Refund initiated: " + savedRefund.getRefundNumber(),
                PaymentHistorySource.SYSTEM);

        orderService.updatePaymentDetails(payment.getOrderId(), UpdatePaymentDetailsRequestDTO.builder()
                .paymentStatus(PaymentStatus.REFUND_PENDING)
                .paymentId(payment.getId())
                .build());

        return paymentMapper.toRefundResponseDTO(savedRefund);
    }

    @Override
    public RefundResponseDTO getRefundById(String refundId) {
        Refund refund = refundRepository.findById(refundId)
                .orElseThrow(() -> new RuntimeException("Refund not found: " + refundId));
        return paymentMapper.toRefundResponseDTO(refund);
    }

    @Override
    public List<RefundResponseDTO> getRefundsByPaymentId(String paymentId) {
        return paymentMapper.toRefundResponseDTOList(refundRepository.findByPaymentIdOrderByCreatedAtDesc(paymentId));
    }

    @Override
    public List<RefundResponseDTO> getRefundsByOrderId(String orderId) {
        return paymentMapper.toRefundResponseDTOList(refundRepository.findByOrderIdOrderByCreatedAtDesc(orderId));
    }

    @Override
    public List<RefundResponseDTO> getRefundsByUserId(Long userId) {
        return paymentMapper.toRefundResponseDTOList(refundRepository.findByUserIdOrderByCreatedAtDesc(userId));
    }

    @Override
    public RefundResponseDTO updateRefundStatus(String refundId, RefundStatus status, String failureReason) {
        Refund refund = refundRepository.findById(refundId)
                .orElseThrow(() -> new RuntimeException("Refund not found: " + refundId));
        refund.setRefundStatus(status);
        refund.setFailureReason(failureReason);
        refund.setUpdatedAt(Instant.now());
        if (status == RefundStatus.SUCCESS) {
            refund.setProcessedAt(Instant.now());
            Payment payment = findPaymentOrThrow(refund.getPaymentId());
            BigDecimal prevRefunded = payment.getRefundedAmount() != null ? payment.getRefundedAmount() : BigDecimal.ZERO;
            BigDecimal newRefunded = prevRefunded.add(refund.getRefundAmount());
            payment.setRefundedAmount(newRefunded);
            PaymentStatus nextStatus = newRefunded.compareTo(payment.getPaidAmount()) >= 0
                    ? PaymentStatus.REFUNDED
                    : PaymentStatus.PARTIALLY_REFUNDED;
            PaymentStatus oldStatus = payment.getPaymentStatus();
            payment.setPaymentStatus(nextStatus);
            payment.setUpdatedAt(Instant.now());
            paymentRepository.save(payment);

            recordStatusHistory(payment.getId(), payment.getOrderId(), oldStatus, nextStatus,
                    "Refund completed: " + refund.getRefundNumber(), PaymentHistorySource.SYSTEM);

            orderService.updatePaymentDetails(payment.getOrderId(), UpdatePaymentDetailsRequestDTO.builder()
                    .paymentStatus(nextStatus)
                    .paymentId(payment.getId())
                    .build());
        }
        return paymentMapper.toRefundResponseDTO(refundRepository.save(refund));
    }

    private Payment markPaymentSucceeded(
            Payment payment,
            String gatewayPaymentId,
            String gatewayTransactionId,
            PaymentHistorySource source,
            String remarks) {
        if (payment.getPaymentStatus() == PaymentStatus.SUCCESS) {
            return payment;
        }

        PaymentStatus oldStatus = payment.getPaymentStatus();
        Instant now = Instant.now();

        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        payment.setPaidAmount(payment.getTotalAmount());
        payment.setGatewayPaymentId(gatewayPaymentId);
        payment.setGatewayTransactionId(gatewayTransactionId);
        payment.setPaymentCompletedAt(now);
        payment.setUpdatedAt(now);

        Payment saved = paymentRepository.save(payment);

        recordTransaction(saved, PaymentStatus.SUCCESS, gatewayTransactionId, null, null);
        recordStatusHistory(saved.getId(), saved.getOrderId(), oldStatus, PaymentStatus.SUCCESS, remarks, source);

        // Wire to OrderService: update payment details & confirm order
        orderService.updatePaymentDetails(saved.getOrderId(), UpdatePaymentDetailsRequestDTO.builder()
                .paymentStatus(PaymentStatus.SUCCESS)
                .paymentMethod(saved.getPaymentMethod())
                .paymentId(saved.getId())
                .build());

        OrderResponseDTO updatedOrder = orderService.updateOrderStatus(saved.getOrderId(),
                UpdateOrderStatusRequestDTO.builder()
                        .newStatus(OrderStatus.CONFIRMED)
                        .remarks("Order confirmed after payment completion (" + source.name() + ")")
                        .updatedBy(saved.getUserId())
                        .updatedByRole(UpdatedByRole.SYSTEM)
                        .build());

        // Remove purchased items from user's cart
        removePurchasedItemsFromCart(updatedOrder);

        // Notify WebSocket subscribers
        publishPaymentStatusUpdate(saved, updatedOrder.getOrderStatus(), "Payment completed successfully");
        return saved;
    }

    private Payment markPaymentFailed(
            Payment payment,
            String gatewayPaymentId,
            String failureCode,
            String failureReason,
            PaymentHistorySource source) {
        PaymentStatus oldStatus = payment.getPaymentStatus();
        Instant now = Instant.now();

        payment.setPaymentStatus(PaymentStatus.FAILED);
        payment.setGatewayPaymentId(gatewayPaymentId);
        payment.setFailureReason(failureReason);
        payment.setUpdatedAt(now);

        Payment saved = paymentRepository.save(payment);

        recordTransaction(saved, PaymentStatus.FAILED, gatewayPaymentId, failureCode, failureReason);
        recordStatusHistory(saved.getId(), saved.getOrderId(), oldStatus, PaymentStatus.FAILED, failureReason, source);

        orderService.updatePaymentDetails(saved.getOrderId(), UpdatePaymentDetailsRequestDTO.builder()
                .paymentStatus(PaymentStatus.FAILED)
                .paymentMethod(saved.getPaymentMethod())
                .paymentId(saved.getId())
                .build());

        OrderResponseDTO order = orderService.getOrderById(saved.getOrderId());
        publishPaymentStatusUpdate(saved, order.getOrderStatus(), failureReason);
        return saved;
    }

    private void removePurchasedItemsFromCart(OrderResponseDTO order) {
        if (order == null || order.getUserId() == null || order.getItems() == null || order.getItems().isEmpty()) {
            return;
        }
        for (OrderItemResponseDTO item : order.getItems()) {
            if (item.getProductId() != null) {
                try {
                    cartService.removeItem(order.getUserId(), item.getProductId());
                } catch (Exception ex) {
                    log.warn("Could not remove product {} from user {} cart after payment: {}",
                            item.getProductId(), order.getUserId(), ex.getMessage());
                }
            }
        }
    }

    private void publishPaymentStatusUpdate(Payment payment, String orderStatus, String message) {
        try {
            PaymentStatusUpdateDTO update = paymentMapper.toPaymentStatusUpdateDTO(payment, orderStatus, message);
            messagingTemplate.convertAndSend(PAYMENT_WS_TOPIC_PREFIX + payment.getOrderId(), update);
        } catch (Exception ex) {
            log.warn("Failed to publish WebSocket update for order {}: {}", payment.getOrderId(), ex.getMessage());
        }
    }

    private void recordTransaction(
            Payment payment,
            PaymentStatus status,
            String gatewayTransactionId,
            String failureCode,
            String failureMessage) {
        Instant now = Instant.now();
        PaymentTransaction tx = new PaymentTransaction();
        tx.setPaymentId(payment.getId());
        tx.setOrderId(payment.getOrderId());
        tx.setUserId(payment.getUserId());
        tx.setTransactionNumber("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        tx.setPaymentMethod(payment.getPaymentMethod());
        tx.setTransactionStatus(status);
        tx.setAmount(payment.getTotalAmount());
        tx.setCurrency(payment.getCurrency());
        tx.setGatewayName(payment.getGatewayName());
        tx.setGatewayTransactionId(gatewayTransactionId);
        tx.setGatewayOrderId(payment.getGatewayOrderId());
        tx.setGatewayPaymentId(payment.getGatewayPaymentId());
        tx.setFailureCode(failureCode);
        tx.setFailureMessage(failureMessage);
        tx.setInitiatedAt(payment.getPaymentInitiatedAt());
        if (isTerminalStatus(status)) {
            tx.setCompletedAt(now);
        }
        tx.setCreatedAt(now);
        paymentTransactionRepository.save(tx);
    }

    private void recordStatusHistory(
            String paymentId,
            String orderId,
            PaymentStatus oldStatus,
            PaymentStatus newStatus,
            String remarks,
            PaymentHistorySource source) {
        PaymentStatusHistory history = new PaymentStatusHistory();
        history.setPaymentId(paymentId);
        history.setOrderId(orderId);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setRemarks(remarks);
        history.setSource(source.name());
        history.setChangedAt(Instant.now());
        paymentStatusHistoryRepository.save(history);
    }

    private Payment findPaymentOrThrow(String paymentId) {
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found with id: " + paymentId));
    }

    private String generateUniquePaymentNumber() {
        String number;
        do {
            number = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (paymentRepository.existsByPaymentNumber(number));
        return number;
    }

    private boolean isTerminalStatus(PaymentStatus status) {
        return status == PaymentStatus.SUCCESS
                || status == PaymentStatus.FAILED
                || status == PaymentStatus.CANCELLED
                || status == PaymentStatus.EXPIRED
                || status == PaymentStatus.REFUNDED;
    }
}


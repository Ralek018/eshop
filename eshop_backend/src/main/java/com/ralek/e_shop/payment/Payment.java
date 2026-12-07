package com.ralek.e_shop.payment;

import com.ralek.e_shop.order.UserOrder;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "payment_seq")
    @SequenceGenerator(name = "payment_seq", sequenceName = "payment_seq", allocationSize = 50)
    @Column(name = "payment_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private UserOrder order;

    @Enumerated(EnumType.STRING)
    private PaymentProvider provider;

    private String providerOrderId;
    private String providerCaptureId;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    private String failureReason;
    private BigDecimal amount;
    private String currency;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;

    private Instant completedAt;

    public Payment(){}

    public Payment(UserOrder order, PaymentProvider provider,
                   BigDecimal amount, String currency) {
        this.order = order;
        this.provider = provider;
        this.status = PaymentStatus.CREATED;
        this.amount = amount;
        this.currency = currency;
    }

    public Long getId() {
        return id;
    }

    public UserOrder getOrder() {
        return order;
    }

    public PaymentProvider getProvider() {
        return provider;
    }

    public String getProviderOrderId() {
        return providerOrderId;
    }

    public String getProviderCaptureId() {
        return providerCaptureId;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }
}

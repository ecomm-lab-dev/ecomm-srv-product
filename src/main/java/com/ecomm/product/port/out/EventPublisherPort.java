package com.ecomm.product.port.out;

public interface EventPublisherPort {
    void publish(String payload);
}

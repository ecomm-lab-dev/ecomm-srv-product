package com.ecomm.product.domain.event;

import java.util.UUID;

public record CreateStock(UUID productId, String sku) {
}

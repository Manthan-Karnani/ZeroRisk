package com.zerorisk.order.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** What the page sends to buy or sell a stock. There is no price here on purpose: the backend looks it up itself. */
public record OrderRequest(
        @NotBlank(message = "Stock symbol is required.")
        @Size(max = 20, message = "Stock symbol is too long.")
        String symbol,

        @Min(value = 1, message = "Quantity must be at least 1.")
        int quantity
) {
}

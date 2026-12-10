package com.example.backend_fullstack_moviles.productos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

record StockRequest(
    @NotNull @Min(0) @Max(100000) Integer stock
){}

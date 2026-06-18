package com.edu.plataforma.dto;

import java.util.List;

public class CheckoutRequest {
    private List<CartItemDTO> items;

    public List<CartItemDTO> getItems() { return items; }
    public void setItems(List<CartItemDTO> items) { this.items = items; }
}

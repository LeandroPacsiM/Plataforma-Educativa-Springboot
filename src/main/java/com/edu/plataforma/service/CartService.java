package com.edu.plataforma.service;

import com.edu.plataforma.dto.CartItemDTO;
import com.edu.plataforma.model.User;

import java.util.List;
import java.util.Map;

/**
 * Service interface for cart/checkout operations.
 */
public interface CartService {

    Map<String, Object> checkout(User user, List<CartItemDTO> items);
}

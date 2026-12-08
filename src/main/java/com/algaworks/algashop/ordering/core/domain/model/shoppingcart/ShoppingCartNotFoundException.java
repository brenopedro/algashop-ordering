package com.algaworks.algashop.ordering.core.domain.model.shoppingcart;

import com.algaworks.algashop.ordering.core.domain.model.DomainEntityNotFoundException;

import java.util.UUID;

import static com.algaworks.algashop.ordering.core.domain.model.ErrorMessages.ERROR_SHOPPING_CART_NOT_FOUND;

public class ShoppingCartNotFoundException extends DomainEntityNotFoundException {
    public ShoppingCartNotFoundException() {}

    public ShoppingCartNotFoundException(String message) {
        super(message);
    }

    public ShoppingCartNotFoundException(ShoppingCartId shoppingCartId) {
        this(String.format(ERROR_SHOPPING_CART_NOT_FOUND, shoppingCartId));
    }

    public static ShoppingCartNotFoundException ofCustomer(UUID customerId) {
        return new ShoppingCartNotFoundException("Shopping cart not found for customer ID " + customerId + " not found.");
    }
}

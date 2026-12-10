package com.algaworks.algashop.ordering.infrastructure.adapters.in.web.shoppingcart;

import com.algaworks.algashop.ordering.infrastructure.adapters.in.web.AbstractPresentationIT;
import com.algaworks.algashop.ordering.infrastructure.adapters.out.persistence.shoppingcart.ShoppingCartPersistenceEntityRepository;
import com.algaworks.algashop.ordering.utils.AlgaShopResourceUtils;
import org.assertj.core.api.Assertions;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.util.UUID;

@Sql(scripts = "classpath:db/testdata/afterMigrate.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class ShoppingCartControllerIT extends AbstractPresentationIT {

    @Autowired
    private ShoppingCartPersistenceEntityRepository shoppingCartRepository;

    private static final UUID VALID_SHOPPING_CART_ID = UUID.fromString("4f31582a-66e6-4601-a9d3-ff608c2d4461");
    private static final UUID VALID_SHOPPING_CART_ITEM_ID = UUID.fromString("8c9a7d6e-5f4c-3b2a-1c0b-9d8e7f6a5b4c");

    @BeforeEach
    void setup() {
        super.beforeEach();
    }

    @BeforeAll
    static void setupBeforeAll() {
        AbstractPresentationIT.initWireMock();
    }

    @AfterAll
    static void afterAll() {
        AbstractPresentationIT.stopMock();
    }

    @Test
    void shouldGetMyShoppingCart() {
        givenAuthenticated()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .get("/api/v1/customers/me/shopping-cart")
                .then()
                .assertThat()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .statusCode(HttpStatus.OK.value())
                .body("id", Matchers.is(VALID_SHOPPING_CART_ID.toString()));
    }

    @Test
    void shouldListMyShoppingCartItems() {
        givenAuthenticated()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .get("/api/v1/customers/me/shopping-cart/items")
                .then()
                .assertThat()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .statusCode(HttpStatus.OK.value())
                .body("items", Matchers.hasSize(1),
                        "items[0].id", Matchers.is(VALID_SHOPPING_CART_ITEM_ID.toString()));
    }

    @Test
    void shouldAddProductToMyShoppingCart() {
        String json = AlgaShopResourceUtils.readContent("json/add-product-to-shopping-cart.json");

        givenAuthenticated()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(json)
                .when()
                .post("/api/v1/customers/me/shopping-cart/items")
                .then()
                .assertThat()
                .statusCode(HttpStatus.NO_CONTENT.value());

        var shoppingCartPersistenceEntity = shoppingCartRepository.findById(VALID_SHOPPING_CART_ID).orElseThrow();
        Assertions.assertThat(shoppingCartPersistenceEntity.getTotalItems()).isEqualTo(4);
    }

    @Test
    void shouldEmptyMyShoppingCart() {
        givenAuthenticated()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .delete("/api/v1/customers/me/shopping-cart/items")
                .then()
                .assertThat()
                .statusCode(HttpStatus.NO_CONTENT.value());

        var shoppingCartPersistenceEntity = shoppingCartRepository.findById(VALID_SHOPPING_CART_ID).orElseThrow();
        Assertions.assertThat(shoppingCartPersistenceEntity.getTotalItems()).isZero();
        Assertions.assertThat(shoppingCartPersistenceEntity.getItems()).isEmpty();
    }

    @Test
    void shouldRemoveItemFromMyShoppingCart() {
        givenAuthenticated()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .delete("/api/v1/customers/me/shopping-cart/items/{itemId}", VALID_SHOPPING_CART_ITEM_ID)
                .then()
                .assertThat()
                .statusCode(HttpStatus.NO_CONTENT.value());

        var shoppingCartPersistenceEntity = shoppingCartRepository.findById(VALID_SHOPPING_CART_ID).orElseThrow();
        Assertions.assertThat(shoppingCartPersistenceEntity.getItems())
                .noneMatch(item -> VALID_SHOPPING_CART_ITEM_ID.equals(item.getId()));
    }

    @Test
    void shouldReturnForbiddenWhenGettingMyShoppingCartWithoutReadScope() {
        givenAuthenticatedWithNoScopeToken()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .get("/api/v1/customers/me/shopping-cart")
                .then()
                .assertThat()
                .statusCode(HttpStatus.FORBIDDEN.value());
    }
}
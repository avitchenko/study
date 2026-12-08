package tech.inni.study.ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

public class SelenideTests extends SelenideBaseTest {

    private void loginToAdmin() {
        open("/login");
        $("#username").setValue("admin");
        $("#password").setValue("secret123");
        $("button[type='submit']").click();
    }

    @Test
    @DisplayName("2.1. Добавить товар через админку и проверить на витрине")
    public void testAddProductAndCheckOnShowcase() {
        loginToAdmin();

        String uniqueName = "Selenide_Товар_" + System.currentTimeMillis();

        // Заполняем форму
        $("#n-name").setValue(uniqueName);
        $("#n-price").setValue("100");
        $("#add-btn").click();

        // Проверяем, что товар появился в таблице
        $x("//input[@value='" + uniqueName + "']").shouldBe(visible);

        // Переходим на витрину и проверяем наличие товара
        open("/");
        $(".product-card").shouldBe(visible); // Ждем загрузки карточек
        $("body").shouldHave(text(uniqueName));
    }

    @Test
    @DisplayName("2.2. Добавить товар в корзину и проверить, что он там")
    public void testAddToCart() {
        $(".product-card").shouldBe(visible); // Ждем прогрузки карточек

        String firstProductName = $(".product-card h4").getText();

        $("[data-action='add-to-cart']").click();
        $("#open-cart-btn").click();

        $("#cart-items").shouldHave(text(firstProductName));
    }

    @Test
    @DisplayName("2.3. Вход в админку с неверным логином и паролем")
    public void testInvalidAdminLogin() {
        open("/login");
        $("#username").setValue("wrong_user");
        $("#password").setValue("wrong_pass");
        $("button[type='submit']").click();

        String currentUrl = webdriver().driver().url();
        org.junit.jupiter.api.Assertions.assertTrue(currentUrl.contains("login") || currentUrl.contains("error"));
    }

    @Test
    @DisplayName("2.4. Проверить сохранение товаров в корзине после обновления страницы (фиксируем сброс корзины)")
    public void testCartPersistenceAfterRefresh() {
        $(".product-card").shouldBe(visible);

        // Добавляем товар в корзину
        $("[data-action='add-to-cart']").click();

        // Ждем
        $("#cart-count").shouldNotHave(text("0"));
        sleep(1000);

        refresh();

        // Так как корзина сбрасывается, проверяем, что счетчик снова равен 0
        // (Это баг текущей версии приложения)
        $("#cart-count").shouldHave(text("0"));
    }

    @Test
    @DisplayName("2.5. JS Alert при оформлении заказа > 300 руб")
    public void testAlertWhenOrderMoreThan300() {
        $(".product-card").shouldBe(visible);

        $x("//div[contains(@class, 'product-card')][.//h4[text()='Стол']]//button[@data-step='1']").click();
        $x("//div[contains(@class, 'product-card')][.//h4[text()='Стол']]//button[@data-step='1']").click();

        $x("//div[contains(@class, 'product-card')][.//h4[text()='Стол']]//button[@data-action='add-to-cart']").click();

        $("#open-cart-btn").click();
        $("#makeOrder").click();

        String alertText = switchTo().alert().getText();
        org.junit.jupiter.api.Assertions.assertTrue(alertText.contains("лимит") || alertText.contains("превышает"));

        switchTo().alert().accept();
    }
}
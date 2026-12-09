package tech.inni.study.ui;

import com.codeborne.selenide.SelenideElement;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

public class DragAndDropTests extends SelenideBaseTest {

    @Test
    @DisplayName("1.1 Перетащить элемент в корзину с помощью Drag-and-Drop.")
    public void testDragAndDropToCart() {
        $(".product-card").shouldBe(visible);

        String productName = $(".product-card h4").getText();

        executeJavaScript(
                "const source = document.querySelector('.product-card');" +
                        "const target = document.querySelector('#open-cart-btn');" +
                        "const dataTransfer = new DataTransfer();" +

                        "const dragStartEvent = new DragEvent('dragstart', { bubbles: true, cancelable: true, dataTransfer });" +
                        "source.dispatchEvent(dragStartEvent);" +

                        "const dragOverEvent = new DragEvent('dragover', { bubbles: true, cancelable: true, dataTransfer });" +
                        "target.dispatchEvent(dragOverEvent);" +

                        "const dropEvent = new DragEvent('drop', { bubbles: true, cancelable: true, dataTransfer });" +
                        "target.dispatchEvent(dropEvent);" +

                        "const dragEndEvent = new DragEvent('dragend', { bubbles: true, cancelable: true, dataTransfer });" +
                        "source.dispatchEvent(dragEndEvent);"
        );

        $("#open-cart-btn").click();
        $("#cart-items").shouldBe(visible).shouldHave(text(productName));
    }

    @Test
    @DisplayName("1.2 Удалить добавленный элемент из корзины и проверить, что он там больше не отображается.")
    public void testRemoveItemFromCart() {
        $(".product-card").shouldBe(visible);
        String productName = $(".product-card h4").getText();

        $(".product-card [data-action='add-to-cart']").click();

        $("#open-cart-btn").click();

        $("#cart-items").shouldHave(text(productName));

        SelenideElement removeBtn = $x("//div[@id='cart-items']//*[text()='×' or @data-action='remove']");

        removeBtn.click();

        $("#cart-items").shouldNotHave(text(productName));
    }
}
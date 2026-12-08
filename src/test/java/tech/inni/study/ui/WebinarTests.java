package tech.inni.study.ui;

import com.codeborne.selenide.SelenideElement;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static io.restassured.RestAssured.given;

public class WebinarTests extends SelenideBaseTest {

    private Integer testProductId;

    @BeforeEach
    public void setUpApi() {
        // Настраиваем RestAssured
        RestAssured.baseURI = "http://localhost:8080";
        RestAssured.port = 8080;
        testProductId = null;
    }

    // 3.6. Удаление тестовых данных в @AfterEach
    @AfterEach
    public void tearDownApi() {
        if (testProductId != null) {
            given()
                    .auth().basic("admin", "secret123") // Раскомментируйте, если API требует пароль
                    .when()
                    .delete("/goods/" + testProductId)
                    .then()
                    .statusCode(200);
            System.out.println("Товар с ID " + testProductId + " удален через API.");
        }
    }

    // 3.5. Генерация тестовых данных через API
    private void createProductViaApi(String name, int price) {
        testProductId = given()
                .auth().basic("admin", "secret123")
                .contentType(ContentType.JSON)
                .body("{\"name\": \"" + name + "\", \"price\": " + price + "}")
                .when()
                .post("/goods/add")
                .then()
                .statusCode(200)
                .extract()
                .path("data.id"); // Достаем ID из ответа
    }


    @Test
    @DisplayName("3.3. Войти в админку и добавить товар. Проверить уведомление")
    public void testAddProductViaAdmin() {
        open("/login");
        $("#username").setValue("admin");
        $("#password").setValue("secret123");
        $("button[type='submit']").click();

        String uniqueName = "AdminProduct_" + System.currentTimeMillis();

        $("#n-name").setValue(uniqueName);
        $("#n-price").setValue("100");
        $("#add-btn").click();


        $(".toast").shouldBe(visible).shouldHave(text("Товар успешно добавлен"));
    }

    @Test
    @DisplayName("3.4. Отредактировать товар в админке и проверить на витрине")
    public void testEditProduct() {
        String oldName = "СтароеИмя_" + System.currentTimeMillis();
        createProductViaApi(oldName, 100);

        open("/login");
        $("#username").setValue("admin");
        $("#password").setValue("secret123");
        $("button[type='submit']").click();

        String newName = "НовоеИмя_" + System.currentTimeMillis();

        SelenideElement row = $x("//tr[.//input[@value='" + oldName + "']]");

        row.$("input").clear();
        row.$("input").setValue(newName);

        row.$x(".//button[contains(text(), 'Сохранить')]").click();

        sleep(1000);

        open("/");
        $(".product-card").shouldBe(visible);
        $("body").shouldHave(text(newName));
    }

    @Test
    @DisplayName("3.1. Добавить три единицы товара и оплатить (сумма < 300)")
    public void testPayThreeItemsUnder300() {
        String productName = "Дешевый_" + System.currentTimeMillis();
        createProductViaApi(productName, 50);

        open("/");

        $x("//div[contains(@class, 'product-card')][.//h4[text()='" + productName + "']]//button[@data-step='1']").click();
        $x("//div[contains(@class, 'product-card')][.//h4[text()='" + productName + "']]//button[@data-step='1']").click();
        $x("//div[contains(@class, 'product-card')][.//h4[text()='" + productName + "']]//button[@data-action='add-to-cart']").click();

        $("#open-cart-btn").click();
        $("#makeOrder").click();

        $$(".toast").findBy(text("Заказ принят в обработку!")).shouldBe(visible);
    }

    @Test
    @DisplayName("3.2. Добавить несколько разных товаров и проверить общую цену")
    public void testTotalPriceForMultipleProducts() {
        // Создаем два товара через API
        String prod1 = "Товар1_" + System.currentTimeMillis();
        createProductViaApi(prod1, 100);

        String prod2 = "Товар2_" + System.currentTimeMillis();
        createProductViaApi(prod2, 200);

        open("/");

        // Добавляем оба товара в корзину
        $x("//div[contains(@class, 'product-card')][.//h4[text()='" + prod1 + "']]//button[@data-action='add-to-cart']").click();
        $x("//div[contains(@class, 'product-card')][.//h4[text()='" + prod2 + "']]//button[@data-action='add-to-cart']").click();

        // Открываем корзину
        $("#open-cart-btn").click();

        // Проверяем, что итоговая сумма равна 100 + 200 = 300
        $("#total-price").shouldHave(text("300"));
    }
}
package tech.inni.study.ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class SeleniumTests extends SeleniumBaseTest {

    private void loginToAdmin() {
        driver.get("http://localhost:8080/login");
        driver.findElement(By.id("username")).sendKeys("admin");
        driver.findElement(By.id("password")).sendKeys("secret123");
        driver.findElement(By.tagName("button")).click();
    }

    @Test
    @DisplayName("1.1. Добавить товар через админку и проверить на витрине")
    public void testAddProductAndCheckOnShowcase() {
        loginToAdmin();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("n-name")));

        String uniqueName = "Товар_" + System.currentTimeMillis();

        driver.findElement(By.id("n-name")).sendKeys(uniqueName);
        driver.findElement(By.id("n-price")).sendKeys("100");
        driver.findElement(By.id("add-btn")).click();

        // ИЩЕМ ПО АТРИБУТУ
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//input[@value='" + uniqueName + "']")));

        // Переходим на витрину и проверяем
        driver.get("http://localhost:8080/");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("product-card")));

        boolean isProductVisible = driver.getPageSource().contains(uniqueName);
        assertTrue(isProductVisible, "Ошибка: товар '" + uniqueName + "' не найден на витрине!");
    }

    @Test
    @DisplayName("1.2. Добавить товар в корзину и проверить, что он там")
    public void testAddToCart() {
        driver.get("http://localhost:8080/");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("product-card")));

        String firstProductName = driver.findElement(By.cssSelector(".product-card h4")).getText();

        // Ищем кнопку по атрибуту data-action="add-to-cart"
        driver.findElement(By.cssSelector("[data-action='add-to-cart']")).click();
        driver.findElement(By.id("open-cart-btn")).click();

        boolean isProductInCart = driver.getPageSource().contains(firstProductName);
        assertTrue(isProductInCart, "Ошибка: товар '" + firstProductName + "' не появился в корзине!");
    }

    @Test
    @DisplayName("1.3. Вход в админку с неверным логином и паролем")
    public void testInvalidAdminLogin() {
        driver.get("http://localhost:8080/login");

        driver.findElement(By.id("username")).sendKeys("wrong_user");
        driver.findElement(By.id("password")).sendKeys("wrong_pass");
        driver.findElement(By.tagName("button")).click();

        String currentUrl = driver.getCurrentUrl();
        boolean isStillOnLoginPage = currentUrl.contains("login") || currentUrl.contains("error");

        assertTrue(isStillOnLoginPage, "Ошибка: нас пустило в админку с неверным паролем!");
    }

    @Test
    @DisplayName("1.4. Проверить сохранение товаров в корзине после обновления страницы")
    public void testCartPersistenceAfterRefresh() {
        driver.get("http://localhost:8080/");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("product-card")));

        String firstProductName = driver.findElement(By.cssSelector(".product-card h4")).getText();

        // Используем правильный локатор для кнопки
        driver.findElement(By.cssSelector("[data-action='add-to-cart']")).click();

        driver.navigate().refresh();

        wait.until(ExpectedConditions.elementToBeClickable(By.id("open-cart-btn")));
        driver.findElement(By.id("open-cart-btn")).click();

        boolean isProductInCart = driver.getPageSource().contains(firstProductName);
        assertTrue(isProductInCart, "Ошибка: товар пропал из корзины после обновления страницы!");
    }
}
package tech.inni.study.ui;

import com.codeborne.selenide.Configuration;
import org.junit.jupiter.api.BeforeEach;

import static com.codeborne.selenide.Selenide.open;

public class SelenideBaseTest {

    @BeforeEach
    public void setUp() {
        Configuration.baseUrl = "http://localhost:8080";
        Configuration.browser = "chrome";
        Configuration.timeout = 5000;
        Configuration.headless = false;
        open("/");
    }
}
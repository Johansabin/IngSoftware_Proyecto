package pe.edu.unsa.menteencasa.functional;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas funcionales automatizadas de caja negra con Selenium WebDriver
 * sobre el Frontend SPA desacoplado de MenteEnCasa (frontend/index.html).
 */
@Tag("functional")
class MenteEnCasaSpaSeleniumTest {

    private static HttpServer staticServer;
    private static String baseUrl;
    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeAll
    static void iniciarServidorFrontend() throws IOException {
        Path frontendRoot = Path.of("frontend").toAbsolutePath().normalize();
        staticServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        staticServer.createContext("/", exchange -> {
            String rawPath = exchange.getRequestURI().getPath();
            String relative = ("/".equals(rawPath) || rawPath.isBlank()) ? "index.html" : rawPath.substring(1);
            Path target = frontendRoot.resolve(relative).normalize();

            if (!target.startsWith(frontendRoot) || !Files.isRegularFile(target)) {
                exchange.sendResponseHeaders(404, -1);
                exchange.close();
                return;
            }

            byte[] content = Files.readAllBytes(target);
            exchange.getResponseHeaders().set("Content-Type", contentTypeOf(relative));
            exchange.sendResponseHeaders(200, content.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(content);
            }
        });
        staticServer.start();
        baseUrl = "http://127.0.0.1:" + staticServer.getAddress().getPort();
    }

    @AfterAll
    static void detenerServidorFrontend() {
        if (staticServer != null) {
            staticServer.stop(0);
        }
    }

    @BeforeEach
    void abrirNavegador() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--window-size=1280,900");
        if (Files.isExecutable(Path.of("/usr/bin/chromium"))) {
            options.setBinary("/usr/bin/chromium");
        }
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    void cerrarNavegador() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @DisplayName("TC-SPA-01: Muestra la pantalla inicial de login con campos institucionales")
    void debeMostrarPantallaInicialDeLogin() {
        driver.get(baseUrl + "/index.html");

        assertEquals("MenteEnCasa", driver.getTitle());
        WebElement loginView = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginView")));
        assertTrue(loginView.isDisplayed());
        assertTrue(driver.findElement(By.id("email")).isDisplayed());
        assertTrue(driver.findElement(By.id("password")).isDisplayed());
        assertFalse(driver.findElement(By.id("dashboardView")).isDisplayed());
    }

    @Test
    @DisplayName("TC-SPA-02: Ingresa al dashboard y lista los 5 módulos de bienestar")
    void debeIngresarAlDashboardYMostrarModulos() {
        iniciarSesionEnSpa("20214567");

        WebElement status = driver.findElement(By.id("dashboardStatus"));
        assertTrue(status.getText().contains("20214567"));

        List<WebElement> modules = driver.findElements(By.cssSelector(".module-row"));
        assertEquals(5, modules.size());
    }

    @Test
    @DisplayName("TC-SPA-03: Navega al módulo BC3 Soporte Chat y retorna al dashboard")
    void debeNavegarAModuloChatYVolverAlDashboard() {
        iniciarSesionEnSpa("20214567");

        driver.findElement(By.cssSelector("[data-module='bc3']")).click();
        WebElement moduleView = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("moduleView")));
        assertTrue(moduleView.isDisplayed());
        assertFalse(driver.findElement(By.id("moduleContent")).getText().isBlank());

        driver.findElement(By.id("btnTopBack")).click();
        WebElement dashboardView = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("dashboardView")));
        assertTrue(dashboardView.isDisplayed());
    }

    @Test
    @DisplayName("TC-SPA-04: Cierra sesión desde el dashboard y regresa a la vista de login")
    void debeCerrarSesionYRegresarALogin() {
        iniciarSesionEnSpa("20214567");

        driver.findElement(By.id("btnDashboardLogout")).click();
        WebElement loginView = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginView")));
        assertTrue(loginView.isDisplayed());
        assertFalse(driver.findElement(By.id("dashboardView")).isDisplayed());
    }

    private void iniciarSesionEnSpa(String codigoInstitucional) {
        driver.get(baseUrl + "/index.html");
        WebElement emailInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("email")));
        emailInput.clear();
        emailInput.sendKeys(codigoInstitucional);
        driver.findElement(By.cssSelector(".login-button")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("dashboardView")));
    }

    private static String contentTypeOf(String path) {
        if (path.endsWith(".html")) {
            return "text/html; charset=UTF-8";
        }
        if (path.endsWith(".js")) {
            return "application/javascript; charset=UTF-8";
        }
        if (path.endsWith(".css")) {
            return "text/css; charset=UTF-8";
        }
        return "application/octet-stream";
    }
}

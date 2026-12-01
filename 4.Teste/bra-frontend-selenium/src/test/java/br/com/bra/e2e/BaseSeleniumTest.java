package br.com.bra.e2e;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Classe base para testes funcionais E2E com Selenium WebDriver no front-end JSF/PrimeFaces.
 * Encapsula helpers especificos para componentes PrimeFaces (p:selectOneMenu, p:password, p:growl, p:confirmDialog).
 */
public abstract class BaseSeleniumTest {

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected String baseUrl;

    @BeforeEach
    void setUp() {
        this.baseUrl = System.getProperty("bra.jsf.url", "http://localhost:8080/bra-jsf");

        ChromeOptions options = new ChromeOptions();
        if ("true".equalsIgnoreCase(System.getProperty("headless", "false"))) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1366,900");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        this.driver = new ChromeDriver(options);
        this.driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(12));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    protected void abrirPagina(String caminhoRelativo) {
        driver.get(baseUrl + caminhoRelativo);
    }

    /**
     * Seleciona uma opcao em um p:selectOneMenu do PrimeFaces pelo indice (1 = primeira opcao valida apos placeholder)
     * ou pelo texto visivel.
     */
    protected void selecionarPrimeFacesMenuPorIndice(String componentSuffixId, int optionIndex) {
        WebElement menuContainer = wait.until(
            ExpectedConditions.elementToBeClickable(By.cssSelector("[id$=':" + componentSuffixId + "']"))
        );
        menuContainer.click();

        String panelSelector = "[id$=':" + componentSuffixId + "_panel'] li.ui-selectonemenu-item";
        List<WebElement> items = wait.until(
            ExpectedConditions.visibilityOfAllElementsLocatedBy(By.cssSelector(panelSelector))
        );
        WebElement alvo = items.get(optionIndex);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", alvo);
        alvo.click();
    }

    protected void selecionarPrimeFacesMenuPorTexto(String componentSuffixId, String textoExato) {
        WebElement menuContainer = wait.until(
            ExpectedConditions.elementToBeClickable(By.cssSelector("[id$=':" + componentSuffixId + "']"))
        );
        menuContainer.click();

        String panelSelector = "[id$=':" + componentSuffixId + "_panel'] li.ui-selectonemenu-item";
        List<WebElement> items = wait.until(
            ExpectedConditions.visibilityOfAllElementsLocatedBy(By.cssSelector(panelSelector))
        );
        for (WebElement item : items) {
            if (item.getText().trim().equalsIgnoreCase(textoExato.trim())) {
                item.click();
                return;
            }
        }
        throw new AssertionError("Opção '" + textoExato + "' não encontrada no menu " + componentSuffixId);
    }

    protected String obterTextoMensagensPagina() {
        List<WebElement> msgs = driver.findElements(By.cssSelector(".ui-messages, .ui-growl-item"));
        StringBuilder sb = new StringBuilder();
        for (WebElement m : msgs) {
            sb.append(m.getText()).append(" ");
        }
        return sb.toString();
    }

    protected void realizarCadastroRapido(String nome, String email, String senha, int indiceClube) {
        abrirPagina("/cadastro.xhtml");
        WebElement inputNome = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("cadastroForm:nome")));
        inputNome.clear();
        inputNome.sendKeys(nome);

        WebElement inputEmail = driver.findElement(By.id("cadastroForm:email"));
        inputEmail.clear();
        inputEmail.sendKeys(email);

        selecionarPrimeFacesMenuPorIndice("clube", indiceClube);

        WebElement inputSenha = driver.findElement(By.id("cadastroForm:senha"));
        inputSenha.clear();
        inputSenha.sendKeys(senha);

        WebElement inputConfirma = driver.findElement(By.id("cadastroForm:confirmaSenha"));
        inputConfirma.clear();
        inputConfirma.sendKeys(senha);

        driver.findElement(By.xpath("//button[contains(., 'Cadastrar')]")).click();
        wait.until(ExpectedConditions.urlContains("atletas.xhtml"));
    }
}

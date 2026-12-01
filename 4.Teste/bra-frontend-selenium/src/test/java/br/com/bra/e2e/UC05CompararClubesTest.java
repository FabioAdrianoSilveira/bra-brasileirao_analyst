package br.com.bra.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * UC 05 - Comparar Clubes e Calcular Probabilidades de Vitória.
 */
public class UC05CompararClubesTest extends BaseSeleniumTest {

    @Test
    @DisplayName("UC05-FALHA-01: Deve exibir aviso e não gerar cálculo ao selecionar dois clubes iguais")
    void deveImpedirComparacaoDeClubesIguais() throws InterruptedException {
        String email = "comp.falha." + System.currentTimeMillis() + "@bra.local";
        realizarCadastroRapido("Torcedor Comparador Falha", email, "Senha@2026", 1);

        abrirPagina("/comparador.xhtml");
        selecionarPrimeFacesMenuPorIndice("selTimeA", 1);
        Thread.sleep(500);
        selecionarPrimeFacesMenuPorIndice("selTimeB", 1);

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".ui-growl-item")));
        String mensagens = obterTextoMensagensPagina();
        assertTrue(
            mensagens.contains("Seleção inválida") || mensagens.contains("dois clubes diferentes"),
            "Deveria alertar sobre clubes iguais. Mensagens: " + mensagens
        );
        assertTrue(driver.findElement(By.cssSelector(".bra-empty-box")).isDisplayed());
    }

    @Test
    @DisplayName("UC05-SUCESSO-01: Deve comparar dois clubes distintos e exibir os 3 percentuais de chance")
    void deveCompararDoisClubesComSucesso() throws InterruptedException {
        String email = "comp.sucesso." + System.currentTimeMillis() + "@bra.local";
        realizarCadastroRapido("Torcedor Comparador Sucesso", email, "Senha@2026", 1);

        abrirPagina("/comparador.xhtml");
        selecionarPrimeFacesMenuPorIndice("selTimeA", 1);
        Thread.sleep(500);
        selecionarPrimeFacesMenuPorIndice("selTimeB", 2);

        WebElement painelChances = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".bra-chances-panel"))
        );
        assertTrue(painelChances.isDisplayed());

        List<WebElement> percentuais = driver.findElements(By.cssSelector(".bra-chance-number"));
        assertEquals(3, percentuais.size(), "Devem existir 3 percentuais: Vitória Time A, Empate e Vitória Time B.");
        for (WebElement pct : percentuais) {
            assertTrue(pct.getText().trim().endsWith("%"), "Valor percentual mal formatado: " + pct.getText());
        }
    }
}

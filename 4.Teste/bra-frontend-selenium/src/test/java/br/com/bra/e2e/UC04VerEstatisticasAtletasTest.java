package br.com.bra.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * UC 04 - Ver Estatísticas dos Atletas e Favoritar (com ordenação no topo da lista).
 */
public class UC04VerEstatisticasAtletasTest extends BaseSeleniumTest {

    @Test
    @DisplayName("UC04-FALHA-01: Seletor de jogador deve permanecer desabilitado enquanto posição não for selecionada")
    void deveManterSeletorJogadorDesabilitadoSemPosicao() {
        String email = "atleta.falha." + System.currentTimeMillis() + "@bra.local";
        realizarCadastroRapido("Torcedor Filtro", email, "Senha@2026", 1);

        WebElement selJogador = wait.until(
            ExpectedConditions.presenceOfElementLocated(By.id("atletasForm:selJogador"))
        );
        assertTrue(
            selJogador.getAttribute("class").contains("ui-state-disabled"),
            "O dropdown de jogador deve estar desabilitado antes de selecionar a posição."
        );
        assertTrue(driver.findElement(By.cssSelector(".bra-empty-box")).isDisplayed());
    }

    @Test
    @DisplayName("UC04-SUCESSO-01: Deve filtrar atletas por clube/posição, exibir estatísticas e colocar favorito no topo")
    void deveExibirEstatisticasEFavoritarNoTopo() throws InterruptedException {
        String email = "atleta.sucesso." + System.currentTimeMillis() + "@bra.local";
        realizarCadastroRapido("Torcedor Estatísticas", email, "Senha@2026", 1);

        // Seleciona clube (indice 1) e posicao "Linha"
        selecionarPrimeFacesMenuPorIndice("selTime", 1);
        Thread.sleep(600);
        selecionarPrimeFacesMenuPorTexto("selPosicao", "Linha");
        Thread.sleep(800);

        // Abre dropdown de jogadores e escolhe o 2o jogador da lista (indice 2, pois 0 eh placeholder)
        WebElement menuJogador = wait.until(
            ExpectedConditions.elementToBeClickable(By.id("atletasForm:selJogador"))
        );
        assertFalse(menuJogador.getAttribute("class").contains("ui-state-disabled"));
        menuJogador.click();

        List<WebElement> opcoesJogadores = wait.until(
            ExpectedConditions.visibilityOfAllElementsLocatedBy(
                By.cssSelector("[id$=':selJogador_panel'] li.ui-selectonemenu-item")
            )
        );
        int indiceAlvo = opcoesJogadores.size() > 2 ? 2 : 1;
        String nomeJogadorEscolhido = opcoesJogadores.get(indiceAlvo).getText().replace("★ ", "").trim();
        opcoesJogadores.get(indiceAlvo).click();

        // Verifica exibicao do banner e estatisticas individuais
        WebElement bannerNome = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".bra-athlete-name"))
        );
        assertEquals(nomeJogadorEscolhido, bannerNome.getText().trim());

        // Clica no botao Favoritar
        WebElement btnFavoritar = wait.until(
            ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(., 'Favoritar')]"))
        );
        btnFavoritar.click();

        // Aguarda alteracao do botao para "Favoritado"
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[contains(., 'Favoritado')]")));

        // Abre novamente o dropdown de jogadores e valida que o atleta favoritado subiu para o topo (indice 1)
        wait.until(ExpectedConditions.elementToBeClickable(By.id("atletasForm:selJogador"))).click();
        List<WebElement> opcoesAposFavoritar = wait.until(
            ExpectedConditions.visibilityOfAllElementsLocatedBy(
                By.cssSelector("[id$=':selJogador_panel'] li.ui-selectonemenu-item")
            )
        );
        String primeiroItemLista = opcoesAposFavoritar.get(1).getText().trim();
        assertTrue(
            primeiroItemLista.contains("★") && primeiroItemLista.contains(nomeJogadorEscolhido),
            "O atleta favoritado deveria aparecer no topo da lista com estrela. Encontrado: " + primeiroItemLista
        );
    }
}

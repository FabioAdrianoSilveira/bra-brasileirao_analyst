package br.com.bra.e2e;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * UC 02 - Fazer Login e Proteção de Rotas (SessaoFilter).
 */
public class UC02FazerLoginTest extends BaseSeleniumTest {

    @Test
    @DisplayName("UC02-FALHA-01: Deve bloquear acesso direto a rota protegida (/atletas.xhtml) sem autenticação")
    void deveRedirecionarParaLoginQuandoNaoAutenticado() {
        abrirPagina("/atletas.xhtml");
        wait.until(ExpectedConditions.urlContains("login.xhtml"));
        assertTrue(driver.getCurrentUrl().contains("login.xhtml"));
    }

    @Test
    @DisplayName("UC02-FALHA-02: Deve exibir erro ao tentar autenticar com credenciais inválidas")
    void deveFalharComCredenciaisInvalidas() {
        abrirPagina("/login.xhtml");

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginForm:email")))
            .sendKeys("invalido@bra.local");
        driver.findElement(By.id("loginForm:senha")).sendKeys("SenhaErrada@123");
        driver.findElement(By.xpath("//button[contains(., 'Entrar')]")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".ui-growl-item")));
        String mensagens = obterTextoMensagensPagina();
        assertTrue(
            mensagens.contains("Falha no login") || mensagens.contains("inválidos"),
            "Deveria exibir mensagem de falha no login. Mensagens: " + mensagens
        );
    }

    @Test
    @DisplayName("UC02-SUCESSO-01: Deve realizar login com conta válida, acessar painel e encerrar sessão")
    void deveRealizarLoginELogoutComSucesso() {
        String email = "login.e2e." + System.currentTimeMillis() + "@bra.local";
        String senha = "SenhaLogin@2026";

        // Pre-condicao: criar conta e sair
        realizarCadastroRapido("Torcedor Login", email, senha, 1);
        driver.findElement(By.xpath("//a[contains(., 'Sair')]")).click();
        wait.until(ExpectedConditions.urlContains("login.xhtml"));

        // Execucao do UC 02: Login
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginForm:email"))).sendKeys(email);
        driver.findElement(By.id("loginForm:senha")).sendKeys(senha);
        driver.findElement(By.xpath("//button[contains(., 'Entrar')]")).click();

        wait.until(ExpectedConditions.urlContains("atletas.xhtml"));
        assertTrue(driver.getCurrentUrl().contains("atletas.xhtml"));
    }
}

package br.com.bra.e2e;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * UC 01 - Manter Cadastro (Criar, Editar e Excluir conta do Torcedor).
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UC01ManterCadastroTest extends BaseSeleniumTest {

    private static final String EMAIL_UNICO = "torcedor.e2e." + System.currentTimeMillis() + "@bra.local";
    private static final String SENHA_VALIDA = "SenhaForte@2026";

    @Test
    @Order(1)
    @DisplayName("UC01-FALHA-01: Deve impedir cadastro quando senha e confirmação divergem")
    void deveFalharQuandoSenhasDivergem() {
        abrirPagina("/cadastro.xhtml");

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("cadastroForm:nome")))
            .sendKeys("Torcedor Senha Divergente");
        driver.findElement(By.id("cadastroForm:email")).sendKeys("divergente@bra.local");
        selecionarPrimeFacesMenuPorIndice("clube", 1);

        driver.findElement(By.id("cadastroForm:senha")).sendKeys("Senha@123");
        driver.findElement(By.id("cadastroForm:confirmaSenha")).sendKeys("OutraSenha@456");

        driver.findElement(By.xpath("//button[contains(., 'Cadastrar')]")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".ui-growl-item")));
        String mensagens = obterTextoMensagensPagina();
        assertTrue(
            mensagens.contains("Senhas divergentes") || mensagens.contains("devem ser iguais"),
            "Deveria exibir aviso de senhas divergentes. Mensagens: " + mensagens
        );
    }

    @Test
    @Order(2)
    @DisplayName("UC01-FALHA-02: Deve impedir cadastro com campos obrigatórios vazios")
    void deveFalharComCamposObrigatoriosVazios() {
        abrirPagina("/cadastro.xhtml");

        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(., 'Cadastrar')]"))).click();

        WebElement msgBox = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("cadastroForm:cadastroMsgs")));
        String textoErro = msgBox.getText();
        assertTrue(
            textoErro.contains("Informe seu nome") && textoErro.contains("Informe seu e-mail"),
            "Deveria validar campos obrigatórios no JSF. Retorno: " + textoErro
        );
    }

    @Test
    @Order(3)
    @DisplayName("UC01-SUCESSO-01: Deve cadastrar novo torcedor com sucesso e redirecionar para atletas.xhtml")
    void deveCadastrarTorcedorComSucesso() {
        realizarCadastroRapido("Fábio E2E Teste", EMAIL_UNICO, SENHA_VALIDA, 1);
        assertTrue(driver.getCurrentUrl().contains("atletas.xhtml"));
    }

    @Test
    @Order(4)
    @DisplayName("UC01-FALHA-03: Deve impedir cadastro com e-mail já utilizado")
    void deveFalharAoCadastrarEmailDuplicado() {
        abrirPagina("/cadastro.xhtml");

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("cadastroForm:nome")))
            .sendKeys("Torcedor Duplicado");
        driver.findElement(By.id("cadastroForm:email")).sendKeys(EMAIL_UNICO);
        selecionarPrimeFacesMenuPorIndice("clube", 1);
        driver.findElement(By.id("cadastroForm:senha")).sendKeys(SENHA_VALIDA);
        driver.findElement(By.id("cadastroForm:confirmaSenha")).sendKeys(SENHA_VALIDA);

        driver.findElement(By.xpath("//button[contains(., 'Cadastrar')]")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".ui-growl-item")));
        String mensagens = obterTextoMensagensPagina();
        assertTrue(
            mensagens.contains("Erro ao salvar") || mensagens.contains("Ja existe uma conta"),
            "Deveria exibir erro de conflito de e-mail. Mensagens: " + mensagens
        );
    }

    @Test
    @Order(5)
    @DisplayName("UC01-SUCESSO-02 e 03: Deve editar dados cadastrais e depois excluir a conta do torcedor")
    void deveEditarEExcluirContaComSucesso() {
        // Faz login com o usuario criado no Order(3)
        abrirPagina("/login.xhtml");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginForm:email"))).sendKeys(EMAIL_UNICO);
        driver.findElement(By.id("loginForm:senha")).sendKeys(SENHA_VALIDA);
        driver.findElement(By.xpath("//button[contains(., 'Entrar')]")).click();
        wait.until(ExpectedConditions.urlContains("atletas.xhtml"));

        // Navega para Meu Cadastro (modo edicao)
        abrirPagina("/cadastro.xhtml");
        WebElement campoNome = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("cadastroForm:nome")));
        campoNome.clear();
        campoNome.sendKeys("Fábio E2E Atualizado");

        driver.findElement(By.xpath("//button[contains(., 'Salvar Alterações')]")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".ui-growl-item")));
        assertTrue(obterTextoMensagensPagina().contains("Dados atualizados"));

        // Exclui a conta confirmando o p:confirmDialog
        driver.findElement(By.xpath("//button[contains(., 'Excluir Minha Conta')]")).click();
        WebElement btnConfirmarExclusao = wait.until(
            ExpectedConditions.elementToBeClickable(By.cssSelector(".ui-confirm-dialog .ui-confirmdialog-yes"))
        );
        btnConfirmarExclusao.click();

        wait.until(ExpectedConditions.urlContains("login.xhtml"));
        assertTrue(driver.getCurrentUrl().contains("login.xhtml"));
    }
}

package com.bb.ml_nf_automation.automation;

import java.math.BigDecimal;
import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import com.bb.ml_nf_automation.domain.dto.IssueNoteDTO;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class SebraeNfEmitter {

    private WebDriver driver;
    private WebDriverWait wait;

    public SebraeNfEmitter(boolean headless) {
        ChromeOptions options = new ChromeOptions();

        options.addArguments("user-data-dir="+ System.getProperty("user.home") + "\\selenium\\chrome-sebrae-profile");
        options.addArguments("profile-directory=Default");

        options.addArguments("--start-maximized");
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--disable-gpu");

        if (headless) {
            options.addArguments("--headless=new");
        }

        this.driver = new ChromeDriver(options);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    public void startManualSession() {
        driver.get("https://www.sebrae.com.br/");

        System.out.println("⚠ Please log in manually and press ENTER in the terminal when finished...");
        try {
            System.in.read();
        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("Session saved in Chrome profile.");
    }

    public void issueInvoice(
            IssueNoteDTO issueNoteDto
    ) {
        try {
            openInvoicePage();
            fillInvoiceData(
                issueNoteDto.getCnpj(),
                issueNoteDto.getClientName(),
                issueNoteDto.getServiceDescription(),
                issueNoteDto.getAmount());
            confirmInvoice();

            System.out.println("✅ Invoice successfully issued!");

        } catch (Exception e) {
            takeErrorScreenshot();
        }
    }
    private void openInvoicePage() {

        driver.get("https://www.sebrae.com.br/emissao-nf");

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("cnpj-field"))
        );
    }

    private void fillInvoiceData(
            String cnpj,
            String customerName,
            String serviceDescription,
            BigDecimal amount
    ) {

        driver.findElement(By.id("cnpj-field")).sendKeys(cnpj);
        driver.findElement(By.id("customer-field")).sendKeys(customerName);
        driver.findElement(By.id("description-field")).sendKeys(serviceDescription);
        driver.findElement(By.id("amount-field")).sendKeys(amount.toString());
    }

    private void confirmInvoice() {

        WebElement issueButton = driver.findElement(By.id("issue-button"));
        issueButton.click();

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("success-message"))
        );
    }

    private void takeErrorScreenshot() {
        try {
            var screenshot = ((org.openqa.selenium.TakesScreenshot) driver)
                    .getScreenshotAs(org.openqa.selenium.OutputType.FILE);

            java.nio.file.Files.copy(
                    screenshot.toPath(),
                    java.nio.file.Paths.get("invoice-error.png"),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING
            );

            System.out.println("📸 Screenshot saved as invoice-error.png");

        } catch (Exception ignored) {
        }
    }
}
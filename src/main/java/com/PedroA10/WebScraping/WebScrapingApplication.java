package com.PedroA10.WebScraping;

import com.PedroA10.WebScraping.model.Product;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

import javax.swing.*;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class WebScrapingApplication {

    public static void main(String[] args) {
        SpringApplication.run(WebScrapingApplication.class, args);
        excelCreate(scrapeData());
    }

    private static ArrayList<Product> scrapeData() {
        System.setProperty("webdriver.chrome.driver", "C:\\Users\\Pedro\\Downloads\\chromedriver-win64\\chromedriver.exe");

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--no-sandBox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.setExperimentalOption("excludeSwitches", Collections.singletonList("enable-automation"));
        options.setExperimentalOption("useAutomationExtension", null);
        options.addArguments("window-size=1200,800");
        options.addArguments("user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/74.0.3729.169 Safari/537.36");

        WebDriver driver = new ChromeDriver(options);

        driver.get("https://www.amazon.com.br/ref=nav_logo");

        WebElement input = driver.findElement(By.xpath("//input[@id='twotabsearchtextbox']"));
        input.sendKeys("Notebook");
        input.submit();

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        List<WebElement> descriptionProducts = driver.findElements(By.xpath("//*[@class='a-size-base-plus a-spacing-none a-color-base a-text-normal']"));
        List<WebElement> priceProducts = driver.findElements(By.xpath("//*[@class='a-row a-size-base a-color-base']"));

        ArrayList<Product> products = new ArrayList<>();

        for (int i = 0; i < descriptionProducts.size(); i++) {
            String description = descriptionProducts.get(i).getText();
            String price = priceProducts.get(i).getText();

            // Log para depuração
            System.out.println("Produto " + i + ": " + description + " - " + price);

            if (description != null && !description.isEmpty() && price != null && !price.isEmpty()) {
                products.add(new Product(description, price));
            } else {
                System.out.println("Produto inválido ou sem preço: " + description + " - " + price);
            }
        }

        driver.quit();
        return products;
    }

    private static void excelCreate(ArrayList<Product> products) {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("PRODUCTS");
        Font font = workbook.createFont();
        font.setBold(true);
        CellStyle fontN = workbook.createCellStyle();
        fontN.setFont(font);

        Row line = sheet.createRow(0);
        Cell cell1 = line.createCell(0);
        cell1.setCellValue("Description:");
        cell1.setCellStyle(fontN);

        Cell cell2 = line.createCell(1);
        cell2.setCellValue("Cash value:");
        cell2.setCellStyle(fontN);

        Cell cell3 = line.createCell(2);
        cell3.setCellValue("Qtd.Installments:");
        cell3.setCellStyle(fontN);

        Cell cell4 = line.createCell(3);
        cell4.setCellValue("Term value:");
        cell4.setCellStyle(fontN);

        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
        sheet.autoSizeColumn(2);
        sheet.autoSizeColumn(3);

        if (products.size() > 0) {
            for (int i = 0; i < products.size(); i++) {
                Product product = products.get(i);
                Row row = sheet.createRow(i + 1);

                row.createCell(0).setCellValue(product.getDescription());
                row.createCell(1).setCellValue(product.getCashValue().toString());
                row.createCell(2).setCellValue(product.getInstallments());
                row.createCell(3).setCellValue(product.getTermValue().toString());
            }

            try (FileOutputStream fileOut = new FileOutputStream("products.xlsx")) {
                workbook.write(fileOut);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
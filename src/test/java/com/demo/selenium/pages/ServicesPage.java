package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class ServicesPage extends ClinicPage {
    private static final By WELCOME = By.id("welcome-user");
    private static final By TABLE = By.id("service-table");
    private static final By ROWS = By.cssSelector("tbody tr[data-service-code]");
    private static final By SERVICE_ID = By.id("service-id");
    private static final By CODE = By.id("code");
    private static final By NAME = By.id("name");
    private static final By FEE = By.id("fee");
    private static final By QUOTA = By.id("quota");
    private static final By DEPARTMENT = By.id("department");
    private static final By SAVE = By.id("btn-save");
    private static final By SEARCH = By.id("search-input");
    private static final By SEARCH_BUTTON = By.id("btn-search");
    private static final By FEEDBACK = By.cssSelector("#success-msg, #error-msg");

    public ServicesPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public String welcome() {
        return visible(WELCOME).getText();
    }

    public void create(String code, String name, int fee, int quota, String department) {
        fill(CODE, code);
        fill(NAME, name);
        fill(FEE, String.valueOf(fee));
        fill(QUOTA, String.valueOf(quota));
        fill(DEPARTMENT, department);
        click(SAVE);
    }

    public void openEdit(ServiceRow row) {
        click(By.id("btn-edit-" + row.id()));
    }

    public String selectedEditId() {
        return driver.findElement(SERVICE_ID).getDomProperty("value");
    }

    public void saveEditedName(String newName) {
        fill(NAME, newName);
        click(SAVE);
    }

    public void delete(ServiceRow row) {
        click(By.id("btn-delete-" + row.id()));
    }

    public void search(String keyword) {
        fill(SEARCH, keyword);
        click(SEARCH_BUTTON);
        visible(TABLE);
    }

    public String feedback() {
        return visible(FEEDBACK).getText();
    }

    public List<ServiceRow> rows() {
        return visible(TABLE).findElements(ROWS).stream().map(this::readRow).toList();
    }

    private ServiceRow readRow(WebElement row) {
        List<WebElement> cells = row.findElements(By.tagName("td"));
        return new ServiceRow(cells.get(0).getText(), cells.get(1).getText(), cells.get(2).getText(),
                Double.parseDouble(cells.get(3).getText()), Integer.parseInt(cells.get(4).getText()),
                cells.get(5).getText());
    }

    public record ServiceRow(String id, String code, String name, double fee, int quota, String department) {}
}

package utils;

import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;

/**
 * Run this class ONCE (right-click → Run 'main') before executing any tests.
 * It creates   test-data/testData.xlsx   with all required test data sheets.
 *
 * LoginData sheet      → Tests 3 & 4  (valid / invalid login)
 * RegistrationData     → Tests 1 & 2  (register with / without errors)
 * CurrencyData         → Test 5       (change currency)
 * NavigationData       → Test 6       (breadcrumb & left menu)
 */
public class TestDataCreator {

    public static void main(String[] args) throws Exception {

        XSSFWorkbook workbook = new XSSFWorkbook();

        createLoginSheet(workbook);
        createRegistrationSheet(workbook);
        createCurrencySheet(workbook);
        createNavigationSheet(workbook);
        createSearchSheet(workbook);
        createSortingSheet(workbook);
        createCheckoutSheet(workbook);

        new File("test-data").mkdirs();
        FileOutputStream fos = new FileOutputStream("test-data/testData.xlsx");
        workbook.write(fos);
        fos.close();
        workbook.close();

        System.out.println("test-data/testData.xlsx created successfully.");
    }

    // ── Sheet 1: Login Data ───────────────────────────────────────────────────
    private static void createLoginSheet(XSSFWorkbook wb) {
        XSSFSheet sheet = wb.createSheet("LoginData");

        XSSFRow header = sheet.createRow(0);
        header.createCell(0).setCellValue("email");
        header.createCell(1).setCellValue("password");
        header.createCell(2).setCellValue("expected");

        // Valid login row
        XSSFRow row1 = sheet.createRow(1);
        row1.createCell(0).setCellValue("lordmarawanshrief@gmail.com");
        row1.createCell(1).setCellValue("validpass");
        row1.createCell(2).setCellValue("valid");

        // Invalid login row
        XSSFRow row2 = sheet.createRow(2);
        row2.createCell(0).setCellValue("wrong@email.com");
        row2.createCell(1).setCellValue("wrongpass");
        row2.createCell(2).setCellValue("invalid");
    }

    // ── Sheet 2: Registration Data ────────────────────────────────────────────
    private static void createRegistrationSheet(XSSFWorkbook wb) {
        XSSFSheet sheet = wb.createSheet("RegistrationData");

        XSSFRow header = sheet.createRow(0);
        header.createCell(0).setCellValue("testType");
        header.createCell(1).setCellValue("firstName");
        header.createCell(2).setCellValue("lastName");
        header.createCell(3).setCellValue("emailPrefix");   // code appends timestamp
        header.createCell(4).setCellValue("telephone");
        header.createCell(5).setCellValue("password");
        header.createCell(6).setCellValue("confirmPassword");
        header.createCell(7).setCellValue("expected");

        // Test 1 – successful registration
        XSSFRow row1 = sheet.createRow(1);
        row1.createCell(0).setCellValue("validReg");
        row1.createCell(1).setCellValue("John");
        row1.createCell(2).setCellValue("Doe");
        row1.createCell(3).setCellValue("testuser");
        row1.createCell(4).setCellValue("0123456789");
        row1.createCell(5).setCellValue("Test@1234");
        row1.createCell(6).setCellValue("Test@1234");
        row1.createCell(7).setCellValue("success");

        // Test 2a – missing required fields
        XSSFRow row2 = sheet.createRow(2);
        row2.createCell(0).setCellValue("missingFields");
        row2.createCell(1).setCellValue("John");
        row2.createCell(2).setCellValue("Doe");
        row2.createCell(3).setCellValue("");
        row2.createCell(4).setCellValue("");
        row2.createCell(5).setCellValue("");
        row2.createCell(6).setCellValue("");
        row2.createCell(7).setCellValue("error_required");

        // Test 2b – password too short (< 4 characters)
        XSSFRow row3 = sheet.createRow(3);
        row3.createCell(0).setCellValue("shortPassword");
        row3.createCell(1).setCellValue("Jane");
        row3.createCell(2).setCellValue("Smith");
        row3.createCell(3).setCellValue("testuser");
        row3.createCell(4).setCellValue("0987654321");
        row3.createCell(5).setCellValue("ab");
        row3.createCell(6).setCellValue("ab");
        row3.createCell(7).setCellValue("error_password");
    }

    // ── Sheet 3: Currency Data ────────────────────────────────────────────────
    private static void createCurrencySheet(XSSFWorkbook wb) {
        XSSFSheet sheet = wb.createSheet("CurrencyData");

        XSSFRow header = sheet.createRow(0);
        header.createCell(0).setCellValue("currencyCode");
        header.createCell(1).setCellValue("currencyName");
        header.createCell(2).setCellValue("expectedSymbol");

        XSSFRow row1 = sheet.createRow(1);
        row1.createCell(0).setCellValue("EUR");
        row1.createCell(1).setCellValue("Euro");
        row1.createCell(2).setCellValue("€");
    }

    // ── Sheet 4: Navigation Data ──────────────────────────────────────────────
    private static void createNavigationSheet(XSSFWorkbook wb) {
        XSSFSheet sheet = wb.createSheet("NavigationData");

        XSSFRow header = sheet.createRow(0);
        header.createCell(0).setCellValue("category");
        header.createCell(1).setCellValue("expectedBreadcrumb");

        XSSFRow row1 = sheet.createRow(1);
        row1.createCell(0).setCellValue("Tablets");
        row1.createCell(1).setCellValue("Tablets");
    }

    // ── Sheet 5: Search Data ──────────────────────────────────────────────────
    private static void createSearchSheet(XSSFWorkbook wb) {
        XSSFSheet sheet = wb.createSheet("SearchData");
        XSSFRow header = sheet.createRow(0);
        header.createCell(0).setCellValue("searchTerm");
        header.createCell(1).setCellValue("expectedProduct");
        header.createCell(2).setCellValue("subCategory");

        // Basic Search
        XSSFRow row1 = sheet.createRow(1);
        row1.createCell(0).setCellValue("MacBook");
        row1.createCell(1).setCellValue("MacBook");

        // Subcategory Search
        XSSFRow row2 = sheet.createRow(2);
        row2.createCell(0).setCellValue("Apple Cinema 30");
        row2.createCell(1).setCellValue("Apple Cinema 30");
        row2.createCell(2).setCellValue("Desktops");
    }

    // ── Sheet 6: Sorting Data ─────────────────────────────────────────────────
    private static void createSortingSheet(XSSFWorkbook wb) {
        XSSFSheet sheet = wb.createSheet("SortingData");
        XSSFRow header = sheet.createRow(0);
        header.createCell(0).setCellValue("category");
        header.createCell(1).setCellValue("sortOption");

        XSSFRow row1 = sheet.createRow(1);
        row1.createCell(0).setCellValue("Desktops");
        row1.createCell(1).setCellValue("Name (A - Z)");
    }

    // ── Sheet 7: Checkout Data ────────────────────────────────────────────────
    private static void createCheckoutSheet(XSSFWorkbook wb) {
        XSSFSheet sheet = wb.createSheet("CheckoutData");
        XSSFRow header = sheet.createRow(0);
        header.createCell(0).setCellValue("product");
        header.createCell(1).setCellValue("paymentMethod");

        XSSFRow row1 = sheet.createRow(1);
        row1.createCell(0).setCellValue("iPhone");
        row1.createCell(1).setCellValue("Cash On Delivery");
    }
}

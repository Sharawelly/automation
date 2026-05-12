package configuration;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ExcelUtils {

    /**
     * Reads all data rows from the given sheet in the xlsx file.
     * Row 0 is treated as the header and is skipped.
     * Returns a 2D Object array usable directly by TestNG @DataProvider.
     */
    public static Object[][] getTestData(String filePath, String sheetName) throws Exception {

        FileInputStream fis = new FileInputStream(filePath);
        Workbook workbook = new XSSFWorkbook(fis);
        Sheet sheet = workbook.getSheet(sheetName);

        int totalRows = sheet.getLastRowNum();       // 0-indexed; row 0 = header
        int totalCols = sheet.getRow(0).getLastCellNum();

        List<Object[]> data = new ArrayList<>();

        for (int rowIndex = 1; rowIndex <= totalRows; rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) continue;

            String[] rowData = new String[totalCols];
            for (int colIndex = 0; colIndex < totalCols; colIndex++) {
                rowData[colIndex] = getCellValue(row.getCell(colIndex));
            }
            data.add(rowData);
        }

        workbook.close();
        fis.close();

        return data.toArray(new Object[0][]);
    }

    /**
     * Reads a sheet whose first row is a header row and whose second row is data,
     * returning a map of header-name → cell-value.
     * Useful for single-row test-data sheets (e.g. CheckoutData).
     */
    public static Map<String, String> getDataAsMap(String filePath, String sheetName) throws Exception {
        FileInputStream fis = new FileInputStream(filePath);
        Workbook workbook = new XSSFWorkbook(fis);
        Sheet sheet = workbook.getSheet(sheetName);

        if (sheet == null) {
            workbook.close();
            fis.close();
            throw new IllegalArgumentException(
                "Sheet '" + sheetName + "' not found in " + filePath
                + ". Run utils.TestDataCreator.main() to add the missing sheet.");
        }

        Row headerRow = sheet.getRow(0);
        Row dataRow   = sheet.getRow(1);

        int totalCols = headerRow.getLastCellNum();
        Map<String, String> map = new LinkedHashMap<>();
        for (int col = 0; col < totalCols; col++) {
            String key   = getCellValue(headerRow.getCell(col));
            String value = getCellValue(dataRow.getCell(col));
            if (!key.isEmpty()) map.put(key, value);
        }

        workbook.close();
        fis.close();
        return map;
    }

    private static String getCellValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:  return cell.getStringCellValue().trim();
            case NUMERIC: return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            default:      return "";
        }
    }
}

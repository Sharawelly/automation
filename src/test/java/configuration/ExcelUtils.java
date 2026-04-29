package configuration;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;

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

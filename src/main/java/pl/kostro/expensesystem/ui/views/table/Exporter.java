package pl.kostro.expensesystem.ui.views.table;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import pl.kostro.expensesystem.model.entity.ExpenseEntity;
import pl.kostro.expensesystem.utils.msg.Msg;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.List;

final class Exporter {

  private Exporter() {
  }

  static InputStream exportAsExcel(List<ExpenseEntity> expenses) {
    String[] headers = {
        Msg.get("findPage.date"),
        Msg.get("findPage.category"),
        Msg.get("findPage.user"),
        Msg.get("findPage.formula"),
        Msg.get("findPage.value"),
        Msg.get("findPage.comment"),
        Msg.get("findPage.updateDate")
    };
    try (HSSFWorkbook workbook = new HSSFWorkbook();
         ByteArrayOutputStream output = new ByteArrayOutputStream()) {
      Sheet sheet = workbook.createSheet("Expenses");
      Font headerFont = workbook.createFont();
      headerFont.setBold(true);
      CellStyle headerStyle = workbook.createCellStyle();
      headerStyle.setFont(headerFont);

      Row header = sheet.createRow(0);
      for (int column = 0; column < headers.length; column++) {
        Cell cell = header.createCell(column);
        cell.setCellValue(headers[column]);
        cell.setCellStyle(headerStyle);
      }

      int rowIndex = 1;
      for (ExpenseEntity expense : expenses) {
        Row row = sheet.createRow(rowIndex++);
        setText(row, 0, expense.getDate());
        setText(row, 1, expense.getCategory() == null ? null : expense.getCategory().getName());
        setText(row, 2, expense.getUser() == null ? null : expense.getUser().getName());
        setText(row, 3, expense.getFormula());
        setNumber(row, 4, expense.getValue());
        setText(row, 5, expense.getComment());
        setText(row, 6, expense.getUpdateDate());
      }

      for (int column = 0; column < headers.length; column++) {
        sheet.autoSizeColumn(column);
      }
      workbook.write(output);
      return new ByteArrayInputStream(output.toByteArray());
    } catch (IOException e) {
      throw new IllegalStateException("Could not create the expense spreadsheet", e);
    }
  }

  private static void setText(Row row, int column, Object value) {
    if (value != null) {
      row.createCell(column).setCellValue(value.toString());
    }
  }

  private static void setNumber(Row row, int column, BigDecimal value) {
    if (value != null) {
      row.createCell(column).setCellValue(value.doubleValue());
    }
  }
}

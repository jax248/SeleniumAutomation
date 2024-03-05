package com.csf.utils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.RegionUtil;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.csf.reporter.Log;

public class ExcelWriter {

	private String writeFilePath;
	private XSSFWorkbook workbook;
	private XSSFSheet spreadsheet;

	public ExcelWriter(String writeFilePath) {
		this.writeFilePath = writeFilePath;

		Log.info("Excel file path : " + writeFilePath);
		File file = new File(writeFilePath);
		file.getParentFile().mkdirs();
		// Create blank workbook
		workbook = new XSSFWorkbook();
	}

	public void mergeRangeAndWriteExcel(int firstRow, int lastRow, int firstCol, int lastCol, boolean isWriteFile) {

		CellRangeAddress range = new CellRangeAddress(firstRow, lastRow, firstCol, lastCol);
		spreadsheet.addMergedRegion(range);
		RegionUtil.setBorderBottom(BorderStyle.THICK, range, spreadsheet);
		RegionUtil.setBorderTop(BorderStyle.THICK, range, spreadsheet);
		RegionUtil.setBorderLeft(BorderStyle.THICK, range, spreadsheet);
		RegionUtil.setBorderRight(BorderStyle.THICK, range, spreadsheet);
		if (isWriteFile) {
			// Write the workbook in file system
			FileOutputStream out = null;
			try {
				out = new FileOutputStream(new File(writeFilePath));
				workbook.write(out);
			} catch (IOException e) {
				Log.error("Not able to write file at Path : " + writeFilePath + "\n" + e.getMessage());
				e.printStackTrace();
			} finally {
				try {
					if (null != out)
						out.close();
				} catch (IOException e) {
					Log.error("Not able to close ouput stream!" + "\n" + e.getMessage());
					e.printStackTrace();
				}
			}
		}
	}

	public void writeNewExcelSheet(String sheetName, Map<Integer, Map<Integer, Map<Object, XSSFCellStyle>>> excelData,
			List<Integer> columnNoToAutoSize, boolean isWriteFile) {

		// Create a blank sheet
		spreadsheet = workbook.createSheet(sheetName);

		Set<Integer> rowNumberSet = excelData.keySet();
		Iterator<Integer> excelRowIterator = rowNumberSet.iterator();

		// Create row object
		XSSFRow row;
		while (excelRowIterator.hasNext()) {

			int excelRowNumber = excelRowIterator.next();
			//Log.info("Writing Excel Row number : " + excelRowNumber);
			Map<Integer, Map<Object, XSSFCellStyle>> rowData = excelData.get(excelRowNumber);
			row = spreadsheet.createRow(excelRowNumber);

			Set<Integer> cellNumberSet = rowData.keySet();
			Iterator<Integer> excelCellIterator = cellNumberSet.iterator();

			// Create row object
			Cell cell;
			while (excelCellIterator.hasNext()) {

				int rowCellNumber = excelCellIterator.next();
				//Log.info("Writing Excel Cell number : " + rowCellNumber);

				Map<Object, XSSFCellStyle> cellData = rowData.get(rowCellNumber);
				Map.Entry<Object, XSSFCellStyle> entry = cellData.entrySet().iterator().next();
				Object cellDataObj = entry.getKey();
				XSSFCellStyle cellStyle = entry.getValue();

				cell = row.createCell(rowCellNumber);

				if (null != cellData && !cellData.isEmpty()) {

					//Log.info("Writing data : " + cellDataObj);
					if (cellDataObj instanceof Double) {
						cell.setCellValue(((Double) cellDataObj).doubleValue());
						cell.setCellType(CellType.NUMERIC);

					} else if (cellDataObj instanceof Long) {
						cell.setCellValue(((Long) cellDataObj).longValue());
						cell.setCellType(CellType.NUMERIC);

					} else if (cellDataObj instanceof String) {
						cell.setCellValue((String) cellDataObj);
					} else {
						cell.setCellValue(cellDataObj.toString());
					}
				} else {
					Log.error("Cell data is NULL at Row : " + excelRowNumber + " and Cell : " + rowCellNumber);
				}

				if (null != cellStyle)
					cell.setCellStyle(cellStyle);
			}
		}

		if (null != columnNoToAutoSize)
			for (int i : columnNoToAutoSize)
				spreadsheet.autoSizeColumn(i);

		if (isWriteFile) {
			// Write the workbook in file system
			FileOutputStream out = null;
			try {
				out = new FileOutputStream(new File(writeFilePath));
				workbook.write(out);
			} catch (IOException e) {
				Log.error("Not able to write file at Path : " + writeFilePath + "\n" + e.getMessage());
				e.printStackTrace();
			} finally {
				try {
					if (null != out)
						out.close();
				} catch (IOException e) {
					Log.error("Not able to close ouput stream!" + "\n" + e.getMessage());
					e.printStackTrace();
				}
			}
		}
	}

	// Calibri, 11, false
	public XSSFCellStyle getNormalCellStyle(String fontName, short fontSize, XSSFColor fontColor, boolean isBold) {

		XSSFCellStyle style = null;
		// Creating a font
		XSSFFont font = workbook.createFont();
		font.setFontHeightInPoints(fontSize);
		font.setFontName(fontName);
		font.setColor(fontColor);
		font.setBold(isBold);
		font.setItalic(false);

		style = workbook.createCellStyle();

		// Setting font to style
		style.setFont(font);

		// Setting alignment
		style.setVerticalAlignment(VerticalAlignment.BOTTOM);
		style.setAlignment(HorizontalAlignment.LEFT);

		// Setting border
		style.setBorderBottom(BorderStyle.THIN);
		style.setBorderTop(BorderStyle.THIN);
		style.setBorderRight(BorderStyle.THIN);
		style.setBorderLeft(BorderStyle.THIN);
		// Setting cell style

		return style;

	}

	// Calibri, 11, false
	public XSSFCellStyle getNormalCenterCellStyle(String fontName, short fontSize, XSSFColor fontColor,
			boolean isBold) {

		XSSFCellStyle style = getNormalCellStyle(fontName, fontSize, fontColor, isBold);

		// Setting center alignment
		style.setVerticalAlignment(VerticalAlignment.CENTER);
		style.setAlignment(HorizontalAlignment.CENTER);

		return style;
	}

	// Arial, 10, true
	// getEffortInHoursCellStyle

	// Arial, 10, true, new Color(204, 205, 255)
	public XSSFCellStyle getNormalCellStyle(String fontName, short fontSize, boolean isBold, XSSFColor fontColor,
			XSSFColor backgroundColor) {

		XSSFCellStyle style = getNormalCellStyle(fontName, fontSize, fontColor, isBold);

		style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		style.setFillForegroundColor(backgroundColor);

		return style;
	}

	// Arial, 9, true, new Color(0, 0, 128), new Color(150, 150, 150)
	public XSSFCellStyle getNormalCenterCellStyle(String fontName, short fontSize, boolean isBold, XSSFColor fontColor,
			XSSFColor backgroundColor) {

		XSSFCellStyle style = getNormalCenterCellStyle(fontName, fontSize, fontColor, isBold);

		style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		style.setFillForegroundColor(backgroundColor);
		return style;
	}
}
package com.csf.utils;

import java.io.FileInputStream;

import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.csf.reporter.Log;

public class ExcelReader {
	private static XSSFSheet excelWSheet;
	private static XSSFWorkbook excelWBook;

	/**
	 * Constructor Pass excel file path where file is to be read
	 * 
	 * @param excelFilePath
	 * @throws Exception
	 */
	public ExcelReader(String excelFilePath) throws Exception {
		try {

			FileInputStream excelFile = new FileInputStream(excelFilePath);
			excelWBook = new XSSFWorkbook(excelFile);

			Log.debug("Excel workbook created");
			excelFile.close();

		} catch (Exception e) {
			Log.error("Error occurred while opening excel sheet : " + e.getMessage());
			throw (e);
		}
	}
	
	public int getNoOfSheet() {
		return excelWBook.getNumberOfSheets();
	}

	/**
	 * Set current sheet name from where data is to be read
	 * 
	 * @param SheetName
	 */
	public void setSheet(String SheetName) {

		excelWSheet = excelWBook.getSheet(SheetName);
		Log.debug("Excel worksheet loaded. Name : " + SheetName);
	}

	/**
	 * Set current sheet index from where data is to be read
	 * 
	 * @param SheetName
	 */
	public void setSheet(int index) {

		excelWSheet = excelWBook.getSheetAt(index);
		Log.debug("Excel worksheet loaded at index : " + index);
	}

	/**
	 * Get cell data in String format
	 * 
	 * @param RowNum
	 * @param ColNum
	 * @return
	 * @throws Exception
	 */
	public String getCellData(int RowNum, int ColNum) throws Exception {
		XSSFCell cell = excelWSheet.getRow(RowNum).getCell(ColNum);
		if (null == cell)
			return "";

		String cellData = "";

		switch (cell.getCellType()) {
		case STRING:
			cellData = String.valueOf(cell.getStringCellValue());
			break;

		case BOOLEAN:
			cellData = String.valueOf(cell.getBooleanCellValue());
			break;

		case NUMERIC:
			if (DateUtil.isCellDateFormatted(cell)) {
				cellData = String.valueOf(cell.getDateCellValue());
			} else {
				cellData = String.valueOf(cell.getNumericCellValue());
				Double d = new Double(cellData);

				if (d % 1 == 0) {
					int intValue;
					intValue = d.intValue();
					cellData = String.valueOf(intValue);
				}
			}

			break;

		case BLANK:
			cellData = "";
			break;

		case FORMULA:

			switch (cell.getCachedFormulaResultType()) {
			case NUMERIC:
				cellData = String.valueOf(cell.getNumericCellValue());
				break;
			case STRING:
				cellData = String.valueOf(cell.getStringCellValue());
				break;
			case BOOLEAN:
				cellData = String.valueOf(cell.getBooleanCellValue());
				break;
			default:
				throw (new Exception("Unknown Value type from excel sheet for Formula"));
			}
			break;

		default:
			throw (new Exception("Unknown Value type from excel sheet"));
		}

		return cellData.trim();
	}

	/**
	 * Get number of rows present in Excel
	 * 
	 * @return
	 * @throws Exception
	 */
	public int getLastRowCount() throws Exception {
		try {
			int rowCount = excelWSheet.getLastRowNum();
			return (rowCount + 1);
		} catch (Exception e) {
			Log.error(e.getMessage());
			throw (e);
		}
	}

	/**
	 * Get number of rows present in Excel
	 * 
	 * @return
	 * @throws Exception
	 */
	public int getCellCount(int rowNumber) throws Exception {
		try {
			int rowCount = getLastRowCount();
			if (rowNumber < 0 || rowNumber >= rowCount) {
				throw new Exception(
						"Invalid row number passed : " + rowNumber + ". It should be between 0 and " + (rowCount - 1));
			}

			XSSFRow row = excelWSheet.getRow(rowNumber);
			int cellCount = row.getPhysicalNumberOfCells();
			return cellCount;
		} catch (Exception e) {
			Log.error(e.getMessage());
			throw (e);
		}
	}

	/**
	 * Excluding top row as header and first column as numbering column
	 * 
	 * @return
	 * @throws Exception
	 */
	public String[][] getTableArray() throws Exception {

		int totalRows = getLastRowCount();
		int totalCols = getCellCount(0);

		String[][] tabArray = null;

		int startRow = 0;

		int startCol = 0;

		int ci, cj;

		// you can write a function as well to get Column count

		tabArray = new String[totalRows][totalCols];

		ci = 0;

		for (int i = startRow; i < totalRows; i++, ci++) {
			cj = 0;
			for (int j = startCol; j < totalCols; j++, cj++) {

				tabArray[ci][cj] = getCellData(i, j);
				Log.debug("Row : " + i + ", Col : " + j + ", Value : " + tabArray[ci][cj]);
			}
		}

		return (tabArray);
	}
}
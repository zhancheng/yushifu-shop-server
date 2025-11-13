package com.jemmy.framework.utils;

import com.jemmy.framework.exception.ResultException;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ExcelUtils {

    public static Map<String, Set<String>> getAllRowTitle(File file, Integer titleRows) throws IOException, InvalidFormatException {
        Map<String, Set<String>> res = new HashMap<>();

        XSSFWorkbook workbook = new XSSFWorkbook(file);

        int sheetNum = workbook.getNumberOfSheets();

        for (int s = 0; s < sheetNum; s++) {
            //定义工作表
            XSSFSheet xssfSheet = workbook.getSheetAt(s);

            Set<String> set = new HashSet<>();

            //定义行
            //默认第一行为标题行，index = 0
            XSSFRow titleRow = xssfSheet.getRow(titleRows);

            if (titleRow == null) {
                throw new ResultException("当前标题行数据不存在");
            }

            // 循环取每个单元格(cell)的数据
            for (int i = 0; i < titleRow.getLastCellNum(); i++) {
                XSSFCell titleCell = titleRow.getCell(i);
                set.add(getString(titleCell));
            }

            res.put(xssfSheet.getSheetName(), set);
        }

        return res;
    }

    public static List<Map<String, String>> toList(InputStream inputStream) throws IOException {
        XSSFWorkbook workbook = new XSSFWorkbook(inputStream);

        //定义工作表
        XSSFSheet xssfSheet = workbook.getSheetAt(0);

        List<Map<String, String>> list = new ArrayList<Map<String, String>>();

        //定义行
        //默认第一行为标题行，index = 0
        XSSFRow titleRow = xssfSheet.getRow(0);

        //循环取每行的数据
        for (int rowIndex = 1; rowIndex < xssfSheet.getPhysicalNumberOfRows(); rowIndex++) {
            XSSFRow xssfRow = xssfSheet.getRow(rowIndex);
            if (xssfRow == null) {
                continue;
            }

            Map<String, String> map = new LinkedHashMap<>();

            // 循环取每个单元格(cell)的数据
            for (int i = 0; i < xssfRow.getLastCellNum(); i++) {
                XSSFCell titleCell = titleRow.getCell(i);
                XSSFCell xssfCell = xssfRow.getCell(i);

                String value = getString(xssfCell);

                if (StringUtils.isExist(value)) {
                    map.put(getString(titleCell) , value);
                }
            }

            list.add(map);
        }

        return list;
    }

    public static File toFile(List<Map<String, String>> list) throws IOException {
        Map<String, List<Map<String, String>>> map = new HashMap<>();
        map.put("Sheet", list);
        return toFile(map);
    }

    public static File toFile(Map<String, List<Map<String, String>>> map) throws IOException {
        HSSFWorkbook workbook = new HSSFWorkbook();

        map.forEach((k, v) -> {
            List<String> names = new ArrayList<>();

            for (Map<String, String> item : v) {
                item.forEach((key, val) -> {
                    if (!names.contains(key)) {
                        names.add(key);
                    }
                });
            }

            HSSFSheet sheet = workbook.createSheet(k);

            HSSFRow nameRows = sheet.createRow(0);

            for (int i = 0; i < names.size(); i++) {
                HSSFCell cell = nameRows.createCell(i);
                cell.setCellValue(names.get(i));
            }

            for (int i = 0; i < v.size(); i++) {
                HSSFRow rows = sheet.createRow(i + 1);

                Map<String, String> item = v.get(i);

                for (int ni = 0; ni < names.size(); ni++) {
                    HSSFCell cell = rows.createCell(ni);
                    String n = names.get(ni);
                    cell.setCellValue(item.getOrDefault(n, ""));
                }
            }
        });

        File file = File.createTempFile("process-excel-", ".xlsx");

        workbook.write(file);

        return file;
    }

    public static File blockToFile(Map<String, List<List<Map<String, String>>>> map) throws IOException {
        HSSFWorkbook workbook = new HSSFWorkbook();

        AtomicInteger startCell = new AtomicInteger();

        map.forEach((k, v) -> {

            HSSFSheet sheet = workbook.createSheet(k);

            for (List<Map<String, String>> list : v) {
                List<String> names = new ArrayList<>();

                for (Map<String, String> item : list) {
                    item.forEach((key, val) -> {
                        if (!names.contains(key)) {
                            names.add(key);
                        }
                    });
                }

                HSSFRow nameRows = sheet.getRow(0);

                if (nameRows == null) {
                    nameRows = sheet.createRow(0);
                }

                for (int i = startCell.get(); i < names.size() + startCell.get(); i++) {
                    HSSFCell cell = nameRows.createCell(i);
                    cell.setCellValue(names.get(i - startCell.get()));
                }

                for (int i = 0; i < list.size(); i++) {
                    HSSFRow rows = sheet.getRow(i + 1);

                    if (rows == null) {
                        rows = sheet.createRow(i + 1);
                    }

                    Map<String, String> item = list.get(i);

                    for (int ni = startCell.get(); ni < names.size() + startCell.get(); ni++) {
                        HSSFCell cell = rows.getCell(ni);

                        if (cell == null) {
                            cell = rows.createCell(ni);
                        }

                        String n = names.get(ni - startCell.get());
                        cell.setCellValue(item.getOrDefault(n, ""));
                    }
                }

                startCell.set(startCell.get() + names.size() + 1);
            }
        });

        File file = File.createTempFile("process-excel-", ".xlsx");

        workbook.write(file);

        return file;
    }

    public static Map<String, List<Map<String, String>>> toJson(File file, Integer titleRows) throws IOException, InvalidFormatException {
        XSSFWorkbook workbook = new XSSFWorkbook(file);

        Map<String, List<Map<String, String>>> res = new HashMap<>();

        int sheetNum = workbook.getNumberOfSheets();

        for (int s = 0; s < sheetNum; s++) {
            //定义工作表
            XSSFSheet xssfSheet = workbook.getSheetAt(s);

            List<Map<String, String>> list = new ArrayList<Map<String, String>>();

            //定义行
            //默认第一行为标题行，index = 0
            XSSFRow titleRow = xssfSheet.getRow(titleRows);

            //循环取每行的数据
            for (int rowIndex = titleRows + 1; rowIndex < xssfSheet.getPhysicalNumberOfRows(); rowIndex++) {
                XSSFRow xssfRow = xssfSheet.getRow(rowIndex);
                if (xssfRow == null) {
                    continue;
                }

                Map<String, String> map = new LinkedHashMap<>();

                // 循环取每个单元格(cell)的数据
                for (int idx = 0, i = 0; i < xssfRow.getPhysicalNumberOfCells(); i++, idx++) {
                    XSSFCell titleCell = titleRow.getCell(idx);
                    XSSFCell xssfCell = xssfRow.getCell(idx);

                    String value = getString(xssfCell);

                    if (StringUtils.isExist(value)) {
                        map.put(getString(titleCell) , value);
                    } else {
                        i--;
                    }
                }

                list.add(map);
            }

            res.put(xssfSheet.getSheetName(), list);
        }

        return res;
    }

    public static List<Map<String, String>> toJson(File file, Integer titleRows, String sheet) throws IOException, InvalidFormatException {
        XSSFWorkbook workbook = new XSSFWorkbook(file);

        List<Map<String, String>> list = new ArrayList<Map<String, String>>();

        int sheetNum = workbook.getNumberOfSheets();

        for (int s = 0; s < sheetNum; s++) {
            //定义工作表
            XSSFSheet xssfSheet = workbook.getSheetAt(s);

            if (xssfSheet.getSheetName().equals(sheet)) {
                //定义行
                XSSFRow titleRow = xssfSheet.getRow(titleRows);

                //循环取每行的数据
                for (int rowIndex = titleRows + 1; rowIndex < xssfSheet.getPhysicalNumberOfRows(); rowIndex++) {
                    XSSFRow xssfRow = xssfSheet.getRow(rowIndex);
                    if (xssfRow == null) {
                        continue;
                    }

                    Map<String, String> map = new LinkedHashMap<>();

                    // 循环取每个单元格(cell)的数据
                    for (int idx = 0, i = 0; i < xssfRow.getPhysicalNumberOfCells(); i++, idx++) {
                        XSSFCell titleCell = titleRow.getCell(idx);
                        XSSFCell xssfCell = xssfRow.getCell(idx);

                        String title = getString(titleCell);

                        if (StringUtils.isExist(title)) {
                            map.put(title, getString(xssfCell));
                        }
                    }

                    list.add(map);
                }

                break;
            }
        }

        return list;
    }

    private static String getString(XSSFCell xssfCell) {
        if (xssfCell == null) {
            return "";
        }

        if (!xssfCell.getCellType().equals(CellType.STRING)) {
            xssfCell.setCellType(CellType.STRING);
        }

        return xssfCell.getStringCellValue();
    }
}

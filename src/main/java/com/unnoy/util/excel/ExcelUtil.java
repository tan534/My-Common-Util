package com.unnoy.util.excel;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.lang.reflect.Field;
import java.util.*;

/**
 * Excel 操作工具类，支持 xls 和 xlsx 格式的读取与写入。
 *
 * <p>适用场景：
 * <ul>
 *   <li>导入 Excel 数据到系统（如批量导入用户）</li>
 *   <li>导出报表数据为 Excel 文件，提供给用户下载</li>
 *   <li>基于 Excel 模板的动态数据填充</li>
 * </ul>
 *
 * <p>设计要点：
 * <ul>
 *   <li>所有单元格读取时统一转为字符串，调用方自行处理类型转换</li>
 *   <li>自动识别 xls/xlsx 格式</li>
 *   <li>依赖 poi-ooxml 5.2.5</li>
 * </ul>
 */
public final class ExcelUtil {

    private ExcelUtil() {
    }

    // ==================== 读取 ====================

    /**
     * 读取 Excel 文件第一页的全部内容，每行为 List&lt;String&gt;。
     *
     * <p>应用场景：导入 Excel 数据前预览内容。
     *
     * @param filePath Excel 文件路径
     * @return 二维列表，每行是一个 List&lt;String&gt;
     */
    public static List<List<String>> read(String filePath) {
        return read(filePath, 0);
    }

    /**
     * 读取 Excel 指定页的全部内容。
     *
     * @param filePath   Excel 文件路径
     * @param sheetIndex 页索引（从0开始）
     * @return 二维列表
     */
    public static List<List<String>> read(String filePath, int sheetIndex) {
        if (filePath == null) {
            return new ArrayList<>();
        }
        try (FileInputStream fis = new FileInputStream(filePath)) {
            return read(fis, filePath, sheetIndex);
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    /**
     * 从输入流读取 Excel，需要提供文件名以判断格式。
     *
     * <p>应用场景：处理上传的 Excel 文件流（Spring MVC MultipartFile）。
     *
     * @param is       输入流
     * @param fileName 文件名（用于判断 xls/xlsx）
     * @return 二维列表
     */
    public static List<List<String>> read(InputStream is, String fileName) {
        return read(is, fileName, 0);
    }

    /**
     * 从输入流读取 Excel 指定页。
     */
    public static List<List<String>> read(InputStream is, String fileName, int sheetIndex) {
        List<List<String>> result = new ArrayList<>();
        if (is == null) {
            return result;
        }
        try {
            Workbook workbook = createWorkbook(is, fileName);
            if (workbook == null) {
                return result;
            }
            Sheet sheet = workbook.getSheetAt(sheetIndex);
            for (Row row : sheet) {
                List<String> rowData = new ArrayList<>();
                for (int i = 0; i < row.getLastCellNum(); i++) {
                    rowData.add(getCellString(row.getCell(i)));
                }
                result.add(rowData);
            }
            workbook.close();
        } catch (IOException e) {
            // return whatever was read
        }
        return result;
    }

    /**
     * 读取 Excel 第一页，将首行作为表头，返回 List&lt;Map&gt;。
     *
     * <p>应用场景：导入带表头的 Excel 数据，每行映射为 Map（key=表头，value=单元格值）。
     *
     * @param filePath Excel 文件路径
     * @return List&lt;Map&gt;，每个 Map 的 key 来自首行表头
     */
    public static List<Map<String, String>> readWithHeader(String filePath) {
        List<List<String>> allData = read(filePath);
        return convertToHeaderMap(allData);
    }

    // ==================== 写入 ====================

    /**
     * 将二维数据写入 Excel 文件（xlsx 格式）。
     *
     * <p>应用场景：导出数据报表。
     *
     * @param filePath 目标文件路径
     * @param data     数据（每行一个 List&lt;String&gt;）
     */
    public static void write(String filePath, List<List<String>> data) {
        write(filePath, null, data);
    }

    /**
     * 将二维数据写入 Excel（xlsx），首行为表头。
     *
     * @param filePath 目标文件路径
     * @param headers  表头（作为第一行）
     * @param data     数据行
     */
    public static void write(String filePath, List<String> headers, List<List<String>> data) {
        if (filePath == null) {
            return;
        }
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Sheet1");
            int rowIndex = 0;
            // 写表头
            if (headers != null && !headers.isEmpty()) {
                Row headerRow = sheet.createRow(rowIndex++);
                for (int i = 0; i < headers.size(); i++) {
                    headerRow.createCell(i).setCellValue(headers.get(i));
                }
            }
            // 写数据
            if (data != null) {
                for (List<String> rowData : data) {
                    Row row = sheet.createRow(rowIndex++);
                    for (int i = 0; i < rowData.size(); i++) {
                        row.createCell(i).setCellValue(rowData.get(i));
                    }
                }
            }
            // 写出
            File parent = new File(filePath).getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
            }
        } catch (IOException e) {
            // silently fail
        }
    }

    /**
     * 将带表头的数据写入 Excel。
     *
     * @param filePath 目标文件路径
     * @param headers  表头
     * @param data     Map 列表（key=表头值, value=单元格值）
     */
    public static void writeWithHeader(String filePath, List<String> headers,
                                       List<Map<String, String>> data) {
        if (filePath == null) {
            return;
        }
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Sheet1");
            int rowIndex = 0;
            // 写表头
            Row headerRow = sheet.createRow(rowIndex++);
            for (int i = 0; i < headers.size(); i++) {
                headerRow.createCell(i).setCellValue(headers.get(i));
            }
            // 写数据行
            if (data != null) {
                for (Map<String, String> rowMap : data) {
                    Row row = sheet.createRow(rowIndex++);
                    for (int i = 0; i < headers.size(); i++) {
                        String value = rowMap.get(headers.get(i));
                        row.createCell(i).setCellValue(value != null ? value : "");
                    }
                }
            }
            File parent = new File(filePath).getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
            }
        } catch (IOException e) {
            // silently fail
        }
    }

    /**
     * 将 Java Bean 列表导出为 Excel，使用 Bean 字段名作为表头。
     *
     * <p>应用场景：将数据库查询结果直接导出为 Excel。
     *
     * @param filePath 目标文件路径
     * @param beans    Bean 列表
     */
    public static void writeBeans(String filePath, List<?> beans) {
        if (filePath == null || beans == null || beans.isEmpty()) {
            return;
        }
        Class<?> clazz = beans.get(0).getClass();
        Field[] fields = clazz.getDeclaredFields();
        List<String> headers = new ArrayList<>();
        for (Field f : fields) {
            headers.add(f.getName());
        }
        List<List<String>> data = new ArrayList<>();
        for (Object bean : beans) {
            List<String> row = new ArrayList<>();
            for (Field f : fields) {
                f.setAccessible(true);
                try {
                    Object val = f.get(bean);
                    row.add(val != null ? val.toString() : "");
                } catch (IllegalAccessException e) {
                    row.add("");
                }
            }
            data.add(row);
        }
        write(filePath, headers, data);
    }

    // ==================== 模板导出 ====================

    /**
     * 基于模板文件导出 Excel，用 params 中的键值替换模板中的 ${key} 占位符。
     *
     * <p>应用场景：合同、报表等有固定模板的导出。
     *
     * @param filePath     输出文件路径
     * @param templatePath 模板文件路径
     * @param params       替换参数（key → value）
     */
    public static void writeFromTemplate(String filePath, String templatePath, Map<String, String> params) {
        if (filePath == null || templatePath == null || params == null) {
            return;
        }
        try (FileInputStream fis = new FileInputStream(templatePath);
             Workbook workbook = createWorkbook(fis, templatePath)) {
            if (workbook == null) {
                return;
            }
            Sheet sheet = workbook.getSheetAt(0);
            for (Row row : sheet) {
                for (int i = 0; i < row.getLastCellNum(); i++) {
                    Cell cell = row.getCell(i);
                    if (cell != null && cell.getCellType() == CellType.STRING) {
                        String val = cell.getStringCellValue();
                        for (Map.Entry<String, String> entry : params.entrySet()) {
                            val = val.replace("${" + entry.getKey() + "}", entry.getValue());
                        }
                        cell.setCellValue(val);
                    }
                }
            }
            File parent = new File(filePath).getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
            }
            workbook.close();
        } catch (IOException e) {
            // silently fail
        }
    }

    // ==================== 工具方法 ====================

    /**
     * 根据文件名判断是否为 xlsx 格式。
     */
    public static boolean isXlsx(String fileName) {
        return fileName != null && fileName.toLowerCase().endsWith(".xlsx");
    }

    /**
     * 获取 Excel 文件的页数量。
     */
    public static int sheetCount(String filePath) {
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = createWorkbook(fis, filePath)) {
            return workbook != null ? workbook.getNumberOfSheets() : 0;
        } catch (IOException e) {
            return 0;
        }
    }

    /**
     * 获取 Excel 文件所有页的名称。
     */
    public static List<String> sheetNames(String filePath) {
        List<String> names = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = createWorkbook(fis, filePath)) {
            if (workbook != null) {
                for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                    names.add(workbook.getSheetName(i));
                }
            }
        } catch (IOException e) {
            // return empty
        }
        return names;
    }

    // ==================== 内部方法 ====================

    private static Workbook createWorkbook(InputStream is, String fileName) throws IOException {
        if (isXlsx(fileName)) {
            return new XSSFWorkbook(is);
        } else {
            return new HSSFWorkbook(is);
        }
    }

    private static String getCellString(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                }
                // 防止科学计数法
                double val = cell.getNumericCellValue();
                if (val == Math.floor(val) && !Double.isInfinite(val)) {
                    return String.valueOf((long) val);
                }
                return String.valueOf(val);
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return cell.getStringCellValue();
                } catch (Exception e) {
                    return String.valueOf(cell.getNumericCellValue());
                }
            default:
                return "";
        }
    }

    private static List<Map<String, String>> convertToHeaderMap(List<List<String>> allData) {
        List<Map<String, String>> result = new ArrayList<>();
        if (allData == null || allData.size() < 2) {
            return result;
        }
        List<String> headers = allData.get(0);
        for (int i = 1; i < allData.size(); i++) {
            Map<String, String> row = new LinkedHashMap<>();
            List<String> rowData = allData.get(i);
            for (int j = 0; j < headers.size(); j++) {
                String value = j < rowData.size() ? rowData.get(j) : "";
                row.put(headers.get(j), value);
            }
            result.add(row);
        }
        return result;
    }
}

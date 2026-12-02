package com.linkpay.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class PrintUtils {

    // JSON格式输出（最推荐）
    public static void printAsJson(Object obj) {
        ObjectMapper mapper = new ObjectMapper()
                .enable(SerializationFeature.INDENT_OUTPUT)
                .disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
                .setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));

        try {
            System.out.println(mapper.writeValueAsString(obj));
        } catch (Exception e) {
            System.out.println(obj.toString());
        }
    }

    // 表格格式输出
    public static void printAsTable(List<?> list) {
        if (list == null || list.isEmpty()) {
            System.out.println("No data");
            return;
        }
        System.out.println(formatAsTable(list));
    }


    // 兼容Java 8及以下版本的repeat方法
    private static String repeat(String str, int count) {
        if (count <= 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(str);
        }
        return sb.toString();
    }
    public static String formatAsTable(Object obj) {
        if (obj == null) return "null";

        Class<?> clazz = obj.getClass();
        Field[] fields = clazz.getDeclaredFields();

        StringBuilder sb = new StringBuilder();
        sb.append("\n").append(repeat("=", 60)).append("\n");
        sb.append(String.format("  %s Details\n", clazz.getSimpleName()));
        sb.append(repeat("=", 60)).append("\n");

        List<String[]> rows = new ArrayList<>();
        int maxKeyLength = 0;

        for (Field field : fields) {
            field.setAccessible(true);
            try {
                String key = field.getName();
                Object value = field.get(obj);
                String valueStr = (value == null) ? "null" : value.toString();

                maxKeyLength = Math.max(maxKeyLength, key.length());
                rows.add(new String[]{key, valueStr});
            } catch (IllegalAccessException e) {
                rows.add(new String[]{field.getName(), "N/A"});
            }
        }

        for (String[] row : rows) {
            sb.append(String.format("  %-" + (maxKeyLength + 2) + "s : %s\n",
                    row[0], row[1]));
        }

        sb.append(repeat("=", 60));
        return sb.toString();
    }

    // 批量打印多个对象
    public static String formatAsTable(List<?> objects) {
        if (objects == null || objects.isEmpty()) {
            return "No data available";
        }

        StringBuilder sb = new StringBuilder();
        Class<?> clazz = objects.get(0).getClass();
        Field[] fields = clazz.getDeclaredFields();

        // 获取表头
        String[] headers = new String[fields.length];
        for (int i = 0; i < fields.length; i++) {
            headers[i] = fields[i].getName();
        }

        // 收集数据
        List<String[]> data = new ArrayList<>();
        for (Object obj : objects) {
            String[] row = new String[fields.length];
            for (int i = 0; i < fields.length; i++) {
                fields[i].setAccessible(true);
                try {
                    Object value = fields[i].get(obj);
                    row[i] = (value == null) ? "null" : value.toString();
                } catch (Exception e) {
                    row[i] = "N/A";
                }
            }
            data.add(row);
        }

        return formatTable(headers, data.toArray(new String[0][]));
    }

    private static String formatTable(String[] headers, String[][] data) {
        int[] columnWidths = new int[headers.length];

        // 计算每列最大宽度
        for (int i = 0; i < headers.length; i++) {
            columnWidths[i] = headers[i].length();
            for (String[] row : data) {
                if (row[i] != null && row[i].length() > columnWidths[i]) {
                    columnWidths[i] = row[i].length();
                }
            }
            columnWidths[i] += 2; // 添加一些padding
        }

        StringBuilder sb = new StringBuilder();
        sb.append("\n").append("+");
        for (int width : columnWidths) {
            sb.append(repeat("-", width)).append("+");
        }
        sb.append("\n");

        // 表头
        sb.append("|");
        for (int i = 0; i < headers.length; i++) {
            sb.append(String.format(" %-" + (columnWidths[i] - 1) + "s|", headers[i]));
        }
        sb.append("\n");

        // 分隔线
        sb.append("+");
        for (int width : columnWidths) {
            sb.append(repeat("=",width)).append("+");
        }
        sb.append("\n");

        // 数据行
        for (String[] row : data) {
            sb.append("|");
            for (int i = 0; i < row.length; i++) {
                sb.append(String.format(" %-" + (columnWidths[i] - 1) + "s|",
                        row[i] != null ? row[i] : ""));
            }
            sb.append("\n");

            // 行分隔线
            sb.append("+");
            for (int width : columnWidths) {
                sb.append(repeat("-",width)).append("+");
            }
            sb.append("\n");
        }

        return sb.toString();
    }
}

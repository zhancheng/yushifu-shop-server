package com.jemmy.framework.controller.plusin.backup;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BackupInterceptor {
    private final static Set<String> tables = new HashSet<>();

    /**
     * 添加备份表
     * @param table 表名
     */
    public static void addTable(String table) {
        tables.add(table);
    }

    /**
     * 执行备份拦截
     * @param table 表名
     * @param sql sql 语句
     * @return sql 语句
     */
    public static String execute(String table, String sql) {
        if (!tables.contains(table)) {
            return sql;
        }

        // 判断是否为分页语句
        if (!sql.contains("limit")) {
            return sql;
        }

        System.out.println(sql);

        // 获取表别名
        Pattern pattern = Pattern.compile("\\bFROM\\s+([\\w.]+)\\s+([\\w.]+)", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(sql);

        if (!matcher.find()) {
            return sql;
        }

        String alias = matcher.group(2);

        // 查找语句中 where 位置
        int whereIndex = sql.indexOf("where");

        // 查找表名位置
        int tableIndex = sql.indexOf(table + " " + alias);

        StringBuilder sb = new StringBuilder(sql);

        // 如果不存在 where ，直接在表别名后面加上 where
        if (whereIndex == -1) {
            sb.insert(tableIndex + table.length() + alias.length() + 1, " where " + alias + ".backup <> 1");
        } else {
            sb.insert(whereIndex + 6, alias + ".backup <> 1 and ");
        }

        sql = sb.toString();

        return sql;
    }
}

package com.jemmy.framework.controller;

import com.jemmy.framework.controller.plusin.backup.BackupInterceptor;
import org.hibernate.resource.jdbc.spi.StatementInspector;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JpaInterceptor implements StatementInspector {
    @Override
    public String inspect(String s) {
        // 过滤非 select 语句
        if (!s.startsWith("select")) {
            return s;
        }

        // 获取表名
        Pattern pattern = Pattern.compile("\\bFROM\\s+([\\w.]+)", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(s);

        if (!matcher.find()) {
            return s;
        }

        String table = matcher.group(1);

        if (table.equals("statistics")) {
            return s;
        }

        s = BackupInterceptor.execute(table, s);

        return s;
    }
}

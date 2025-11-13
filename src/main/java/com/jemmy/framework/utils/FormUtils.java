package com.jemmy.framework.utils;

public class FormUtils {

    /**
     * 对电话号码进行掩码处理，保留最后 4 位数字，其余数字用 * 代替。
     * 对于非数字字符（例如 -、空格等）保持不变。
     *
     * @param phone 电话号码，可能包含格式字符
     * @return 掩码后的电话号码，如果输入为 null 则返回 null
     */
    public static String maskPhone(String phone) {
        if (phone == null) {
            return null;
        }

        // 统计输入中数字的总个数
        int totalDigits = 0;
        for (char c : phone.toCharArray()) {
            if (Character.isDigit(c)) {
                totalDigits++;
            }
        }

        // 如果数字不足或等于 4 个，则不进行掩码处理
        if (totalDigits <= 4) {
            return phone;
        }

        StringBuilder sb = new StringBuilder();
        int digitCount = 0;
        // 遍历原字符串，遇到数字则根据位置决定是否掩码
        for (char c : phone.toCharArray()) {
            if (Character.isDigit(c)) {
                digitCount++;
                // 掩码条件：当前数字位在总数字数减去4之前
                if (digitCount <= totalDigits - 4) {
                    sb.append("*");
                } else {
                    sb.append(c);
                }
            } else {
                // 非数字字符直接保留
                sb.append(c);
            }
        }
        return sb.toString();
    }

}

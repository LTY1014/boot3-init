package com.lty.util;

import com.lty.constant.UserConstant;
import org.springframework.util.DigestUtils;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.regex.Pattern;

/**
 * 密码工具类
 *
 * @author lty
 */
public class PasswordUtil {

    private static final Pattern UPPER_CASE = Pattern.compile("[A-Z]");  // 大写字母
    private static final Pattern LOWER_CASE = Pattern.compile("[a-z]");  // 小写字母
    private static final Pattern DIGIT = Pattern.compile("\\d");  // 数字
    private static final Pattern SPECIAL_CHAR = Pattern.compile("[^A-Za-z0-9\\s]");  // 特殊字符
    private static final String[] KEYBOARD_ROWS = {
            "qwertyuiop",
            "asdfghjkl",
            "zxcvbnm",
            "1234567890"
    };
    private static final int SALT_LENGTH = 16;  // 盐值长度

    /**
     * 验证密码是否匹配
     */
    public static boolean isValidPassword(String inputPassword, String storedPassword) {
        String hashedInput = encodePassword(inputPassword);
        return hashedInput.equals(storedPassword);
    }

    /**
     * 密码加密
     */
    public static String encodePassword(String password) {
        return DigestUtils.md5DigestAsHex((UserConstant.SALT + password).getBytes());
    }

    /**
     * 检查密码强度（长度 >=位数，必须同时包含大写字母、小写字母、数字、特殊字符，且不含连续/重复/键盘序列等弱口令模式）
     */
    public static boolean isPasswordStrong(String password) {
        if (password == null || password.length() < UserConstant.PASSWORD_LENGTH) {
            return false;
        }
        return UPPER_CASE.matcher(password).find()
                && LOWER_CASE.matcher(password).find()
                && DIGIT.matcher(password).find()
                && SPECIAL_CHAR.matcher(password).find()
                && !hasWeakPattern(password);
    }

    /**
     * 检查是否存在弱口令模式：
     * 1. 连续重复字符（>=3位，如 aaa、111）
     * 2. 连续递增或递减字母/数字（>=3位，如 123、321、abc、cba）
     * 3. 常见键盘连续序列（>=3位，如 qwe、asd、zxc、ewq）
     */
    public static boolean hasWeakPattern(String password) {
        if (password == null || password.length() < 3) {
            return false;
        }
        String lower = password.toLowerCase();
        for (int i = 0; i <= lower.length() - 3; i++) {
            char c1 = lower.charAt(i);
            char c2 = lower.charAt(i + 1);
            char c3 = lower.charAt(i + 2);
            // 连续重复 >= 3 位
            if (c1 == c2 && c2 == c3) {
                return true;
            }
            // 连续递增或递减的数字或字母 >= 3 位
            boolean allDigits = Character.isDigit(c1) && Character.isDigit(c2) && Character.isDigit(c3);
            boolean allLetters = Character.isLetter(c1) && Character.isLetter(c2) && Character.isLetter(c3);
            if ((allDigits || allLetters) && ((c2 - c1 == 1 && c3 - c2 == 1) || (c2 - c1 == -1 && c3 - c2 == -1))) {
                return true;
            }
            // 常见键盘连续序列（正向或反向）>= 3 位
            String sub = lower.substring(i, i + 3);
            String reversedSub = new StringBuilder(sub).reverse().toString();
            for (String row : KEYBOARD_ROWS) {
                if (row.contains(sub) || row.contains(reversedSub)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 获取密码强度详情
     */
    public static String getPasswordStrengthInfo(String password) {
        StringBuilder sb = new StringBuilder();
        if (password == null || password.length() < UserConstant.PASSWORD_LENGTH) {
            sb.append("密码长度至少为").append(UserConstant.PASSWORD_LENGTH).append("位；");
        }
        if (password == null || !UPPER_CASE.matcher(password).find()) {
            sb.append("密码必须包含大写字母；");
        }
        if (password == null || !LOWER_CASE.matcher(password).find()) {
            sb.append("密码必须包含小写字母；");
        }
        if (password == null || !DIGIT.matcher(password).find()) {
            sb.append("密码必须包含数字；");
        }
        if (password == null || !SPECIAL_CHAR.matcher(password).find()) {
            sb.append("密码必须包含特殊字符；");
        }
        if (password != null && hasWeakPattern(password)) {
            sb.append("密码不能包含连续字符（如123、abc）、重复字符（如aaa）或常见键盘序列（如qwe、asd）；");
        }
        return sb.toString();
    }

    /**
     * 生成随机密码（包含数字、大小写字母、特殊字符）
     */
    public static String generateRandomPassword(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()_-+=<>?";
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    /**
     * 生成随机盐值（Base64编码）
     */
    public static String generateSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * 密码工具类测试
     *
     * @author lty
     */
    public static void main(String[] args) {
        String password = "123456";
        String hashedPassword = encodePassword(password);
        System.out.println("哈希后密码: " + hashedPassword);
        System.out.println("验证结果: " + isValidPassword(password, hashedPassword));
        System.out.println("密码强度: " + isPasswordStrong(password));
        System.out.println("密码强度详情: " + getPasswordStrengthInfo(password));
    }

    // 私有构造函数
    private PasswordUtil() {
        throw new IllegalStateException("工具类不可实例化");
    }
}
package cn.iocoder.yudao.framework.datasource.utils;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Lilia
 * @Description 校验用户传入的 SQL 条件字符串是否安全
 * @date 2025/5/5 05:12
 **/
public class SafeConditionParser {
    // 可允许的字段白名单（根据你的数据表字段调整）
    private static final List<String> ALLOWED_FIELDS = Arrays.asList(
            "title", "author", "category", "create_time", "status", "summary", "sub_title",
            "content", "content_type", "sort", "editor", "short_title"
    );

    // 关键词黑名单（防 SQL 注入）
    private static final List<String> FORBIDDEN_KEYWORDS = Arrays.asList(
            "drop", "delete", "insert", "update", "alter", "truncate", ";", "--", "/*", "*/"
    );

    // 简单字段匹配正则（允许字段名、函数名）
    private static final Pattern FIELD_PATTERN = Pattern.compile( "(?i)\\b[a-zA-Z_][a-zA-Z0-9_]*\\b");


    private static boolean isSqlKeyword(String token) {
        List<String> sqlKeywords = Arrays.asList(
                "and", "or", "like", "in", "not", "is", "null", "between"
        );
        return sqlKeywords.contains(token.toLowerCase());
    }


    /**
     * 判断是否是安全的条件 SQL 语句。
     */
    public static boolean isSafe(String condition) {
        if (condition == null || condition.length() > 500) {
            return false;  // 长度限制
        }

        String lower = condition.toLowerCase();

        // 黑名单关键字过滤
        for (String keyword : FORBIDDEN_KEYWORDS) {
            if (lower.contains(keyword)) {
                return false;
            }
        }

        // 提取所有可能的字段/标识符
        Matcher matcher = FIELD_PATTERN.matcher(condition);
        while (matcher.find()) {
            String token = matcher.group();
            if (!ALLOWED_FIELDS.contains(token.toLowerCase()) &&
                    !isSqlKeyword(token)) {
                return false;
            }
        }

        return true;
    }
}

package cn.iocoder.yudao.framework.common.util.string;

import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import org.apache.commons.lang3.StringUtils;

import java.text.MessageFormat;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * 字符串工具类
 *
 * @author 芋道源码
 */
public class StrUtils{

    public static final String DOT = ".";

    /** 下划线 */
    public static final char C_Underline = '_';

    public static final String Underline = "" + C_Underline;

    /**
     * 字符常量：反斜杠 {@code "/"}
     */
    public static final char C_BACKSLASH = '\\';

    /**
     * 字符串常量：反斜杠 {@code "\"}
     */
    public static final String BACKSLASH = "" + C_BACKSLASH;

    /**
     * 字符常量：斜杠 {@code "/"}
     */
    public static final char C_SLASH = '/';

    /**
     * 字符串常量：斜杠 {@code "/"}
     */
    public static final String SLASH = "" + C_SLASH;

    /**
     * 字符常量：逗号 {@code ','}
     */
    public static final char C_COMMA = ',';

    /**
     * 字符串常量：逗号 {@code ','}
     */
    public static final String COMMA = "" + C_COMMA;

    public static String maxLength(CharSequence str, int maxLength) {
        return StrUtil.maxLength(str, maxLength - 3); // -3 的原因，是该方法会补充 ... 恰好
    }

    /**
     * 给定字符串是否以任何一个字符串开始
     * 给定字符串和数组为空都返回 false
     *
     * @param str      给定字符串
     * @param prefixes 需要检测的开始字符串
     * @since 3.0.6
     */
    public static boolean startWithAny(String str, Collection<String> prefixes) {
        if (StrUtil.isEmpty(str) || ArrayUtil.isEmpty(prefixes)) {
            return false;
        }

        for (CharSequence suffix : prefixes) {
            if (StrUtil.startWith(str, suffix, false)) {
                return true;
            }
        }
        return false;
    }

    public static List<Long> splitToLong(String value, CharSequence separator) {
        long[] longs = StrUtil.splitToLong(value, separator);
        return Arrays.stream(longs).boxed().collect(Collectors.toList());
    }

    public static Set<Long> splitToLongSet(String value) {
        return splitToLongSet(value, StrPool.COMMA);
    }

    public static Set<Long> splitToLongSet(String value, CharSequence separator) {
        long[] longs = StrUtil.splitToLong(value, separator);
        return Arrays.stream(longs).boxed().collect(Collectors.toSet());
    }

    public static List<Integer> splitToInteger(String value, CharSequence separator) {
        int[] integers = StrUtil.splitToInt(value, separator);
        return Arrays.stream(integers).boxed().collect(Collectors.toList());
    }

    /**
     * 移除字符串中，包含指定字符串的行
     *
     * @param content 字符串
     * @param sequence 包含的字符串
     * @return 移除后的字符串
     */
    public static String removeLineContains(String content, String sequence) {
        if (StrUtil.isEmpty(content) || StrUtil.isEmpty(sequence)) {
            return content;
        }
        return Arrays.stream(content.split("\n"))
                .filter(line -> !line.contains(sequence))
                .collect(Collectors.joining("\n"));
    }


    public static String leftPad(String str, int size, char padChar) {
        if (str == null) {
            return null;
        } else {
            int pads = size - str.length();
            if (pads <= 0) {
                return str;
            } else {
                return pads > 8192 ? leftPad(str, size, String.valueOf(padChar)) : repeat(padChar, pads).concat(str);
            }
        }
    }

    public static String leftPad(String str, int size, String padStr) {
        if (str == null) {
            return null;
        } else {
            if (StrUtil.isEmpty(padStr)) {
                padStr = " ";
            }

            int padLen = padStr.length();
            int strLen = str.length();
            int pads = size - strLen;
            if (pads <= 0) {
                return str;
            } else if (padLen == 1 && pads <= 8192) {
                return leftPad(str, size, padStr.charAt(0));
            } else if (pads == padLen) {
                return padStr.concat(str);
            } else if (pads < padLen) {
                return padStr.substring(0, pads).concat(str);
            } else {
                char[] padding = new char[pads];
                char[] padChars = padStr.toCharArray();

                for(int i = 0; i < pads; ++i) {
                    padding[i] = padChars[i % padLen];
                }

                return (new String(padding)).concat(str);
            }
        }
    }

    public static String repeat(char ch, int repeat) {
        if (repeat <= 0) {
            return "";
        } else {
            char[] buf = new char[repeat];
            Arrays.fill(buf, ch);
            return new String(buf);
        }
    }

    /**
     * 转二进制字符串
     *
     * @param str 字符串
     * @param leftPad 高位补零
     */
    public static String toBinary(String str, boolean leftPad) {
        StringBuilder binary = new StringBuilder();
        for (char ch : str.toCharArray()) {
            String binaryString = Integer.toBinaryString(ch);
            if (leftPad) {
                binaryString = leftPad(binaryString, 8, '0');
            }
            binary.append(binaryString);
        }
        return binary.toString();
    }

    public static String toBinary(String str) {
        return toBinary(str, true);
    }


    /**
     * 将一个字符串中的指定片段全部替换，替换过程中不进行正则处理。
     *
     * @param str
     * @param searchStr
     * @param replacement
     * @return
     */
    public static String replaceEx(String str, String searchStr, String replacement) {
        if (str == null || str.length() == 0 || replacement == null) {
            return str;
        }
        if (searchStr == null || searchStr.length() == 0 || searchStr.length() > str.length()) {
            return str;
        }
        StringBuilder sb = null;
        int lastIndex = 0;
        while (true) {
            int index = str.indexOf(searchStr, lastIndex);
            if (index < 0) {
                break;
            } else {
                if (sb == null) {
                    sb = new StringBuilder();
                }
                sb.append(str.substring(lastIndex, index));
                sb.append(replacement);
            }
            lastIndex = index + searchStr.length();
        }
        if (lastIndex == 0) {
            return str;
        }
        sb.append(str.substring(lastIndex));
        return sb.toString();
    }



    /**
     * 格式化路径，去掉`../`、`./`等类似路径避免文件泄露
     *
     * @param path 路径
     * @return 格式化路径
     */
    public static String normalizePath(String path) {
        path = path.replace('\\', '/');

        path = replaceEx(path, "../", "/");
        path = replaceEx(path, "./", "/");
        path = replaceEx(path, "~/", "/");
        if (path.endsWith("..")) {
            path = path.substring(0, path.length() - 2);
        }
        path = path.replaceAll("/+", "/");
        return path;
    }

    /**
     * MessageFormat.format
     *
     * @param message
     * @param params
     * @return
     */
    public static String messageFormat(String message, Object... params) {
        if (StringUtils.isBlank(message) || isEmpty(params)) {
            return message;
        }
        return MessageFormat.format(message, params);
    }

    /**
     * 首字符转小写
     *
     * @param str
     * @return
     */
    public static String lowerFirst(String str) {
        if (StringUtils.isEmpty(str)) {
            return str;
        }
        char firstChar = str.charAt(0);
        if (Character.isUpperCase(firstChar)) {
            return Character.toLowerCase(firstChar) + str.substring(1);
        }
        return str;
    }


    /**
     * 首字符转大写
     *
     * @param str
     * @return
     */
    public static String upperFirst(String str) {
        if (StringUtils.isEmpty(str)) {
            return str;
        }
        char firstChar = str.charAt(0);
        if (Character.isLowerCase(firstChar)) {
            return Character.toUpperCase(firstChar) + str.substring(1);
        }
        return str;
    }

    /**
     * 字符串转Map
     *
     * @param str
     * @param entrySpliter
     * @param keySpliter
     * @return
     */
    public static Map<String, String> splitToMap(String str, String entrySpliter, String keySpliter) {
        Map<String, String> map = new HashMap<>();
        if (StringUtils.isEmpty(str)) {
            return map;
        }
        String[] entries = str.split(entrySpliter);
        for (String entry : entries) {
            String[] kv = entry.split(keySpliter);
            String key = kv[0].trim();
            if (StringUtils.isEmpty(key)) {
                continue;
            }
            map.put(key, kv.length > 1 ? kv[1] : null);
        }
        return map;
    }


    public static String firstNotBlankStr(String... strArr) {
        return filterFirst(StringUtils::isNotBlank, strArr);
    }

    /**
     * 获取符合条件的第一个字符串
     *
     * @param predicate
     * @param strArr
     * @return
     */
    public static String filterFirst(Predicate<String> predicate, String... strArr) {
        if (isEmpty(strArr)) {
            return null;
        }
        for (int i = 0; i < strArr.length; i++) {
            if (predicate.test(strArr[i])) {
                return strArr[i];
            }
        }
        return null;
    }

    /**
     * * 判断一个Collection是否为空， 包含List，Set，Queue
     *
     * @param coll
     *            要判断的Collection
     * @return true：为空 false：非空
     */
    public static boolean isEmpty(Collection<?> coll) {
        return Objects.isNull(coll) || coll.isEmpty();
    }

    /**
     * * 判断一个Collection是否非空，包含List，Set，Queue
     *
     * @param coll
     *            要判断的Collection
     * @return true：非空 false：空
     */
    public static boolean isNotEmpty(Collection<?> coll) {
        return !isEmpty(coll);
    }

    /**
     * * 判断一个对象数组是否为空
     *
     * @param objects
     *            要判断的对象数组
     ** @return true：为空 false：非空
     */
    public static boolean isEmpty(Object[] objects) {
        return Objects.isNull(objects) || (objects.length == 0);
    }

    /**
     * * 判断一个对象数组是否非空
     *
     * @param objects
     *            要判断的对象数组
     * @return true：非空 false：空
     */
    public static boolean isNotEmpty(Object[] objects) {
        return !isEmpty(objects);
    }

    /**
     * * 判断一个Map是否为空
     *
     * @param map
     *            要判断的Map
     * @return true：为空 false：非空
     */
    public static boolean isEmpty(Map<?, ?> map) {
        return Objects.isNull(map) || map.isEmpty();
    }

    /**
     * * 判断一个Map是否为空
     *
     * @param map
     *            要判断的Map
     * @return true：非空 false：空
     */
    public static boolean isNotEmpty(Map<?, ?> map) {
        return !isEmpty(map);
    }

    /**
     * * 判断一个字符串是否为空串
     *
     * @param str
     *            String
     * @return true：为空 false：非空
     */
    public static boolean isEmpty(String str) {
        return Objects.isNull(str) || StringUtils.EMPTY.equals(str.trim());
    }

    /**
     * * 判断一个字符串是否为非空串
     *
     * @param str
     *            String
     * @return true：非空串 false：空串
     */
    public static boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }

    /**
     * 返回url路径后的参数集合
     *
     * @param path
     * @return
     */
    public static Map<String, String> getPathParameterMap(String path) {
        String str = StringUtils.substringAfter(path, "?");
        return splitToMap(str, "&", "=");
    }


    public static String appendIfNotEmpty(String str, String value, String appendStr) {
        if (isNotEmpty(value)) {
            str += appendStr;
        }
        return str;
    }


    /**
     * 保证路径以 `/` 结尾
     */
    public static String ensureTrailingSlash(String path) {
        if(isEmpty(path)) return "/";
        return path.endsWith("/") ? path : path + "/";
    }


    /**
     * 截取字符串
     */
    public static String truncate(String input, int maxLength) {
        if (input == null) return "";
        return input.length() <= maxLength ? input : input.substring(0, maxLength);
    }

    public static String truncate(String input) {
        return truncate(input, 350);
    }


    /**
     * 比较两个逗号分隔号分隔的字符串是否包含相同元素（忽略顺序和重复）
     * @param str1 第一个字符串（如 "a,b,c"）
     * @param str2 第二个字符串（如 "b,a,c"）
     * @return 元素集合是否一致
     */
    public static boolean isEqual(String str1, String str2) {
        // 处理null和空字符串情况
        if (str1 == null && str2 == null) return true;
        if (str1 == null || str2 == null) return false;

        // 拆分字符串并处理：去空格、过滤空值
        Set<String> set1 = processString(str1);
        Set<String> set2 = processString(str2);

        return set1.equals(set2);
    }

    /**
     * 处理字符串：拆分号拆分 -> 去空格 -> 过滤空值 -> 转为Set
     */
    public static Set<String> processString(String str, String separator) {
        if(separator == null) separator = ",";
        return Arrays.stream(str.split(separator))  // 拆号拆分，转为Stream
                .map(String::trim)           // 去除前后空格
                .filter(s -> !s.isEmpty())   // 过滤空字符串
                .collect(Collectors.toSet()); // 转为Set（自动去重）
    }

    private static Set<String> processString(String str) {
        return processString(str, null);
    }

    /**
     * 移除字符串中多余的转义符（主要处理 \" 转换为 "）
     * @param str 原始字符串（可能包含转义符）
     * @return 处理后的字符串
     */
    public static String removeEscapeCharacters(String str) {
        if (str == null) {
            return null;
        }
        // 将 \" 替换为 "（反斜杠转义的双引号还原）
        // 同时处理可能存在的其他多余反斜杠（如 \\ 转义为 \）
        return str.replace("\\\"", "\"").replace("\\\\", "\\");
    }
}

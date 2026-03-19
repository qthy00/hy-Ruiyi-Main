package cn.iocoder.yudao.framework.common.util.object;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.ReflectUtil;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Object 工具类
 *
 * @author 芋道源码
 */
public class ObjectUtils {

    /**
     * 复制对象，并忽略 Id 编号
     *
     * @param object 被复制对象
     * @param consumer 消费者，可以二次编辑被复制对象
     * @return 复制后的对象
     */
    public static <T> T cloneIgnoreId(T object, Consumer<T> consumer) {
        T result = ObjectUtil.clone(object);
        // 忽略 id 编号
        Field field = ReflectUtil.getField(object.getClass(), "id");
        if (field != null) {
            ReflectUtil.setFieldValue(result, field, null);
        }
        // 二次编辑
        if (result != null) {
            consumer.accept(result);
        }
        return result;
    }

    public static <T extends Comparable<T>> T max(T obj1, T obj2) {
        if (obj1 == null) {
            return obj2;
        }
        if (obj2 == null) {
            return obj1;
        }
        return obj1.compareTo(obj2) > 0 ? obj1 : obj2;
    }

    @SafeVarargs
    public static <T> T defaultIfNull(T... array) {
        for (T item : array) {
            if (item != null) {
                return item;
            }
        }
        return null;
    }

    @SafeVarargs
    public static <T> boolean equalsAny(T obj, T... array) {
        return Arrays.asList(array).contains(obj);
    }

    /**
     * 数组中是否存在任意对象为空
     *
     * @param objects
     * @return
     */
    public static boolean isAnyNull(Object... objects) {
        if (Objects.isNull(objects)) {
            return true;
        }
        for (Object object : objects) {
            if (Objects.isNull(object)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 字符串如果为null则返回默认值
     */
    public static String toStr(Object obj, String defaultValue) {
        return Objects.isNull(obj) ? defaultValue : obj.toString();
    }

    public static String toStr(Object obj) {
        return toStr(obj, null);
    }

    /**
     * 对象Object转指定格式
     *
     * @param obj 对象
     * @param nonNullSupplier 非空转换器
     * @param nullSupplier 空值转换器
     */
    public static <T> T nonNullOrElse(Object obj, Supplier<T> nonNullSupplier, Supplier<T> nullSupplier) {
        if (Objects.isNull(obj)) {
            return nullSupplier.get();
        }
        return nonNullSupplier.get();
    }

    public static <T> String nonNullOrElseAsString(T obj, Function<T, String> nonNullFunc) {
        return Objects.isNull(obj) ? StringUtils.EMPTY : nonNullFunc.apply(obj);
    }

    /**
     * 转长整数类型，默认返回null
     */
    public static Long toLong(Object obj) {
        return toLong(obj, null);
    }

    /**
     * 转长整数类型
     */
    public static Long toLong(Object obj, Long defaultV) {
        return nonNullOrElse(obj, () -> {
            try {
                return Long.parseLong(obj.toString());
            } catch (final NumberFormatException nfe) {
                return defaultV;
            }
        }, () -> defaultV);
    }

    /**
     * 转双精度浮点类型，默认返回null
     */
    public static Double toDouble(Object obj) {
        return toDouble(obj, null);
    }

    /**
     * 转双精度浮点类型
     */
    public static Double toDouble(Object obj, Double defaultV) {
        return nonNullOrElse(obj, () -> {
            try {
                return Double.parseDouble(obj.toString());
            } catch (final NumberFormatException nfe) {
                return defaultV;
            }
        }, () -> defaultV);
    }

    public static LocalDateTime toLocalDateTime(Object obj) {
        return toLocalDateTime(obj, null);
    }

    public static LocalDateTime toLocalDateTime(Object obj, LocalDateTime defaultV) {
        return nonNullOrElse(obj, () -> {
            try {
                return LocalDateTime.parse(obj.toString());
            } catch (DateTimeParseException e) {
                return defaultV;
            }
        }, () -> defaultV);
    }

    /**
     * 指定对象是否为null或者转成string后为空字符串
     *
     * @param obj
     * @return
     */
    public static boolean isNullOrEmptyStr(Object obj) {
        return Objects.isNull(obj) || StringUtils.isEmpty(obj.toString());
    }

}

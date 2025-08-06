package cn.iocoder.yudao.framework.common.util.collection;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.IterUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Function;

import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;

/**
 * Array 工具类
 *
 * @author 芋道源码
 */
public class ArrayUtils {

    /**
     * 将 object 和 newElements 合并成一个数组
     *
     * @param object 对象
     * @param newElements 数组
     * @param <T> 泛型
     * @return 结果数组
     */
    @SafeVarargs
    public static <T> Consumer<T>[] append(Consumer<T> object, Consumer<T>... newElements) {
        if (object == null) {
            return newElements;
        }
        Consumer<T>[] result = ArrayUtil.newArray(Consumer.class, 1 + newElements.length);
        result[0] = object;
        System.arraycopy(newElements, 0, result, 1, newElements.length);
        return result;
    }

    public static <T, V> V[] toArray(Collection<T> from, Function<T, V> mapper) {
        return toArray(convertList(from, mapper));
    }

    @SuppressWarnings("unchecked")
    public static <T> T[] toArray(Collection<T> from) {
        if (CollectionUtil.isEmpty(from)) {
            return (T[]) (new Object[0]);
        }
        return ArrayUtil.toArray(from, (Class<T>) IterUtil.getElementType(from.iterator()));
    }

    public static <T> T get(T[] array, int index) {
        if (null == array || index >= array.length) {
            return null;
        }
        return array[index];
    }


    /**
     * 在数组arr中查找与searchStr值相等的第一个元素，返回元素所在位置索引
     *
     * @param searchStr
     * @param arr
     * @return
     */
    public static int indexOf(String searchStr, String... arr) {
        if (Objects.isNull(arr) || arr.length == 0) {
            return -1;
        }
        for (int i = 0; i < arr.length; i++) {
            if (searchStr == null) {
                if (arr[i] == null) {
                    return i;
                }
            } else {
                if (searchStr.equals(arr[i])) {
                    return i;
                }
            }
        }
        return -1;
    }

    public static boolean contains(String searchStr, String... arr) {
        return indexOf(searchStr, arr) > -1;
    }


    public static <T> T firstOrElse(Collection<T> list, T defaultV) {
        if (StrUtils.isNotEmpty(list)) {
            return list.iterator().next();
        }
        return defaultV;
    }

    public static <T, R> List<R> mapNotNull(List<T> list, Function<T, R> mapper) {
        if (Objects.isNull(list)) {
            return List.of();
        }
        return list.stream().map(mapper).filter(Objects::nonNull).toList();
    }

    public static int indexOf(Integer searchStr, Integer... arr) {
        if (Objects.isNull(arr) || arr.length == 0) {
            return -1;
        }
        for (int i = 0; i < arr.length; i++) {
            if (searchStr == null) {
                if (arr[i] == null) {
                    return i;
                }
            } else {
                if (searchStr.equals(arr[i])) {
                    return i;
                }
            }
        }
        return -1;
    }

    public static boolean contains(Integer searchStr, Integer... arr) {
        return indexOf(searchStr, arr) > -1;
    }


    public static <T> long sumLongValue(List<T> list, Function<T, Long> getter) {
        if (Objects.isNull(list)) {
            return 0;
        }
        long sum = 0L;
        for (T t : list) {
            Long v = getter.apply(t);
            if (Objects.nonNull(v)) {
                sum += v;
            }
        }
        return sum;
    }

    public static <T> int sumIntValue(List<T> list, Function<T, Integer> getter) {
        if (Objects.isNull(list)) {
            return 0;
        }
        int sum = 0;
        for (T t : list) {
            Integer v = getter.apply(t);
            sum += Objects.requireNonNullElse(v, 0);
        }
        return sum;
    }

    /**
     * 从List中随机获取一个元素（排除第一个元素）
     * @param list 源列表
     * @param <T> 元素类型
     * @return 随机元素（排除第一个），若不满足条件则返回null
     */
    public static <T> T getRandomElementExceptFirst(List<T> list) {
        // 校验：列表为空或只有一个元素，无法获取（排除第一个后无元素）
        if (list == null || list.size() <= 1) {
            return null;
        }

        // 生成随机索引：范围是 [1, list.size() - 1]（包含边界）
        Random random = new Random();
        int randomIndex = 1 + random.nextInt(list.size() - 1); // 核心：排除索引0

        // 返回随机元素
        return list.get(randomIndex);
    }
}

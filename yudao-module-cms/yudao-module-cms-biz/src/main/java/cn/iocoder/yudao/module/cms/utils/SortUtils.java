package cn.iocoder.yudao.module.cms.utils;

import java.time.Instant;

/**
 * @author Lilia
 * @Description 排序工具类
 * @date 2025/2/28 18:03
 **/
public class SortUtils {

    private static long currentOrder = Instant.now().getEpochSecond();

    private static long order = 0L;

    public static synchronized long getDefaultSortValue() {
        if (Instant.now().getEpochSecond() <= currentOrder) {
            currentOrder++;
            order += 5L;
        } else {
            currentOrder = Instant.now().getEpochSecond();
            order = 0L;
        }
        return order;
    }
}

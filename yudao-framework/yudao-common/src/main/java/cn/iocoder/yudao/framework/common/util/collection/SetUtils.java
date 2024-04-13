package cn.iocoder.yudao.framework.common.util.collection;

import cn.hutool.core.collection.CollUtil;

import java.util.Set;


/**
 * @author 好游-叶福东
 * @date 2024年04月12日 7:48
 *
 *  代码说明：
 *      1.Set 工具类
 *      2.
 */


public class SetUtils {

    @SafeVarargs
    public static <T> Set<T> asSet(T... objs) {
        return CollUtil.newHashSet(objs);
    }

}

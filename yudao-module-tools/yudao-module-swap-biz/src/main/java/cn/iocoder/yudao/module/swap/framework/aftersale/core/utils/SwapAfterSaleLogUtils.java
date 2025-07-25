package cn.iocoder.yudao.module.swap.framework.aftersale.core.utils;


import cn.iocoder.yudao.module.swap.framework.aftersale.core.aop.SwapAfterSaleLogAspect;

import java.util.Map;

/**
 * @author Lilia
 * @Description 操作日志工具类 目前主要的作用，是提供给业务代码，记录操作明细和拓展字段
 * @date 2025/7/25 12:48
 **/
public class SwapAfterSaleLogUtils {

    public static void setAfterSaleInfo(Long id, Integer beforeStatus, Integer afterStatus) {
        setAfterSaleInfo(id, beforeStatus, afterStatus, null);
    }

    public static void setAfterSaleInfo(Long id, Integer beforeStatus, Integer afterStatus,
                                        Map<String, Object> exts) {
        SwapAfterSaleLogAspect.setAfterSale(id, beforeStatus, afterStatus, exts);
    }

}

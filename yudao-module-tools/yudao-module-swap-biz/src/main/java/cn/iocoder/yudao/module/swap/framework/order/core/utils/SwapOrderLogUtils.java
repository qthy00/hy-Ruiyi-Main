package cn.iocoder.yudao.module.swap.framework.order.core.utils;

import cn.iocoder.yudao.module.swap.framework.order.core.aop.SwapOrderLogAspect;

import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/15 09:39
 **/
public class SwapOrderLogUtils {

    public static void setOrderInfo(Long id, Integer beforeStatus, Integer afterStatus) {
        SwapOrderLogAspect.setOrderInfo(id, beforeStatus, afterStatus, null);
    }

    public static void setOrderInfo(Long id, Integer beforeStatus, Integer afterStatus,
                                    Map<String, Object> exts) {
        SwapOrderLogAspect.setOrderInfo(id, beforeStatus, afterStatus, exts);
    }

    public static void setUserInfo(Long userId, Integer userType) {
        SwapOrderLogAspect.setUserInfo(userId, userType);
    }


}

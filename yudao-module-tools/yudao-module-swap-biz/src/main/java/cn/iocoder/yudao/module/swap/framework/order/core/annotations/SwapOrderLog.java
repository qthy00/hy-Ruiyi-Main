package cn.iocoder.yudao.module.swap.framework.order.core.annotations;

import cn.iocoder.yudao.module.swap.enums.order.SwapOrderOperateTypeEnum;
import cn.iocoder.yudao.module.swap.framework.order.core.aop.SwapOrderLogAspect;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.METHOD;

/**
 * @author Lilia
 * @Description 交易订单的操作日志 AOP 注解
 * @date 2025/7/14 17:03
 * @see SwapOrderLogAspect
 **/
@Target({METHOD, ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SwapOrderLog {

    /**
     * 操作类型
     */
    SwapOrderOperateTypeEnum operateType();
}

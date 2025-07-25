package cn.iocoder.yudao.module.swap.framework.aftersale.core.annotations;

import cn.iocoder.yudao.module.swap.enums.aftersale.SwapAfterSaleOperateTypeEnum;
import cn.iocoder.yudao.module.swap.framework.aftersale.core.aop.SwapAfterSaleLogAspect;

import java.lang.annotation.*;


/**
 * 售后日志的注解
 *
 * @author Lilia
 * @Description 写在方法上时，会自动记录售后日志
 * @date 2025/7/24 00:15
 * @see SwapAfterSaleLogAspect
 **/
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SwapAfterSaleLog {

    /**
     * 操作类型
     */
    SwapAfterSaleOperateTypeEnum operateType();

}

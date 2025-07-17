package cn.iocoder.yudao.module.swap.service.price.bo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/14 18:06
 **/
@Data
public class SwapPriceCalculateReqBO {

    /**
     * 用户编号
     *
     * 对应 MemberUserDO 的 id 编号
     */
    private Long userId;

    /**
     * 是否使用积分
     */
    @NotNull(message = "是否使用积分不能为空")
    private Boolean pointStatus;

    /**
     * 商品编号
     */
    @NotNull(message = "商品不能为空")
    private Long itemId;



}

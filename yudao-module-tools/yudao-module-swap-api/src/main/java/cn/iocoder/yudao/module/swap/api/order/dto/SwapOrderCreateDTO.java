package cn.iocoder.yudao.module.swap.api.order.dto;

import cn.iocoder.yudao.module.swap.enums.order.SwapOrderTypeEnum;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/14 16:51
 **/

@Data
public class SwapOrderCreateDTO {

    private SwapOrderTypeEnum type;

    private Integer userType;

    private Long userId;

    private Long itemId;

    private Integer quantity;

    private String receiverMobile;

    private Boolean pointStatus;

    private String remark;

}

package cn.iocoder.yudao.module.swap.api.order.dto;

import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/14 16:51
 **/

@Data
public class SwapOrderCreateDTO {

    private Long userId;

    private Long itemId;

    private String receiverMobile;

    private Boolean pointStatus;

    private String remark;

}

package cn.iocoder.yudao.module.swap.api.order.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/14 16:51
 **/

@Data
public class SwapOrderPageDTO {

    private List<Integer> types;

    private Long userId;

    private Integer userType;

    private Integer status;

    private LocalDateTime[] createTime;
}

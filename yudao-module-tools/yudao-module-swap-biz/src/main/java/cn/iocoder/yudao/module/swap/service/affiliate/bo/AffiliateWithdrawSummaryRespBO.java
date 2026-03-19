package cn.iocoder.yudao.module.swap.service.affiliate.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Lilia
 * @Description 佣金提现合计 BO
 * @date 2025/7/29 05:09
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AffiliateWithdrawSummaryRespBO {

    /**
     * 用户编号
     */
    private Long userId;
    /**
     * 推广数量
     */
    private Integer count;
    /**
     * 佣金总额
     */
    private Integer price;

}

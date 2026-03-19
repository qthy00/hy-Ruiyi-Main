package cn.iocoder.yudao.module.tools.controller.app.mentalTest.mbti.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/15 11:48
 **/
@Data
@Schema(description = "用户APP - 测试问卷提交 Resp VO")
public class SubmitRespVO {


    @Schema(description = "测试会话ID")
    private Long sessionId;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "支付订单ID")
    private Long payOrderId;

}

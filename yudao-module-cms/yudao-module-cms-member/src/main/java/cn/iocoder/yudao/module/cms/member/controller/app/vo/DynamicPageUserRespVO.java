package cn.iocoder.yudao.module.cms.member.controller.app.vo;

import cn.iocoder.yudao.module.member.controller.admin.user.vo.MemberUserBaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/4/5 11:12
 **/
@Schema(description = "用户APP - 会员用户 Response VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class DynamicPageUserRespVO extends MemberUserBaseVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "23788")
    private Long id;

    @Schema(description = "用户唯一码")
    private String uid;

    @Schema(description = "展示昵称")
    private String displayName;

    @Schema(description = "注册 IP", requiredMode = Schema.RequiredMode.REQUIRED, example = "127.0.0.1")
    private String registerIp;

    @Schema(description = "最后登录IP", requiredMode = Schema.RequiredMode.REQUIRED, example = "127.0.0.1")
    private String loginIp;

    @Schema(description = "最后登录时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime loginDate;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    // ========== 其它信息 ==========

    @Schema(description = "积分", requiredMode  = Schema.RequiredMode.REQUIRED, example = "100")
    private Integer point;

    @Schema(description = "总积分", requiredMode = Schema.RequiredMode.REQUIRED, example = "2000")
    private Integer totalPoint;

    @Schema(description = "会员标签", example = "[红色, 快乐]")
    private List<String> tagNames;

    @Schema(description = "会员等级", example = "黄金会员")
    private String levelName;

    @Schema(description = "用户分组", example = "购物达人")
    private String groupName;

    @Schema(description = "用户经验值", requiredMode  = Schema.RequiredMode.REQUIRED, example = "200")
    private Integer experience;

    // ========== VIP信息 ==========

    @Schema(description = "VIP类型ID", example = "1")
    private Long vipId;

    @Schema(description = "VIP标签", example = "免费")
    private String vipLabel;

    @Schema(description = "VIP到期时间")
    private LocalDateTime vipExpireTime;

    // ========== 钱包信息 ==========

    @Schema(description = "钱包余额", example = "200")
    private Integer balance;

    @Schema(description = "累计支出")
    private String totalExpense;

    @Schema(description = "累计充值")
    private String totalRecharge;
}

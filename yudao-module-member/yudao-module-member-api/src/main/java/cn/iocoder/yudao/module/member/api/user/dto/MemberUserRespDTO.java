package cn.iocoder.yudao.module.member.api.user.dto;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户信息 Response DTO
 *
 * @author 芋道源码
 */
@Data
public class MemberUserRespDTO {

    /**
     * 用户ID
     */
    private Long id;

    /**
     * 用户唯一ID
     */
    private String uid;
    /**
     * 用户昵称
     */
    private String nickname;
    private String name;
    private Integer sex;
    private Long areaId;
    private String areaName;
    private LocalDateTime birthday;
    private String mark;
    private List<Long> tagIds;
    private Long groupId;
    private String groupName;
    private String registerIp;
    private String loginIp;
    private LocalDateTime loginDate;
    /**
     * 帐号状态
     *
     * 枚举 {@link CommonStatusEnum}
     */
    private Integer status;
    /**
     * 用户头像
     */
    private String avatar;
    /**
     * 手机
     */
    private String mobile;
    /**
     * 创建时间（注册时间）
     */
    private LocalDateTime createTime;

    // ========== 其它信息 ==========
    private Integer totalPoint;
    private List<String> tagNames;

    private Integer experience;
    /**
     * 会员级别编号
     */
    private Long levelId;
    private String levelName;

    /**
     * 积分
     */
    private Integer point;

    private Long vipId;
    private String vipLabel;
    private LocalDateTime vipExpireTime;

}

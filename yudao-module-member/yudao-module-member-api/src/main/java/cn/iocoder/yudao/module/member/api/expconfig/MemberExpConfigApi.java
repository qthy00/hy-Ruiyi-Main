package cn.iocoder.yudao.module.member.api.expconfig;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/22 11:13
 **/
public interface MemberExpConfigApi {

    /**
     * 触发操作项，处理操作项配置等级经验值
     *
     * @param expOpType 操作项类型
     * @param memberId 会员ID
     */
    void triggerExpOperation(String expOpType, Long memberId);
}

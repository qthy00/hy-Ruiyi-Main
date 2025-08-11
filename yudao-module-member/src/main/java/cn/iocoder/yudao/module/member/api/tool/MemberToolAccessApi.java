package cn.iocoder.yudao.module.member.api.tool;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/18 13:48
 **/
public interface MemberToolAccessApi {


    /**
     * 更新用户的工具使用权限
     *
     */
    void updateToolAccess(Long toolId, Long userId, Long siteId, Integer quantity);

}

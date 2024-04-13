package cn.iocoder.yudao.module.system.api.permission;

import java.util.Collection;

/**
 * @author 好游-叶福东
 * @date 2024年04月12日 13:42
 *
 *  代码说明：
 *      1.角色 API 接口
 *      2.
 */

public interface RoleApi {

    /**
     * 校验角色们是否有效。如下情况，视为无效：
     * 1. 角色编号不存在
     * 2. 角色被禁用
     *
     * @param ids 角色编号数组
     */
    void validRoleList(Collection<Long> ids);

}

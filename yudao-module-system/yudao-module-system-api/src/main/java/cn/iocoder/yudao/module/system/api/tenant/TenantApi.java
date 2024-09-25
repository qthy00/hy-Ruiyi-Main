package cn.iocoder.yudao.module.system.api.tenant;

import java.util.List;

/**
 * @author 好游-叶福东
 * @date 2024年04月12日 13:39
 *
 *  代码说明：
 *      1.多租户的 API 接口
 *      2.
 */


public interface TenantApi {

    /**
     * 获得所有租户
     *
     * @return 租户编号数组
     */
    List<Long> getTenantIdList();

    /**
     * 校验租户是否合法
     *
     * @param id 租户编号
     */
    void validateTenant(Long id);

}

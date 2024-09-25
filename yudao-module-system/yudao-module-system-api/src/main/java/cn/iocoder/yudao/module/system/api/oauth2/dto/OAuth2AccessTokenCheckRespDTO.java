package cn.iocoder.yudao.module.system.api.oauth2.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author 好游-叶福东
 * @date 2024年04月12日 13:45
 *
 *  代码说明：
 *      1.OAuth2.0 访问令牌的校验 Response DTO
 *      2.
 */

@Data
public class OAuth2AccessTokenCheckRespDTO implements Serializable {

    /**
     * 用户编号
     */
    private Long userId;
    /**
     * 用户类型
     */
    private Integer userType;
    /**
     * 租户编号
     */
    private Long tenantId;
    /**
     * 授权范围的数组
     */
    private List<String> scopes;

}

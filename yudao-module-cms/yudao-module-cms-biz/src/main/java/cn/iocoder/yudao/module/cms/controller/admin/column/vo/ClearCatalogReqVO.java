package cn.iocoder.yudao.module.cms.controller.admin.column.vo;

import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/7 04:28
 **/
@Data
public class ClearCatalogReqVO {
    public Long id;

    private AdminUserRespDTO operator;
}

package cn.iocoder.yudao.module.cms.controller.admin.column.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.Set;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-25 14:44
 **/
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsCateSpuReqVO extends PageParam {
    private Long categoryId;
}

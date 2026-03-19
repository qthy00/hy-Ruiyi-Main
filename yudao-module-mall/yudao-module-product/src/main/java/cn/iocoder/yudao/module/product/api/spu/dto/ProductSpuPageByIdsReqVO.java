package cn.iocoder.yudao.module.product.api.spu.dto;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.Set;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-25 14:25
 **/

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ProductSpuPageByIdsReqVO extends PageParam {

    private Set<Long> spuIds;
}

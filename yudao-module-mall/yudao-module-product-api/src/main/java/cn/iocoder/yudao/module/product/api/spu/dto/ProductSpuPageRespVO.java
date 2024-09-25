package cn.iocoder.yudao.module.product.api.spu.dto;

import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.module.product.enums.DictTypeConstants;

import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-25 13:59
 **/
@Data
public class ProductSpuPageRespVO {

    private Long id;

    private String name;

    private String picUrl;

    private Integer stock;

    private Integer salesCount;

}

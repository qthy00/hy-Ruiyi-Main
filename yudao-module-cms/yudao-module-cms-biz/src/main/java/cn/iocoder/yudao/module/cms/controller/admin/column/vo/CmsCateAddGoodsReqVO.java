package cn.iocoder.yudao.module.cms.controller.admin.column.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-25 11:39
 **/

@Schema(description = "CMS - 栏目下添加商品 Request VO")
@Data
@Builder
public class CmsCateAddGoodsReqVO {

    @Schema(description = "所属栏目ID")
    private Long id;

    @Schema(description = "商品ID集合")
    private List<Integer> spuIds;
}

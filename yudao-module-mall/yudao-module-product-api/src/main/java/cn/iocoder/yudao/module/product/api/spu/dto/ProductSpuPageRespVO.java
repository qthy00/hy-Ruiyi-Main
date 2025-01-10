package cn.iocoder.yudao.module.product.api.spu.dto;

import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.module.product.enums.DictTypeConstants;

import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-25 13:59
 **/
@Data
public class ProductSpuPageRespVO {
    /**
     * 商品 SPU 编号，自增
     */
    private Long id;
    /**
     * 商品名称
     */
    private String name;
    /**
     * 商品简介
     */
    private String introduction;
    /**
     * 商品分类编号
     */
    private Long categoryId;
    /**
     * 商品封面图
     */
    private String picUrl;
    /**
     * 商品轮播图
     */
    private List<String> sliderPicUrls;

    /**
     * 规格类型
     *
     * false - 单规格
     * true - 多规格
     */
    private Boolean specType;
    /**
     * 商品价格，单位使用：分
     */
    private Integer price;
    /**
     * 市场价，单位使用：分
     */
    private Integer marketPrice;
    /**
     * 库存
     */
    private Integer stock;
    /**
     * 商品销量
     */
    private Integer salesCount;
    /**
     * 虚拟销量
     */
    private Integer virtualSalesCount;

}

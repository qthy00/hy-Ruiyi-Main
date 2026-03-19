package cn.iocoder.yudao.framework.common.biz.system.dict.dto;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import lombok.Data;


/**
 * @author Lilia
 * @Description 字典数据 Response DTO
 * @date 2025/8/10 10:38
 **/
@Data
public class DictDataRespDTO {

    /**
     * 字典标签
     */
    private String label;
    /**
     * 字典值
     */
    private String value;
    /**
     * 字典值
     */
    private Long dictId;
    /**
     * 字典类型
     */
    private String dictType;
    /**
     * 状态
     *
     * 枚举 {@link CommonStatusEnum}
     */
    private Integer status;


    private String remark;
}

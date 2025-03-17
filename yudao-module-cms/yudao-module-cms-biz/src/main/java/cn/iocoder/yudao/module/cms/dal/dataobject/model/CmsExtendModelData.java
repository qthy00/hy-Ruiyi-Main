package cn.iocoder.yudao.module.cms.dal.dataobject.model;

import cn.iocoder.yudao.framework.common.util.object.ObjectUtils;
import cn.iocoder.yudao.module.cms.dal.dto.BaseModelData;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * @author Lilia
 * @Description 扩展模型数据默认表 [ExtendModelData]
 * @date 2025/2/22 23:15
 **/
@Data
@TableName(CmsExtendModelData.TABLE_NAME)
public class CmsExtendModelData extends BaseModelData {

    public static final String TABLE_NAME = "cms_exd_default";

    /**
     * 关联数据ID（联合主键）
     */
    @TableId(value = "data_id", type = IdType.INPUT)
    private Long dataId;

    /**
     * 关联数据类型（联合主键）
     */
    private String dataType;

    /**
     * 关联元数据模型ID（联合主键）
     */
    private Long modelId;

    @Override
    public void setFieldValue(String fieldName, Object fieldValue) {
        switch(fieldName) {
            case "data_id" -> this.setDataId(ObjectUtils.toLong(fieldValue));
            case "data_type" -> this.setDataType(ObjectUtils.toStr(fieldValue));
            case "model_id" -> this.setModelId(ObjectUtils.toLong(fieldValue));
            default -> super.setFieldValue(fieldName, fieldValue);
        }
    }
}

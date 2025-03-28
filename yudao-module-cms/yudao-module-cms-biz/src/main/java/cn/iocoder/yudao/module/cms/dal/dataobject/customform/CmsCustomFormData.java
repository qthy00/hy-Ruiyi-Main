package cn.iocoder.yudao.module.cms.dal.dataobject.customform;

import cn.iocoder.yudao.framework.common.util.object.ObjectUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.BaseModelData;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/22 23:23
 **/
@Data
@TableName(value = CmsCustomFormData.TABLE_NAME, autoResultMap = true)
public class CmsCustomFormData extends BaseModelData {

    public static final String TABLE_NAME = "cms_cfd_default";

    @TableId(value = "data_id", type = IdType.INPUT)
    private Long dataId;

    /**
     * 关联表单ID（元数据模型ID）
     */
    private Long modelId;

    /**
     * 所属站点ID
     */
    private Long siteId;

    /**
     * IP
     */
    private String clientIp;

    /**
     * 用户唯一性标识（浏览器指纹，会员ID）
     */
    private String uuid;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    @Override
    public void setFieldValue(String fieldName, Object fieldValue) {
        switch(fieldName) {
            case "data_id" -> this.setDataId(ObjectUtils.toLong(fieldValue));
            case "model_id" -> this.setModelId(ObjectUtils.toLong(fieldValue));
            case "site_id" -> this.setSiteId(ObjectUtils.toLong(fieldValue));
            case "client_ip" -> this.setClientIp(ObjectUtils.toStr(fieldValue));
            case "uuid" -> this.setUuid(ObjectUtils.toStr(fieldValue));
            case "create_time" -> this.setCreateTime(ObjectUtils.toLocalDateTime(fieldValue));
            default -> super.setFieldValue(fieldName, fieldValue);
        }
    }
}

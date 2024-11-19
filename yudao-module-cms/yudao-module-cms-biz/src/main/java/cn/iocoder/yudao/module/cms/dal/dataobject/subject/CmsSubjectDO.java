package cn.iocoder.yudao.module.cms.dal.dataobject.subject;

import lombok.*;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 科目 DO
 *
 * @author Lilia
 */
@TableName("cms_column_subject")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsSubjectDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 科目名
     */
    private String name;
    /*
      科目简称
     */
    private String aliasName;

    private Long siteId;

    private Integer isDefault;

    private Integer myOrder;

    private String properties;

}
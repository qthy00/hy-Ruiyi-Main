package cn.iocoder.yudao.module.cms.dal.dataobject.columnManager;

import lombok.*;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

import java.util.List;

/**
 * 科目 DO
 *
 * @author Lilia
 */
@TableName("cms_tag")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsTagDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 科目名
     */
    private String name;


    private Long siteId;

}
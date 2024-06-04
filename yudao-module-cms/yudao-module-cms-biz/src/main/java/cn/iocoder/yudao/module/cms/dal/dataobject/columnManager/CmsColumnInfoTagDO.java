package cn.iocoder.yudao.module.cms.dal.dataobject.columnManager;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 科目 DO
 *
 * @author Lilia
 */
@TableName("cms_column_info_tag")
@Data
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsColumnInfoTagDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 标签ID
     */
    private Long tagId;
    /**
     * 栏目ID
     */
    private Long columnId;
    /**
     * 信息ID
     */
    private Long infoId;
    /**
     * 信息表
     */
    private String tableName;
    /**
     * 所属站点
     */
    private Long siteId;

}
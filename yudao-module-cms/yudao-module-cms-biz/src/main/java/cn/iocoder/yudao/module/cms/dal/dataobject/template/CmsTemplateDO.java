package cn.iocoder.yudao.module.cms.dal.dataobject.template;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 模板管理 DO
 *
 * @author Lilia
 */
@TableName("cms_template")
@KeySequence("cms_template_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsTemplateDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 站点ID
     */
    private Long siteId;
    /**
     * 发布通道编码
     */
    private String publishPipeCode;
    /**
     * 模板路径
     */
    private String path;
    /**
     * 模板内容
     */
    private String content;
    /**
     * 模板文件大小
     */
    private Long filesize;
    /**
     * 备注
     */
    private String remark;
    /**
     * 文件修改时间
     */
    private Long modifyTime;

}
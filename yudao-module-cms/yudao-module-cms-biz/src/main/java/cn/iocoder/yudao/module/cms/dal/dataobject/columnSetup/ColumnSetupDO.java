package cn.iocoder.yudao.module.cms.dal.dataobject.columnSetup;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 栏目设置  DO
 *
 * @author 叶福东
 */
@TableName("cms_column_setup")
@KeySequence("cms_column_setup_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ColumnSetupDO extends BaseDO {

    /**
     * 栏目名称
     */
    private String className;
    /**
     * 栏目缩略图
     */
    private String classImage;
    /**
     * 栏目简介
     */
    private String introduction;
    /**
     * 栏目页关键字
     */
    private String classPageKey;
    /**
     * 所属系统模型ID
     */
    private Integer modelId;
    /**
     * 列表模板ID
     */
    private Integer listTempId;
    /**
     * 内容模板ID
     */
    private Integer contentTempId;
    /**
     * 栏目点击数
     */
    private Integer onclick;
    /**
     * 栏目绑定域名
     */
    private String classUrl;
    /**
     * 显示总记录数
     */
    private Integer maxNum;
    /**
     * 排序
     */
    private Integer myOrder;
    /**
     * 是否开启评论
     *
     * 枚举 {@link TODO infra_boolean_string 对应的类}
     */
    private Boolean isOpenComment;
    /**
     * 是否开放投稿
     *
     * 枚举 {@link TODO infra_boolean_string 对应的类}
     */
    private Boolean isOpenContribute;
    /**
     * 状态（0正常 1停用）
     *
     * 枚举 {@link TODO common_status 对应的类}
     */
    private Boolean status;
    /**
     * 删除时间
     */
    private LocalDateTime deletedTime;
    /**
     * 父栏目id
     */
    private Integer parentId;
    /**
     * 父栏目id合集【逗号分割】
     */
    private String parentList;
    /**
     * 子栏目id合集【逗号分割】
     */
    private String sonList;
    /**
     * 信息默认是否审核
     *
     * 枚举 {@link TODO infra_boolean_string 对应的类}
     */
    private Boolean isChecked;
    /**
     * 栏目id
     */
    @TableId
    private Integer id;
    /**
     * 栏目别名
     */
    private String classAliasName;

}
package cn.iocoder.yudao.module.cms.dal.dataobject.columnManager;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * @author 好游-叶福东
 * @date 2024年04月16日 16:28
 *
 *  代码说明：
 *      1.数据表实体类
 *      2.
 */
@TableName("cms_column_setup")
@KeySequence("cms_column_setup_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ColumnManagerDO extends BaseDO {

    public static final Long PARENT_ID_ROOT = 0L;

    /**
     * 栏目id
     */
    @TableId
    private Long id;
    /**
     * 父栏目id
     */
    private Long parentId;
    /**
     * 归属网站id
     */
    private Long siteId;
    /**
     * 信息归属的数据表
     */
    private String tableName;
    /**
     * 栏目名称
     */
    private String name;
    /**
     * 栏目别名
     */
    private String aliasName;
    /**
     * 父栏目id合集【逗号分割】
     */
    private String parentList;
    /**
     * 子栏目id合集【逗号分割】
     */
    private String sonList;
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
    private Long onclick;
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
     * 是否为终极栏目
     */
    private Boolean isLast;
    /**
     * 是否需要审核
     */
    private Boolean isChecked;
    /**
     * 是否开启评论
     */
    private Boolean isOpenComment;
    /**
     * 是否开放投稿
     */
    private Boolean isOpenContribute;
    /**
     * 状态
     * 枚举 {@link CommonStatusEnum}
     */
    private Integer status;

    /**
     * 栏目层级
     */
    private Integer level;


}
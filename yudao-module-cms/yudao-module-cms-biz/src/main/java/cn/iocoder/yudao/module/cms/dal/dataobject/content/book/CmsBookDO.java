package cn.iocoder.yudao.module.cms.dal.dataobject.content.book;

import cn.iocoder.yudao.framework.datasource.domain.IBackupable;
import cn.iocoder.yudao.framework.mybatis.core.type.StringListTypeHandler;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BaseContentDO;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import org.springframework.beans.BeanUtils;

import java.util.List;

/**
 * 图书模型 DO
 *
 * @author Lilia
 */
@TableName(CmsBookDO.TABLE_NAME)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsBookDO extends BaseContentDO implements IBackupable<BCmsBookDO> {

    public static final String TABLE_NAME = "cms_models_ebook";

    /**
     * 图书名称
     */
    private String bookName;
    /**
     * 图书语言
     */
    private Integer language;
    /**
     * 总字数
     */
    private Integer wordCount;
    /**
     * 总页数（0表示未知）
     */
    private Integer pageCount;
    /**
     * 作品国籍
     */
    private Integer country;
    /**
     * 图书版本
     */
    private String version;
    /**
     * 出版社
     */
    private String publisher;
    /**
     * 出版社官网，单独管理
     */
    private Integer publisherWebsite;
    /**
     * ISBN编号（无则为空，国际标准书号）
     */
    private String isbn;
    /**
     * 图片集（多张图片URL用逗号分隔）
     */
    @TableField(typeHandler = StringListTypeHandler.class)
    private List<String> imageSet;

    @Override
    public BCmsBookDO toBackupEntity() {
        BCmsBookDO backupEntity = new BCmsBookDO();
        BeanUtils.copyProperties(this, backupEntity);
        return backupEntity;
    }
}
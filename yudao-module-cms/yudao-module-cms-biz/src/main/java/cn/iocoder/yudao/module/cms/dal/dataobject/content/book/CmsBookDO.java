package cn.iocoder.yudao.module.cms.dal.dataobject.content.book;

import cn.iocoder.yudao.framework.datasource.domain.IBackupable;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import cn.iocoder.yudao.framework.mybatis.core.type.StringListTypeHandler;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;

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
public class CmsBookDO extends BaseDO implements IBackupable<BCmsBookDO> {

    public static final String TABLE_NAME = "cms_models_ebook";

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 所属主表id
     */
    private Long contentId;
    /**
     * 所属站点id
     */
    private Long siteId;
    /**
     * 图书名称
     */
    private String bookName;
    /**
     * 文件格式
     */
    private String format;
    /**
     * 图书语言
     */
    private Integer language;
    /**
     * 文件大小-保存字节数后转对应M,G等单位
     */
    private Long fileSize;

    @TableField(exist = false)
    private String fileSizeName;
    /**
     * 文件MD5值
     */
    private String md5;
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
     * 作者
     */
    private String author;
    /**
     * 版权信息
     */
    private String copyright;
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
     * 发布日期
     */
    private LocalDateTime releaseDate;
    /**
     * 封面图
     */
    private String cover;
    /**
     * 图片集（多张图片URL用逗号分隔）
     */
    @TableField(typeHandler = StringListTypeHandler.class)
    private String imageSet;
    /**
     * 详情
     */
    private String detail;
    /**
     * 是否下载远程图片
     */
    private Boolean downloadRemoteImage;
    /**
     * 下载收费模式开关（0=免费，1=会员免费，2=积分下载，3=金额下载）
     */
    private Integer payMode;
    /**
     * 下载所需金额（单位：分）
     */
    private Integer downloadPrice;
    /**
     * 累计下载次数
     */
    private Long downloadCount;
    /**
     * 下载消耗积分
     */
    private Integer downloadPoint;
    /**
     * 下载地址-站内
     */
    private String downloadUrl;
    /**
     * 下载地址-网盘
     */
    private String downloadUrlWp;
    /**
     * 下载地址-采集
     */
    private String downloadUrlCj;
    /**
     * 解压密码（仅压缩包资源，无则为空）
     */
    private String extractPassword;

    @Override
    public BCmsBookDO toBackupEntity() {
        BCmsBookDO backupEntity = new BCmsBookDO();
        BeanUtils.copyProperties(this, backupEntity);
        return backupEntity;
    }
}
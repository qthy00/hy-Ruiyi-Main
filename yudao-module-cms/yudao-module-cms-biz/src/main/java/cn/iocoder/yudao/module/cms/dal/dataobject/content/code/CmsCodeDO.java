package cn.iocoder.yudao.module.cms.dal.dataobject.content.code;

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
 * 开发源码 DO
 *
 * @author Lilia
 */
@TableName(value = CmsCodeDO.TABLE_NAME, autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsCodeDO extends BaseDO implements IBackupable<BCmsCodeDO> {

    public static final String TABLE_NAME = "cms_models_code";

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
     * 模型名称
     */
    private String codeName;
    /**
     * 文件格式
     */
    private String format;
    /**
     * 开发语言，如Java，Python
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
     * 源码版本，如v2.1.0
     */
    private String version;
    /**
     * 支持操作系统
     */
    private Integer osSupport;
    /**
     * 运行环境要求
     */
    private String environment;
    /**
     * 演示地址
     */
    private String demoUrl;
    /**
     * 开源协议
     */
    private String licenseType;
    /**
     * 作者/厂商
     */
    private String author;
    /**
     * 版权归属,单独管理,int 单选
     */
    private Integer copyright;
    /**
     * 版权授权范围：个人非商用、企业商用
     */
    private String copyrightScope;
    /**
     * 发布日期
     */
    private LocalDateTime releaseDate;
    /**
     * 封面图
     */
    private String cover;
    /**
     * 预览图，缩略图
     */
    private String previewImage;
    /**
     * 原图封面（无压缩）
     */
    private String originalImage;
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
     * 代码仓库地址
     */
    private String repositoryUrl;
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
    public BCmsCodeDO toBackupEntity() {
        BCmsCodeDO backupEntity = new BCmsCodeDO();
        BeanUtils.copyProperties(this, backupEntity);
        return backupEntity;
    }
}
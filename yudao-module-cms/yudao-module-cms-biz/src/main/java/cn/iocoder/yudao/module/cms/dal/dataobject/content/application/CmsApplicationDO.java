package cn.iocoder.yudao.module.cms.dal.dataobject.content.application;

import cn.iocoder.yudao.framework.datasource.domain.IBackupable;
import lombok.*;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import org.springframework.beans.BeanUtils;

/**
 * 应用程序详情 DO
 *
 * @author Lilia
 */
@TableName(CmsApplicationDO.TABLE_NAME)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsApplicationDO extends BaseDO implements IBackupable<BCmsApplicationDO> {

    public static final String TABLE_NAME = "cms_models_down";

    /**
     * 所属内容ID
     */
    @TableId
    private Long contentId;
    /**
     * 所属站点ID
     */
    private Long siteId;
    /**
     * 文章正文（json格式）
     */
    private String contentHtml;
    /**
     * 是否下载远程图片
     */
    private Boolean downloadRemoteImage;
    /**
     * 控件类型
     */
    private String controlType;
    /**
     * 下载名称
     */
    private String downName;
    /**
     * 图标-站内url
     */
    private String downLogo;
    /**
     * 预览视频播放
     */
    private String previewVideo;
    /**
     * 文件大小-保存字节数后转对应M,G等单位
     */
    private Long fileSize;

    @TableField(exist = false)
    private String fileSizeName;
    /**
     * 版本
     */
    private String version;
    /**
     * 文件格式
     */
    private String format;
    /**
     * 评级
     */
    private Double rating;
    /**
     * 文件MD5值
     */
    private String md5;
    /**
     * 开发商,单独管理,int 单选
     */
    private Integer softDev;
    /**
     * 官网,单独管理,int 单选
     */
    private Integer softWebsite;
    /**
     * 类型,单独管理,int 单选
     */
    private Integer softType;
    /**
     * 下载消耗积分
     */
    private Integer points;
    /**
     * 下载地址-站内
     */
    private String downUrl;
    /**
     * 下载地址-站外
     */
    private String downUrlWp;
    /**
     * 下载地址-采集
     */
    private String downUrlCj;
    /**
     * 简介
     */
    private String description;
    /**
     * 详情
     */
    private String detailed;
    /**
     * 排序字段
     */
    private Integer sortFlag;

    @Override
    public BCmsApplicationDO toBackupEntity() {
        BCmsApplicationDO backupEntity = new BCmsApplicationDO();
        BeanUtils.copyProperties(this, backupEntity);
        return backupEntity;
    }

}
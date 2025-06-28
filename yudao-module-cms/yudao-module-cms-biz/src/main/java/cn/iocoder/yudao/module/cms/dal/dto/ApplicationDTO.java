package cn.iocoder.yudao.module.cms.dal.dto;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.application.CmsApplicationDO;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import org.springframework.beans.BeanUtils;

/**
 * @author Lilia
 * @Description
 * @date 2025/4/8 17:59
 **/
@Data
public class ApplicationDTO extends ContentDTO {
    /**
     * 文章正文（html格式）
     */
    private String contentHtml;
    /**
     * 是否下载远程图片
     */
    private Boolean downloadRemoteImage;
    /**
     * 文档格式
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

    public static ApplicationDTO newInstance(CmsContentDO content, CmsApplicationDO articleDetail, boolean preview) {
        ApplicationDTO dto = new ApplicationDTO();
        dto.initByContent(content, preview);
        BeanUtils.copyProperties(articleDetail, dto);
        return dto;
    }
}

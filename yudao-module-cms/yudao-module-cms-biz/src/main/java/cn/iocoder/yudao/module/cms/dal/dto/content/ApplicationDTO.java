package cn.iocoder.yudao.module.cms.dal.dto.content;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.application.CmsApplicationDO;
import cn.iocoder.yudao.module.cms.enums.CopyrightScopeEnum;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/4/8 17:59
 **/
@Data
public class ApplicationDTO extends BaseContentDTO {
    /**
     * 应用名称
     */
    private String softName;
    /**
     * 应用图标
     */
    private String softLogo;
    /**
     * 预览视频播放
     */
    private String previewVideo;
    /**
     * 版本
     */
    private String version;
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
     * 运行环境,单独管理,int 单选
     */
    private Integer softEnv;
    /**
     * 简介
     */
    private String description;
    /**
     * 语言
     */
    private Integer language;
    /**
     * 国家
     */
    private Integer country;
    /**
     * 授权范围
     */
    private CopyrightScopeEnum copyrightScope;
    /**
     * 图片集
     */
    private List<String> imageSet;
    /**
     * 控件类型
     */
    private String controlType;
    /**
     * 排序字段
     */
    private Integer sortFlag;

    public static ApplicationDTO newInstance(CmsContentDO content, CmsApplicationDO application, boolean preview) {
        ApplicationDTO dto = new ApplicationDTO();
        dto.initByContent(content, preview);
        BeanUtils.copyProperties(application, dto);
        return dto;
    }
}

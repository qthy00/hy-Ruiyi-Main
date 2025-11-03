package cn.iocoder.yudao.module.cms.controller.admin.content.vo.application;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.BaseContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.application.CmsApplicationDO;
import cn.iocoder.yudao.module.cms.enums.CopyrightScopeEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 23:20
 **/
@Getter
@Setter
public class ApplicationVO extends BaseContentVO {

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


    public static ApplicationVO newInstance(CmsContentDO content, CmsApplicationDO application) {
        ApplicationVO vo = new ApplicationVO();
        vo.initByContent(content, true);
        if (Objects.nonNull(application)) {
            vo.initByBaseDO(application);
            vo.setControlType(application.getControlType());
            vo.setSoftName(application.getSoftName());
            vo.setSoftLogo(application.getSoftLogo());
            vo.setPreviewVideo(application.getPreviewVideo());
            vo.setVersion(application.getVersion());
            vo.setSoftDev(application.getSoftDev());
            vo.setSoftWebsite(application.getSoftWebsite());
            vo.setSoftType(application.getSoftType());
            vo.setSoftEnv(application.getSoftEnv());
            vo.setDescription(application.getDescription());
            vo.setLanguage(application.getLanguage());
            vo.setCountry(application.getCountry());
            vo.setCopyrightScope(application.getCopyrightScope());
            vo.setImageSet(application.getImageSet());
        }
        return vo;
    }
}

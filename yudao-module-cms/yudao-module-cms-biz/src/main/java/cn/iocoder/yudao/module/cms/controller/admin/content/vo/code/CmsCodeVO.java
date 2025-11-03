package cn.iocoder.yudao.module.cms.controller.admin.content.vo.code;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.BaseContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.code.CmsCodeDO;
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
public class CmsCodeVO extends BaseContentVO {

    /**
     * 代码名称
     */
    private String codeName;
    /**
     * 开发语言，如Java，Python
     */
    private Integer language;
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
     * 版权授权范围：个人非商用、企业商用
     */
    private CopyrightScopeEnum copyrightScope;
    /**
     * 图片集（多张图片URL用逗号分隔）
     */
    private List<String> imageSet;
    /**
     * 代码仓库地址
     */
    private String repositoryUrl;


    public static CmsCodeVO newInstance(CmsContentDO content, CmsCodeDO code) {
        CmsCodeVO vo = new CmsCodeVO();
        vo.initByContent(content, true);
        if (Objects.nonNull(code)) {
            vo.initByBaseDO(code);

            vo.setCodeName(code.getCodeName());
            vo.setLanguage(code.getLanguage());
            vo.setVersion(code.getVersion());
            vo.setOsSupport(code.getOsSupport());
            vo.setEnvironment(code.getEnvironment());
            vo.setDemoUrl(code.getDemoUrl());
            vo.setLicenseType(code.getLicenseType());
            vo.setCopyrightScope(code.getCopyrightScope());
            vo.setImageSet(code.getImageSet());
            vo.setRepositoryUrl(code.getRepositoryUrl());
        }
        return vo;
    }
}

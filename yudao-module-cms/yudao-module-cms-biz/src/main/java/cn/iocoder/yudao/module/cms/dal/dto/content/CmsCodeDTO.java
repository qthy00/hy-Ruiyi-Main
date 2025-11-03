package cn.iocoder.yudao.module.cms.dal.dto.content;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.code.CmsCodeDO;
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
public class CmsCodeDTO extends BaseContentDTO {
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


    public static CmsCodeDTO newInstance(CmsContentDO content, CmsCodeDO code, boolean preview) {
        CmsCodeDTO dto = new CmsCodeDTO();
        dto.initByContent(content, preview);
        BeanUtils.copyProperties(code, dto);
        return dto;
    }
}

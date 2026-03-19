package cn.iocoder.yudao.module.cms.controller.admin.content.vo.wps;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.BaseContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.wps.CmsWpsDO;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 23:20
 **/
@Getter
@Setter
public class CmsWpsVO extends BaseContentVO {

    private CmsWpsDO wpsInfo;

//    /**
//     * 文档名称
//     */
//    private String fileName;
//    /**
//     * 图书语言
//     */
//    private Integer language;
//    /**
//     * 总字数
//     */
//    private Integer wordCount;
//    /**
//     * 总页数（0表示未知）
//     */
//    private Integer pageCount;
//    /**
//     * 文档版式，横版，竖版，方版
//     */
//    private Integer layout;
//    /**
//     * 主色调，如#FF0000
//     */
//    private List<String> colors;
//    /**
//     * 版权授权范围：个人非商用、企业商用
//     */
//    private CopyrightScopeEnum copyrightScope;
//    /**
//     * 图片集（多张图片URL用逗号分隔）
//     */
//    private List<String> imageSet;

    public static CmsWpsVO newInstance(CmsContentDO content, CmsWpsDO wps) {
        CmsWpsVO vo = new CmsWpsVO();
        vo.initByContent(content, true);
        if (Objects.nonNull(wps)) {
//            vo.initByBaseDO(wps);
            vo.setWpsInfo(wps);

//            vo.setFileName(wps.getFileName());
//            vo.setLanguage(wps.getLanguage());
//            vo.setWordCount(wps.getWordCount());
//            vo.setPageCount(wps.getPageCount());
//            vo.setLayout(wps.getLayout());
//            vo.setColors(wps.getColors());
//            vo.setCopyrightScope(wps.getCopyrightScope());
//            vo.setImageSet(wps.getImageSet());
        }
        return vo;
    }
}

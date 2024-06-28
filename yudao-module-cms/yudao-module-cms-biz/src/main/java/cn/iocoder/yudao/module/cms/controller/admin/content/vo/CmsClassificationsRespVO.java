package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectTreeVO;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024/5/2 23:05
 **/
@Data
public class CmsClassificationsRespVO {

    private Long categoryId;

    private String categoryName;

    private List<String> value;

    private List<CmsSubjectTreeVO> subjectTree;

}
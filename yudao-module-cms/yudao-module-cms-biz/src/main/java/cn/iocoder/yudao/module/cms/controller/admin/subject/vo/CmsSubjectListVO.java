package cn.iocoder.yudao.module.cms.controller.admin.subject.vo;

import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2024-11-16 13:51
 **/
@Data
public class CmsSubjectListVO {
    private Long id;
    private String name;
    private Long categoryId;
    private String categoryName;
}

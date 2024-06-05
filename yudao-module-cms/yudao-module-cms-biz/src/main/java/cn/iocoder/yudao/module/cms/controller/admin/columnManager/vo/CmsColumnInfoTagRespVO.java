package cn.iocoder.yudao.module.cms.controller.admin.columnManager.vo;

import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024/5/2 23:05
 **/
@Data
public class CmsColumnInfoTagRespVO {

    private Long columnId;
    private String columnName;

    private Long tagId;
    private String tagName;

    private List<CmsTagRespVO> tagList;

}
package cn.iocoder.yudao.module.cms.controller.app.chapter.vo;

import cn.iocoder.yudao.module.cms.controller.app.section.vo.AppCmsSectionRespVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description CMS章节响应VO
 * @date 2024-06-16 15:30
 **/
@Data
public class AppCmsChapterTotal {

    private Long chapterId;

    private Long total;


}

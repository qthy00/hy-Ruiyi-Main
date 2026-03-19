package cn.iocoder.yudao.module.search.vo;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/6/19 15:44
 **/
@Data
public class ESQuestionVO {

    private Long id;

    private Long contentId;

    private Long siteId;

    private Integer type;

    private Integer sourceType;

    private Integer difficulty;

    private String content;

    private Map<String, String> options;

    private String answer;

    private String analysis;

    private String point;

    private Long num;

    private Long correctNum;

    private Integer subjected;

    private Boolean duplicated;

    private Long parentId;

    private Integer parentSonType;

    private Integer parentSonOrder;

    private String parentQuestion;

    private Integer year;

    private Long fingerprint;

    private List<CmsClassificationsReqVO> classifications;

    private Map<String, Object> extendData = new HashMap<>();
}


package cn.iocoder.yudao.module.cms.member.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

import java.util.List;


/**
 * @author Lilia
 * @Description 文章投稿 DTO
 * @date 2025/4/12 05:58
 **/
@Getter
@Setter
public class ArticleContributeDTO {

    private Long contentId;

    /**
     * 分类ID
     */
    private Long catalogId;

    /**
     * 标题
     */
    @NotBlank
    @Length(max = 120)
    private String title;

    /**
     * 摘要
     */
    private String summary;

    /**
     * 文章标签
     */
    private List<String> tags;

    /**
     * 正文内容
     */
    @NotBlank
    private String contentHtml;

    /**
     * 引导图
     */
    private String logo;
}

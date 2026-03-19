package cn.iocoder.yudao.module.cms.controller.app.qBank.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description 首页考试详情数据VO
 * @date 2026-01-27 11:19
 **/
@Data
@Schema(description = "用户 APP - 首页考试详情数据 Response VO")
public class AppExamDetailRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "所属栏目名称")
    private String name;

    @Schema(description = "所属栏目封面")
    private String image;

    @Schema(description = "距离考试天数")
    private Integer daysLeft;

    @Schema(description = "考试科目")
    private List<Subject> subjects;

    @Schema(description = "资讯")
    private List<NewsItem> news;

    @Schema(description = "资料")
    private List<Material> materials;

    @Schema(description = "报名信息")
    private List<String> registrationItems;

    @Schema(description = "考试信息")
    private List<String> examItems;

    @Schema(description = "成绩查询")
    private List<String> scoreItems;

    @Data
    public static class Subject {
        @Schema(description = "编号")
        private Long id;
        @Schema(description = "名称")
        private String name;
        @Schema(description = "简称")
        private String alias;
    }

    @Data
    public static class NewsItem {
        @Schema(description = "标题")
        private String title;
        @Schema(description = "链接")
        private String url;
    }

    @Data
    public static class Material {
        @Schema(description = "标题")
        private String title;
        @Schema(description = "描述")
        private String description;
        @Schema(description = "图片")
        private String image;
        @Schema(description = "链接")
        private String url;
    }

}

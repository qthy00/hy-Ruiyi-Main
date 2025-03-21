package cn.iocoder.yudao.module.search.controller.admin.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import jakarta.validation.constraints.*;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "管理后台 - 索引模型新增/修改 Request VO")
@Data
public class SearchModelReqVO {

    @Schema(description = "索引标签")
    private String label;

    @Schema(description = "索引名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "索引名不能为空")
    private String name;

    @Schema(description = "索引字段列表")
    private List<SearchIndexField> fields = new ArrayList<>();

    @Schema(description = "用户ID")
    private Long userId;

    @Data
    public static class SearchIndexField {
        /*
         * 字段标签
         */
        private String label;

        /*
         * 字段名
         */
        private String name;

        /*
         * 字段类型
         */
        private String type;

        /*
         * 是否主键
         */
        private boolean primary;

        /*
         * 字段权重
         */
        private double weight = 1;

        /*
         * 是否索引/可搜索
         */
        private boolean index;

        /*
         * 分词策略
         */
        private String analyzer;

        public SearchIndexField(String label, String name, String type, boolean primary) {
            this.label = label;
            this.name = name;
            this.type = type;
            this.primary = primary;
            this.index = true;
        }
    }
}
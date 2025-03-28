package cn.iocoder.yudao.module.spider.controller.admin.tasklog.vo;

import cn.iocoder.yudao.module.spider.controller.admin.task.vo.SpiderTaskTestRespVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 采集记录 Response VO")
@Data
@ExcelIgnoreUnannotated
public class TaskLogRespVO {

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "12781")
    @ExcelProperty("索引id")
    private Integer id;

    @Schema(description = "采集地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://www.qthy.cc")
    @ExcelProperty("采集地址")
    private String url;

    @Schema(description = "是否已采集", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否已采集")
    private Boolean collected;

    @Schema(description = "是否已发布", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否已发布")
    private Boolean published;

    @Schema(description = "采集具体数据", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("采集具体数据")
    private List<SpiderTaskTestRespVO> results;

    @Schema(description = "采集具体数据-json")
    private String data;

    @Schema(description = "采集时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("采集时间")
    private LocalDateTime createTime;


}
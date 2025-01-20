package cn.iocoder.yudao.module.search.controller.admin;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.search.controller.admin.vo.CmsSearchQuestionReqVO;
import cn.iocoder.yudao.module.search.service.CmsSearchService;
import cn.iocoder.yudao.module.search.service.CmsSearchServiceImpl;
import cn.iocoder.yudao.module.search.vo.CmsQuestionDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * @author Lilia
 * @Description
 * @date 2025/1/15 22:02
 **/
@Tag(name = "管理后台 - 全文检索")
@RestController
@RequestMapping("/cms/search")
@Validated
public class CmsSearchController {

    @Resource
    private CmsSearchService cmsSearchService;

    @GetMapping("/question")
    @Operation(summary = "全文检索题目列表")
    public CommonResult<PageResult<CmsQuestionDoc>> searchQuestion(@Valid CmsSearchQuestionReqVO reqVO) {
        return success(cmsSearchService.queryDocument(reqVO));
    }

    //@PostMapping("/index")
    //public String indexDocument(@RequestParam String index, @RequestParam String id, @RequestBody Map<String, Object> document) {
    //    try {
    //        elasticsearchService.indexDocument(index, id, document);
    //        return "Document indexed successfully.";
    //    } catch (IOException e) {
    //        return "Failed to index document: " + e.getMessage();
    //    }
    //}
    //
    //@GetMapping("/test")
    //public CommonResult<String> test(@RequestParam String index, @RequestParam String id) {
    //    return success(index + id);
    //}
    //
    //@GetMapping("/index")
    //public CommonResult<Boolean> indexExists(@RequestParam String indexName) throws IOException{
    //    return success(elasticsearchService.indexExists(indexName));
    //}
    //
    //@GetMapping("/get")
    //public CommonResult<Object> getDocument(@RequestParam String index, @RequestParam String id) throws IOException {
    //
    //    return success(elasticsearchService.getDocument(index, id, Map.class));
    //}
}

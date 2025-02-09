package cn.iocoder.yudao.module.search.controller.admin;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.search.controller.admin.vo.CmsSearchQuestionReqVO;
import cn.iocoder.yudao.module.search.service.CmsSearchService;
import cn.iocoder.yudao.module.search.vo.CmsQuestionDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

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
@Slf4j
public class CmsSearchController {

    @Resource
    private CmsSearchService cmsSearchService;

    @GetMapping("/question")
    @Operation(summary = "全文检索题目列表")
    public CommonResult<PageResult<CmsQuestionDoc>> searchQuestion(@Valid CmsSearchQuestionReqVO reqVO) {
        return success(cmsSearchService.queryDocument(reqVO));
    }

    @GetMapping("/fp")
    @Operation(summary = "给所有数据加上指纹")
    @Parameter(name = "size", description = "批量数",  required = true, example = "100")
    public CommonResult<Boolean> insertFingerprint(@RequestParam("size") int size) {
        cmsSearchService.updateFingerprint(size);
        return success(true);
    }

    @GetMapping("/duplicate")
    @Operation(summary = "查询重复数据")
    public CommonResult<PageResult<List<CmsQuestionDoc>>> groupDocuments(@Valid CmsSearchQuestionReqVO reqVO) throws IOException {
        return success(cmsSearchService.groupDuplicateDocuments(reqVO));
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

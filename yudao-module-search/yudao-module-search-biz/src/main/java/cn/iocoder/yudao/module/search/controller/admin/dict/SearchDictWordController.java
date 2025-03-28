package cn.iocoder.yudao.module.search.controller.admin.dict;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.indices.AnalyzeRequest;
import co.elastic.clients.elasticsearch.indices.AnalyzeResponse;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.constraints.*;
import jakarta.validation.*;
import jakarta.servlet.http.*;
import java.util.*;
import java.io.IOException;
import java.util.stream.Collectors;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.module.search.controller.admin.dict.vo.*;
import cn.iocoder.yudao.module.search.dal.dataobject.dict.SearchDictWordDO;
import cn.iocoder.yudao.module.search.service.dict.SearchDictWordService;

@Tag(name = "管理后台 - 自定义词词库")
@RestController
@RequestMapping("/search/dict")
@Validated
@RequiredArgsConstructor
public class SearchDictWordController {


    private final SearchDictWordService dictWordService;

    private final ElasticsearchClient esClient;

    @PostMapping("/create")
    @Operation(summary = "新增检索词")
    @PreAuthorize("@ss.hasPermission('search:dict-word:create')")
    public CommonResult<Boolean> createDictWord(@Valid @RequestBody SearchDictWordSaveReqVO createReqVO) {
        dictWordService.batchAddDictWords(createReqVO);
        return success(true);
    }


    @DeleteMapping("/delete")
    @Operation(summary = "删除检索词")
    @Parameter(name = "ids", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('search:dict-word:delete')")
    public CommonResult<Boolean> deleteDictWord(@RequestParam("ids") @NotEmpty List<Long> ids) {
        dictWordService.deleteDictWord(ids);
        return success(true);
    }


    @GetMapping("/page")
    @Operation(summary = "获得检索词分页")
    @PreAuthorize("@ss.hasPermission('search:dict-word:query')")
    public CommonResult<PageResult<SearchDictWordRespVO>> getDictWordPage(@Valid SearchDictWordPageReqVO pageReqVO) {
        PageResult<SearchDictWordDO> pageResult = dictWordService.getDictWordPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, SearchDictWordRespVO.class));
    }

    @RequestMapping(value = "/ik/{type}", method = RequestMethod.HEAD)
    @Operation(summary = "检查词库是否有变更")
    public void checkDictNewest(@PathVariable("type") @NotEmpty String type,
                                HttpServletRequest request,
                                HttpServletResponse response) {
        String lastModified = this.dictWordService.getLastModified(type);
        response.setHeader("Last-Modified", StringUtils.isEmpty(lastModified) ? "0" : lastModified);
    }


    @RequestMapping(value = "/ik/{type}", method = RequestMethod.GET, produces = { "text/html;charset=utf-8" })
    @Operation(summary = "IK热更词库API")
    public CommonResult<String> dictNewest(@PathVariable("type") @NotEmpty String type) {
        String words = dictWordService.selectListByType(type).stream()
                .map(SearchDictWordDO::getWord)
                .collect(Collectors.joining("\n"));
        return success(words);
    }

    @PostMapping("/analyze")
    @Operation(summary = "分词测试")
    public CommonResult<String> wordAnalyze(@Valid @RequestBody WordAnalyzeReqVO reqVO) throws IOException {
        AnalyzeRequest analyzeRequest = new AnalyzeRequest.Builder().analyzer(reqVO.getType()).text(reqVO.getText()).build();
        AnalyzeResponse analyzeResponse = this.esClient.indices().analyze(analyzeRequest);
        String result = analyzeResponse.tokens().stream().map(
                token -> token.token() + "/" + token.type()
        ).collect(Collectors.joining(", "));
        return success(result);
    }

}
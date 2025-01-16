package cn.iocoder.yudao.module.search.controller.admin;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.search.service.ElasticsearchService;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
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
public class ElasticsearchController {

    @Resource
    private ElasticsearchService elasticsearchService;

    @PostMapping("/index")
    public String indexDocument(@RequestParam String index, @RequestParam String id, @RequestBody Map<String, Object> document) {
        try {
            elasticsearchService.indexDocument(index, id, document);
            return "Document indexed successfully.";
        } catch (IOException e) {
            return "Failed to index document: " + e.getMessage();
        }
    }

    @GetMapping("/test")
    public CommonResult<String> test(@RequestParam String index, @RequestParam String id) {
        return success(index + id);
    }

    @GetMapping("/index")
    public CommonResult<Boolean> indexExists(@RequestParam String indexName) throws IOException{
        return success(elasticsearchService.indexExists(indexName));
    }

    @GetMapping("/get")
    public CommonResult<Object> getDocument(@RequestParam String index, @RequestParam String id) throws IOException {

        return success(elasticsearchService.getDocument(index, id, Map.class));

    }
}

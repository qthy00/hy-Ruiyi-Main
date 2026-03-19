package cn.iocoder.yudao.module.cms.framework;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsErrorProneWordDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsSensitiveWordDO;
import cn.iocoder.yudao.module.cms.sensitive.ErrorProneWordProcessor;
import cn.iocoder.yudao.module.cms.sensitive.SensitiveWordProcessor;
import cn.iocoder.yudao.module.cms.service.words.CmsErrorProneWordService;
import cn.iocoder.yudao.module.cms.service.words.CmsSensitiveWordService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/11/21 15:12
 **/
@Component
@Slf4j
public class WordLoaderRunner implements ApplicationRunner {
    @Resource
    private CmsSensitiveWordService sensitiveWordService;

    @Resource
    private SensitiveWordProcessor sensitiveWordProcessor;

    @Resource
    private CmsErrorProneWordService errorProneWordService;

    @Resource
    private ErrorProneWordProcessor errorProneProcessor;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.info("应用启动，开始加载敏感词...");
        // 1. 从 Service 获取所有敏感词
        List<CmsSensitiveWordDO> allSensitiveWords = sensitiveWordService.getAllSensitiveWords();
        // 2. 调用 Processor 的 init 方法初始化模型
        if (CollUtil.isNotEmpty(allSensitiveWords)) {
            sensitiveWordProcessor.init(allSensitiveWords);
        } else {
            log.info("未加载到任何敏感词。");
        }

        log.info("开始加载易错词...");
        List<CmsErrorProneWordDO> allErrorProneWords = errorProneWordService.getAllErrorProneWords();
        if (CollUtil.isNotEmpty(allErrorProneWords)) {
            errorProneProcessor.init(allErrorProneWords);
        } else {
            log.info("未加载到任何易错词。");
        }
    }
}

package cn.iocoder.yudao.module.system.api.tools;

import cn.iocoder.yudao.module.system.api.tools.web.HyExtractContentApi;
import cn.iocoder.yudao.module.system.tools.web.HyExtractContent_;
import org.springframework.stereotype.Service;

/**
 * @author Lilia
 * @Description
 * @date 2024-10-04 15:41
 **/
@Service
public class HyExtractContentImpl implements HyExtractContentApi {


    @Override
    public String extractContent(String source, String startPattern, String endPattern) {
        return HyExtractContent_.extractContentS(source, startPattern, endPattern);
    }
}

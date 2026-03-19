package cn.iocoder.yudao.module.cms.service.publish;

import cn.iocoder.yudao.module.cms.publish.IStaticizeType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/27 01:22
 **/
@Service
@RequiredArgsConstructor
public class CmsStaticizeService {

    private final Map<String, IStaticizeType> staticizeTypeMap;

    public IStaticizeType getStaticizeType(String type) {
        return staticizeTypeMap.get(IStaticizeType.BEAN_PREFIX + type);
    }
}

package cn.iocoder.yudao.module.system.api.tools;

import cn.iocoder.yudao.module.system.api.tools.web.HyGetCodeApi;
import cn.iocoder.yudao.module.system.tools.web.HyGetCode_;
import org.springframework.stereotype.Service;

/**
 * @author hy-yfd
 * @date 2024年09月21日 10:03
 */
@Service
public class HyGetCodeImpl implements HyGetCodeApi {
    // 通过url获取网页源码
    @Override
    public String getCode(String url) throws Exception {
        return HyGetCode_.getWebRequest(url);
    }

}

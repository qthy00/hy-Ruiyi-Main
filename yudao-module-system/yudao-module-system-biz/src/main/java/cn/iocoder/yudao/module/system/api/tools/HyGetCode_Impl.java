package cn.iocoder.yudao.module.system.api.tools;

import cn.iocoder.yudao.module.system.api.tools.web.HyGetCodeApi;
import cn.iocoder.yudao.module.system.tools.web.HyGetCode_;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;

/**
 * @author hy-yfd
 * @date 2024年09月21日 10:03
 */
@Service
public class HyGetCode_Impl implements HyGetCodeApi {

    @Resource
    private HyGetCode_ hyGetCode_;

    // 通过url获取网页源码
    @Override
    public String GetCode(String Url) throws Exception {
        return hyGetCode_.getWebRequest(Url);
    }

}

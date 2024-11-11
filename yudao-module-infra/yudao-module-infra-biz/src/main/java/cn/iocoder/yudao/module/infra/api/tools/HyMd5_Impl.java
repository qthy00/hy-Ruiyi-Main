package cn.iocoder.yudao.module.infra.api.tools;

import cn.iocoder.yudao.module.infra.tools.ryption.HyMd5_;
import cn.iocoder.yudao.module.infra.api.tools.ryption.HyMd5Api;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;

/**
 * @author Lilia
 * @Description
 * @date 2024-11-11 13:26
 **/
@Service
public class HyMd5_Impl  implements HyMd5Api {
    // 获取文件MD5值
    @Override
    public String getMd5(File file) throws NoSuchAlgorithmException, IOException {
        return HyMd5_.getMd5(file);
    }

    // 获取字节数组MD5值
    @Override
    public String getMd5(byte[] file) throws IOException, NoSuchAlgorithmException {
        return HyMd5_.getMd5(file);
    }

    // 获取字符串MD5值
    @Override
    public String getMd5(String file) throws IOException, NoSuchAlgorithmException {
        return HyMd5_.getMd5(file);
    }
}

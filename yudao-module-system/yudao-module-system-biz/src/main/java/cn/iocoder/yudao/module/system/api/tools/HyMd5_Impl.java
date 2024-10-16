package cn.iocoder.yudao.module.system.api.tools;

import cn.iocoder.yudao.module.system.api.tools.ryption.HyMd5Api;
import cn.iocoder.yudao.module.system.tools.ryption.HyMd5_;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;

/**
 * @author hy-yfd
 * @date 2024年09月18日 4:04
 */
@Service
public class HyMd5_Impl implements HyMd5Api {

    public HyMd5_Impl() {
        System.out.println("@@@@@@@@@@@@@@@@@@@@@  HyMd5_Impl  @@@@@ Bean 被加载！");
    }

    @Resource
    private HyMd5_ hyMd5_;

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

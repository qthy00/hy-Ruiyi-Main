package cn.iocoder.yudao.module.system.api.tools.ryption;

import java.io.File;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;

public interface HyMd5Api {

    // 获取文件MD5值
    String getMd5(File file) throws IOException, NoSuchAlgorithmException;

    // 获取字节数组MD5值
    String getMd5(byte[] file) throws IOException, NoSuchAlgorithmException;

    String getMd5(String file)throws IOException, NoSuchAlgorithmException ;

}

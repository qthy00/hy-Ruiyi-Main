package cn.iocoder.yudao.module.infra.api.file;

import cn.iocoder.yudao.module.infra.api.file.dto.FilePropertiesVO;
import cn.iocoder.yudao.module.infra.service.file.FileService;
import cn.iocoder.yudao.module.infra.tools.file.hyReadTextToList_;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.List;

/**
 * 文件 API 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class FileApiImpl implements FileApi {

    @Resource
    private FileService fileService;


    @Resource
    private hyReadTextToList_ fileTools;

    @Override
    public String createFile(String name, String md5, byte[] content, String category) {
        return fileService.createFile(name, md5, content, category);
    }

    @Override
    public String createFile(String name, String md5, byte[] content) {
        return fileService.createFile(name, md5, content, null);
    }

    @Override
    public void upload(Long configId, byte[] content, String path, String type, String category) throws Exception {
        fileService.upload(configId, content, path, type, category);
    }

    @Override
    public List<String> readTextToList(String filePath) {
        return fileTools.readTextToList(filePath);
    }

    @Override
    public byte[] getFileContent(Long configId, String path) throws Exception {
        return fileService.getFileContent(configId, path);
    }


    @Override
    public String downloadFile(String uri, String localPath, String name) {
        return fileService.downloadFile(uri, localPath, name);
    }

    @Override
    public String downloadFile(String uri, String localPath, String name, FilePropertiesVO properties) throws IOException, NoSuchAlgorithmException {
        return fileService.downloadFile(uri, localPath, name, properties);
    }

}

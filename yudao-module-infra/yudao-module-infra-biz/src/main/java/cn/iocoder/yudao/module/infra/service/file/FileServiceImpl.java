package cn.iocoder.yudao.module.infra.service.file;


import cn.hutool.core.io.FileTypeUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.FileNameUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.infra.api.tools.ryption.HyMd5Api;
import cn.iocoder.yudao.module.infra.controller.admin.file.vo.file.FileCreateReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.file.vo.file.FilePageReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.file.vo.file.FilePresignedUrlRespVO;
import cn.iocoder.yudao.module.infra.controller.admin.file.vo.file.FilePropertiesVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.file.FileDO;
import cn.iocoder.yudao.module.infra.dal.dataobject.file.FileMgrDO;
import cn.iocoder.yudao.module.infra.dal.mysql.file.FileMapper;
import cn.iocoder.yudao.module.infra.dal.mysql.file.FileMgrMapper;
import cn.iocoder.yudao.module.infra.framework.file.core.client.FileClient;
import cn.iocoder.yudao.module.infra.framework.file.core.client.s3.FilePresignedUrlRespDTO;
import cn.iocoder.yudao.module.infra.framework.file.core.utils.FileTypeUtils;
import cn.iocoder.yudao.module.infra.tools.images.HyImagesWatermark_;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.geometry.Positions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.io.ByteArrayInputStream;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.infra.enums.ErrorCodeConstants.FILE_NOT_EXISTS;

/**
 * 文件 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Slf4j
public class FileServiceImpl implements FileService {
    @Value("${qthy.env}")
    private String env;
    @Value("${qthy.spider.root-url}")
    private String rootDir;
    @Value("${qthy.spider.access-url}")
    private String accessUrl;

    @Resource
    private HyMd5Api hyMd5Api;

    @Resource
    private FileConfigService fileConfigService;

    @Resource
    private FileMapper fileMapper;

    @Resource
    private FileMgrMapper fileMgrMapper;

    @Resource
    private RestTemplate restTemplate;

    @Override
    public PageResult<FileDO> getFilePage(FilePageReqVO pageReqVO) {
        return fileMapper.selectPage(pageReqVO);
    }

    @Override
    @SneakyThrows
    @Transactional(rollbackFor = Exception.class)
    public String createFile(String name, String path, byte[] content, String category) {
        // 计算默认的 path 名
        String type = FileTypeUtils.getMineType(content, name);
        if (StrUtil.isEmpty(path)) {

            // 获取文件Md5值
            String md5Hex = hyMd5Api.getMd5(content);

            // 情况一：如果存在 name，则优先使用 name 的后缀
            if (StrUtil.isNotBlank(name)) {
                String extName = FileNameUtil.extName(name);
                path = StrUtil.isBlank(extName) ? md5Hex : md5Hex + "." + extName;
            } else {
                // 情况二：基于 content 计算
                path = md5Hex + '.' + FileTypeUtil.getType(new ByteArrayInputStream(content));
            }
            // 原代码 // path = FileUtils.generatePath(content, name);

        }
        // 校验 path 不存在
        String url = validatePathExists(path);
        if (StrUtil.isNotEmpty(url)) {
            return url;
        }
        // 如果 name 为空，则使用 path 填充
        if (StrUtil.isEmpty(name)) {
            name = path;
        }
        // 上传到文件存储器
        FileClient client = fileConfigService.getMasterFileClient();
        Assert.notNull(client, "客户端(master) 不能为空");
        url = client.upload(content, path, type, category);
        // 保存到数据库
        FileDO file = new FileDO()
                .setConfigId(client.getId())
                .setName(name)
                .setPath(path)
                .setUrl(url)
                .setType(type)
                .setSize(content.length)
                .setCategory(category);
        fileMapper.insert(file);
        return url;
    }

    @Override
    public Long createFile(FileCreateReqVO createReqVO) {
        FileDO file = BeanUtils.toBean(createReqVO, FileDO.class);
        fileMapper.insert(file);
        return file.getId();
    }

    @Override
    public void deleteFile(Long id) throws Exception {
        // 校验存在
        FileDO file = validateFileExists(id);

        // 从文件存储器中删除
        FileClient client = fileConfigService.getFileClient(file.getConfigId());
        Assert.notNull(client, "客户端({}) 不能为空", file.getConfigId());
        // 删除文件
        client.delete(file.getPath(), file.getType(), file.getCategory());

        // 删除记录
        fileMapper.deleteById(id);
    }

    private FileDO validateFileExists(Long id) {
        FileDO fileDO = fileMapper.selectById(id);
        if (fileDO == null) {
            throw exception(FILE_NOT_EXISTS);
        }
        return fileDO;
    }

    private String validatePathExists(String path) {
        FileDO fileDO = fileMapper.selectByPath(path);
        if (fileDO != null) {
            return fileDO.getUrl();
        }
        return null;
    }

    private String validateMd5Exists(String md5) {
        FileMgrDO fileDO = fileMgrMapper.selectByMd5(md5);
        if (fileDO != null && !fileDO.getMUrl().isBlank()) {
            return fileDO.getMUrl();
        } else if (fileDO != null) {
            return "NOT_EXISTS";
        }
        return null;
    }

    @Override
    public byte[] getFileContent(Long configId, String path) throws Exception {
        FileClient client = fileConfigService.getFileClient(configId);
        Assert.notNull(client, "客户端({}) 不能为空", configId);
        return client.getContent(path);
    }

    @Override
    public FilePresignedUrlRespVO getFilePresignedUrl(String path) throws Exception {
        FileClient fileClient = fileConfigService.getMasterFileClient();
        FilePresignedUrlRespDTO presignedObjectUrl = fileClient.getPresignedObjectUrl(path);
        return BeanUtils.toBean(presignedObjectUrl, FilePresignedUrlRespVO.class,
                object -> object.setConfigId(fileClient.getId()));
    }

    @Override
    @SneakyThrows
    public String downloadFile(String uri, String localPath, String name) {
        String url = null;
        // 1. 发送请求并获取文件的字节数组
        ResponseEntity<byte[]> response = restTemplate.getForEntity(uri, byte[].class);
        // 2. 检查响应状态码是否成功
        if (response.getStatusCode().is2xxSuccessful()) {
            // 3. 获取字节数组
            byte[] fileBytes = response.getBody();

            if (fileBytes != null) {

                // 获取文件Md5值
                String md5 = hyMd5Api.getMd5(fileBytes);
                // 校验 md5 不存在
                url = validateMd5Exists(md5);
                if (StrUtil.isNotEmpty(url)) {
                    return url;
                }
                // 生成文件路径
                String newName = getNewName(name, md5, fileBytes);
                String path = localPath + newName;
                // 4. 将字节数组保存到本地文件
                if ("local".equals(this.env)) {
                    FileClient client = fileConfigService.getMasterFileClient();
                    Assert.notNull(client, "客户端(master) 不能为空");
                    client.uploadForSpider(fileBytes, localPath, newName);
                } else {
                    FileUtil.writeBytes(fileBytes, path);
                }
                // 5. 返回文件类型和大小
                String type = FileTypeUtils.getMineType(fileBytes, name);
                url = path.replace(this.rootDir, this.accessUrl);
                // 保存到数据库
                FileMgrDO fileDO = new FileMgrDO()
                        .setName(name)
                        .setMd5(md5)
                        .setPath(path)
                        .setUrl(url)
                        .setType(type)
                        .setSize(fileBytes.length)
                        .setCategory("spider");
                fileMgrMapper.insert(fileDO);
            } else {
                log.error("Empty file content received from URI: " + uri);
            }
        } else {
            log.error("Failed to download file, HTTP Status: " + response.getStatusCode());
        }
        return url;
    }

    @Override
    @SneakyThrows
    public String downloadFile(String uri, String localPath, String name, FilePropertiesVO properties) {
        String url = null;
        // 1. 发送请求并获取文件的字节数组
        ResponseEntity<byte[]> response = restTemplate.getForEntity(uri, byte[].class);
        // 2. 检查响应状态码是否成功
        if (response.getStatusCode().is2xxSuccessful()) {
            // 3. 获取字节数组
            byte[] fileBytes = response.getBody();
            if (fileBytes != null) {
                // 获取文件Md5值
                String md5 = hyMd5Api.getMd5(fileBytes);
                // 校验 md5 不存在
                FileMgrDO fileVO = fileMgrMapper.selectByMd5(md5);
                if (fileVO != null && StrUtil.isNotBlank(fileVO.getMUrl())) {
                    return fileVO.getMUrl();
                }

                // 生成文件路径
                String newName = getNewName(name, md5, fileBytes);
                String path = localPath + newName;
                //临时存储地址
                String tempPath = localPath + "temp/" +newName;

                if(fileVO != null && StrUtil.isBlank(fileVO.getMUrl())){
                    // 添加文本水印
                    addTextWatermark(fileVO.getPath(), tempPath, properties);
                    // 添加图片水印
                    addImageWatermark(tempPath, path, properties);
                }






                // 4. 将字节数组保存到本地文件
                if ("local".equals(this.env)) {
                    FileClient client = fileConfigService.getMasterFileClient();
                    Assert.notNull(client, "客户端(master) 不能为空");
                    client.uploadForSpider(fileBytes, localPath, newName);
                } else {
                    FileUtil.writeBytes(fileBytes, path);
                }
                // 5. 返回文件类型和大小
                String type = FileTypeUtils.getMineType(fileBytes, name);
                url = path.replace(this.rootDir, this.accessUrl);

                // 保存到数据库
                FileMgrDO fileDO = new FileMgrDO()
                        .setName(name)
                        .setMd5(md5)
                        .setPath(path)
                        .setUrl(url)
                        .setType(type)
                        .setSize(fileBytes.length)
                        .setCategory("spider");
                fileMgrMapper.insert(fileDO);
            } else {
                log.error("Empty file content received from URI: " + uri);
            }
        } else {
            log.error("Failed to download file, HTTP Status: " + response.getStatusCode());
        }
        return url;
    }

    private void addImageWatermark(String path, String tempPath, FilePropertiesVO properties) {
        String fileUrl = properties.getWatermark().getImg().getFileUrl();
        //水印位置
        String positionValue = properties.getWatermark().getImg().getPosition();
        Positions position = null;
        if(StrUtil.isNotBlank(positionValue) && !"RANDOM".equals(positionValue)) {
            position = Positions.valueOf(positionValue);
        }

        float quality = 1;
        int width = 0;
        int height = 0;
        Integer compress = properties.getWatermark().getImg().getCompress();
        switch (compress) {
            case 1:
                quality = (float) properties.getWatermark().getImg().getCompressScale() / 100;
                break;
            case 2:
                width = properties.getWatermark().getImg().getCompressWidth();
                height = properties.getWatermark().getImg().getCompressHeight();
                break;
            default:
                break;
        }
        //添加图片水印
        HyImagesWatermark_.addWatermark(path, fileUrl, tempPath, width,height,1.0f, quality , position, Positions.CENTER );
    }

    private void addTextWatermark(String path, String tempPath, FilePropertiesVO properties) {
        String title = properties.getWatermark().getText().getName();
        String positionValue = properties.getWatermark().getText().getPosition();
        Positions position = null;
        if(StrUtil.isNotBlank(positionValue) && !"RANDOM".equals(positionValue)) {
            position = Positions.valueOf(positionValue);
        }

        if(StrUtil.isNotBlank(title)) {
            String outPath = HyImagesWatermark_.addTextWatermark(path, tempPath, title, null, position, 1, 1, 1);
            if(StrUtil.isBlank(outPath)) {
                log.error("文字水印添加失败: " + path);
            }
        }

    }

    private String getPath(String name, String md5, byte[] content, String basePath) {
        String path = getNewName(name, md5, content);
        return basePath + path;
    }

    private String getNewName(String name, String md5, byte[] content) {
        String newName;
        // 情况一：如果存在 name，则优先使用 name 的后缀
        if (StrUtil.isNotBlank(name)) {
            String extName = FileNameUtil.extName(name);
            newName = StrUtil.isBlank(extName) ? md5 : md5 + "." + extName;
        } else {
            // 情况二：基于 content 计算
            newName = md5 + '.' + FileTypeUtil.getType(new ByteArrayInputStream(content));
        }
        return newName;
    }

}

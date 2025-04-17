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
import cn.iocoder.yudao.module.infra.api.file.dto.FilePropertiesVO;
import cn.iocoder.yudao.module.infra.controller.admin.file.vo.file.FileUploadRespVO;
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

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.security.NoSuchAlgorithmException;
import java.util.List;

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
    public PageResult<FileMgrDO> getFilePage(FilePageReqVO pageReqVO) {
        return fileMgrMapper.selectPage(pageReqVO);
    }

    @Override
    @SneakyThrows
    @Transactional(rollbackFor = Exception.class)
    public String createFile(String name, String md5, byte[] content, String category) {
        // 获取文件Md5值
        String md5Name = "";
        if (StrUtil.isEmpty(md5)) {
            md5 = hyMd5Api.getMd5(content);
            md5Name = getNewName(name, md5, content);
        }
        // 校验 md5 不存在
        FileMgrDO fileDO = validateMd5Exists(md5);
        if (fileDO != null) {
            // 优先返回 mUrl，如果为空则返回 url
            return fileDO.getMUrl() != null && !fileDO.getMUrl().isBlank()
                    ? fileDO.getMUrl()
                    : fileDO.getUrl();
        }

        // 如果 name 为空，则使用md5值命名
        if (StrUtil.isEmpty(name)) {
            name = md5Name;
        }
        // 获取文件类型
        String type = FileTypeUtils.getMineType(content, name);
        // 上传到文件存储器
        FileClient client = fileConfigService.getMasterFileClient();
        Assert.notNull(client, "客户端(master) 不能为空");
        FileUploadRespVO respVO = client.upload(content, md5Name, type, category);
        // 保存到数据库
        FileMgrDO file = new FileMgrDO()
                .setConfigId(client.getId())
                .setName(name)
                .setMd5(md5)
                .setPath(respVO.getPath())
                .setUrl(respVO.getUrl())
                .setType(type)
                .setSize(content.length)
                .setCategory(category);
        fileMgrMapper.insert(file);
        return respVO.getUrl();
    }

    @Override
    @SneakyThrows
    @Transactional(rollbackFor = Exception.class)
    public FileMgrDO addFile(String name, byte[] content, String category, Long configId) {
        // 获取文件Md5值
        String md5 = hyMd5Api.getMd5(content);
        String md5Name = getNewName(name, md5, content);
        // 校验 md5 不存在
        FileMgrDO fileDO = validateMd5Exists(md5);
        if (fileDO != null) {
            // 优先返回 mUrl，如果为空则返回 url
            return fileDO;
        }
        // 如果 name 为空，则使用md5值命名
        if (StrUtil.isEmpty(name)) {
            name = md5Name;
        }
        // 获取文件类型
        String type = FileTypeUtils.getMineType(content, name);

        // 上传到文件存储器
        FileClient client = fileConfigService.getFileClient(configId);
        Assert.notNull(client, "存储策略的客户端为空，请检查配置");
        FileUploadRespVO respVO = client.upload(content, md5Name, type, category);
        // 保存到数据库
        FileMgrDO file = new FileMgrDO()
                .setConfigId(client.getId())
                .setName(name)
                .setMd5(md5)
                .setPath(respVO.getPath())
                .setUrl(respVO.getUrl())
                .setType(type)
                .setSize(content.length)
                .setCategory(category);
        fileMgrMapper.insert(file);
        return file;
    }

    @Override
    public Long createFile(FileCreateReqVO createReqVO) {
        FileDO file = BeanUtils.toBean(createReqVO, FileDO.class);
        fileMapper.insert(file);
        return file.getId();
    }



    @Override
    @Transactional
    public void deleteFile(List<Long> ids) {
        fileMgrMapper.deleteBatchIds(ids);
        // 校验存在
        //FileMgrDO file = validateFileExists(id);


        //// 从文件存储器中删除
        //FileClient client = fileConfigService.getFileClient(file.getConfigId());
        //Assert.notNull(client, "客户端({}) 不能为空", file.getConfigId());
        //// 删除文件
        //client.delete(file.getPath(), file.getType(), file.getCategory());

        // 删除记录
        //fileMgrMapper.deleteById(id);
    }

    private FileMgrDO validateFileExists(Long id) {
        FileMgrDO fileDO = fileMgrMapper.selectById(id);
        if (fileDO == null) {
            throw exception(FILE_NOT_EXISTS);
        }
        return fileDO;
    }

    private FileMgrDO validateMd5Exists(String md5) {
        FileMgrDO fileDO = fileMgrMapper.selectByMd5(md5);
        if (fileDO == null) {
            return null;
        }
        if (fileDO.getDeleted()) {
            fileMgrMapper.updateByIdRecycle(fileDO.getId());
        }
        return fileDO;
    }

    @Override
    public byte[] getFileContent(Long configId, String path) throws Exception {
        FileClient client = fileConfigService.getFileClient(configId);
        Assert.notNull(client, "客户端({}) 不能为空", configId);
        return client.getContent(path);
    }

    @Override
    public InputStream getFileStream(Long configId, String path) throws Exception {
        byte[] data = this.getFileContent(configId, path);
        return new ByteArrayInputStream(data);
    }

    @Override
    public FileUploadRespVO upload(Long configId, byte[] content, String path, String type, String category) throws Exception{
        FileClient client = fileConfigService.getFileClient(configId);
        Assert.notNull(client, "客户端({}) 不能为空", configId);
        return client.upload(content, path, type, category);
    }

    @Override
    public void updateFileInfo(FileMgrDO waterFile) {
        fileMgrMapper.updateById(waterFile);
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
                FileMgrDO file = validateMd5Exists(md5);
                if (file != null) {
                    // 优先返回 mUrl，如果为空则返回 url
                    return file.getMUrl() != null && !file.getMUrl().isBlank()
                            ? file.getMUrl()
                            : file.getUrl();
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
    public String downloadFile(String uri, String localPath, String name, FilePropertiesVO properties) throws IOException, NoSuchAlgorithmException {
        String url = null;
        String mUrl = null;
        byte[] fileBytes;
        // 1. 发送请求并获取文件的字节数组
        try {
            ResponseEntity<byte[]> response = restTemplate.getForEntity(uri, byte[].class);
            // 2. 检查响应状态码是否成功
            if (!response.getStatusCode().is2xxSuccessful()) {
                log.error("Failed to download file, HTTP Status: " + response.getStatusCode());
                return "访问目标文件404";
            }
            // 3. 获取字节数组
            fileBytes = response.getBody();
        } catch (Exception e) {
            log.error("下载文件失败, Status: " + e.getMessage());
            return null;
        }

        if (fileBytes == null || fileBytes.length == 0) {
            log.error("Empty file content received from URI: " + uri);
            return null;
        }

        // 获取文件Md5值 并校验 md5 是否已存在
        String md5 = hyMd5Api.getMd5(fileBytes);
        FileMgrDO file = validateMd5Exists(md5);
        if (file != null && file.getMUrl() != null && !file.getMUrl().isBlank()) {
            return file.getMUrl();
        }


        // 返回文件类型
        String type = FileTypeUtils.getMineType(fileBytes, name);

        // 添加水印（如果需要）
        byte[] mFileBytes = addWatermarkIfNeeded(fileBytes, properties, name);

        String mMd5 = mFileBytes != null && mFileBytes.length != 0 ? hyMd5Api.getMd5(mFileBytes) : "";

        // 生成文件路径
        String newName = getNewName(name, md5, fileBytes);
        String path = localPath + newName;
        String mName = "";
        String mPath = "";
        if (StrUtil.isNotBlank(mMd5)) {
            String fileUrl = properties.getWatermark().getImg().getFileUrl();
            Boolean hasImgType = properties.getWatermark().getImg().getHasImgType();
            String extName = null;
            if (StrUtil.isNotBlank(fileUrl) && hasImgType) {
                extName = properties.getWatermark().getImg().getImgType();
            }
            mName = getNewName(name, mMd5, mFileBytes, extName);
            mPath = localPath + mName;
        }

        // 4. 将字节数组保存到本地文件
        saveFileToLocal(fileBytes, mFileBytes, localPath, newName, mName, file);

        // 5. 返回文件 URL
        url = path.replace(this.rootDir, this.accessUrl);
        mUrl = mPath.replace(this.rootDir, this.accessUrl);

        // 6. 保存文件信息到数据库
        if (file == null) {
            saveFileToDatabase(name, md5, path, url, type, fileBytes.length, mMd5, mPath, mUrl, mFileBytes);
        } else if (mFileBytes != null) {
            updateFileToDatabase(file.getId(), name, mMd5, mPath, mUrl, mFileBytes);
        }

        return StrUtil.isNotBlank(mUrl) ? mUrl : url;
    }


    private byte[] addWatermarkIfNeeded(byte[] fileBytes, FilePropertiesVO properties, String name) {
        // 判断文件是否为图片
        if (!FileTypeUtils.getMineType(fileBytes, name).contains("image")) {
            return null;
        }

        InputStream inputStream = new ByteArrayInputStream(fileBytes);
        InputStream inputStream2 = new ByteArrayInputStream(fileBytes);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        String title = properties.getWatermark().getText().getName();
        String imgUrl = properties.getWatermark().getImg().getFileUrl();

        if (StrUtil.isNotBlank(title)) {
            // 添加文本水印
            addTextWatermark(inputStream, outputStream, properties, title);
            // 添加水印后直接返回
            return outputStream.toByteArray();
        }

        if (StrUtil.isNotBlank(imgUrl)) {
            // 添加图片水印
            if (shouldAddImageWatermark(fileBytes, properties, inputStream)) {
                addImageWatermark(inputStream2, outputStream, properties);
            }
        }

        return outputStream.toByteArray();
    }

    private void addImageWatermark(InputStream inputStream, OutputStream outputStream, FilePropertiesVO properties) {
        String fileUrl = properties.getWatermark().getImg().getFileUrl();
        //fileUrl = fileUrl.replace(this.accessUrl, this.rootDir);
        //水印位置
        String positionValue = properties.getWatermark().getImg().getPosition();
        Positions position = null;
        if (StrUtil.isNotBlank(positionValue) && !"RANDOM".equals(positionValue)) {
            position = Positions.valueOf(positionValue);
        }
        // 水印透明度（0.0 - 1.0）
        float transparency = properties.getWatermark().getImg().getTransparency();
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
        try {
            HyImagesWatermark_.addWatermark(inputStream, fileUrl, outputStream, width, height, transparency, quality, position, Positions.CENTER);
        } catch (Exception e) {
            log.error("addImageWatermark error", e);
        }
    }

    private void addTextWatermark(InputStream inputStream, OutputStream outputStream, FilePropertiesVO properties, String title) {
        // 传入的颜色值为#FFE4B5格式，故首先去掉开头的#，再转换成16进制
        String hexColor = properties.getWatermark().getText().getColor().substring(1);
        Color color = new Color(Integer.parseInt(hexColor, 16));
        // 文字透明度（0.0 - 1.0）
        float transparency = properties.getWatermark().getText().getTransparency();
        // 输出图像质量（0.0 - 1.0）
        float quality = properties.getWatermark().getText().getCompressScale();
        // 文字水印位置
        String positionValue = properties.getWatermark().getText().getPosition();
        Positions position = null;
        if (StrUtil.isNotBlank(positionValue) && !"RANDOM".equals(positionValue)) {
            position = Positions.valueOf(positionValue);
        }
        HyImagesWatermark_.addTextWatermark(inputStream, outputStream, title, color, position, 1f, transparency, quality, null);
    }

    private String getNewName(String name, String md5, byte[] content, String extName) {
        String newName;
        // 情况一：如果存在 name，则优先使用 name 的后缀
        if (extName != null) {
            newName = md5 + "." + extName;
        } else if (StrUtil.isNotBlank(name)) {
            extName = FileNameUtil.extName(name);
            newName = StrUtil.isBlank(extName) ? md5 : md5 + "." + extName;
        } else {
            // 情况二：基于 content 计算
            newName = md5 + '.' + FileTypeUtil.getType(new ByteArrayInputStream(content));
        }
        return newName;
    }

    private String getNewName(String name, String md5, byte[] content) {
        return getNewName(name, md5, content, null);
    }

    private void saveFileToLocal(byte[] fileBytes, byte[] mFileBytes, String localPath, String name, String mName, FileMgrDO existingFile) {
        if ("local".equals(this.env)) {
            FileClient client = fileConfigService.getMasterFileClient();
            Assert.notNull(client, "客户端(master) 不能为空");
            try {
                if (existingFile == null) {
                    client.uploadForSpider(fileBytes, localPath, name);
                }

                if (mFileBytes != null) {
                    client.uploadForSpider(mFileBytes, localPath, mName);
                }
            } catch (Exception e) {
                log.error("文件上传失：{}", e.getMessage());
            }
        } else {
            if (existingFile == null) {
                FileUtil.writeBytes(fileBytes, localPath + name);
            }

            if (mFileBytes != null && mFileBytes.length > 0) {
                FileUtil.writeBytes(mFileBytes, localPath + mName);
            }
        }
    }

    private void saveFileToDatabase(String name, String md5, String path, String url, String type, int size,
                                    String mMd5, String mPath, String mUrl, byte[] mFileBytes) {
        FileMgrDO fileDO = new FileMgrDO()
                .setName(name)
                .setMd5(md5)
                .setPath(path)
                .setUrl(url)
                .setType(type)
                .setSize(size)
                .setCategory("spider");
        if (mFileBytes != null) {
            fileDO.setMMd5(mMd5)
                    .setMPath(mPath)
                    .setMSize(mFileBytes.length)
                    .setMUrl(mUrl)
                    .setMType(FileTypeUtils.getMineType(mFileBytes, name));
        }

        fileMgrMapper.insert(fileDO);
    }

    private void updateFileToDatabase(Long id, String name, String mMd5, String mPath, String mUrl, byte[] mFileBytes) {
        FileMgrDO fileDO = new FileMgrDO()
                .setId(id)
                .setMMd5(mMd5)
                .setMPath(mPath)
                .setMSize(mFileBytes.length)
                .setMUrl(mUrl)
                .setMType(FileTypeUtils.getMineType(mFileBytes, name));
        fileMgrMapper.updateById(fileDO);
    }

    private boolean shouldAddImageWatermark(byte[] fileBytes, FilePropertiesVO properties, InputStream inputStream) {
        try {
            BufferedImage image = ImageIO.read(inputStream);
            if (image == null) {
                return false;
            }

            // 获取图片的宽度和高度
            int width = image.getWidth();
            int height = image.getHeight();

            // 获取水印图片的限制条件
            boolean isSizeLimit = properties.getWatermark().getImg().getIsSizeLimit();
            int sizeLimit = properties.getWatermark().getImg().getSizeLimit() * 1024;
            boolean isWidthLimit = properties.getWatermark().getImg().getIsWidthLimit();
            Integer widthLimit = properties.getWatermark().getImg().getWidthLimit();
            boolean isHeightLimit = properties.getWatermark().getImg().getIsHeightLimit();
            Integer heightLimit = properties.getWatermark().getImg().getHeightLimit();

            // 检查是否符合水印添加的条件
            return !(isSizeLimit && fileBytes.length < sizeLimit) &&
                    !(isWidthLimit && width < widthLimit) &&
                    !(isHeightLimit && height < heightLimit);
        } catch (IOException e) {
            log.error("Failed to read image for watermark validation", e);
            return false;
        }
    }
}

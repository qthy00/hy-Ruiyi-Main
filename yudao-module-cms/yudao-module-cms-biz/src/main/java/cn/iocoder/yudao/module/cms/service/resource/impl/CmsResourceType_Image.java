package cn.iocoder.yudao.module.cms.service.resource.impl;

import cn.hutool.core.io.file.FileNameUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.image.ImageHelper;
import cn.iocoder.yudao.framework.common.util.image.ImageUtils;
import cn.iocoder.yudao.framework.common.util.image.enums.WatermarkPosition;
import cn.iocoder.yudao.framework.common.util.io.FileExUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.mysql.resource.CmsResourceMapper;
import cn.iocoder.yudao.module.cms.service.property.impl.*;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceService;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceType;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.ResourceUtils;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import cn.iocoder.yudao.module.infra.api.file.FileApi;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/16 15:26
 **/
@Slf4j
@RequiredArgsConstructor
@Component(CmsResourceType.BEAN_NAME_PREFIX + CmsResourceType_Image.ID)
public class CmsResourceType_Image implements CmsResourceType{

    @Resource
    private FileApi fileApi;

    public final static String ID = "image";

    public static final  String NAME = "图片";

    public final static String[] SuffixArray = { "jpg", "jpeg", "gif", "png", "ico", "webp", "svg" };

    private final CmsSiteService siteService;

    private final CmsResourceMapper resourceMapper;

    private final AsyncTaskManager asyncTaskManager;


    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String[] getUsableSuffix() {
        return SuffixArray;
    }

    public static boolean isImage(String path) {
        String ext = FileNameUtil.extName(path);
        return Objects.nonNull(path) && ArrayUtils.contains(SuffixArray, ext);
    }

    @Override
    public void asyncProcess(CmsResourceDO resource) {
        asyncTaskManager.execute(() -> {
            CmsSiteDO site = siteService.getSite(resource.getSiteId());
            String tempDirectory = ResourceUtils.getResourceTempDirectory(site);
            File tempFile = new File(tempDirectory + resource.getPath());
            FileExUtils.mkdirs(tempFile.getParent());
            // 万一漏删也自动清理
            tempFile.deleteOnExit();

            byte[] read = new byte[0];
            try {
                read = fileApi.getFileContent(resource.getConfigId(), resource.getPath());
                Files.write(tempFile.toPath(), read);
            } catch (Exception e) {
                log.error("Failed to fetch or write file content: {}", resource.getPath(), e);
            }

            Map<String, File> paths = new HashMap<>();
            try (ByteArrayInputStream bais = new ByteArrayInputStream(read)) {
                BufferedImage image = ImageIO.read(bais);
                if (image != null) {
                    resource.setWidth(image.getWidth());
                    resource.setHeight(image.getHeight());
                }else {
                    log.warn("无法识别的图片格式: {}", resource.getPath());
                }
                // 先处理图片水印
                if (watermark(site, image, tempFile)) {
                    paths.put(resource.getPath(), tempFile);
                    resource.setFileSize(tempFile.length());
                }
                // 默认缩略图处理
                thumbnail(site, resource, tempFile, paths);
            } catch (IOException e) {
                log.error("图片处理失败: {}", resource.getPath(), e);
            } finally {
                for (Map.Entry<String, File> entry : paths.entrySet()) {
                    Path path = entry.getValue().toPath();
                    try {
                        byte[] bytes = Files.readAllBytes(path);
                        fileApi.upload(resource.getConfigId(), bytes, entry.getKey(), "image", "cms");
                        log.info("文件上传成功: {}", entry.getKey());
                    } catch (Exception e) {
                        log.error("上传文件失败: {}", entry.getKey(), e);
                    }
                    // 删除临时图片文件
                    try {
                        Files.deleteIfExists(path);
                        log.debug("临时文件删除: {}", path);
                    } catch (IOException e) {
                        log.error("删除临时文件失败: {}", path, e);
                    }
                }
                try {
                    resourceMapper.updateById(resource);
                } catch (Exception e) {
                    log.error("更新资源数据库信息失败: {}", resource.getId(), e);
                }
            }
        });

    }

    private boolean watermark(CmsSiteDO site, BufferedImage bi, File output) {
        if (!ImageWatermarkProperty.getValue(site.getConfigProps())) {
            return false;
        }
        ImageWatermarkArgsProperty.ImageWatermarkArgs args = ImageWatermarkArgsProperty.getValue(site.getConfigProps());
        if (StringUtils.isEmpty(args.getImage())) {
            return false;
        }
        String siteResourceRoot = SiteUtils.getSiteResourceRoot(site);
        File file = new File(siteResourceRoot + args.getImage());
        if (!file.exists()) {
            return false;
        }
        try {
            BufferedImage biWatermarkImage = ImageIO.read(file);
            String ext = FilenameUtils.getExtension(output.getName());
            ImageHelper.of(bi).format(ext).watermark(
                    biWatermarkImage,
                    args.getRatio() * 0.01f,
                    args.getOpacity(),
                    WatermarkPosition.str2Position(args.getPosition())
            ).toFile(output);
            log.debug("Watermark success: {}", output.getAbsolutePath());
            return true;
        } catch (IOException e) {
            log.error("Watermark image fail.", e);
        }
        return false;
    }

    private void thumbnail(CmsSiteDO site, CmsResourceDO resource, File tempFile, Map<String, File> paths) {
        // 读取存储配置
        int w = ThumbnailWidthProperty.getValue(site.getConfigProps());
        int h = ThumbnailHeightProperty.getValue(site.getConfigProps());
        if (w > 0 && h > 0) {
            // 生成默认缩略图
            String tempDirectory = ResourceUtils.getResourceTempDirectory(site);
            String ext = FilenameUtils.getExtension(resource.getName());
            String thumbnailPath = ImageUtils.getThumbnailFileName(resource.getPath(), w, h);
            File output = new File(tempDirectory + thumbnailPath);
            try {
                ImageHelper.of(tempFile).format(ext).resize(w, h).toFile(output);
                paths.put(thumbnailPath, output);
                log.debug("Thumbnail success: {}", output.getAbsolutePath());
            } catch (IOException e) {
                try {
                    // 生成缩略图失败直接使用源图作为缩略图
                    Files.copy(tempFile.toPath(), Path.of(thumbnailPath), StandardCopyOption.REPLACE_EXISTING);
                    paths.put(thumbnailPath, output);
                } catch (IOException ex) {
                    log.error("Copy thumbnail file err.", ex);
                }
            }
        }
    }
}

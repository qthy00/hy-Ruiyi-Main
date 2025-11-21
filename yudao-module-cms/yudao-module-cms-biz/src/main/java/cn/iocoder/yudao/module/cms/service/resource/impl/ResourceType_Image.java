package cn.iocoder.yudao.module.cms.service.resource.impl;

import cn.hutool.core.io.file.FileNameUtil;
import cn.iocoder.yudao.framework.common.util.file.FileValidationUtils;
import cn.iocoder.yudao.framework.common.util.file.HyMd5_;
import cn.iocoder.yudao.framework.common.util.image.FastImageMainColors;
import cn.iocoder.yudao.framework.common.util.image.ImageHelper;
import cn.iocoder.yudao.framework.common.util.image.ImageUtils;
import cn.iocoder.yudao.framework.common.util.image.enums.WatermarkPosition;
import cn.iocoder.yudao.framework.common.util.io.FileExUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.dto.resource.Properties_Image;
import cn.iocoder.yudao.module.cms.dal.mysql.resource.CmsResourceMapper;
import cn.iocoder.yudao.module.cms.service.property.impl.ImageWatermarkArgsProperty;
import cn.iocoder.yudao.module.cms.service.property.impl.ImageWatermarkProperty;
import cn.iocoder.yudao.module.cms.service.property.impl.ThumbnailHeightProperty;
import cn.iocoder.yudao.module.cms.service.property.impl.ThumbnailWidthProperty;
import cn.iocoder.yudao.module.cms.service.resource.IResourceType;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.ResourceUtils;
import cn.iocoder.yudao.module.infra.controller.admin.file.vo.file.FileUploadRespVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.file.FileMgrDO;
import cn.iocoder.yudao.module.infra.service.file.FileService;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static cn.iocoder.yudao.framework.common.util.image.FastImageMainColors.ExtractAlgorithm.K_MEANS;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/16 15:26
 **/
@Slf4j
@RequiredArgsConstructor
@Component(IResourceType.BEAN_NAME_PREFIX + ResourceType_Image.ID)
public class ResourceType_Image implements IResourceType {


    public final static String ID = "image";

    public static final String NAME = "图片";

    public final static String[] SuffixArray = { "jpg", "jpeg", "png", "gif", "bmp", "ico", "jfif", "webp" };

    private static final Set<String> ALLOWED_IMAGE_MIME_TYPES;

    static {
        // 静态代码块，初始化 MIME 类型集合
        ALLOWED_IMAGE_MIME_TYPES = new HashSet<>(Arrays.asList(
                "image/png",
                "image/jpeg",
                "image/webp",
//                "image/svg+xml",
                "image/bmp",
                "image/gif",
                "image/x-icon"
//                "image/tiff",
//                "image/vnd.adobe.photoshop",
//                "application/postscript", // 用于 AI 文件
//                "application/pdf"         // 部分新的 AI 文件可能是 PDF 格式
        ));
    }

    private final CmsSiteService siteService;

    private final CmsResourceMapper resourceMapper;

    private final AsyncTaskManager asyncTaskManager;

    private final FileService fileService;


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

    @Override
    public boolean checkMineType(MultipartFile file){
        try {
            return FileValidationUtils.isImage(file, ALLOWED_IMAGE_MIME_TYPES);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean isImage(String path) {
        String ext = FileNameUtil.extName(path);
        return Objects.nonNull(path) && ArrayUtils.contains(SuffixArray, ext);
    }

    @Override
    public void asyncProcess(CmsResourceDO resource) {
        asyncTaskManager.execute(() -> processResource(resource));
    }

    // 新增同步方法（直接调用核心逻辑）
    @Override
    public CmsResourceDO syncProcess(CmsResourceDO resource) {
        return processResource(resource); // 无异步包装，直接同步执行
    }

    private CmsResourceDO processResource(CmsResourceDO resource) {
        Long siteId = resource.getSiteId();
        CmsSiteDO site = siteService.getSite(siteId);
        String resourcePath = ResourceUtils.resolveStoragePath(resource.getPath(), resource.getConfigId());

        File tempFile = createTempFile(site, resourcePath);
        byte[] fileBytes = fetchFileBytes(resource, tempFile);
        if (fileBytes == null) return  resource;

        try (ByteArrayInputStream bais = new ByteArrayInputStream(fileBytes)) {
            BufferedImage image = ImageIO.read(bais);
            if (image == null) {
                log.warn("无法识别的图片格式: {}", resource.getPath());
                return  resource;
            }

            resource.setWidth(image.getWidth());
            resource.setHeight(image.getHeight());
            String colorMode = getColorModeByType(image.getType());
            List<String> colors = FastImageMainColors.extractMainColors(image, K_MEANS);
            Map<String, Float> dpiMap = ImageUtils.getImagePhysicalResolution(fileBytes);

            Properties_Image properties = new Properties_Image();
            properties.setColorMode(colorMode);
            properties.setColors(colors);
            if(dpiMap.get("horizontalDpi") != null || dpiMap.get("verticalDpi") != null ){
                properties.setResolution(String.format("水平 %.0f dpi，垂直 %.0f dpi",
                        dpiMap.get("horizontalDpi"), dpiMap.get("verticalDpi")));
            }
            resource.setProperties(properties);

            if (applyWatermark(site, image, tempFile, resource.getConfigId())) {
                uploadWatermarkedImage(resource, tempFile);
            }
            String thumbnail = generateThumbnail(site, resource, tempFile, resourcePath);
            properties.setThumbnail(thumbnail);
        } catch (Exception e) {
            log.error("图片处理失败: {}", resource.getPath(), e);
        } finally {
            updateResource(resource);
        }

        return resource;
    }

    private static String getColorModeByType(int type) {
        return switch (type) {
            case BufferedImage.TYPE_INT_RGB -> "24位RGB";
            case BufferedImage.TYPE_INT_ARGB -> "32位ARGB(含透明通道)";
            case BufferedImage.TYPE_INT_ARGB_PRE -> "32位ARGB(预乘透明度)";
            case BufferedImage.TYPE_INT_BGR -> "24位BGR";
            case BufferedImage.TYPE_3BYTE_BGR -> "24位BGR(字节存储)";
            case BufferedImage.TYPE_4BYTE_ABGR -> "32位ABGR(含透明通道)";
            case BufferedImage.TYPE_4BYTE_ABGR_PRE -> "32位ABGR(预乘透明度)";
            case BufferedImage.TYPE_USHORT_565_RGB -> "16位5-6-5 RGB";
            case BufferedImage.TYPE_USHORT_555_RGB -> "16位5-5-5 RGB";
            case BufferedImage.TYPE_BYTE_GRAY -> "8位灰度图";
            case BufferedImage.TYPE_USHORT_GRAY -> "16位灰度图";
            case BufferedImage.TYPE_BYTE_BINARY -> "1位二进制黑白模式";
            case BufferedImage.TYPE_BYTE_INDEXED -> "索引颜色模式";
            default -> "未知模式";
        };
    }

    private File createTempFile(CmsSiteDO site, String resourcePath) {
        String tempDirectory = ResourceUtils.getResourceTempDirectory(site);
        File tempFile = new File(tempDirectory + resourcePath);
        FileExUtils.mkdirs(tempFile.getParent());
        tempFile.deleteOnExit(); // 万一异常也自动清除
        return tempFile;
    }

    private byte[] fetchFileBytes(CmsResourceDO resource, File tempFile) {
        try {
            byte[] bytes = fileService.getFileContent(resource.getConfigId(), resource.getPath());
            Files.write(tempFile.toPath(), bytes);
            return bytes;
        } catch (Exception e) {
            log.error("获取或写入文件失败: {}", resource.getPath(), e);
            return null;
        }
    }

    private void uploadWatermarkedImage(CmsResourceDO resource, File tempFile) throws Exception {
        String name = ImageUtils.getWatermarkFileName(resource.getPath());
        Path path = tempFile.toPath();
        byte[] bytes = Files.readAllBytes(path);

        FileUploadRespVO respVO = fileService.upload(resource.getConfigId(), bytes, name, "image", "cms");

        resource.setFileSize(tempFile.length());

        String md5 = HyMd5_.getMd5(bytes);
        FileMgrDO waterFile = new FileMgrDO()
                .setId(resource.getFileId())
                .setMMd5(md5)
                .setMSize((int) tempFile.length())
                .setMPath(respVO.getPath())
                .setMUrl(respVO.getUrl());
        fileService.updateFileInfo(waterFile);
    }

    private void deleteTempFile(Path path) {
        try {
            Files.deleteIfExists(path);
            log.debug("临时文件删除: {}", path);
        } catch (IOException e) {
            log.error("删除临时文件失败: {}", path, e);
        }
    }

    private boolean applyWatermark(CmsSiteDO site, BufferedImage image, File output, Long configId) {
        if (!ImageWatermarkProperty.getValue(site.getConfigProps())) return false;

        var args = ImageWatermarkArgsProperty.getValue(site.getConfigProps());
        if (StringUtils.isEmpty(args.getImage())) return false;

        String imagePath = ResourceUtils.resolveStoragePath(args.getImage(), configId);
        File watermarkImageFile = new File(imagePath);
        if (!watermarkImageFile.exists()) return false;

        try {
            BufferedImage watermarkImage = ImageIO.read(watermarkImageFile);
            String ext = FilenameUtils.getExtension(output.getName());

            // 目标图片（原图）的宽高
            int targetWidth = image.getWidth();
            int targetHeight = image.getHeight();

            // 水印图片的宽高（固定为8192x8192）
            int watermarkWidth = watermarkImage.getWidth();
            int watermarkHeight = watermarkImage.getHeight();

            // 计算从水印图中截取的起始坐标（根据位置自适应）
            int[] cropPos = calculateCropPosition(
                    targetWidth, targetHeight,
                    watermarkWidth, watermarkHeight,
                    args.getPosition()
            );
            int x = cropPos[0];
            int y = cropPos[1];

            // 截取与目标图等大的水印区域（若水印图小于目标图则全取，此处水印更大）
            BufferedImage croppedWatermark = watermarkImage.getSubimage(
                    x, y,
                    Math.min(targetWidth, watermarkWidth),
                    Math.min(targetHeight, watermarkHeight)
            );

            // 添加水印（比例设为1.0，不缩放；通过截取已保证尺寸匹配）
            ImageHelper.of(image).format(ext).watermark(
                    croppedWatermark,
                    args.getRatio() * 0.01f,
                    args.getOpacity(),
                    WatermarkPosition.str2Position(args.getPosition())
            ).toFile(output);

            log.debug("水印添加成功: {}", output.getAbsolutePath());
            return true;
        } catch (IOException e) {
            log.error("添加水印失败", e);
            return false;
        }
    }

    /**
     * 根据目标位置计算水印图的截取起始坐标
     */
    private int[] calculateCropPosition(int targetW, int targetH, int watermarkW, int watermarkH, String position) {
        int x = 0;
        int y = 0;
        WatermarkPosition pos = WatermarkPosition.str2Position(position);

        // 根据不同位置计算截取起点，确保截取区域与目标位置对应
        switch (pos) {
            case TOP_LEFT:
                break;
            case TOP_RIGHT:
                x = watermarkW - targetW;  // 右对齐
                break;
            case BOTTOM_LEFT:
                y = watermarkH - targetH;  // 下对齐
                break;
            case BOTTOM_RIGHT:
                x = watermarkW - targetW;
                y = watermarkH - targetH;
                break;
            case CENTER:
            default:
                // 中央对齐（水印图中心与目标图中心对齐）
                x = (watermarkW - targetW) / 2;
                y = (watermarkH - targetH) / 2;
                break;
        }

        // 确保坐标非负（防止目标图大于水印图的极端情况，此处水印更大，可省略）
        x = Math.max(x, 0);
        y = Math.max(y, 0);
        return new int[]{x, y};
    }

    private String generateThumbnail(CmsSiteDO site, CmsResourceDO resource, File tempFile, String resourcePath) {
        int w = ThumbnailWidthProperty.getValue(site.getConfigProps());
        int h = ThumbnailHeightProperty.getValue(site.getConfigProps());
        String thumbnailPath = null;
        if (w <= 0 || h <= 0) return null;

        try {
            String ext = FilenameUtils.getExtension(resource.getName());
            String fileName = FilenameUtils.getName(resourcePath);
            String thumbnailName = ImageUtils.getThumbnailFileName(fileName, w, h);
            thumbnailPath = resourcePath.replace(fileName, thumbnailName);
            File output = new File(ResourceUtils.getResourceTempDirectory(site) + thumbnailPath);

            ImageHelper.of(tempFile).format(ext).resize(w, h).toFile(output);
            byte[] bytes = Files.readAllBytes(output.toPath());
            fileService.upload(resource.getConfigId(), bytes, thumbnailName, "image", "cms");

            deleteTempFile(output.toPath());
            log.debug("缩略图生成成功: {}", output.getAbsolutePath());
        } catch (Exception e) {
            log.error("缩略图生成失败: {}", e.getMessage());
        }
        return thumbnailPath;
    }


    private void updateResource(CmsResourceDO resource) {
        try {
            resourceMapper.updateById(resource);
        } catch (Exception e) {
            log.error("更新资源数据库信息失败: {}", resource.getId(), e);
        }
    }



}

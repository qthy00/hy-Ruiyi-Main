package cn.iocoder.yudao.module.cms.service.resource.impl;

import cn.hutool.core.io.file.FileNameUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.image.ImageHelper;
import cn.iocoder.yudao.framework.common.util.image.ImageUtils;
import cn.iocoder.yudao.framework.common.util.image.enums.WatermarkPosition;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.property.impl.*;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceType;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.infra.api.file.FileApi;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.FileNameUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/16 15:26
 **/
@Slf4j
@RequiredArgsConstructor
@Component(CmsResourceType.BEAN_NAME_PREFIX + ResourceType_Image.ID)
public class ResourceType_Image implements CmsResourceType{

    @Resource
    private FileApi fileApi;

    public final static String ID = "image";

    public static final  String NAME = "图片";

    public final static String[] SuffixArray = { "jpg", "jpeg", "gif", "png", "ico", "webp", "svg" };

    private final CmsSiteService siteService;

    //private final Map<String, IFileStorageType> fileStorageTypeMap;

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
    public byte[] process(CmsResourceDO resource, byte[] bytes) throws IOException {
        CmsSiteDO site = siteService.getSite(resource.getSiteId());
        try (ByteArrayInputStream is = new ByteArrayInputStream(bytes)) {
            // 提取图片宽高属性
            BufferedImage bi = ImageIO.read(is);
            resource.setWidth(bi.getWidth());
            resource.setHeight(bi.getHeight());
            // 添加水印
            if (ImageWatermarkProperty.getValue(site.getConfigProps())) {
                ImageWatermarkArgsProperty.ImageWatermarkArgs args = ImageWatermarkArgsProperty.getValue(site.getConfigProps());
                if (StrUtil.isNotEmpty(args.getImage())) {
                    // TODO 路径优化
                    //String siteResourceRoot = SiteUtils.getSiteResourceRoot(site);
                    File file = new File("wwwqthy/102/hyserver/cms/" + args.getImage());
                    if (file.exists()) {
                        BufferedImage biWatermarkImage = ImageIO.read(file);
                        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
                            String ext = FilenameUtils.getExtension(resource.getName());
                            ImageHelper.of(bi).format(ext).watermark(
                                    biWatermarkImage,
                                    args.getRatio() * 0.01f,
                                    args.getOpacity(),
                                    WatermarkPosition.str2Position(args.getPosition())
                            ).to(os);
                            bytes = os.toByteArray();
                        }
                    }
                }
            }
        } catch (IOException e) {
            log.error("Read image failed: {}", resource.getPath(), e);
            resource.setWidth(0);
            resource.setHeight(0);
        }
        resource.setFileSize((long) bytes.length);
        return bytes;
    }

    @Override
    public void afterProcess(CmsResourceDO resource) {
        CmsSiteDO site = siteService.getSite(resource.getSiteId());
        int w = ThumbnailWidthProperty.getValue(site.getConfigProps());
        int h = ThumbnailHeightProperty.getValue(site.getConfigProps());
        if (w > 0 && h > 0) {
            // 读取存储配置
            String fileStorageType = FileStorageTypeProperty.getValue(site.getConfigProps());
            // 生成默认缩略图
            String ext = FilenameUtils.getExtension(resource.getName());
            String thumbnailPath = ImageUtils.getThumbnailFileName(resource.getPath(), w, h);

            byte[] read = null;
            try {
                read = fileApi.getFileContent(resource.getConfigId(), resource.getPath());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
                ImageHelper.of(read).format(ext).resize(w, h).to(bos);
                fileApi.upload(resource.getConfigId(), bos.toByteArray(), thumbnailPath, "image", "cms");
            } catch (Exception e) {
                log.warn("Generate default thumbnail image failed: " + resource.getPath(), e);
                // 生成缩略图失败直接使用源图作为缩略图
                try {
                    fileApi.upload(resource.getConfigId(), read, thumbnailPath, "image", "cms");
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }
        }
    }
}

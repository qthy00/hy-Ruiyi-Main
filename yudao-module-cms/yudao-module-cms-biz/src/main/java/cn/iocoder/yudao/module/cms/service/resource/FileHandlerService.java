package cn.iocoder.yudao.module.cms.service.resource;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.config.CmsConfig;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.dto.resource.FileAttribute;
import cn.iocoder.yudao.module.cms.dal.redis.FileMonitoredDAO;
import cn.iocoder.yudao.module.cms.dal.redis.NotResourceCache;
import cn.iocoder.yudao.module.cms.service.property.impl.FileStorageTypeProperty;
import cn.iocoder.yudao.module.cms.utils.EncodingDetects;
import cn.iocoder.yudao.module.cms.utils.ResourceUtils;
import cn.iocoder.yudao.module.infra.dal.dataobject.file.FileConfigDO;
import cn.iocoder.yudao.module.infra.framework.file.core.client.local.LocalFileClientConfig;
import cn.iocoder.yudao.module.infra.framework.file.core.enums.FileStorageEnum;
import cn.iocoder.yudao.module.infra.service.file.FileConfigService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.tools.imageio.ImageIOUtil;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Component;

import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * @author Lilia
 * @Description
 * @date 2025/11/25 13:28
 **/
@Component
@Slf4j
@DependsOn(CmsConfig.BEAN_NAME)
public class FileHandlerService implements InitializingBean {

    @Value("${qthy.env:local}")
    private String env;

    @Value("${qthy.cms.cad.thread:5}")
    private Integer cadThread;

    @Value("${qthy.cms.cad.preview-type:svg}")
    private String cadPreviewType;

    @Value("${qthy.cms.tif.preview-type:tif}")
    private String tifPreviewType;

    @Value("${qthy.cms.resource-preview-host}")
    private String previewHost;

    @Value("${qthy.cms.resource-covers}")
    private String coverDir;

    @Value("${pdf2jpg.dpi:105}")
    private Integer pdf2JpgDpi;

    private static final String PDF2JPG_IMAGE_FORMAT = ".jpg";

    @Resource
    private FileMonitoredDAO cacheService;

    @Resource
    private FileConfigService fileConfigService;
    /**
     * cad定义线程池
     */
    private ExecutorService pool = null;

    @Override
    public void afterPropertiesSet() {
        pool = Executors.newFixedThreadPool(cadThread);
    }




    public FileAttribute getFileAttribute(CmsResourceDO resource, CmsSiteDO site, HttpServletRequest req) {
        String name = resource.getName();
        String suffix = resource.getSuffix();
        String path = resource.getPath();

        IResourceType type = ResourceUtils.getResourceTypeBySuffix(suffix);

        FileAttribute attribute = new FileAttribute()
                .setName(name)
                .setPath(path)
                .setSuffix(suffix)
                .setType(type);

        Long configId = FileStorageTypeProperty.getValue(site.getConfigProps());
        if(IdUtils.validate(configId)){
            FileConfigDO fileConfig = fileConfigService.getFileConfig(configId);
            if(FileStorageEnum.LOCAL.getStorage().equals(fileConfig.getStorage())){
                LocalFileClientConfig config = (LocalFileClientConfig) fileConfig.getConfig();
                String localPath;
                if ("local".equals(this.env)) {
                    String basePath = "D:\\wwwqthy\\102\\hyserver\\";
                    localPath = path.replace(config.getDomain(), basePath);
                } else {
                    localPath = path.replace(config.getDomain(), config.getBasePath());
                }
                attribute.setLocalPath(localPath);
            }
        }

        boolean isHtmlView = suffix.equalsIgnoreCase("xls") ||
                suffix.equalsIgnoreCase("xlsx") ||
                suffix.equalsIgnoreCase("csv") ||
                suffix.equalsIgnoreCase("xlsm") ||
                suffix.equalsIgnoreCase("xlt") ||
                suffix.equalsIgnoreCase("xltm") ||
                suffix.equalsIgnoreCase("et") ||
                suffix.equalsIgnoreCase("ett") ||
                suffix.equalsIgnoreCase("xlam");
        attribute.setHtmlView(isHtmlView);

        String cacheFilePrefixName = null;
        try {
            //统一文件名处理 下面根据类型 各自添加后缀
            cacheFilePrefixName = resource.getId().toString() + suffix + ".";
        } catch (Exception e) {
            log.error("获取文件名后缀错误：", e);
        }

        boolean isCompressFile = false;

        if (req != null) {
            String officePreviewType = req.getParameter("officePreviewType");
            String forceUpdatedCache = req.getParameter("forceUpdatedCache");
            String usePasswordCache = req.getParameter("usePasswordCache");
            String compressFileKey = req.getParameter("compressFileKey");
            String tifPreviewType = req.getParameter("tifPreviewType");
            String filePassword = req.getParameter("filePassword");
            String proxyAuthorization = req.getHeader("hy-proxy-authorization");
            attribute.setHyProxyAuthorization(proxyAuthorization);

            if(StrUtils.isNotEmpty(officePreviewType)){
                attribute.setOfficePreviewType(officePreviewType);
            }

            if(StrUtils.isNotEmpty(tifPreviewType)){
                attribute.setTifPreviewType(tifPreviewType);
            }

            if(StrUtils.isNotEmpty(filePassword)){
                attribute.setFilePassword(filePassword);
            }

            if ("true".equalsIgnoreCase(forceUpdatedCache)) {
                attribute.setForceUpdatedCache(true);
            }

            if ("true".equalsIgnoreCase(usePasswordCache)) {
                attribute.setUsePasswordCache(true);
            }

            isCompressFile = StrUtils.isNotEmpty(compressFileKey);
            attribute.setCompressFile(isCompressFile);
            if (isCompressFile) {
                attribute.setSkipDownLoad(true);
                attribute.setCompressFileKey(compressFileKey);
            }

        }
        String cacheFileName = this.getCacheFileName(type, resource.getId().toString(), cacheFilePrefixName, isHtmlView, isCompressFile);
        attribute.setCacheName(cacheFileName);
        attribute.setPreviewPath(CmsConfig.getResourcePreview() + cacheFileName);
        attribute.setCacheListName(cacheFilePrefixName + "ListName"); //文件列表缓存文件名

        return attribute;
    }



    /**
     * 获取缓存的文件名
     *
     * @return 文件名
     */
    public String getCacheFileName(IResourceType type,
                                   String originFileName,
                                   String cacheFilePrefixName,
                                   boolean isHtmlView,
                                   boolean isCompressFile) {
        String cacheFileName;
        switch (type.getId()) {
            //生成文件添加类型后缀 防止同名文件
//            case "wps" ->  cacheFileName = cacheFilePrefixName + (isHtmlView ? "html" : "pdf");
            case "wps" ->  cacheFileName = cacheFilePrefixName + "pdf";
            case "mediaConvert" ->  cacheFileName = cacheFilePrefixName + "mp4";
            case "cad" -> cacheFileName = cacheFilePrefixName + cadPreviewType;
            case "tiff" -> cacheFileName = cacheFilePrefixName + tifPreviewType;
            default -> cacheFileName = originFileName;
        }
        //判断是否使用特定压缩包符号
        if (isCompressFile) {
            cacheFileName = "_decompression" + cacheFileName;
        }
        return cacheFileName;
    }


    public void doActionConvertedFile(String outFilePath) {
        String charset = EncodingDetects.getJavaEncode(outFilePath);
        StringBuilder sb = new StringBuilder();
        try (InputStream inputStream = new FileInputStream(outFilePath);
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, charset))) {
            String line;
            while (null != (line = reader.readLine())) {
                if (line.contains("charset=gb2312")) {
                    line = line.replace("charset=gb2312", "charset=utf-8");
                }
                sb.append(line);
            }
            // 添加sheet控制头
            sb.append("<script src=\"js/jquery-3.6.1.min.js\" type=\"text/javascript\"></script>");
            sb.append("<script src=\"excel/excel.header.js\" type=\"text/javascript\"></script>");
            sb.append("<link rel=\"stylesheet\" href=\"excel/excel.css\">");
        } catch (IOException e) {
            log.error("Failed to read file: {}", outFilePath, e);
        }
        // 重新写入文件
        try (FileOutputStream fos = new FileOutputStream(outFilePath);
             BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(fos, StandardCharsets.UTF_8))) {
            writer.write(sb.toString());
        } catch (IOException e) {
            log.error("Failed to write file: {}", outFilePath, e);
        }
    }

    /**
     * @return 已转换过的文件集合(缓存)
     */
    public Map<String, String> listConvertedFiles() {
        return cacheService.getPDFCache();
    }

    /**
     * 添加转换后PDF缓存
     *
     * @param fileName pdf文件名
     * @param value    缓存相对路径
     */
    public void addConvertedFile(String fileName, String value) {
        cacheService.putPDFCache(fileName, value);
    }

    /**
     * @param key pdf本地路径
     * @return 已将pdf转换成图片的图片本地相对路径
     */
    public Integer getPdf2jpgCache(String key) {
        return cacheService.getPdfImageCache(key);
    }


    /**
     * 获取本地 pdf 转 image 后的 web 访问地址
     *
     * @param pdfFilePath pdf文件名
     * @param index       图片索引
     * @return 图片访问地址
     */
    private String getPdf2jpgUrl(String pdfFilePath, int index) {
        String unifiedPath = pdfFilePath.replace("\\", "/");
        pdfFilePath = unifiedPath.replace(CmsConfig.getResourcePreview(), "");
        String pdfFolder = pdfFilePath.substring(0, pdfFilePath.length() - 4);
        String urlPrefix;
        urlPrefix = previewHost + URLEncoder.encode(pdfFolder, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        return urlPrefix + "/" + index + PDF2JPG_IMAGE_FORMAT;
    }

    /**
     * 获取缓存中的 pdf 转换成 jpg 图片集
     *
     * @param pdfFilePath pdf文件路径
     * @return 图片访问集合
     */
    private Map<Integer, String> loadPdf2jpgCache(String pdfFilePath) {
        Map<Integer, String> imageUrls = new HashMap<>();
        Integer imageCount = this.getPdf2jpgCache(pdfFilePath);
        if (Objects.isNull(imageCount)) {
            return imageUrls;
        }
        IntStream.range(0, imageCount).forEach(i -> {
            String imageUrl = this.getPdf2jpgUrl(pdfFilePath, i);
            imageUrls.put(i, imageUrl);
        });
        return imageUrls;
    }


    /**
     * 将 PDF 文件的指定页码转换为图片。
     *
     * @param pdfFilePath      PDF 文件的完整路径
     * @param fileAttribute    文件属性（包含密码、缓存策略等）
     * @param pageSpec        页码规格（如"1"、"1,3-5"、"all"）
     * @return 转换后的图片 URL
     * @throws Exception 当转换失败时抛出异常
     */
    public Map<String, Object> pdf2jpg(
            String pdfFilePath,
            FileAttribute fileAttribute,
            String pageSpec) throws Exception {
        // 1. 参数校验
        if (StrUtils.isEmpty(pdfFilePath)) {
            throw new IllegalArgumentException("文件路径不能为空");
        }
        if (fileAttribute == null) {
            throw new IllegalArgumentException("文件属性不能为空");
        }
        if (StrUtils.isEmpty(pageSpec)) {
            pageSpec = "all";
        }
        Map<String, Object> result = new HashMap<>();
        boolean forceUpdatedCache = fileAttribute.getForceUpdatedCache();
        String filePassword = fileAttribute.getFilePassword();
        File pdfFile = new File(pdfFilePath);
        // 2. 检查文件存在性
        if (!pdfFile.exists()) {
            throw exception(FILE_NOT_EXIST);
        }
        // 3. 处理输出目录
        Path pdfPath = Paths.get(pdfFilePath);
        Path outputDir = pdfPath.getParent().resolve(pdfPath.getFileName().toString().replaceFirst("\\.[^.]+$", ""));
        try {
            Files.createDirectories(outputDir); // 目录不存在则创建，存在则无操作
        } catch (IOException e) {
            throw exception(FILE_CREATE_DIRECTORY_ERROR, outputDir);
        }
        // 4. 解析页码
        int totalPages;
        List<Integer> pageNumbers;
        try (PDDocument doc = Loader.loadPDF(pdfFile, filePassword)) {
            doc.setResourceCache(new NotResourceCache());
            totalPages = doc.getNumberOfPages();
            pageNumbers = parsePageSpec(pageSpec, totalPages);
            result.put("totalPages", totalPages);
            // 5. 缓存检查
            if (!forceUpdatedCache) {
                Map<Integer, String> cacheMap = loadPdf2jpgCache(pdfFilePath);
                List<String> cachedImages = pageNumbers.stream()
                        .map(cacheMap::get)
                        .filter(Objects::nonNull)
                        .toList();
                // 若所有页码都有缓存，直接返回
                if (cachedImages.size() == pageNumbers.size()) {
                    result.put("images", cachedImages);
                    return result;
                }
            }

            // 6. 转换PDF为图片
            PDFRenderer pdfRenderer = new PDFRenderer(doc);
            pdfRenderer.setSubsamplingAllowed(true);
            List<String> images = new ArrayList<>();

            for (int pageNum : pageNumbers) {
                Path imagePath = outputDir.resolve(pageNum + PDF2JPG_IMAGE_FORMAT);
                BufferedImage image = pdfRenderer.renderImageWithDPI(pageNum - 1 , pdf2JpgDpi, ImageType.RGB);
                try {
                    ImageIOUtil.writeImage(image, imagePath.toString(), pdf2JpgDpi);
                } finally {
                    image.flush(); // 释放图片资源
                }
                String imageUrl = this.getPdf2jpgUrl(pdfFilePath, pageNum);
                images.add(imageUrl);
            }

            if (CollUtil.isEmpty(images)) {
                throw exception(FILE_TRANSFORM_IMAGE_ERROR);
            }
            result.put("images", images);
        } catch (IOException e) {
            throw exception(FILE_TRANSFORM_IMAGE_ERROR);
        }

        return result;
    }

    /**
     * 解析页码规格（支持"all"、单页、范围）
     */
    private List<Integer> parsePageSpec(String pageSpec, int totalPages) {
        List<Integer> pageNumbers = new ArrayList<>();
        if ("all".equalsIgnoreCase(pageSpec)) {
            for (int i = 1; i <= totalPages; i++) {
                pageNumbers.add(i);
            }
            return pageNumbers;
        }

        // 匹配页码格式：数字或数字范围（如1-5）
        Pattern pattern = Pattern.compile("(\\d+)(?:-(\\d+))?");
        Matcher matcher = pattern.matcher(pageSpec.replaceAll("\\s+", ""));

        while (matcher.find()) {
            int start = Integer.parseInt(matcher.group(1));
            int end = matcher.group(2) != null ? Integer.parseInt(matcher.group(2)) : start;
            start = Math.max(1, start);
            end = Math.min(totalPages, end);
            for (int i = start; i <= end; i++) {
                pageNumbers.add(i);
            }
        }

        if (pageNumbers.isEmpty()) {
            throw exception(FILE_INVALID_PAGE_SPEC_PARAM, pageSpec);
        }
        return pageNumbers;
    }

    /**
     * 便捷方法：获取 PDF 的首页作为封面图。
     *
     * @param pdfFilePath PDF 文件的路径
     * @return 首页图片的 URL
     */
    public Map<String, Object> pdf2CoverJpg(String pdfFilePath) {
        Map<String, Object> info = new HashMap<>();
        File pdfFile = new File(pdfFilePath);
        if (!pdfFile.exists()) {
            log.error("PDF 文件不存在: {}", pdfFilePath);
            return null;
        }
        File path = new File(coverDir);
        if (!path.exists() && !path.mkdirs()) {
            log.error("创建转换文件【{}】目录失败，请检查目录权限！", coverDir);
        }
        try (PDDocument document = Loader.loadPDF(pdfFile)) {
            document.setResourceCache(new NotResourceCache());
            PDFRenderer renderer = new PDFRenderer(document);
            // 渲染第一页
            String imageFilePath = coverDir + IdUtils.getSnowflakeId() + PDF2JPG_IMAGE_FORMAT;
            BufferedImage image = renderer.renderImageWithDPI(0, pdf2JpgDpi, ImageType.RGB);
            ImageIOUtil.writeImage(image, imageFilePath, pdf2JpgDpi);
            image.flush(); // 释放内存

            info.put("cover", imageFilePath.replace(coverDir, previewHost.replace("preview", "prefiles")));
            info.put("pageCount", document.getNumberOfPages());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return info;

    }


}

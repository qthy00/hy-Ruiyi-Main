package cn.iocoder.yudao.module.cms.service.resource.impl;

import cn.iocoder.yudao.framework.common.util.http.HttpUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.dto.resource.FileAttribute;
import cn.iocoder.yudao.module.cms.dal.dto.resource.Properties_Wps;
import cn.iocoder.yudao.module.cms.dal.mysql.resource.CmsResourceMapper;
import cn.iocoder.yudao.module.cms.service.resource.FileHandlerService;
import cn.iocoder.yudao.module.cms.service.resource.IResourceType;
import cn.iocoder.yudao.module.cms.service.resource.OfficeToPdfService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.OfficeUtils;
import cn.iocoder.yudao.module.cms.utils.ResourceUtils;
import cn.iocoder.yudao.module.infra.service.file.FileService;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.poi.EncryptedDocumentException;
import org.jodconverter.core.office.OfficeException;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/16 15:01
 **/
@Slf4j
@RequiredArgsConstructor
@Component(IResourceType.BEAN_NAME_PREFIX + ResourceType_Wps.ID)
public class ResourceType_Wps implements IResourceType {

    public final static String ID = "wps";

    public static final String NAME = "办公文档";

    private static final String OFFICE_PASSWORD_MSG = "password";
    private final static String[] SuffixArray = {"docx", "doc",
            "xlsx", "xls", "csv",
            "pptx", "ppt",
            "pdf",
            "wps", "md", "txt", "rtf",
            "docm", "xlsm", "vsd", "rtf", "odt", "wmf", "emf", "dps",
            "et", "ods", "ots", "tsv", "odp", "otp", "sxi", "ott",
            "vsdx", "fodt", "fods", "xltx", "tga", "psd", "dotm",
            "ett", "xlt", "xltm", "wpt", "dot", "xlam", "dotx", "xla", "pages", "eps"};

    private final CmsSiteService siteService;

    private final CmsResourceMapper resourceMapper;

    private final AsyncTaskManager asyncTaskManager;

    private final FileService fileService;

    private final OfficeToPdfService officeToPdfService;

    private final FileHandlerService fileHandlerService;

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
    public void asyncProcess(CmsResourceDO resource) {
        asyncTaskManager.execute(() -> processResource(resource));
    }

    @Override
    public CmsResourceDO syncProcess(CmsResourceDO resource) {
        return processResource(resource); // 无异步包装，直接同步执行
    }

    private CmsResourceDO processResource(CmsResourceDO resource) {
        Long siteId = resource.getSiteId();
        CmsSiteDO site = siteService.getSite(siteId);
        String resourcePath = ResourceUtils.resolveStoragePath(resource.getPath(), resource.getConfigId());

        FileAttribute fileAttribute = fileHandlerService.getFileAttribute(resource, site, null);

        File tempFile = ResourceUtils.createTempFile(site, resourcePath);
        fetchFileBytes(resource, tempFile);

        String cacheFileName = fileAttribute.getCacheName();

        Properties_Wps properties = new Properties_Wps();
        properties.setMd5(resource.getIdentifier());
        try {
            Map<String, Object> fileInfo = OfficeUtils.extractDocumentInfo(tempFile);
            properties.setWordCount((Integer) fileInfo.getOrDefault("wordCount", 0));
            properties.setPageCount((Integer) fileInfo.getOrDefault("pageCount", 0));
            String orientation = String.valueOf(fileInfo.getOrDefault("orientation", "portrait"));
            properties.setLayout("portrait".equals(orientation) ? 0 : 1);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        String pdfPath = fileAttribute.getPreviewPath();
        // 没有缓存则生成pdf
        if (!fileHandlerService.listConvertedFiles().containsKey(cacheFileName)) {
            try {
                convertOfficeToPdf(fileAttribute, tempFile, pdfPath);
            } catch (OfficeException e) {
                throw new RuntimeException(e);
            }
        }

        // pdf 转图片
        try {
            Map<String, Object> coverImg = fileHandlerService.pdf2CoverJpg(pdfPath);
            if(coverImg != null){
                properties.setCover(String.valueOf(coverImg.get("cover")));
                if (properties.getPageCount() == 0) {
                    properties.setPageCount((Integer) coverImg.getOrDefault("pageCount", 0));
                }
            }
        } catch (Exception e) {
            log.error("获取封面失败:{}", e.getMessage());
        }
        resource.setProperties(properties);
        resourceMapper.updateById(resource);
        return resource;
    }

    private void fetchFileBytes(CmsResourceDO resource, File tempFile) {
        try {
            byte[] bytes = fileService.getFileContent(resource.getConfigId(), resource.getPath());
            Files.write(tempFile.toPath(), bytes);
        } catch (Exception e) {
            log.error("获取或写入文件失败: {}", resource.getPath(), e);
        }
    }


    @Override
    public Map<String, Object> filePreviewHandle(FileAttribute attribute, String page) {
        // 参数校验
        validateAttribute(attribute);

        File pdfFile = preparePdfFile(attribute);
        validateFilePermission(attribute, pdfFile);

        try {
            return fileHandlerService.pdf2jpg(pdfFile.getPath(), attribute, page);
        } catch (Exception e) {
            handlePdf2JpgException(e);
        }
        return Map.of();
    }

    /**
     * 校验FileAttribute参数合法性
     */
    private void validateAttribute(FileAttribute attribute) {
        if (attribute == null) {
            throw new IllegalArgumentException("文件属性不能为空");
        }
        if (StrUtils.isEmpty(attribute.getPreviewPath())) {
            throw new IllegalArgumentException("预览文件路径不能为空");
        }
        if (StrUtils.isEmpty(attribute.getPath()) && StrUtils.isEmpty(attribute.getLocalPath())) {
            throw new IllegalArgumentException("文件路径（本地/远程）不能为空");
        }
    }

    /**
     * 确保PDF文件存在（下载/转换）
     */
    private File preparePdfFile(FileAttribute attribute) {
        String previewPath = attribute.getPreviewPath();
        File pdfFile = new File(previewPath);

        if (pdfFile.exists()) {
            log.info("预览文件已存在：{}", previewPath);
            return pdfFile;
        }
        log.info("预览文件不存在，开始预处理：{}", previewPath);
        try {
            if (StrUtils.isNotEmpty(attribute.getLocalPath())) {
                // 本地文件转换为PDF
                officeToPdfService.openOfficeToPDF(new File(attribute.getLocalPath()), previewPath, attribute.getFilePassword());
            } else {
                File tempFile = File.createTempFile("previewPdf_", ".pdf");
                // 下载远程文件并转换
                downloadRemoteFile(attribute, tempFile);
                convertOfficeToPdf(attribute, tempFile, previewPath);
                // 删除临时水印文件
                boolean delete = tempFile.delete();
            }
        } catch (OfficeException e) {
            throw exception(FILE_CONVERT_ERROR, e.getMessage());
        } catch (Exception e) {
            throw exception(FILE_PREPARE_ERROR, e.getMessage());
        }

        return pdfFile;
    }

    /**
     * 下载远程文件
     */
    private void downloadRemoteFile(FileAttribute attribute, File pdfFile) throws Exception {
        byte[] bytes = HttpUtils.syncDownload(attribute.getPath());
        Files.write(pdfFile.toPath(), bytes);
        log.info("远程文件下载完成：{}", pdfFile.getPath());
    }

    /**
     * 转换Office文件为PDF
     */
    private void convertOfficeToPdf(FileAttribute attribute,File tempFile, String pdfFilePath) throws OfficeException {
        boolean isEncrypted = OfficeUtils.isPwdProtected(tempFile.getPath());
        String password = attribute.getFilePassword();

        if (isEncrypted && StrUtils.isEmpty(password)) {
            throw exception(FILE_NEED_PASSWORD);
        }

        officeToPdfService.openOfficeToPDF(tempFile, pdfFilePath, password);

//        if (attribute.isHtmlView()) {
//            fileHandlerService.doActionConvertedFile(pdfFilePath);
//        }
        if (!isEncrypted) {
            // 缓存路径
            fileHandlerService.addConvertedFile(attribute.getCacheName(), pdfFilePath);
        }
    }

    /**
     * 校验文件权限（密码）
     */
    private void validateFilePermission(FileAttribute attribute, File pdfFile) {
        boolean isEncrypted = OfficeUtils.isPwdProtected(pdfFile.getPath());
        if (isEncrypted && !OfficeUtils.isCompatible(pdfFile.getPath(), attribute.getFilePassword())) {
            throw exception(FILE_PASSWORD_ERROR);
        }
    }

    /**
     * 处理PDF转图片异常
     */
    private void handlePdf2JpgException(Exception e) {
        Throwable[] throwable = ExceptionUtils.getThrowables(e);
        for (Throwable t : throwable) {
            if (t instanceof IOException || t instanceof EncryptedDocumentException) {
                String msg = t.getMessage() == null ? "" : t.getMessage().toLowerCase();
                if (msg.contains(OFFICE_PASSWORD_MSG)) {
                    throw exception(FILE_NEED_PASSWORD);
                }
            }
        }
        throw exception(FILE_CONVERT_ERROR, e.getMessage());
    }
}

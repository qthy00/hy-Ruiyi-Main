package cn.iocoder.yudao.module.cms.service.resource;

import cn.hutool.extra.spring.SpringUtil;
import cn.iocoder.yudao.module.cms.utils.OfficeUtils;
import com.sun.star.document.UpdateDocMode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jodconverter.core.office.OfficeException;
import org.jodconverter.local.LocalConverter;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/11/25 00:00
 **/
@Slf4j
@Component
public class OfficeToPdfService {

    public static final String OFFICE_PAGE_RANGE_KEY = "office.page-range";
    public static final String OFFICE_WATERMARK_KEY = "office.watermark.text";
    public static final String OFFICE_WATERMARK_FONT_KEY = "office.watermark.font";
    public static final String OFFICE_WATERMARK_FONTSIZE_KEY = "office.watermark.fontsize";
    public static final String OFFICE_QUALITY_KEY = "office.quality";
    public static final String OFFICE_MAX_IMAGE_RESOLUTION_KEY = "office.max-image-resolution";
    public static final String OFFICE_EXPORT_BOOKMARKS_KEY = "office.export-bookmarks";
    public static final String OFFICE_EXPORT_NOTES_KEY = "office.export-notes";
    public static final String OFFICE_DOCUMENT_OPEN_PASSWORDS_KEY = "office.document-open-passwords";


    private static final String officePageRange = SpringUtil.getProperty(OFFICE_PAGE_RANGE_KEY);
    private static final String officeWatermarkText = SpringUtil.getProperty(OFFICE_WATERMARK_KEY);
    private static final String officeWatermarkFont = SpringUtil.getProperty(OFFICE_WATERMARK_FONT_KEY);
    private static final Double officeWatermarkFontSize = Double.parseDouble(SpringUtil.getProperty(OFFICE_WATERMARK_FONTSIZE_KEY));
    private static final String officeQuality = SpringUtil.getProperty(OFFICE_QUALITY_KEY);
    private static final String officeMaxImageResolution = SpringUtil.getProperty(OFFICE_MAX_IMAGE_RESOLUTION_KEY);
    private static final Boolean officeExportBookmarks = Boolean.valueOf(SpringUtil.getProperty(OFFICE_EXPORT_BOOKMARKS_KEY));
    private static final Boolean officeExportNotes = Boolean.valueOf(SpringUtil.getProperty(OFFICE_EXPORT_NOTES_KEY));
    private static final Boolean officeDocumentOpenPasswords = Boolean.valueOf(SpringUtil.getProperty(OFFICE_DOCUMENT_OPEN_PASSWORDS_KEY));

    public static String getPostfix(String inputFilePath) {
        return inputFilePath.substring(inputFilePath.lastIndexOf(".") + 1);
    }

    public static String getOutputFilePath(String inputFilePath) {
        return inputFilePath.replaceAll("."+ getPostfix(inputFilePath), ".pdf");
    }

    public void openOfficeToPDF(File inputFile, String outputFilePath_end, String filePassword) throws OfficeException {
        // 保存最终 PDF
        File outputFile = new File(outputFilePath_end);
        // 假如目标路径不存在,则新建该路径
        if (!outputFile.getParentFile().exists() && !outputFile.getParentFile().mkdirs()) {
            log.error("创建目录【{}】失败，请检查目录权限！",outputFilePath_end);
        }
        File tempFile;
        try {
            tempFile = File.createTempFile("watermark_to_", ".pdf");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        LocalConverter.Builder builder;
        Map<String, Object> filterData = new HashMap<>();
        filterData.put("EncryptFile", true);
        if(!"false".equals(officePageRange)){
            filterData.put("PageRange", officePageRange); //限制页面
        }
        filterData.put("Quality", officeQuality); //图片压缩
        filterData.put("MaxImageResolution", officeMaxImageResolution); //DPI
        if(Boolean.TRUE.equals(officeExportBookmarks)){
            filterData.put("ExportBookmarks", true); //导出书签
        }
        if(Boolean.TRUE.equals(officeExportNotes)){
            filterData.put("ExportNotes", true); //批注作为PDF的注释
        }
        if(Boolean.TRUE.equals(officeDocumentOpenPasswords)){
            filterData.put("DocumentOpenPassword", filePassword); //给PDF添加密码
        }
        Map<String, Object> customProperties = new HashMap<>();
        customProperties.put("FilterData", filterData);

        if (StringUtils.isNotBlank(filePassword)) {
            Map<String, Object> loadProperties = new HashMap<>();
            loadProperties.put("Hidden", true);
            loadProperties.put("ReadOnly", true);
            loadProperties.put("UpdateDocMode", UpdateDocMode.NO_UPDATE);
            loadProperties.put("Password", filePassword);
            builder = LocalConverter.builder().loadProperties(loadProperties).storeProperties(customProperties);
        } else {
            builder = LocalConverter.builder().storeProperties(customProperties);
        }
        builder.build().convert(inputFile).to(tempFile).execute();
        if(!"false".equals(officeWatermarkText)){
            try {
                OfficeUtils.addWatermarkToPdf(tempFile, outputFile, officeWatermarkText, officeWatermarkFont, officeWatermarkFontSize, 0.6f);
            } catch (IOException e) {
                log.error("添加水印失败: {}", e.getMessage());
            }
        }
        // 删除临时水印文件
        tempFile.delete();

    }



}

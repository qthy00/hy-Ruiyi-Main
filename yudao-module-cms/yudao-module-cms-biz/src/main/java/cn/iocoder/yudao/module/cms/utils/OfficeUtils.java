package cn.iocoder.yudao.module.cms.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.multipdf.Overlay;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.PDPageTree;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState;
import org.apache.pdfbox.util.Matrix;
import org.apache.poi.EncryptedDocumentException;
import org.apache.poi.extractor.ExtractorFactory;
import org.apache.poi.hslf.usermodel.HSLFShape;
import org.apache.poi.hslf.usermodel.HSLFSlide;
import org.apache.poi.hslf.usermodel.HSLFSlideShow;
import org.apache.poi.hslf.usermodel.HSLFTextShape;
import org.apache.poi.hssf.record.crypto.Biff8EncryptionKey;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.ooxml.POIXMLProperties;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFShape;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xslf.usermodel.XSLFTextShape;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.*;
import org.jodconverter.core.office.OfficeException;
import org.jodconverter.local.LocalConverter;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTBody;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageSz;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STPageOrientation;

import java.awt.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * @author Lilia
 * @Description Office工具类
 * @date 2025/11/26 12:59
 **/
@Slf4j
public class OfficeUtils {

    private static final String POI_INVALID_PASSWORD_MSG = "password";

    /**
     * 判断office（word,excel,ppt）文件是否受密码保护
     *
     * @param path office文件路径
     * @return 是否受密码保护
     */
    public static boolean isPwdProtected(String path) {
        InputStream propStream = null;
        try {
            propStream = Files.newInputStream(Paths.get(path));
            ExtractorFactory.createExtractor(propStream);
        } catch (IOException | EncryptedDocumentException e) {
            if (e.getMessage().toLowerCase().contains(POI_INVALID_PASSWORD_MSG)) {
                return true;
            }
        } catch (Exception e) {
            Throwable[] throwableArray = ExceptionUtils.getThrowables(e);
            for (Throwable throwable : throwableArray) {
                if (throwable instanceof IOException || throwable instanceof EncryptedDocumentException) {
                    if (e.getMessage().toLowerCase().contains(POI_INVALID_PASSWORD_MSG)) {
                        return true;
                    }
                }
            }
        }finally {
            if(propStream!=null) {//如果文件输入流不是null
                try {
                    propStream.close();//关闭文件输入流
                } catch (IOException e) {
                    log.error("Failed to close input stream for file: {}", path, e);
                }
            }
        }
        return false;
    }
    /**
     * 判断office文件是否可打开（兼容）
     *
     * @param path     office文件路径
     * @param password 文件密码
     * @return 是否可打开（兼容）
     */
    public static synchronized boolean isCompatible(String path, String password) {
        InputStream propStream = null;
        try {
            propStream = Files.newInputStream(Paths.get(path));
            Biff8EncryptionKey.setCurrentUserPassword(password);
            ExtractorFactory.createExtractor(propStream);
        } catch (Exception e) {
            return false;
        } finally {
            Biff8EncryptionKey.setCurrentUserPassword(null);
            if (propStream != null) {//如果文件输入流不是null
                try {
                    propStream.close();//关闭文件输入流
                } catch (IOException e) {
                    log.error("Failed to close input stream for file: {}", path, e);
                }
            }
        }
        return true;
    }

    /** Word docx/docm/dotx/dotm */
    public static Map<String, Object> extractWordDocxInfo(File file) throws IOException {
        Map<String, Object> info = new HashMap<>();
        try (FileInputStream fis = new FileInputStream(file);
             XWPFDocument doc = new XWPFDocument(fis)) {

            // 基础属性
            POIXMLProperties props = doc.getProperties();
            POIXMLProperties.ExtendedProperties ext = props.getExtendedProperties();
            POIXMLProperties.CoreProperties core = props.getCoreProperties();



            int wordsCount = ext.getUnderlyingProperties().getWords();
            if(wordsCount == 0){
                for (XWPFParagraph para : doc.getParagraphs()) {
                    wordsCount += para.getText().trim().length();
                }
                for (XWPFTable table : doc.getTables()) {
                    for (XWPFTableRow row : table.getRows()) {
                        for (XWPFTableCell cell : row.getTableCells()) {
                            for (XWPFParagraph para : cell.getParagraphs()) {
                                wordsCount += para.getText().trim().length();
                            }
                        }
                    }
                }
            }
            info.put("title", core.getTitle());
            info.put("creator", core.getCreator());
            info.put("wordCount", wordsCount);
            info.put("pageCount", ext.getUnderlyingProperties().getPages());
            // 布局（默认取第一个 section）
            CTBody body = doc.getDocument().getBody();
            CTSectPr sectPr = body.getSectPr(); // 获取唯一的节(多数文档只有一个)
            if (sectPr != null) {
                CTPageSz pageSz = sectPr.getPgSz();
                STPageOrientation.Enum orient = pageSz.getOrient();
                info.put("orientation", orient != null ? orient.toString() : "portrait");
            }
        }
        return info;
    }
    /** Word doc */
    private static Map<String, Object> extractWordDocInfo(File file) throws Exception {
        Map<String, Object> info = new HashMap<>();
        try (FileInputStream fis = new FileInputStream(file);
             HWPFDocument doc = new HWPFDocument(fis)) {
            WordExtractor extractor = new WordExtractor(doc);
            info.put("wordCount", extractor.getText().length());
        }
        return info;
    }
    /** Excel */
    public static Map<String, Object> extractExcelInfo(File file) throws Exception {
        Map<String, Object> info = new HashMap<>();

        try (FileInputStream fis = new FileInputStream(file);
             XSSFWorkbook wb = new XSSFWorkbook(fis)) {

            info.put("sheetCount", wb.getNumberOfSheets());

            int cellCount = 0;
            int textCellCount = 0;

            for (Sheet sheet : wb) {
                for (Row row : sheet) {
                    for (Cell cell : row) {
                        cellCount++;
                        if (cell.getCellType() == CellType.STRING) textCellCount++;
                    }
                }

                // 页面方向
                PrintSetup ps = sheet.getPrintSetup();
                info.put("orientation", ps.getLandscape() ? "landscape" : "portrait");
            }

            info.put("cellCount", cellCount);
            info.put("wordCount", textCellCount);
        }

        return info;
    }
    /** PPT */
    public static Map<String, Object> extractPptInfo(File file) throws Exception {
        Map<String, Object> info = new HashMap<>();

        try (FileInputStream fis = new FileInputStream(file);
             HSLFSlideShow ppt = new HSLFSlideShow (fis)) {

            List<HSLFSlide> slides = ppt.getSlides();
            info.put("pageCount", slides.size());

            int textCount = 0;
            for (HSLFSlide slide : slides) {
                for (HSLFShape shape : slide.getShapes()) {
                    if (shape instanceof HSLFTextShape) {
                        textCount += ((HSLFTextShape) shape).getText().length();
                    }
                }
            }
            info.put("wordCount", textCount);

            // 页面大小
            Dimension pgSize = ppt.getPageSize();
            info.put("pageWidth", pgSize.getWidth());
            info.put("pageHeight", pgSize.getHeight());
            info.put("orientation", pgSize.getWidth() > pgSize.getHeight() ? "landscape" : "portrait");
        }

        return info;
    }

    /** PPTX */
    private static Map<String, Object> extractPptxInfo(File file) throws Exception {
        Map<String, Object> info = new HashMap<>();
        try (FileInputStream fis = new FileInputStream(file);
             XMLSlideShow ppt = new XMLSlideShow(fis)) {

            List<XSLFSlide> slides = ppt.getSlides();
            info.put("pageCount", slides.size());
            int textCount = 0;
            for (XSLFSlide slide : slides) {
                for (XSLFShape shape : slide.getShapes()) {
                    if (shape instanceof XSLFTextShape) {
                        textCount += ((XSLFTextShape) shape).getText().length();
                    }
                }
            }
            double width = ppt.getPageSize().getWidth();
            double height = ppt.getPageSize().getHeight();
            info.put("wordCount", textCount);
            info.put("pageWidth", width);
            info.put("pageHeight", height);
            info.put("orientation", width > height ? "landscape" : "portrait");
        }
        return info;
    }

    /** PDF */
    private static Map<String, Object> extractPdfInfo(File file) throws Exception {
        Map<String, Object> info = new HashMap<>();
        try (PDDocument doc = Loader.loadPDF(file)) {
            info.put("pageCount", doc.getNumberOfPages());
            String text = new org.apache.pdfbox.text.PDFTextStripper().getText(doc);
            info.put("wordCount", text.length());
        }
        return info;
    }

    /** TXT / MD / CSV / RTF */
    private static Map<String, Object> extractTextInfo(File file) throws Exception {
        Map<String, Object> info = new HashMap<>();
        int length = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                length += line.length();
            }
        }
        info.put("wordCount", length);
        return info;
    }


    /**
     * 自动提取文档信息
     */
    public static Map<String, Object> extractDocumentInfo(File file) throws Exception {
        String name = file.getName().toLowerCase();
        if (name.endsWith(".docx") || name.endsWith(".docm") || name.endsWith(".dotx") || name.endsWith(".dotm")) {
            return extractWordDocxInfo(file);
        } else if (name.endsWith(".doc")) {
            return extractWordDocInfo(file);
        } else if (name.endsWith(".xlsx") || name.endsWith(".xlsm") || name.endsWith(".xltx") || name.endsWith(".xltm") || name.endsWith(".xls") || name.endsWith(".xlt")) {
            return extractExcelInfo(file);
        } else if (name.endsWith(".pptx")) {
            return extractPptxInfo(file);
        } else if (name.endsWith(".ppt")) {
            return extractPptInfo(file);
        } else if (name.endsWith(".pdf")) {
            return extractPdfInfo(file);
        } else if (name.endsWith(".txt") || name.endsWith(".md") || name.endsWith(".csv") || name.endsWith(".rtf")) {
            return extractTextInfo(file);
        } else {
            // 对于 POI 不支持的格式，先用 JODConverter 转 PDF 再处理
            File tmpPdf = new File(file.getParent(), UUID.randomUUID() + ".pdf");
            try {
                LocalConverter.builder().build().convert(file).to(tmpPdf).execute();
                Map<String, Object> info = extractPdfInfo(tmpPdf);
                tmpPdf.delete();
                return info;
            } catch (OfficeException e) {
                log.error("不支持的文件格式且转换失败: {}", file.getName(), e);
            }
        }
        return Map.of();
    }


    public static void insertWatermarkImgByPdfBox(File pdfFile, String imgPath, Integer width, Integer height){
        log.info("开始添加水印");

        // 下载并处理水印图像
        File watermarkImage = new File(imgPath);

        try (PDDocument document = Loader.loadPDF(pdfFile)) {
            // 创建 PDFBox 图像对象
            PDImageXObject pdImage = PDImageXObject.createFromFile(watermarkImage.getAbsolutePath(), document);

            // 在每一页添加水印
            for (PDPage page : document.getPages()) {
                try (PDPageContentStream contentStream = new PDPageContentStream(document, page, PDPageContentStream.AppendMode.PREPEND, true, true)) {
                    // 保存当前图形状态
                    contentStream.saveGraphicsState();

                    // 计算水印的位置
                    float x = (page.getMediaBox().getWidth() - width) / 2; // 水平居中
                    float y = (page.getMediaBox().getHeight() - height) / 2; // 垂直居中

                    // 添加水印图像
                    contentStream.drawImage(pdImage, x, y, width, height);

                    // 恢复图形状态
                    contentStream.restoreGraphicsState();
                }
            }
            document.save(pdfFile);
            log.info("水印添加完毕");
        } catch (Exception e) {
            log.error("添加水印失败：{}", e.getMessage());
        } finally {
            if (watermarkImage.exists()) {
                boolean deleted = watermarkImage.delete();
                if (!deleted) {
                    log.warn("未能删除水印文件: {}", watermarkImage.getAbsolutePath());
                }
            }
        }
    }

    /**
     * 用PDFBox为PDF添加文本水印
     * @param pdfFile PDF文件
     * @param watermarkText 水印文本
     * @param rotation 旋转角度
     * @param opacity 透明度（0-1）
     */
    public static void addWatermarkToPdf(File pdfFile, File outputFile, String watermarkText, String fontPath, double rotation, float opacity) throws IOException {
        try (PDDocument document = Loader.loadPDF(pdfFile)) {

            Map<Integer, String> overlayMap = new HashMap<>();
            PDPageTree pages = document.getPages();
            File wmFile = createWatermarkTemplate(pages.get(0).getMediaBox(), watermarkText, fontPath, 30, rotation, opacity);
            int pageNum = 1;
            for (PDPage page : pages) {
                overlayMap.put(pageNum, wmFile.getAbsolutePath());
                pageNum++;
            }

            // 创建Overlay对象，将模板叠加到原PDF每一页
            Overlay overlay = new Overlay();
            overlay.setInputPDF(document);
            overlay.setOverlayPosition(Overlay.Position.FOREGROUND); // 水印在背景（或BACKGROUND）
            PDDocument overlaid = overlay.overlay(overlayMap);

            overlaid.save(outputFile);
            overlaid.close();
            // 删除临时水印文件
            for (String path : overlayMap.values()) {
                new File(path).delete();
            }
            log.info("Overlay方式水印添加完成：{}", pdfFile.getAbsolutePath());
        }


    }

    /**
     * 创建水印模板PDF（单页，包含平铺水印）
     */
    private static File createWatermarkTemplate(PDRectangle mediaBox, String watermarkText, String fontPath, float fontSize, double rotation, float opacity) throws IOException {
        PDDocument watermarkDoc  = new PDDocument();
        PDPage watermarkPage = new PDPage(mediaBox);
        watermarkDoc.addPage(watermarkPage);

        // 加载字体（嵌入）
        PDFont font = PDType0Font.load(watermarkDoc , new File(fontPath));

        try (PDPageContentStream contentStream = new PDPageContentStream(watermarkDoc, watermarkPage)) {
            // 设置透明度
            PDExtendedGraphicsState gs = new PDExtendedGraphicsState();
            gs.setNonStrokingAlphaConstant(opacity);
            contentStream.setGraphicsStateParameters(gs);


            contentStream.setNonStrokingColor(200/255f, 200/255f, 200/255f); // 浅灰色
            contentStream.beginText();
            contentStream.setFont(font, fontSize);
            contentStream.newLineAtOffset(0, -15);
            // 平铺水印
            float pageWidth = mediaBox.getWidth();
            float pageHeight = mediaBox.getHeight();
            for (int h = 50; h < pageHeight; h += 150) {
                for (int w = 30; w < pageWidth; w += 300) {
                    contentStream.setTextMatrix(Matrix.getRotateInstance(rotation / 100, w, h));
                    contentStream.showText(watermarkText);
                }
            }
            contentStream.endText();
        }
        // 保存为临时文件
        File tempFile = File.createTempFile("watermark_", ".pdf");
        watermarkDoc.save(tempFile);
        watermarkDoc.close();
        return tempFile;
    }


}
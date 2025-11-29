package cn.iocoder.yudao.module.cms.dal.redis;

import lombok.RequiredArgsConstructor;
import org.redisson.api.RMapCache;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.module.cms.dal.redis.RedisKeyConstants.*;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/27 17:44
 **/
@Repository
@RequiredArgsConstructor
public class FileMonitoredDAO {

    private final RedissonClient redissonClient;

    public void putPDFCache(String key, String value) {
        RMapCache<String, String> convertedList = redissonClient.getMapCache(CMS_FILE_PREVIEW_PDF_KEY);
        convertedList.fastPut(key, value);
    }

    public Map<String, String> getPDFCache() {
        return redissonClient.getMapCache(CMS_FILE_PREVIEW_PDF_KEY);
    }

    public String getPDFCache(String key) {
        RMapCache<String, String> convertedList = redissonClient.getMapCache(CMS_FILE_PREVIEW_PDF_KEY);
        return convertedList.get(key);
    }


    public void putImgCache(String key, List<String> value) {
        RMapCache<String, List<String>> convertedList = redissonClient.getMapCache(CMS_FILE_PREVIEW_IMGS_KEY);
        convertedList.fastPut(key, value);
    }

    public Map<String, List<String>> getImgCache() {
        return redissonClient.getMapCache(CMS_FILE_PREVIEW_IMGS_KEY);
    }

    public List<String> getImgCache(String key) {
        RMapCache<String, List<String>> convertedList = redissonClient.getMapCache(CMS_FILE_PREVIEW_IMGS_KEY);
        return convertedList.get(key);
    }

    public void putPdfImageCache(String pdfFilePath, int num) {
        RMapCache<String, Integer> convertedList = redissonClient.getMapCache(CMS_FILE_PREVIEW_PDF_IMGS_KEY);
        convertedList.fastPut(pdfFilePath, num);
    }

    public Integer getPdfImageCache(String key) {
        RMapCache<String, Integer> convertedList = redissonClient.getMapCache(CMS_FILE_PREVIEW_PDF_IMGS_KEY);
        return convertedList.get(key);
    }


    public void putMediaConvertCache(String key, String value) {
        RMapCache<String, String> convertedList = redissonClient.getMapCache(CMS_FILE_PREVIEW_MEDIA_KEY);
        convertedList.fastPut(key, value);
    }

    public Map<String, String> getMediaConvertCache() {
        return redissonClient.getMapCache(CMS_FILE_PREVIEW_MEDIA_KEY);
    }

    public String getMediaConvertCache(String key) {
        RMapCache<String, String> convertedList = redissonClient.getMapCache(CMS_FILE_PREVIEW_MEDIA_KEY);
        return convertedList.get(key);
    }

    private void cleanPdfCache() {
        RMapCache<String, String> pdfCache = redissonClient.getMapCache(CMS_FILE_PREVIEW_PDF_KEY);
        pdfCache.clear();
    }

    private void cleanImgCache() {
        RMapCache<String, List<String>> imgCache = redissonClient.getMapCache(CMS_FILE_PREVIEW_IMGS_KEY);
        imgCache.clear();
    }

    private void cleanPdfImgCache() {
        RMapCache<String, Integer> pdfImg = redissonClient.getMapCache(CMS_FILE_PREVIEW_PDF_IMGS_KEY);
        pdfImg.clear();
    }

    private void cleanMediaConvertCache() {
        RMapCache<String, Integer> mediaConvertCache = redissonClient.getMapCache(CMS_FILE_PREVIEW_MEDIA_KEY);
        mediaConvertCache.clear();
    }

    public void cleanCache() {
        cleanPdfCache();
        cleanImgCache();
        cleanPdfImgCache();
        cleanMediaConvertCache();
    }


}

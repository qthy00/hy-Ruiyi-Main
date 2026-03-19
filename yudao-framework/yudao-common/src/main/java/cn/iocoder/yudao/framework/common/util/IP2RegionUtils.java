package cn.iocoder.yudao.framework.common.util;

import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import org.lionsoul.ip2region.xdb.Searcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.FileCopyUtils;

import java.io.IOException;
import java.io.InputStream;

/**
 * @author Lilia
 * @Description IP2Region工具类，内存查询
 * @date 2025/3/18 15:06
 **/
public class IP2RegionUtils {


    private static final Logger logger = LoggerFactory.getLogger(IP2RegionUtils.class);

    private static final String IP2REGION_DB_PATH = "ip2region/ip2region.xdb";

    private static Searcher searcher;

    static {
        try (InputStream is = IP2RegionUtils.class.getClassLoader().getResourceAsStream(IP2REGION_DB_PATH)) {
            byte[] cBuff;
            cBuff = FileCopyUtils.copyToByteArray(is);
            searcher = Searcher.newWithBuffer(cBuff);
        } catch (IOException e1) {
            logger.error("Load ip2region.xdb failed.", e1);
        }
    }
    /**
     * ip转区域，格式：
     *
     * @param ip IPv4/IPv6
     * @return 国家|0|省份|城市|运营商
     */
    public static String ip2Region(String ip) {
        try {
            if (ServletUtils.isUnknown(ip)) {
                return ServletUtils.UNKNOWN;
            }
            if (ServletUtils.isInternalIp(ip)) {
                return ServletUtils.INTERNAL_IP;
            }
            return searcher.search(ip);
        } catch (Exception e) {
            if (logger.isDebugEnabled()) {
                logger.error("Ip2region failed: {}", ip, e);
            }
            return ServletUtils.UNKNOWN;
        }
    }


    public static void close() {
        try {
            searcher.close();
        } catch (IOException e) {
            logger.error("Close ip2region searcher failed.", e);
        }
    }
}

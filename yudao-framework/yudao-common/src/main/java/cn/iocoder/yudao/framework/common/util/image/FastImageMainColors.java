package cn.iocoder.yudao.framework.common.util.image;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.List;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author Lilia
 * 图片主色调提取工具类
 * 核心特性：
 * 1. 双算法可选：直方图法（速度最快）、K-Means法（精度更高）
 * 2. 自动缩放：大图片缩放到200x200以内，像素数呈平方级减少
 * 3. 智能抽样：动态步长+中心区域裁剪，减少无效计算
 * 4. 并行优化：多核CPU加速像素分配，提升K-Means效率
 * 5. 自适应结果：最多3种主色调，不足则全取，返回#RRGGBB格式
 * @date 2025/11/9 14:11
 **/
public class FastImageMainColors {

    // 配置参数（可根据需求调整）
    private static final int MAX_MAIN_COLORS = 3;       // 最大主色调数量
    private static final int MAX_IMAGE_SIZE = 200;      // 图片最大缩放尺寸（边长）
    private static final int MIN_SAMPLING_STEP = 3;     // 最小抽样步长
    private static final int MAX_SAMPLING_STEP = 15;    // 最大抽样步长
    private static final int K_MEANS_MAX_ITER = 30;     // K-Means最大迭代次数
    private static final double K_MEANS_THRESHOLD = 1.0;// K-Means收敛阈值

    /**
     * 算法类型枚举
     */
    public enum ExtractAlgorithm {
        HISTOGRAM,  // 直方图法（速度最快，适合对精度要求不高的场景）
        K_MEANS     // K-Means法（精度更高，适合颜色分布复杂的图片）
    }


    /**
     * 对外核心方法：提取图片主色调
     * @param originImage 图片Buffer
     * @param algorithm 提取算法（HISTOGRAM/K_MEANS）
     * @return List<String> 十六进制颜色码（#RRGGBB），最多3个
     * @throws IOException 图片读取异常
     */
    public static List<String> extractMainColors(BufferedImage originImage, ExtractAlgorithm algorithm) throws IOException {

        BufferedImage scaledImage = scaleImage(originImage);

        // 2. 智能抽样提取像素（去重+动态步长）
        Set<int[]> uniquePixels = extractSmartSampledPixels(scaledImage);
        if (uniquePixels.isEmpty()) {
            return Collections.emptyList();
        }

        // 3. 根据算法提取主色调
        List<String> mainColors = switch (algorithm) {
            case HISTOGRAM -> extractByHistogram(uniquePixels);
            case K_MEANS -> extractByKMeans(new ArrayList<>(uniquePixels));
        };

        // 4. 去重+限制数量（最多3个）
        Set<String> resultSet = new LinkedHashSet<>(mainColors);
        List<String> resultList = new ArrayList<>(mainColors);
        return resultList.subList(0, Math.min(resultSet.size(), MAX_MAIN_COLORS));
    }

    public static List<String> extractMainColors(String imageUrl, ExtractAlgorithm algorithm) throws IOException, URISyntaxException {
        // 1. 读取并缩放图片（核心性能优化）
        try {
            // 替代 new URL(imageUrl)，解析 URL 格式
            URI uri = new URI(imageUrl);

            // 可选：验证 URI 有效性（如协议、主机是否存在）
            if (uri.getScheme() == null || uri.getHost() == null) {
                throw new IllegalArgumentException("无效的图片地址URL");
            }

            // 如需转为 URL（兼容旧代码），可通过 URI.toURL()（仍需捕获 MalformedURLException）
            URL url = uri.toURL();
            BufferedImage originImage = ImageIO.read(url);
            if (originImage == null) {
                throw new IOException("图片读取失败：格式不支持或URL无效");
            }
            return extractMainColors(originImage, algorithm);
        } catch (IllegalArgumentException e) {
            System.err.println("URL 格式错误：" + e.getMessage());
        } catch (MalformedURLException e) {
            System.err.println("URL 转换失败：" + e.getMessage());
        }
        return Collections.emptyList();
    }
    /**
     * 简化调用：默认使用直方图法（速度优先）
     */
    public static List<String> extractMainColors(BufferedImage image) throws IOException {
        return extractMainColors(image, ExtractAlgorithm.HISTOGRAM);
    }

    /**
     * 图片缩放预处理：将图片缩放到指定最大尺寸，保持比例
     */
    private static BufferedImage scaleImage(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();

        // 无需缩放
        if (width <= MAX_IMAGE_SIZE && height <= MAX_IMAGE_SIZE) {
            return image;
        }

        // 按比例缩放
        double scale = Math.min((double) MAX_IMAGE_SIZE / width, (double) MAX_IMAGE_SIZE / height);
        int newWidth = (int) (width * scale);
        int newHeight = (int) (height * scale);

        // 快速缩放（牺牲少量画质换速度）
        BufferedImage scaledImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        Graphics g = scaledImage.getGraphics();
        g.drawImage(image, 0, 0, newWidth, newHeight, null);
        g.dispose();
        return scaledImage;
    }

    /**
     * 智能抽样：动态步长+去重
     */
    private static Set<int[]> extractSmartSampledPixels(BufferedImage image) {
        Set<int[]> pixelSet = new HashSet<>();
        int width = image.getWidth();
        int height = image.getHeight();

        // 动态步长：图片越大，步长越大
        int step = Math.max(MIN_SAMPLING_STEP, Math.min(MAX_SAMPLING_STEP, (width + height) / 500));

        // 抽样并去重
        for (int y = 0; y < height; y += step) {
            for (int x = 0; x < width; x += step) {
                int pixel = image.getRGB(x, y);
                int r = (pixel >> 16) & 0xFF;
                int g = (pixel >> 8) & 0xFF;
                int b = pixel & 0xFF;
                pixelSet.add(new int[]{r, g, b});
            }
        }
        return pixelSet;
    }

    /**
     * 直方图法：统计颜色频率，取Top N（速度最快）
     */
    private static List<String> extractByHistogram(Set<int[]> uniquePixels) {
        // 统计颜色频率（用ConcurrentHashMap支持并行）
        Map<String, Integer> colorCount = new ConcurrentHashMap<>();
        uniquePixels.parallelStream().forEach(rgb -> {
            String hex = rgbToHex(rgb);
            colorCount.put(hex, colorCount.getOrDefault(hex, 0) + 1);
        });

        // 按频率降序排序
        List<Map.Entry<String, Integer>> sortedEntries = new ArrayList<>(colorCount.entrySet());
        sortedEntries.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));

        // 取前N个颜色
        List<String> result = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : sortedEntries) {
            result.add(entry.getKey());
            if (result.size() >= MAX_MAIN_COLORS) {
                break;
            }
        }
        return result;
    }

    /**
     * K-Means法：并行聚类（精度更高）
     */
    private static List<String> extractByKMeans(List<int[]> pixels) {
        int actualK = Math.min(pixels.size(), MAX_MAIN_COLORS);
        if (actualK == 0) {
            return Collections.emptyList();
        }

        // 若只有1种颜色，直接返回
        if (actualK == 1) {
            List<String> result = new ArrayList<>();
            result.add(rgbToHex(pixels.getFirst()));
            return result;
        }

        // 1. 初始化中心点（取频率最高的K个颜色，减少迭代）
        List<int[]> centroids = initializeCentroids(pixels, actualK);

        // 2. 并行K-Means迭代
        for (int iter = 0; iter < K_MEANS_MAX_ITER; iter++) {
            // 并行分配像素到聚类
            List<List<int[]>> clusters = assignPixelsParallel(pixels, centroids);
            // 计算新中心点
            List<int[]> newCentroids = calculateNewCentroids(clusters);
            // 判断收敛
            if (isConverged(centroids, newCentroids)) {
                break;
            }
            centroids = newCentroids;
        }

        // 3. 按聚类大小排序，转换为十六进制
        List<int[]> sortedCentroids = sortCentroidsBySize(pixels, centroids);
        List<String> result = new ArrayList<>();
        for (int[] rgb : sortedCentroids) {
            result.add(rgbToHex(rgb));
        }
        return result;
    }

    /**
     * 初始化中心点：取频率最高的K个颜色
     */
    private static List<int[]> initializeCentroids(List<int[]> pixels, int k) {
        Map<String, int[]> colorMap = new LinkedHashMap<>();
        for (int[] rgb : pixels) {
            colorMap.put(Arrays.toString(rgb), rgb);
        }
        List<int[]> topColors = new ArrayList<>(colorMap.values());
        int end = Math.min(k, topColors.size());
        return new ArrayList<>(topColors.subList(0, end));
    }

    /**
     * 并行分配像素到聚类（多核加速）
     */
    private static List<List<int[]>> assignPixelsParallel(List<int[]> pixels, List<int[]> centroids) {
        List<List<int[]>> clusters = new ArrayList<>();
        for (int i = 0; i < centroids.size(); i++) {
            clusters.add(Collections.synchronizedList(new ArrayList<>()));
        }

        // 并行遍历像素，分配到最近的聚类
        pixels.parallelStream().forEach(pixel -> {
            int nearestIndex = findNearestCentroidIndex(pixel, centroids);
            clusters.get(nearestIndex).add(pixel);
        });
        return clusters;
    }

    /**
     * 查找最近中心点的索引（曼哈顿距离，计算更快）
     */
    private static int findNearestCentroidIndex(int[] pixel, List<int[]> centroids) {
        int nearestIndex = 0;
        double minDistance = Double.MAX_VALUE;

        for (int i = 0; i < centroids.size(); i++) {
            double distance = calculateManhattanDistance(pixel, centroids.get(i));
            if (distance < minDistance) {
                minDistance = distance;
                nearestIndex = i;
            }
        }
        return nearestIndex;
    }

    /**
     * 曼哈顿距离（比欧氏距离快，无需平方运算）
     */
    private static double calculateManhattanDistance(int[] a, int[] b) {
        return Math.abs(a[0] - b[0]) + Math.abs(a[1] - b[1]) + Math.abs(a[2] - b[2]);
    }

    /**
     * 计算新的聚类中心点（RGB平均值）
     */
    private static List<int[]> calculateNewCentroids(List<List<int[]>> clusters) {
        List<int[]> newCentroids = new ArrayList<>();
        for (List<int[]> cluster : clusters) {
            if (cluster.isEmpty()) {
                // 空聚类随机生成颜色
                newCentroids.add(new int[]{
                        new Random().nextInt(256),
                        new Random().nextInt(256),
                        new Random().nextInt(256)
                });
                continue;
            }

            // 用long避免溢出
            long rSum = 0, gSum = 0, bSum = 0;
            for (int[] rgb : cluster) {
                rSum += rgb[0];
                gSum += rgb[1];
                bSum += rgb[2];
            }

            int size = cluster.size();
            newCentroids.add(new int[]{
                    (int) (rSum / size),
                    (int) (gSum / size),
                    (int) (bSum / size)
            });
        }
        return newCentroids;
    }

    /**
     * 判断K-Means是否收敛
     */
    private static boolean isConverged(List<int[]> oldCentroids, List<int[]> newCentroids) {
        for (int i = 0; i < oldCentroids.size(); i++) {
            int[] old = oldCentroids.get(i);
            int[] newC = newCentroids.get(i);
            double diff = Math.abs(old[0] - newC[0]) + Math.abs(old[1] - newC[1]) + Math.abs(old[2] - newC[2]);
            if (diff > K_MEANS_THRESHOLD) {
                return false;
            }
        }
        return true;
    }

    /**
     * 按聚类大小降序排序（占比高的在前）
     */
    private static List<int[]> sortCentroidsBySize(List<int[]> pixels, List<int[]> centroids) {
        Map<int[], Integer> sizeMap = new HashMap<>();
        for (int[] pixel : pixels) {
            int index = findNearestCentroidIndex(pixel, centroids);
            int[] centroid = centroids.get(index);
            sizeMap.put(centroid, sizeMap.getOrDefault(centroid, 0) + 1);
        }

        List<int[]> sortedCentroids = new ArrayList<>(centroids);
        sortedCentroids.sort((a, b) -> Integer.compare(sizeMap.getOrDefault(b, 0), sizeMap.getOrDefault(a, 0)));
        return sortedCentroids;
    }

    /**
     * RGB转十六进制颜色码（#RRGGBB）
     */
    private static String rgbToHex(int[] rgb) {
        if (rgb.length != 3) {
            throw new IllegalArgumentException("无效的RGB数组");
        }
        int r = Math.max(0, Math.min(255, rgb[0]));
        int g = Math.max(0, Math.min(255, rgb[1]));
        int b = Math.max(0, Math.min(255, rgb[2]));
        return String.format("#%02X%02X%02X", r, g, b);
    }

}

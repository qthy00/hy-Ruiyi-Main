package cn.iocoder.yudao.framework.common.util.image.op;

import java.awt.image.BufferedImage;

/**
 * @author Lilia
 * @Description 图片操作接口
 * @date 2025/2/16 20:21
 **/
public interface ImageOp {

    /**
     * 操作参数校验
     */
    default void validate() {}

    /**
     * 预处理
     */
    default void prepare(int originalWidth, int originalHeight) {}

    BufferedImage op(BufferedImage image);
}

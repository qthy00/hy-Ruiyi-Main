package cn.iocoder.yudao.module.system.tools.images;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.framework.test.core.ut.BaseRedisUnitTest;
import cn.iocoder.yudao.framework.test.core.ut.BaseUnitTest;
import cn.iocoder.yudao.module.system.api.tools.ryption.HyMd5Api;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.List;

/**
 * @author hy-yfd
 * @date 2024年10月16日 18:23
 */


@Import({HyImages_.class, HyMd5Api.class})
public class HyImagesTest extends BaseUnitTest {



    @Resource
    private HyMd5Api hyMd5Api;

//    @Resource
//    private HyImages_ hyImages;

    @Test
    public void test() {

        Assertions.assertNotNull(hyMd5Api);
//        Assertions.assertNotNull(hyImages);

        /** 测试 长图 切片功能*/
        String s1 = "D:\\temp\\1.webp";
        String s2 = "D:\\temp\\";
        String s3 = "5";
        String s4 = "png";
        int i1 = 300;
        int i2 = 150;

        // 测试调用示例
        // cutImage(s1, s2, s3, s4, i1, i2);


        /** 长图切片 以每个切片图像生成md5值为文件名保存 */
//        List<String> generatedFiles = hyImages.cutImageWithMd5(s1, s2, i1, i2,s4);
        List<String> generatedFiles = new ArrayList<>();
        generatedFiles.add("==============");

        // 输出生成的文件路径
        for (String filePath : generatedFiles) {
            System.out.println(filePath);
        }
    }
}

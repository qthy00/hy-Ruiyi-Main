package cn.iocoder.yudao.module.infra.controller.admin.file.vo.file;

import lombok.Data;

/**
 * @author Lilia
 * @Description 上传服务器后返回的字段
 * @date 2024-11-15 20:26
 **/
@Data
public class FileUploadRespVO {
    // 用户访问地址
    private String url;
    // 文件在服务器的路径地址
    private String path;
}

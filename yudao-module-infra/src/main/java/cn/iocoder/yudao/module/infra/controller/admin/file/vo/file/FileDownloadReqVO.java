package cn.iocoder.yudao.module.infra.controller.admin.file.vo.file;

import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2024-11-19 22:25
 **/
@Data
public class FileDownloadReqVO {
    private Long id;
    private String md5;
    private String url;
}

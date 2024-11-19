package cn.iocoder.yudao.module.infra.controller.admin.file.vo.file;

import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-11-19 22:15
 **/
@Data
public class FileDeleteReqVO {
    private List<Long> ids;

    private List<String> fileUrls;
}

package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/6/11 10:49
 **/
@Data
public class DeleteProgressVO {

    private int total;
    private int processed;
    private boolean completed;
    private String progressInfo;
    private List<Long> deleted = new ArrayList<>();
    private List<Long> notFound = new ArrayList<>();
    private List<Long> failed = new ArrayList<>();

    public void updateProgress( int processed, String progressInfo, List<Long> deleted, List<Long> notFound, List<Long> failed) {
        this.progressInfo = progressInfo;
        this.processed = processed;
        this.deleted = new ArrayList<>(deleted);
        this.notFound = new ArrayList<>(notFound);
        this.failed = new ArrayList<>(failed);
    }

}

package cn.iocoder.yudao.module.infra.tools;

import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import us.codecraft.webmagic.Spider;
@Component
public class SpiderController {

    private final MySpiderProcessor mySpiderProcessor;

    public SpiderController(MySpiderProcessor mySpiderProcessor) {
        this.mySpiderProcessor = mySpiderProcessor;
    }

    @GetMapping("/start-spider")
    public String startSpider() {
        // 启动爬虫，爬取指定的页面
        Spider.create(mySpiderProcessor)
                .addUrl("https://github.com/code4craft")
                .thread(5)  // 设置线程数
                .run();     // 启动爬虫

        return "爬虫已启动!";
    }
}

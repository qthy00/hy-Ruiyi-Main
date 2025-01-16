package service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import net.bytebuddy.asm.Advice;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;

/**
 * @author Lilia
 * @Description
 * @date 2025/1/16 01:45
 **/
@SpringBootTest
public class ElasticsearchJdApplicationTests {

    private final ElasticsearchClient esClient;

    // 使用构造函数注入 ElasticsearchClient
    public ElasticsearchJdApplicationTests(ElasticsearchClient client) {
        this.esClient = client;
    }


    @Test
    public void testIndexExists() throws IOException {
        boolean exists = esClient.indices().exists(i -> i.index("my_index")).value();
        System.out.println(exists);
    }
}

package com.jemmy.framework.auto.document;

import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Get;
import com.jemmy.framework.data.redis.RedisHash;
import com.jemmy.framework.utils.result.Result;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@AutoAPI("InterfaceDocument")
public class InterfaceDocumentController {

    private static List<Document> documents = new ArrayList<>();

    private final RedisHash<List<Document>> redisHash;

    @Component
    @Order(value = 1)
    public class AfterRunner implements ApplicationRunner {
        @Override
        public void run(ApplicationArguments args) {
            redisHash.put("interface", documents);
            documents = null;
        }
    }

    public InterfaceDocumentController(RedisConnectionFactory redisConnectionFactory) {
        redisHash = new RedisHash<>("document", redisConnectionFactory);
    }

    public static void add(Document document) {
        documents.add(document);
    }

    @Get(title = "接口文档")
    public Result<List<Document>> findAll() {
        return Result.HTTP200(redisHash.get("interface"));
    }
}

package com.liftore.apis;

import com.liftore.apis.ai.service.IRDAIProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class RDAIProductServiceTest {

    @Autowired
    IRDAIProductService aiProductService;

    @Test
    public void test() {
        for (int i = 0; i < 50; i++) {
            aiProductService.getSuggestedProductIds(i, "abhhiiii");
        }

    }
}

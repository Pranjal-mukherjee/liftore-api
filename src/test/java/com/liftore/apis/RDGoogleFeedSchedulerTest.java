package com.liftore.apis;

import com.liftore.apis.scheduler.RDGoogleFeedScheduler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class RDGoogleFeedSchedulerTest {

    @Autowired
    private RDGoogleFeedScheduler rdGoogleFeedScheduler;

    @Test
    public void productsFeedScheduler() {
        rdGoogleFeedScheduler.productsFeedScheduler();
    }
}

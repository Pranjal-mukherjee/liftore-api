package com.liftore.apis;

import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.enums.RDClause;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class CommonTest {

    @Test
    void testingCommonUtils() {
        String value = "Manoj", value2 = "Rawat", value3 = "India";
        boolean validMultipleStrings = CommonUtils.isValidMultipleStrings(RDClause.AND, value, value2, value3);
        assertTrue(validMultipleStrings, "The strings should all be valid.");

        assertTrue(CommonUtils.isValidMultipleStrings(RDClause.OR, value, value2, value3), "The strings should all be valid.");
    }
}

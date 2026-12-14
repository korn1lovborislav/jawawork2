package kornilov_finance;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TransactionReportGeneratorTest {

    @Test
    public void testBuildBar() {
        Assertions.assertEquals("***", TransactionReportGenerator.buildBar(3000, 1000));
        Assertions.assertEquals("***", TransactionReportGenerator.buildBar(2600, 1000), "Сума округлюється до найближчого символу");
        Assertions.assertEquals("**", TransactionReportGenerator.buildBar(-2400, 1000), "Знак суми не впливає на довжину");
        Assertions.assertEquals("", TransactionReportGenerator.buildBar(300, 1000));
    }
}

package vn.techstore;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DomainRulesTest {
    @Test void productCodeRequired(){assertEquals("LT001",DomainRules.required(" LT001 ","Mã",20));}
    @Test void missingCodeRejected(){assertThrows(IllegalArgumentException.class,()->DomainRules.required("  ","Mã",20));}
    @Test void excessivelyLongNameRejected(){assertThrows(IllegalArgumentException.class,()->DomainRules.required("abcdef","Tên",5));}
    @Test void currencyValid(){assertEquals(1234000,DomainRules.nonNegativeLong("1,234,000","Giá"));}
    @Test void currencyNegativeRejected(){assertThrows(IllegalArgumentException.class,()->DomainRules.nonNegativeLong("-1","Giá"));}
    @Test void invalidThousandSeparatorRejected(){assertThrows(IllegalArgumentException.class,()->DomainRules.nonNegativeLong("1,2","Giá"));}
    @Test void quantityTooLargeRejected(){assertThrows(IllegalArgumentException.class,()->DomainRules.quantity("2147483648"));}
    @Test void warrantyLimit(){assertThrows(IllegalArgumentException.class,()->DomainRules.warranty("121"));}
    @Test void plainHttpRejected(){assertThrows(IllegalArgumentException.class,()->DomainRules.https("http://example.org","Ảnh"));}
    @Test void csvNeutralizesExcelFormula(){assertEquals("\"'  =1+1\"",CsvUtil.cell("  =1+1"));}
    @Test void csvQuotesAreEscaped(){assertEquals("\"a\"\"b\"",CsvUtil.cell("a\"b"));}
}

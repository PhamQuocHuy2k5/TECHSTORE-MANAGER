package vn.techstore;

/** Excel-safe CSV output; a data cell must not be evaluated as a formula. */
public final class CsvUtil {
    private CsvUtil(){}
    public static String cell(String input){
        String s=input==null?"":input;
        // Trim only for detecting risky spreadsheet formulas, preserving original user text.
        String trimmed=s.stripLeading();
        if(!trimmed.isEmpty()){
            char c=trimmed.charAt(0);
            if(c=='='||c=='+'||c=='-'||c=='@'||c=='\t'||c=='\r'||c=='\n')s="'"+s;
        }
        // Also neutralize control characters, which otherwise may create a fresh spreadsheet cell.
        s=s.replace('\r',' ').replace('\n',' ').replace('\t',' ');
        return "\""+s.replace("\"","\"\"")+"\"";
    }
}

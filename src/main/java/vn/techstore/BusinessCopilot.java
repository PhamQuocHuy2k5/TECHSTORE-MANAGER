package vn.techstore;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Grounded assistant: fixed SQL from ManagerAssistant first, optional LOCAL LLM after. */
public final class BusinessCopilot {
    public enum Mode { AUTO, SQL_ONLY, OLLAMA_LOCAL }
    @FunctionalInterface interface Grounder { String run(String question, boolean demo, LocalDate reference) throws Exception; }
    @FunctionalInterface interface Narrator { String run(String question,String evidence,List<String> priorTurns) throws Exception; }
    public record Reply(String text,String provider,String evidenceAvailable){}
    private final Grounder grounder;
    private final Narrator narrator;
    private static final Pattern NUMBER=Pattern.compile("(?<![\\p{L}\\d])\\d+(?:[.,]\\d+)*(?:%|đ)?");
    private BusinessCopilot(Grounder grounder,Narrator narrator){this.grounder=grounder;this.narrator=narrator;}

    public static BusinessCopilot local() throws Exception{
        Properties p=Db.config();
        int port=parseInteger(p.getProperty("ollama.port","11434"),11434,1,65535);
        int timeout=parseInteger(p.getProperty("ollama.timeoutSeconds","50"),50,5,120);
        String model=p.getProperty("ollama.model",OllamaLocalClient.DEFAULT_MODEL);
        OllamaLocalClient llm=new OllamaLocalClient(port,model,timeout);
        return new BusinessCopilot(ManagerAssistant::answer,llm::explain);
    }
    static BusinessCopilot testable(Grounder grounder,Narrator narrator){return new BusinessCopilot(grounder,narrator);}
    static int parseInteger(String v,int fallback,int min,int max){try{int n=Integer.parseInt(v);return n<min||n>max?fallback:n;}catch(Exception e){return fallback;}}
    static Mode configuredMode(){try{return switch(Db.config().getProperty("copilot.mode","auto").trim().toLowerCase(Locale.ROOT)){
        case "off","sql","sql_only"->Mode.SQL_ONLY;
        case "local","ollama","ollama_local"->Mode.OLLAMA_LOCAL;
        default->Mode.AUTO;
    };}catch(Exception e){return Mode.AUTO;}}

    public Reply answer(String question,boolean demo,Mode mode,List<String> priorTurns) throws Exception{
        return answerAt(question,demo,mode,priorTurns,demo?Demo2026Seeder.AS_OF:LocalDate.now());
    }
    Reply answerAt(String question,boolean demo,Mode mode,List<String> priorTurns,LocalDate today) throws Exception{
        if(question==null||question.isBlank())return new Reply("Hãy nhập câu hỏi liên quan tới dữ liệu cửa hàng.","SQL","NONE");
        if(question.length()>500||question.chars().filter(c->c=='\n').count()>15)
            throw new IllegalArgumentException("Câu hỏi quá dài hoặc không đúng định dạng (tối đa 500 ký tự)");
        String effective=resolveFollowUp(question,priorTurns);
        ManagerAssistant.Intent intent=ManagerAssistant.intent(effective);
        // Replenishment only uses operational history, with no recommendation if insufficient.
        // The SQL-grounded advisor checks model evidence and does not create purchase orders.
        LocalDate anchor=referenceDate(effective,today);
        String evidence=grounder.run(effective,demo,anchor);
        if(evidence==null||evidence.isBlank())return new Reply("Không có số liệu để trả lời; không tạo dữ liệu thay thế.","SQL","INSUFFICIENT");
        // Refuse inventory purchase recommendations if a custom/incorrect grounder only
        // returned revenue text, not SKU/stock/forecast evidence. Never infer from DEMO.
        if(intent==ManagerAssistant.Intent.RESTOCK &&
           !evidence.contains("Đề xuất nhập hàng") && !evidence.contains("SKU") && !evidence.contains("tồn ") && !evidence.contains("tồn kho"))
            return new Reply("Chưa có số liệu SKU/tồn kho/dự báo đủ căn cứ để đề xuất nhập hàng. " +
                "Không dùng dữ liệu DEMO hoặc doanh thu đơn thuần để bịa khuyến nghị.","SQL","INSUFFICIENT");
        if(intent==ManagerAssistant.Intent.HELP||intent==ManagerAssistant.Intent.REPORTS)
            return new Reply(evidence+BusinessKnowledge.retrieve(question),"SQL + tài liệu nội bộ","KNOWN");
        String knowledge=BusinessKnowledge.retrieve(question);
        String labelled="[BẢN ĐỐI CHIẾU SQL — không phải đánh giá của AI]\n"+evidence+
            (knowledge.isBlank()?"":"\n[THAM KHẢO NGHIỆP VỤ]\n"+knowledge);
        if(mode==Mode.SQL_ONLY)return new Reply(labelled,"SQL", "KNOWN");
        try{
            String narrative=narrator.run(question,evidence+knowledge,priorTurns==null?List.of():priorTurns);
            if(!validNumbers(narrative,question,evidence+knowledge))
                return new Reply(labelled+"\n\n[Ollama: bỏ phần diễn giải vì xuất hiện con số không có trong nguồn]", "SQL (kiểm soát an toàn)","KNOWN");
            return new Reply(labelled+"\n\n[AI QWEN CỤC BỘ — chỉ là diễn giải/khuyến nghị, cần người quản lý phê duyệt]\n"+
                OllamaLocalClient.limit(narrative,2600),"SQL + Ollama cục bộ","KNOWN");
        }catch(Exception fail){
            // Never fabricate SQL data when Ollama is absent, offline, times out or lacks the model.
            return new Reply(labelled+"\n\n[Chế độ dự phòng: Ollama chưa sẵn sàng; dữ liệu SQL phía trên vẫn dùng được. " +
                "Kiểm tra lệnh 'ollama list' và 'ollama serve'.]","SQL dự phòng","KNOWN");
        }
    }
    static String resolveFollowUp(String q,List<String> turns){
        String n=norm(q);
        if(turns==null||turns.isEmpty())return q;
        boolean abbreviated=n.matches("^(con |vay |the |so sanh |the con )?(thang truoc|thang nay|tuan truoc|tuan nay|quy truoc|quy nay|nam truoc|nam nay|hom qua)( thi sao| the nao| co sao)?[?!. ]*$");
        if(!abbreviated)return q;
        String previous=turns.get(turns.size()-1);
        ManagerAssistant.Intent intent=ManagerAssistant.intent(previous);
        String prefix=switch(intent){case REVENUE->"doanh thu ";case TOP->"top bán chạy ";default->"";};
        return prefix.isBlank()?q:prefix+q;
    }
    static LocalDate referenceDate(String q,LocalDate current){
        String n=norm(q);
        if(n.contains("hom qua"))return current.minusDays(1);
        if(n.contains("tuan truoc"))return current.minusWeeks(1);
        if(n.contains("thang truoc"))return current.minusMonths(1);
        if(n.contains("quy truoc"))return current.minusMonths(3);
        if(n.contains("nam truoc"))return current.minusYears(1);
        return current;
    }
    static String norm(String s){String n=Normalizer.normalize(s.toLowerCase(Locale.ROOT),Normalizer.Form.NFD);
        return n.replaceAll("\\p{M}","").replace('đ','d').replaceAll("\\s+"," ").trim();}
    static boolean validNumbers(String narrative,String question,String evidence){
        if(narrative==null||narrative.isBlank()||narrative.length()>4500)return false;
        Set<String> allowed=new HashSet<>();
        Matcher source=NUMBER.matcher(evidence+" "+question);
        while(source.find())allowed.add(source.group());
        Matcher proposed=NUMBER.matcher(narrative);
        while(proposed.find())if(!allowed.contains(proposed.group()))return false;
        return true;
    }
}

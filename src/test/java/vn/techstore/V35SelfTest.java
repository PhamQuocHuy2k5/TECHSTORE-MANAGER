package vn.techstore;

import com.sun.net.httpserver.HttpServer;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/** New copilot integration tests use a LOCAL simulated Ollama server; no SQL Server or cloud API. */
public final class V35SelfTest {
    private static int pass;
    private static void ok(boolean good,String what){if(!good)throw new AssertionError("FAIL: "+what);pass++;}
    public static void main(String[] args)throws Exception{
        ok(BusinessCopilot.configuredMode()!=null,"config default");
        ok(BusinessCopilot.parseInteger("bad",50,5,120)==50,"invalid timeout");
        ok(BusinessCopilot.parseInteger("1",50,5,120)==50,"unsafe short timeout");
        ok(BusinessCopilot.referenceDate("doanh thu tháng trước",LocalDate.of(2026,11,21)).equals(LocalDate.of(2026,10,21)),"previous month");
        ok(BusinessCopilot.referenceDate("Doanh thu quý trước",LocalDate.of(2026,11,21)).equals(LocalDate.of(2026,8,21)),"previous quarter");
        ok(BusinessCopilot.referenceDate("top bán chạy hôm qua",LocalDate.of(2026,11,21)).equals(LocalDate.of(2026,11,20)),"yesterday");
        ok(BusinessCopilot.resolveFollowUp("tháng trước?",List.of("doanh thu tháng này")).contains("doanh thu"),"context reference");
        ok(BusinessCopilot.resolveFollowUp("tháng trước?",List.of("hàng tồn kho")).equals("tháng trước?"),"no unsupported memory");
        ok(BusinessKnowledge.retrieve("khảo sát khách hàng theo độ tuổi").contains("nhóm tuổi"),"curated knowledge lookup");
        ok(BusinessKnowledge.retrieve("?xyz?unknown").isBlank(),"unknown document doesn't hallucinate");
        ok(OllamaLocalClient.quote("x\"\n\\").equals("\"x\\\"\\n\\\\\""),"json escaping");
        ok(OllamaLocalClient.decodeContent("{\"message\":{\"role\":\"assistant\",\"content\":\"Xin chào \\u0111\\nOK\"}}")
            .equals("Xin chào đ\nOK"),"decode Unicode JSON");
        boolean invalid=false;try{OllamaLocalClient.decodeContent("{\"done\":true}");}catch(IllegalArgumentException ex){invalid=true;}
        ok(invalid,"no answer can't be accepted");
        invalid=false;try{new OllamaLocalClient(0,"qwen2.5:3b",20);}catch(IllegalArgumentException ex){invalid=true;}
        ok(invalid,"no zero ports");
        invalid=false;try{new OllamaLocalClient(11434,"bad model\"",20);}catch(IllegalArgumentException ex){invalid=true;}
        ok(invalid,"no model injection");
        ok(!BusinessCopilot.validNumbers("Doanh thu là 200 đ","doanh thu bao nhiêu","Doanh thu 100 đ"),"reject invented figure");
        ok(BusinessCopilot.validNumbers("Doanh thu 100 đ","doanh thu bao nhiêu","Doanh thu 100 đ"),"accept grounded figure");
        AtomicInteger invokes=new AtomicInteger();
        BusinessCopilot copilot=BusinessCopilot.testable((q,d,t)->"Doanh thu 100 đ",(q,e,h)->{invokes.incrementAndGet();return "Không đủ dữ liệu để kết luận nguyên nhân.";});
        var sql=copilot.answerAt("doanh thu tháng này",true,BusinessCopilot.Mode.SQL_ONLY,List.of(),LocalDate.of(2026,11,21));
        ok(sql.text().contains("100 đ")&&invokes.get()==0,"SQL only mode avoids LLM");
        var local=copilot.answerAt("doanh thu tháng này",true,BusinessCopilot.Mode.OLLAMA_LOCAL,List.of(),LocalDate.of(2026,11,21));
        ok(local.text().contains("Không đủ dữ liệu")&&invokes.get()==1,"narration while preserving evidence");
        var noReal= copilot.answerAt("nên nhập mặt hàng nào",false,BusinessCopilot.Mode.AUTO,List.of(),LocalDate.of(2026,11,21));
        ok(noReal.text().contains("DEMO")&&invokes.get()==1,"no demo forecast presented as real");
        BusinessCopilot liar=BusinessCopilot.testable((q,d,t)->"Doanh thu 100 đ",(q,e,h)->"Doanh thu 200 đ");
        ok(liar.answerAt("doanh thu",true,BusinessCopilot.Mode.OLLAMA_LOCAL,List.of(),LocalDate.now()).text().contains("bỏ phần diễn giải"),"numerical guard fallback");
        BusinessCopilot broken=BusinessCopilot.testable((q,d,t)->"Doanh thu 100 đ",(q,e,h)->{throw new java.io.IOException("no ollama");});
        ok(broken.answerAt("doanh thu",true,BusinessCopilot.Mode.AUTO,List.of(),LocalDate.now()).text().contains("dự phòng"),"LLM outage fallback");
        boolean blocked=false;try{copilot.answerAt("x".repeat(501),true,BusinessCopilot.Mode.SQL_ONLY,List.of(),LocalDate.now());}catch(IllegalArgumentException ex){blocked=true;}
        ok(blocked,"maximum question length");

        // Local fake Ollama endpoint: verify HTTP shape, JSON parsing, and localhost-only URL.
        HttpServer server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        int port=server.getAddress().getPort();
        AtomicInteger posts=new AtomicInteger();
        server.createContext("/api/chat",exchange->{
            String body=new String(exchange.getRequestBody().readAllBytes(),StandardCharsets.UTF_8);
            if(body.contains("\"stream\":false")&&body.contains("qwen2.5:3b")&&body.contains("Doanh thu 100"))posts.incrementAndGet();
            byte[] response="{\"model\":\"qwen2.5:3b\",\"message\":{\"role\":\"assistant\",\"content\":\"Cần đối chiếu thêm dữ liệu.\"},\"done\":true}".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200,response.length);try(OutputStream out=exchange.getResponseBody()){out.write(response);}
        });
        server.createContext("/api/tags",exchange->{
            byte[] response="{\"models\":[{\"name\":\"qwen2.5:3b\"}]}".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200,response.length);try(OutputStream out=exchange.getResponseBody()){out.write(response);}
        });
        server.start();
        try{
            OllamaLocalClient ollama=new OllamaLocalClient(port,"qwen2.5:3b",5);
            ok("127.0.0.1".equals(ollama.endpoint().getHost()),"force loopback endpoint");
            ok(ollama.checkInstalled().contains("Sẵn sàng"),"local health check and model existence");
            ok(ollama.explain("Doanh thu?","Doanh thu 100 đ",List.of()).contains("đối chiếu"),"local /api/chat");
            ok(posts.get()==1,"stream false and grounding included");
        }finally{server.stop(0);}
        System.out.println("V35 OFFLINE SELF TEST PASS "+pass+"/"+pass);
    }
}

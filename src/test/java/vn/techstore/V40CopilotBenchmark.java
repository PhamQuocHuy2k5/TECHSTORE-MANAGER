package vn.techstore;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
/** Measures rule-based intent routing only. Does not claim AI answer quality. */
public final class V40CopilotBenchmark {
 public static void main(String[] args)throws Exception{
    Path questions=Path.of("ml","chat_eval","questions.csv");
    List<String> rows=Files.readAllLines(questions,StandardCharsets.UTF_8);
    if(rows.size()<101)throw new IllegalStateException("Benchmark needs >=100 fixed questions");
    int pass=0,failed=0;StringBuilder report=new StringBuilder("expected,actual,question\n");
    for(String line:rows.subList(1,rows.size())){
      int comma=line.indexOf(',');if(comma<0)throw new IllegalArgumentException("Malformed benchmark line");
      String expected=line.substring(0,comma);
      String question=line.substring(comma+1).replace("\"\"","\"");
      if(question.startsWith("\"")&&question.endsWith("\""))question=question.substring(1,question.length()-1);
      String actual=ManagerAssistant.intent(question).name();
      if(expected.equals(actual))pass++;else {failed++;report.append(expected).append(',').append(actual).append(',').append('"').append(question).append('"').append('\n');}
    }
    Path out=Path.of("ml","results","chat_intent_failures.csv");Files.createDirectories(out.getParent());Files.writeString(out,report.toString(),StandardCharsets.UTF_8);
    System.out.printf(Locale.ROOT,"V4.0 INTENT benchmark %d/%d (%.1f%%), FAIL %d; SQL/LLM answers NOT tested%n",pass,pass+failed,pass*100.0/(pass+failed),failed);
 }
}

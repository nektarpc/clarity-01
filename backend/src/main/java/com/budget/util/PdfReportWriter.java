package com.budget.util;
import com.budget.dto.MonthlyReportResponse; import java.io.ByteArrayOutputStream; import java.nio.charset.StandardCharsets; import java.util.ArrayList; import java.util.List;
/** Writes a small standards-compliant one-page PDF using the built-in Helvetica font. */
public final class PdfReportWriter{
 private PdfReportWriter(){}
 public static byte[] write(MonthlyReportResponse r){
  List<String> lines=new ArrayList<>(List.of("Personal & Family Budget - Monthly Report","Month: "+r.month(),"Income: EUR "+r.income(),"Expenses: EUR "+r.expenses(),"Balance: EUR "+r.balance(),"Savings percentage: "+r.savingsPercentage()+"%","Average daily expenses: EUR "+r.averageDailyExpenses(),"Highest expense category: "+r.highestExpenseCategory(),"","Expense categories:"));
  r.categoryBreakdown().forEach(c->lines.add(c.category()+": EUR "+c.amount()));
  StringBuilder stream=new StringBuilder("BT /F1 12 Tf 50 790 Td 16 TL\n");for(String line:lines)stream.append('(').append(escape(line)).append(") Tj T*\n");stream.append("ET");
  List<byte[]> objects=new ArrayList<>();objects.add(bytes("<< /Type /Catalog /Pages 2 0 R >>"));objects.add(bytes("<< /Type /Pages /Kids [3 0 R] /Count 1 >>"));objects.add(bytes("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>"));objects.add(bytes("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>"));byte[] content=stream.toString().getBytes(StandardCharsets.ISO_8859_1);objects.add(concat(bytes("<< /Length "+content.length+" >>\nstream\n"),content,bytes("\nendstream")));
  ByteArrayOutputStream pdf=new ByteArrayOutputStream();write(pdf,bytes("%PDF-1.4\n%\u00e2\u00e3\u00cf\u00d3\n"));List<Integer> offsets=new ArrayList<>();for(int i=0;i<objects.size();i++){offsets.add(pdf.size());write(pdf,bytes((i+1)+" 0 obj\n"));write(pdf,objects.get(i));write(pdf,bytes("\nendobj\n"));}int xref=pdf.size();write(pdf,bytes("xref\n0 "+(objects.size()+1)+"\n0000000000 65535 f \n"));for(int offset:offsets)write(pdf,bytes(String.format("%010d 00000 n \n",offset)));write(pdf,bytes("trailer\n<< /Size "+(objects.size()+1)+" /Root 1 0 R >>\nstartxref\n"+xref+"\n%%EOF"));return pdf.toByteArray();
 }
 private static String escape(String s){return s.replace("\\","\\\\").replace("(","\\(").replace(")","\\)").replaceAll("[^\\x20-\\x7E]","?");}
 private static byte[] bytes(String s){return s.getBytes(StandardCharsets.ISO_8859_1);} private static byte[] concat(byte[]a,byte[]b,byte[]c){byte[] x=new byte[a.length+b.length+c.length];System.arraycopy(a,0,x,0,a.length);System.arraycopy(b,0,x,a.length,b.length);System.arraycopy(c,0,x,a.length+b.length,c.length);return x;}private static void write(ByteArrayOutputStream o,byte[] b){o.write(b,0,b.length);}
}

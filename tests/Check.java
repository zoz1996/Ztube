package iq.zaid.laqta;
class Check {
 public static void main(String[] args){
  assert Names.safe("راشد الماجد - عنوان الأغنية").equals("راشد الماجد - عنوان الأغنية");
  assert Names.stem("عنوان.تجربة.mp3").equals("عنوان.تجربة");
  assert Names.safe("عنوان/آخر").equals("عنوان آخر");
  assert Names.safe("..").equals("");
  assert Names.safe("🎵".repeat(100)).length()==114;
  System.out.println("5 title tests passed");
 }
}

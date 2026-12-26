package dinboxfix;
public class SessionsTest { static void eq(String n,boolean c){System.out.println((c?"PASS ":"FAIL ")+n);}
 public static void main(String[] a){ long H=3600000,T=1798160000000L; Sessions s=new Sessions();
  eq("nothing known",s.next(T)==0&&s.off(T)==Long.MAX_VALUE);
  eq("first opening",s.add(T)&&s.next(T)==T+2*H); eq("zapping within 30 s is one",!s.add(T+20000)&&s.count()==1);
  eq("later opening kept, earliest first",s.add(T+H/2)&&s.next(T+H/2)==T+2*H);
  eq("first passes without a cut: next one",s.next(T+2*H+1000)==T+2*H+H/2);
  eq("off after the cut",s.off(T+2*H+29000)==29); eq("off before",s.off(T+2*H-4000)==-4); eq("off: nothing near",s.off(T+H)==Long.MAX_VALUE);
  long n=T+2*H+29000; eq("new session after the cut",s.add(n)&&s.next(n)==T+2*H+H/2&&s.count()==3);
  Sessions r=new Sessions(); r.load(s.save(),n); eq("kept over a restart",r.save().equals(s.save())&&r.next(n)==s.next(n));
  r.load(s.save(),T+9*H); eq("old ones dropped",r.count()==0&&r.next(T+9*H)==0); r.load("x,,12,"+T,T); eq("broken text",r.count()==1);
  r.load(""+(T+H),T); eq("clock set back",r.count()==0); r.load(null,T); eq("no text",r.count()==0);
  Sessions z=new Sessions(); for(int i=0;i<235;i++) z.add(T+i*30000L); eq("two hours of zapping",z.count()==235&&z.next(T+2*H-1000)==T+2*H); } }

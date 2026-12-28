import salad.eggs.Eggs;
import java.util.Arrays;
class Odds {
 public static void main(String[] args){
  int[] counts=new int[6];
  for(int i=0;i<400;i++)counts[Eggs.pick(i).ordinal()]++;
  if(!Arrays.equals(counts,new int[]{200,100,50,25,16,9})) throw new AssertionError();
  System.out.println(Arrays.toString(Eggs.Shade.values())+" "+Arrays.toString(counts));
 }
}

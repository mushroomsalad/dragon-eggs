import java.util.Arrays;
import net.minecraft.nbt.CompoundTag;
import salad.eggs.EggOdds;
import salad.eggs.Eggs;
public class EggOddsTest {
 public static void main(String[] args){
  int[] buckets=new int[6];for(int roll=0;roll<400;roll++) buckets[EggOdds.pick(roll).ordinal()]++;
  if(!Arrays.equals(buckets,new int[]{200,100,50,25,16,9})) throw new AssertionError(Arrays.toString(buckets));
  for(int bad:new int[]{-1,400}){try{EggOdds.pick(bad);throw new AssertionError("accepted invalid roll");}catch(IllegalArgumentException expected){}}
  for(String bad:new String[]{"","0","-1","abc","2.4"})if(!EggOdds.validGeneration(bad).equals("?"))throw new AssertionError(bad);
  if(!EggOdds.validGeneration("007").equals("7"))throw new AssertionError();
  var counter=new Eggs.Counter();if(!counter.allocate().equals("2")||!counter.allocate().equals("3"))throw new AssertionError();
  var persisted=counter.save(new CompoundTag());var restored=Eggs.Counter.load(persisted);if(!restored.allocate().equals("4"))throw new AssertionError();
  System.out.println("Exact odds "+Arrays.toString(buckets)+"; first rematch generation 2; NBT persistence 3 -> 4; invalid generation guards passed.");
 }
}

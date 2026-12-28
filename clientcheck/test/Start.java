package test;
public class Start implements net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint{
 public void onPreLaunch(){try{net.minecraft.gametest.Main.main(new String[]{});Thread.sleep(90000);System.exit(9);}catch(Throwable t){t.printStackTrace();System.exit(7);}}
}

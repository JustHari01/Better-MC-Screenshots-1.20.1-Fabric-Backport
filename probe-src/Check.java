package probe;
import net.minecraft.network.chat.*;
import dev.gdlev.better_screenshots.client.*;
import dev.gdlev.better_screenshots.common.ScreenshotConfigData;
import com.mojang.blaze3d.platform.NativeImage;
import java.nio.file.Files;
public class Check implements net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint {
 static void check(boolean ok,String name){if(!ok)throw new AssertionError(name);}
 public void onPreLaunch(){try{
 net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();
 for(String n:new String[]{"Gui","KeyboardHandler","MouseHandler","PauseScreen","TitleScreen","Screenshot","Screen"}){
 String path=switch(n){case "Gui"->"gui.";case "PauseScreen","TitleScreen","Screen"->"gui.screens.";default->"";};
 var cl=Class.forName("net.minecraft.client."+path+n,false,getClass().getClassLoader());
 check(java.util.Arrays.stream(cl.getDeclaredMethods()).anyMatch(m->m.getName().contains("better_screenshots")),n);
 }
 var cfg=new ScreenshotConfigData();
 check(!cfg.uploadAutoUpload&&cfg.uploadProvider==ScreenshotConfigData.UploadProvider.DISABLED,"defaults");
 var game=Files.createTempDirectory(java.nio.file.Path.of("."),"probe");
 var dir=Files.createDirectory(game.resolve("screenshots"));
 var png=dir.resolve("first.png");
 try(var image=new NativeImage(2,2,true)){
 for(int y=0;y<2;y++)for(int x=0;x<2;x++)image.setPixelRGBA(x,y,0xff336699);
 image.writeToFile(png.toFile());
 var sample=ScreenshotGalleryScreen.class.getDeclaredMethod("sampleBilinearArgb",NativeImage.class,float.class,float.class);
 sample.setAccessible(true);
 check((int)sample.invoke(null,image,0.5f,0.5f)==0xff336699,"sampling");
 }
 var later=Files.copy(png,dir.resolve("second.png"));
 var link=Component.literal("first.png").withStyle(s->s.withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE,png.toAbsolutePath().toString())));
 check(SavedCapture.resolve(game.toFile(),Component.translatable("screenshot.success",link)).equals(png.toFile().getCanonicalFile()),"selection");
 check(SavedCapture.resolve(game.toFile(),Component.translatable("screenshot.failure",link))==null,"failure");
 check(SavedCapture.resolve(dir.toFile(),Component.translatable("screenshot.success",link))==null,"outside");
 Files.delete(later);Files.delete(png);Files.delete(dir);Files.delete(game);
 System.out.println("PASS seven client mixins, upload off, thumbnail pixels, correct PNG, failed save and path rejection");
 Runtime.getRuntime().halt(0);
 }catch(Throwable t){t.printStackTrace();Runtime.getRuntime().halt(1);}}
}

"""Compile production IME recovery logic against isolated window and editor doubles."""
from pathlib import Path
import tempfile, subprocess
java = Path('versions/unobfuscated-26.3/java/com/cheatprogram/util/ImeSupport.java').resolve()
stubs = {
    'net.minecraft.client.gui.components.events.GuiEventListener': 'public interface GuiEventListener {}',
    'net.minecraft.client.gui.components.events.ContainerEventHandler': '''
public interface ContainerEventHandler extends GuiEventListener {
    GuiEventListener getFocused();
    java.util.List<GuiEventListener> children();
}''',
    'net.minecraft.client.gui.components.EditBox': '''
public class EditBox implements net.minecraft.client.gui.components.events.GuiEventListener {
    public boolean show=true, focused=true;
    public boolean isVisible(){return show;}
    public boolean canConsumeInput(){return focused;}
}''',
    'com.cheatprogram.gui.GuiBase': '''
public class GuiBase implements net.minecraft.client.gui.components.events.GuiEventListener {
    public boolean typing;
    public boolean isTyping(){return typing;}
}''',
    'com.cheatprogram.gui.ProxyTextScreen': '''
public class ProxyTextScreen implements net.minecraft.client.gui.components.events.GuiEventListener {
    public boolean typing;
    public boolean editingText(){return typing;}
}''',
    'org.lwjgl.sdl.SDLKeyboard': '''
public class SDLKeyboard {
    public static boolean active, fail;
    public static int calls;
    public static long focus=1;
    public static long SDL_GetKeyboardFocus(){return focus;}
    public static boolean SDL_TextInputActive(long win){return active;}
    public static boolean SDL_StartTextInput(long win){calls++; return active=!fail;}
}''',
    'net.minecraft.client.Minecraft': '''
import net.minecraft.client.gui.components.events.GuiEventListener;
import org.lwjgl.sdl.SDLKeyboard;
public class Minecraft {
    public static Minecraft mc = new Minecraft();
    public static Minecraft getInstance(){return mc;}
    public Minecraft gui=this;
    public boolean cached, active=true;
    public Object overlay, owner;
    public GuiEventListener screen;
    public int starts;
    public GuiEventListener screen(){return screen;}
    public Object overlay(){return overlay;}
    public boolean isWindowActive(){return active;}
    public Minecraft getWindow(){return this;}
    public long handle(){return 1;}
    public Minecraft textInputManager(){return this;}
    public void startTextInput(Object o){starts++; owner=o; if(!cached) SDLKeyboard.SDL_StartTextInput(1); cached=true;}
}''',
    'test.Check': '''
import com.cheatprogram.util.ImeSupport;
import com.cheatprogram.gui.*;
import net.minecraft.client.gui.components.events.*;
import net.minecraft.client.gui.components.EditBox;
import static net.minecraft.client.Minecraft.mc;
import org.lwjgl.sdl.SDLKeyboard;
import java.util.List;
public class Check {
    record Parent(GuiEventListener getFocused,List<GuiEventListener> children) implements ContainerEventHandler {}
    static void test(int starts, int calls) {
        ImeSupport.tick();
        if(mc.starts!=starts || SDLKeyboard.calls!=calls) throw new AssertionError("starts="+mc.starts+" calls="+SDLKeyboard.calls+" expected "+starts+","+calls);
    }
    public static void main(String[] args) {
        test(0,0);
        EditBox box=new EditBox();
        mc.screen=new Parent(new Parent(box,List.of(box)),List.of());
        mc.active=false; test(0,0); mc.active=true;
        mc.overlay=new Object(); test(0,0); mc.overlay=null;
        SDLKeyboard.focus=2; test(0,0); SDLKeyboard.focus=1;
        box.show=false; test(0,0); box.show=true;
        box.focused=false; test(0,0); box.focused=true;
        test(1,1); test(1,1);
        if(mc.owner!=box) throw new AssertionError("wrong owner");
        SDLKeyboard.active=false; test(2,2); test(2,2);
        SDLKeyboard.active=false; mc.screen=new Parent(null,List.of(box)); test(3,3);
        SDLKeyboard.active=false; GuiBase page=new GuiBase(); mc.screen=page; test(3,3);
        page.typing=true; test(4,4); test(4,4);
        SDLKeyboard.active=false; ProxyTextScreen proxy=new ProxyTextScreen(); mc.screen=proxy; test(4,4);
        proxy.typing=true; test(5,5); test(5,5);
        if(mc.owner!=proxy) throw new AssertionError("wrong proxy");
        SDLKeyboard.active=false; SDLKeyboard.fail=true; test(6,6); test(6,6);
        System.out.println("SDL_IME_PASS focus / overlay / editability / native owner / cached enabled but inactive / creative search / page and proxy / active session untouched / cooldown");
    }
}'''
}
with tempfile.TemporaryDirectory() as raw:
    root=Path(raw)
    sources=[java]
    for key,body in stubs.items():
        package, name=key.rsplit('.',1)
        path=root/(name+'.java')
        path.write_text('package '+package+';\n'+body, 'utf-8')
        sources.append(path)
    subprocess.run(['javac','-proc:none','--release','25','-d',root,*sources],check=True)
    subprocess.run(['java','-cp',root,'test.Check'],check=True)

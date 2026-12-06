package org.example.launcher;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import javax.imageio.ImageIO;
import static org.junit.jupiter.api.Assertions.*;

class LauncherAccountsTest {
    @TempDir Path home;
    private static final String A="01234567-89ab-cdef-0123-456789abcdef", B="11234567-89ab-cdef-0123-456789abcdef";
    private void saved(String file,String name,String uuid)throws Exception {
        Path target=home.resolve("accounts").resolve(file);Files.createDirectories(target.getParent());
        Files.writeString(target,"{\"minecraftProfile\":{\"name\":\""+name+"\",\"id\":\""+uuid+"\"}}");
    }
    @Test void existingAccountsCanBeSelectedAndSelectionSurvivesRestart()throws Exception {
        saved("legacy.json","Zed",A.replace("-",""));saved("alex.json","Alex",B);
        saved("broken.json","",A);Files.writeString(home.resolve("accounts/bad.json"),"broken");
        var store=new LauncherAccounts(home,file->{throw new AssertionError("Listing must never authenticate");});
        var snapshot=store.load();assertEquals(List.of("Alex","Zed"),snapshot.entries().stream().map(LauncherAccounts.Entry::name).toList());
        store.select(snapshot.entries().getLast());
        assertEquals("Zed",store.load().selected().name());
        assertEquals("legacy.json",Files.readString(home.resolve("active-account.path")));
        assertEquals(A,store.load().selected().uuid());
        assertThrows(java.io.IOException.class,()->store.select(new LauncherAccounts.Entry("../outside.json","Invalid",A)));
    }
    @Test void addingAccountReusesItsExistingIdentityAndSelectsIt()throws Exception {
        saved("legacy-name.json","OldName",A);saved("alex.json","Alex",B);
        var store=new LauncherAccounts(home,file->{
            assertFalse(Files.exists(file),"New sign-in must receive a nonexistent store file");
            Files.writeString(file,"{\"minecraftProfile\":{\"name\":\"NewName\",\"id\":\""+A+"\"}}");
            return new AuthResult("NewName",A,"fixture-token","fixture-xuid");
        });
        var snapshot=store.addMicrosoftAccount();
        assertEquals(2,snapshot.entries().size());assertEquals("NewName",snapshot.selected().name());
        assertEquals("legacy-name.json",snapshot.selected().fileName());
        try(var files=Files.list(home.resolve("accounts"))){assertEquals(2,files.count());}
    }
    @Test void cancelledSignInPreservesSelectionAndDeletesPartialCredentials()throws Exception {
        saved("alex.json","Alex",B);
        var store=new LauncherAccounts(home,file->{Files.writeString(file,"partial");throw new java.util.concurrent.CancellationException();});
        store.select(store.load().selected());
        assertThrows(java.util.concurrent.CancellationException.class,store::addMicrosoftAccount);
        assertEquals("Alex",store.load().selected().name());
        try(var files=Files.list(home.resolve("accounts"))){assertEquals(1,files.count());}
    }
    @Test void failedSelectedAccountDoesNotTryAnotherSavedAccount()throws Exception {
        saved("one.json","One",A);saved("two.json","Two",B);
        var attempted=new ArrayList<String>();
        var store=new LauncherAccounts(home,file->{attempted.add(file.getFileName().toString());throw new java.io.IOException("Expired");});
        store.select(store.load().entries().getLast());
        assertThrows(java.io.IOException.class,()->store.authenticate(store.load().selected()));
        assertEquals(List.of("two.json"),attempted);assertEquals("Two",store.load().selected().name());
    }
    @Test void popupOpensAboveTheNameAndActionsDoNotLaunchTheGame()throws Exception {
        SwingUtilities.invokeAndWait(()->{
            var one=new LauncherAccounts.Entry("one.json","BlackArcadia",A);
            var two=new LauncherAccounts.Entry("two.json","Alex",B);
            int[] actions={0,0};
            LauncherPanel panel=new LauncherPanel(()->fail("Switching an account must not launch"),()->{});
            panel.accounts(new LauncherAccounts.Snapshot(List.of(one,two),one),entry->{assertEquals(two,entry);actions[0]++;},()->actions[1]++);
            panel.state(new LauncherSession.State(LauncherSession.Phase.READY,"Ready to play",100));
            panel.setSize(1120,720);layout(panel);
            LauncherAccountPicker picker=(LauncherAccountPicker)named(panel,"account-switcher");
            JPopupMenu menu=picker.menu();Point offset=picker.popupOffset();
            assertTrue(offset.y+menu.getPreferredSize().height<0);
            ((JMenuItem)named(menu,"account-two.json")).doClick(0);
            ((JMenuItem)named(menu,"add-microsoft-account")).doClick(0);
            assertArrayEquals(new int[]{1,1},actions);
            panel.accountBusy(true);assertFalse(picker.isEnabled());assertFalse(panel.playEnabled());
            panel.accountBusy(false);assertTrue(picker.isEnabled());assertTrue(panel.playEnabled());
            try {
                for(int width:new int[]{1120,860}) {
                    panel.setSize(width,width==1120?720:560);layout(panel);
                    render(panel,picker,picker.menu(),"account-picker-"+width+".png");
                }
                panel.accounts(new LauncherAccounts.Snapshot(List.of(),null),entry->{},()->{});
                render(panel,picker,picker.menu(),"account-picker-empty.png");
            } catch(Exception error){throw new RuntimeException(error);}
            panel.state(new LauncherSession.State(LauncherSession.Phase.LAUNCHING,"Starting Minecraft",100));
            assertFalse(picker.isEnabled());
        });
    }
    private static void render(LauncherPanel panel,LauncherAccountPicker picker,JPopupMenu menu,String file)throws Exception {
        menu.setSize(menu.getPreferredSize());layout(menu);
        Point origin=SwingUtilities.convertPoint(picker,0,0,panel),offset=picker.popupOffset();
        assertTrue(origin.y+offset.y>=0,"Popup must fit above the account button");
        BufferedImage image=new BufferedImage(panel.getWidth(),panel.getHeight(),BufferedImage.TYPE_INT_RGB);
        Graphics2D g=image.createGraphics();panel.printAll(g);g.translate(origin.x+offset.x,origin.y+offset.y);menu.printAll(g);g.dispose();
        Path directory=Path.of("build/reports/launcher");Files.createDirectories(directory);ImageIO.write(image,"png",directory.resolve(file).toFile());
    }
    private static void layout(Container parent){parent.doLayout();for(Component child:parent.getComponents())if(child instanceof Container c)layout(c);}
    private static Component named(Container parent,String name){for(Component child:parent.getComponents()){if(name.equals(child.getName()))return child;if(child instanceof Container c){Component found=named(c,name);if(found!=null)return found;}}return null;}
}

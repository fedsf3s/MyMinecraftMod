package ru.tuuxx.maniac.client;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
public class ManiacLobbyScreen extends Screen {
 public ManiacLobbyScreen(){super(Text.literal("Maniac - Lobby"));}
 public void render(DrawContext context,int mouseX,int mouseY,float delta){
  this.renderBackground(context,mouseX,mouseY,delta);
  int cx=this.width/2;
  context.drawCenteredTextWithShadow(this.textRenderer,"MANIAC",cx,this.height/2-54,0xFF3333);
  context.drawCenteredTextWithShadow(this.textRenderer,"Lobby prototype",cx,this.height/2-30,0xFFFFFF);
  context.drawCenteredTextWithShadow(this.textRenderer,"Bots and round system are not implemented yet.",cx,this.height/2,0xDDDDDD);
  context.drawCenteredTextWithShadow(this.textRenderer,"Press ESC to close",cx,this.height/2+28,0xAAAAAA);
  super.render(context,mouseX,mouseY,delta);
 }
 public boolean shouldPause(){return false;}
}

package railtrip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
public final class Panel extends Screen {
 private final String[] labels={"Скорость","Рельеф","Рубка целиком","Убирать мобов","Мосты","Тоннели","Свет","Ограда","Путь вперёд","Искры"};
 private final String[][] choices={{"Тихий ход","Обычная","Быстрая"},{"Ровно","По земле"},null,null,null,null,{"Авто","Море","Охра","Жемчуг","Выкл"},{"Выкл","Ель","Дуб","Вишня","По биому"},{"3 блока","5 блоков","9 блоков"},null};
 private final Button[] toggles=new Button[10];
 private final Screen parent;
 public Panel(){this(null);}
 public Panel(Screen parent){super(Component.literal("RailTrip 1.6.1"));this.parent=parent;}
 @Override public void onClose(){minecraft.gui.setScreen(parent);}
 private Component text(int i){
  int v=Options.get(i);
  String value=choices[i]==null?(v==1?"Вкл":"Выкл"):choices[i][v];
  return Component.literal(labels[i]+"  "+(value.equals("Выкл")?"§7":"§b")+value);
 }
 @Override protected void init(){
  int left=width/2-151,top=height/2-56;
  for(int i=0;i<10;i++){
   final int k=i;
   toggles[i]=addRenderableWidget(Button.builder(text(i),b->{Options.change(k);b.setMessage(text(k));}).bounds(left+i%2*153,top+i/2*23,149,20).build());
  }
  addRenderableWidget(Button.builder(Component.literal("Сбросить"),b->{Options.change(-1);for(int i=0;i<10;i++)toggles[i].setMessage(text(i));}).bounds(left,top+122,104,20).build());
  addRenderableWidget(Button.builder(Component.literal("Готово"),b->onClose()).bounds(left+109,top+122,193,20).build());
 }
 @Override public void extractRenderState(GuiGraphicsExtractor g,int x,int y,float t){
  super.extractRenderState(g,x,y,t);
  g.centeredText(font,title,width/2,height/2-87,0xff85f5de);
  g.centeredText(font,"Компас в руке включает автопрокладку",width/2,height/2-72,0xffeeeeee);
 }
}


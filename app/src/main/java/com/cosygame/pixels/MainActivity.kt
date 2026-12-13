package com.cosygame.pixels

import android.Manifest
import android.app.*
import android.content.*
import android.os.*
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.YearMonth
import kotlin.random.Random

private val cream=Color(0xFFF8F0E2)
private val sage=Color(0xFF526C55)
private val ink=Color(0xFF343C32)
private val palette=mapOf('.' to 0xFFE9DFCD,'R' to 0xFFC85C58,'G' to 0xFF78966B,'Y' to 0xFFE9BE63,'W' to 0xFFFFF8E8,'B' to 0xFF7696B2,'S' to 0xFF94694D,'P' to 0xFFB48AAD,'O' to 0xFFE69A62,'K' to 0xFF3B4148,'N' to 0xFF3B496D)
private val art=listOf(
"..RR../.RRRR./RWRRWR/..SS..",
".R..R./RRRRRR/.RRRR./..RR..",
"YYOOYY/YOOOOY/PPPPPP/BBBBBB",
"..PP../.PYYP./..GG../.GGGG.",
".GGGG./RRRRRR/.RYRR./..RR..",
"..RR../.RRRR./YWYYWY/YYSSYY",
"..W.../.WWW.W/GGGGGG/SSSSSS",
"NYNNWN/NYYNNN/NNNYNN/NNNNNN",
"..GG../.OOOO./OOYOOO/.OOOO.",
".WWWW./WWKWKW/WWWWWW/WW.WWW",
"..S.S./.WWWW./.SSSWS/.SSSS.",
"..GG../.GYGG./GGRGGG/..SS..",
".S..S./SSSSSS/SKSSKS/.SWW S.".replace(" ",""),
"..YY../.YYYY./YYKYYY/.OOOO.",
"..BB../.BBBB./BBWWBB/..BB..",
"..PP../.PPPP./PPKKPP/.P..P.",
"..WW../.WWWW./.WKKW./..OO..",
".GGGG./GGYGGG/.GGGG./..SS..",
".Y..Y./.YYYY./YYYYYY/.Y..Y.",
"..OO../.OOOO./OOWWOO/..OO..",
".B..B./BBWWBB/.BBBB./..BB..",
"..SS../.SSSS./SWSSWS/SSSSSS",
"..RR../.RYYR./RRRRRR/.GGGG.",
"WW..WW/.WWWW./..WW../..WW.."
).map{it.replace("/","")} + listOf(
 ".O..O.OOOOOOOKOOKO.OWWO.", // Cat
 ".W..W..WWWW.WKWWKW.WPPW.", // Bunny
 ".K..K.WWWWWWWKKKKW.WWWW.", // Panda
 "O....OOOOOOOWKOOKW.WWKW.", // Fox
 ".G..G.GGGGGGGKGGKG.GYYG.", // Frog
 "..KK...KKKK..WKKW..OWWO.", // Penguin
 ".S..S.SSSSSSSKSSKS.SYYS.", // Bear
 "..YY...YYKYOYYYYY..OOOO.", // Duck
 "..G...G.G.GGGGGGG...SS..", // Cactus
 ".P.P...PPPP...GG...GGSG.", // Tulip
 "..YY...YSSY...YY...GGGG.", // Sunflower
 ".GG.G.GGGGGG.G.GG...SS..", // Monstera
 ".P.PP...PP...GGGG...SS..", // Lavender
 ".G..G.GGGGGG.GGGG..SSSS.", // Succulent
 "..WW...WYYW...GG...GGGG.", // Daisy
 ".GGGG.GGGGGG..SS...SSSS.", // Bonsai
 "..W.W..SSSS.WWWWWB.BBBB.", // Tea cup
 "RRRRR.YYYYYY.GGGGGBBBBBB", // Books
 "..Y.....O.....WW...SWWS.", // Candle
 "..YY...YYYY...SS...SSSS.", // Lamp
 ".PPPP.PPWPPPPPPWPP.PPPPW", // Yarn
 "SSSSSSSBNWBSSSSSSSSBBBBS", // Window
 ".W.W...RRRR.RRRRWR.RRRR.", // Mug
 "..RR...RRRR.SYYWYSSSBBSS", // Cozy house
 "..PP...PPPP.WWWWWW.SSSS.", // Cupcake
 ".SSSS.SSRRSSSR..RS.SSSS.", // Donut
 ".GGGG.RRWRRR.RRWR...RR..", // Strawberry
 "..PP...PPPP...SS....SS..", // Ice cream
 ".SSSS.SKSSKSSSKSSS.SSSS.", // Cookie
 "..GG...G..G.RR..RRRR..RR", // Cherry
 ".SSSS.SYYYYSSYWWYS.SSSS.", // Toast
 "..Y.....R...WWWWWWPPPPPP", // Cake
 "NNWNNNNWWNNYNWWWNNNNWWNN", // Moon
 "BBBBBBBWBWBBBBWBWBGGGGGG", // Rain
 ".RRRR.ROOOOROY..YOGG..GG", // Rainbow
 "..W....WGW..GGGGGGSSSSSS", // Mountain
 "BBBBBBBBGGBBBYYYYBBBBBBB", // Island
 "YYOOYYYOOOOYPPPPPPBBBBBB", // Sunset
 "..WW...WWWW.WWWWWWBBBBBB", // Cloud
 "..Y...YYYYYY.YYYY.Y....Y", // Star
 ".WWWW.WKWKWWWWWWWWW.W.WW", // Ghost
 "..SS....WW...PPPP..PYYP.", // Potion
 "..PP...PWP...PPPP...PP..", // Crystal
 "P....PPP..PP.PYYP...YY..", // Fairy wings
 "..RR...RWRR.RRRRRR..SS..", // Mushroom
 "YY....YYW.....SS.....SS.", // Moon wand
 ".YYYY.SSSSSSSSYYSSSSSSSS", // Treasure
 ".PPPP.PPYYPPPPWWPP.SSSS.", // Magic book
)
private val themes = linkedMapOf(
 "Surprise me" to art.indices.toList(),
 "Cute animals" to (24 until 32).toList(),
 "Plants & flowers" to (32 until 40).toList(),
 "Cozy objects" to (40 until 48).toList(),
 "Sweet treats" to (48 until 56).toList(),
 "Sky & nature" to (56 until 64).toList(),
 "Little magic" to (64 until 72).toList()
)
private fun monthKey()=YearMonth.now().toString()
private fun week()=((LocalDate.now().dayOfMonth-1)/7).coerceAtMost(3)
class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);enableEdgeToEdge()
 if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS),1)
 setContent { MaterialTheme(colorScheme=if(isSystemInDarkTheme()) darkColorScheme(primary=Color(0xFFB4CCA8)) else lightColorScheme(primary=sage,background=cream,surface=cream,onSurface=ink)){ Cozy(this) } }
 }
}
private class Store(val context:Context){
 val p=context.getSharedPreferences("cosy",0)
 fun key(h:String,w:Int,m:String=monthKey())="time|"+m+"|"+h+"|"+w
 fun seconds(h:String,w:Int,m:String=monthKey())=p.getLong(key(h,w,m),0)
 fun add(h:String,w:Int,m:String,s:Long){if(s>0)p.edit().putLong(key(h,w,m),seconds(h,w,m)+s).apply()}
 fun theme(m:String)=p.getString("monthlyTheme|"+m,"Surprise me") ?: "Surprise me"
 fun setTheme(m:String,t:String){p.edit().putString("monthlyTheme|"+m,t).remove("monthlyArt|"+m).apply()}
 fun roster(m:String,hobbies:List<String>):List<String>{
 val k="monthlyRoster|"+m
 val old=p.getString(k,null)?.split("|")?.filter{it.isNotBlank()}
 val logged=hobbies.filter{h->(0..3).any{seconds(h,it,m)>0}}
 val list=if(m==monthKey())hobbies else (old?:hobbies).union(logged).toList()
 if(old!=list)p.edit().putString(k,list.joinToString("|")).apply()
 return list
 }
 fun counts(h:String,m:String)=(0..3).map{(seconds(h,it,m)/1800).coerceIn(0,6).toInt()}
 fun completed(hobbies:List<String>,m:String)=hobbies.sumOf{counts(it,m).sum()}
 fun picture(m:String):String{
 val k="monthlyArt|"+m
 val old=p.getInt(k,-1)
 if(old in art.indices)return art[old]
 val pool=themes[theme(m)]?:art.indices.toList()
 val seed=if(p.contains("artSeed"))p.getInt("artSeed",0) else Random.nextInt().also{p.edit().putInt("artSeed",it).apply()}
 val n=pool[Random(seed xor m.hashCode()).nextInt(pool.size)]
 p.edit().putInt(k,n).apply()
 return art[n]
 }

}
@Composable private fun PixelArt(pattern:String,counts:List<Int>,modifier:Modifier=Modifier){
 Canvas(modifier.aspectRatio(1.5f).semantics{contentDescription="Pixel art: "+counts.sum()+" of 24 pixels revealed"}){
 val w=size.width/6;val h=size.height/4
 for(i in 0 until 24){val visible=i%6<counts[i/6];drawRect(if(visible)Color(palette[pattern.getOrElse(i){'.'}]?:0xFFE9DFCD) else Color(0xFFB7AD9D).copy(alpha=.20f),Offset(i%6*w+1,i/6*h+1),Size((w-2).coerceAtLeast(0f),(h-2).coerceAtLeast(0f)))}
 }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun Cozy(ctx:Context){
 val store=remember{Store(ctx)}
 var hobbies by remember{mutableStateOf(store.p.getString("hobbies","Guitar|Reading|Fitness|Sketching")!!.split("|"))}
 var hobby by remember{mutableStateOf(hobbies.first())}
 var page by remember{mutableIntStateOf(0)}
 var month by remember{mutableStateOf(YearMonth.now())}
 var refresh by remember{mutableIntStateOf(0)}
 var mode by remember{mutableStateOf("Pixel")}
 var running by remember{mutableStateOf(false)}
 var elapsed by remember{mutableLongStateOf(0)}
 var anchor by remember{mutableLongStateOf(0)}
 var base by remember{mutableLongStateOf(0)}
 var sessionMonth by remember{mutableStateOf(monthKey())}
 var sessionWeek by remember{mutableIntStateOf(week())}
 var credited by remember{mutableLongStateOf(0)}
 var addDialog by remember{mutableStateOf(false)}
 var themeMonth by remember{mutableStateOf<String?>(null)}
 var night by remember{mutableStateOf(store.p.getBoolean("nightRoom",false))}
 var name by remember{mutableStateOf("")}
 val duration=when(mode){"Pixel"->1800L;"Focus"->1500L;"Break"->300L;else->Long.MAX_VALUE}
 fun stopService(){ctx.stopService(Intent(ctx,TimerService::class.java))}
 fun credit(){if(mode!="Break"){store.add(hobby,sessionWeek,sessionMonth,elapsed-credited);credited=elapsed;refresh++}}
 LaunchedEffect(running){while(running){elapsed=(base+(SystemClock.elapsedRealtime()-anchor)/1000).coerceAtMost(duration);credit();if(elapsed>=duration){running=false;stopService();notifyDone(ctx,mode);break};delay(500)}}
 val labels=listOf("Calendar","Cozy corner","Collection")
 @Composable fun nav(i:Int){Text(labels[i],fontSize=12.sp)}
 @Composable fun monthArt(m:String,people:List<String>){
 val done=remember(refresh,m,people){store.completed(people,m)}
 val total=(people.size*24).coerceAtLeast(1)
 val fraction=done.toFloat()/total
 val pattern=remember(refresh,m){store.picture(m)}
 Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally){
 MonthlyArt(pattern,m,fraction,Modifier.widthIn(max=360.dp).fillMaxWidth())
 Spacer(Modifier.height(8.dp))
 Text("Progress: "+String.format(Locale.US,"%.1f%%",fraction*100),style=MaterialTheme.typography.titleLarge)
 LinearProgressIndicator(progress={fraction.coerceIn(0f,1f)},modifier=Modifier.fillMaxWidth().padding(vertical=8.dp))
 Text("$done / $total half-hour checks · "+String.format(Locale.US,"%.1f",done/2.0)+" hours",style=MaterialTheme.typography.bodySmall)
 }
 }
 @Composable fun sheet(m:String,people:List<String>){
 Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(10.dp)){
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
 Text("Hobby task sheet",Modifier.weight(1f),style=MaterialTheme.typography.titleLarge)
 TextButton(onClick={addDialog=true}){Text("+ Hobby")}
 }
 Text("Each check = 30 minutes · 3 hours/week",style=MaterialTheme.typography.bodySmall)
 people.forEach{h->
 val counts=remember(refresh,m,h){store.counts(h,m)}
 ElevatedCard(Modifier.fillMaxWidth()){
 Column(Modifier.padding(12.dp)){
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
 Text(h,Modifier.weight(1f),style=MaterialTheme.typography.titleMedium)
 Text(String.format(Locale.US,"%.1f / 12 h",counts.sum()/2.0))
 }
 Row(Modifier.fillMaxWidth().padding(top=8.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){
 counts.forEachIndexed{w,n->Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally){
 Text("W"+(w+1),style=MaterialTheme.typography.labelSmall)
 RepeatChecks(n,Modifier.fillMaxWidth())
 }}
 }
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.End){
 TextButton(enabled=!running,onClick={if(hobby!=h){elapsed=0;credited=0};hobby=h;page=1}){Text("Timer")}
 TextButton(enabled=m==monthKey(),onClick={store.add(h,week(),m,1800);refresh++}){Text("+ 30 min")}
 }
 }
 }
 }
 }
 }
 @Composable fun timerPanel(){
 ElevatedCard(Modifier.fillMaxWidth()){
 Column(Modifier.padding(14.dp),horizontalAlignment=Alignment.CenterHorizontally){
 Text("Your quiet time",style=MaterialTheme.typography.titleMedium)
 Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)){hobbies.forEach{h->FilterChip(selected=h==hobby,onClick={hobby=h;elapsed=0;credited=0},label={Text(h)},enabled=!running)}}
 Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf("Pixel","Focus","Free","Break").forEach{m->FilterChip(selected=mode==m,onClick={mode=m;elapsed=0;credited=0},label={Text(m)},enabled=!running)}}
 val shown=if(mode=="Free")elapsed else (duration-elapsed).coerceAtLeast(0)
 Text("%02d:%02d".format(shown/60,shown%60),fontSize=54.sp,fontFamily=FontFamily.Monospace)
 Text(if(mode=="Break")"Rest for five minutes" else "Every 30 minutes reveals more of your picture",style=MaterialTheme.typography.bodySmall)
 Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){
 Button(onClick={if(running){elapsed=(base+(SystemClock.elapsedRealtime()-anchor)/1000).coerceAtMost(duration);credit();running=false;stopService()}else{if(elapsed>=duration){elapsed=0;credited=0};if(elapsed==0L){sessionMonth=monthKey();sessionWeek=week()};base=elapsed;anchor=SystemClock.elapsedRealtime();running=true;ctx.startForegroundService(Intent(ctx,TimerService::class.java).putExtra("label",hobby+" · "+mode))}}){Text(if(running)"Pause" else if(elapsed>0)"Resume" else "Start")}
 OutlinedButton(onClick={if(running)elapsed=(base+(SystemClock.elapsedRealtime()-anchor)/1000).coerceAtMost(duration);running=false;credit();stopService();elapsed=0;credited=0}){Text("Reset")}
 }
 val done=remember(refresh,hobbies){store.completed(hobbies,monthKey())}
 Text("Monthly artwork · $done / "+(hobbies.size*24)+" checks",style=MaterialTheme.typography.labelMedium)
 }
 }
 }
 @Composable fun content(){
 Column(Modifier.fillMaxSize().padding(horizontal=16.dp,vertical=10.dp)){
 Text(when(page){0->"A Life in Pixels";1->"The Cozy Corner";else->"Your collection"},style=MaterialTheme.typography.headlineMedium,fontFamily=FontFamily.Serif)
 Text(when(page){0->"One little masterpiece each month.";1->"A quiet room for the things you love.";else->"Twelve months, twelve pictures."},style=MaterialTheme.typography.bodyMedium)
 Spacer(Modifier.height(12.dp))
 if(page==0 || page==2){
 Row(verticalAlignment=Alignment.CenterVertically){TextButton(onClick={month=if(page==2)month.minusYears(1) else month.minusMonths(1)}){Text("‹ Previous")};Text(if(page==2)month.year.toString() else month.format(DateTimeFormatter.ofPattern("MMMM yyyy")),Modifier.weight(1f),style=MaterialTheme.typography.titleMedium);TextButton(onClick={month=if(page==2)month.plusYears(1) else month.plusMonths(1)}){Text("Next ›")}}
 if(page==0){
 val m=month.toString()
 val people=remember(m,hobbies){store.roster(m,hobbies)}
 val done=remember(refresh,m,people){store.completed(people,m)}
 BoxWithConstraints(Modifier.fillMaxSize()){
 if(maxWidth>=720.dp){
 Row(Modifier.fillMaxSize(),horizontalArrangement=Arrangement.spacedBy(24.dp)){
 Column(Modifier.weight(1f).verticalScroll(rememberScrollState())){
 monthArt(m,people)
 TextButton(onClick={themeMonth=m},enabled=done==0){Text("Theme: "+store.theme(m))}
 }
 Column(Modifier.weight(1f).verticalScroll(rememberScrollState())){sheet(m,people)}
 }
 }else{
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),horizontalAlignment=Alignment.CenterHorizontally){
 monthArt(m,people)
 TextButton(onClick={themeMonth=m},enabled=done==0){Text("Theme: "+store.theme(m))}
 sheet(m,people)
 }
 }
 }
 }else{
 LazyVerticalGrid(columns=GridCells.Adaptive(220.dp),verticalArrangement=Arrangement.spacedBy(12.dp),horizontalArrangement=Arrangement.spacedBy(12.dp)){
 items((1..12).toList()){n->
 val m=YearMonth.of(month.year,n).toString()
 val people=remember(m,hobbies){store.roster(m,hobbies)}
 ElevatedCard(Modifier.fillMaxWidth()){
 Column(Modifier.padding(12.dp)){
 Text(YearMonth.parse(m).format(DateTimeFormatter.ofPattern("MMMM")),style=MaterialTheme.typography.titleMedium)
 monthArt(m,people)
 }
 }
 }
 }
 }
 }else{
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
 Text(if(night)"Moonlit study" else "Afternoon study",Modifier.weight(1f),style=MaterialTheme.typography.titleMedium)
 TextButton(onClick={night=!night;store.p.edit().putBoolean("nightRoom",night).apply()}){Text(if(night)"Daylight" else "Nightfall")}
 }
 BoxWithConstraints(Modifier.fillMaxSize()){
 if(maxWidth>=720.dp){
 Row(Modifier.fillMaxSize(),horizontalArrangement=Arrangement.spacedBy(16.dp),verticalAlignment=Alignment.CenterVertically){
 Box(Modifier.weight(1.1f)){CozyRoom(night,running,Modifier.fillMaxWidth().aspectRatio(.86f))}
 Column(Modifier.weight(1f).verticalScroll(rememberScrollState())){timerPanel()}
 }
 }else{
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
 CozyRoom(night,running,Modifier.fillMaxWidth().aspectRatio(1.05f))
 timerPanel()
 }
 }
 }
 }
 }
 }
 BoxWithConstraints(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)){
 if(maxWidth>=600.dp){Row(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)){NavigationRail{labels.indices.forEach{i->NavigationRailItem(selected=page==i,onClick={page=i},icon={Text(listOf("▦","◷","◇")[i],fontSize=24.sp)},label={nav(i)})}};Box(Modifier.weight(1f)){content()}}}
 else Scaffold(bottomBar={NavigationBar{labels.indices.forEach{i->NavigationBarItem(selected=page==i,onClick={page=i},icon={Text(listOf("▦","◷","◇")[i],fontSize=24.sp)},label={nav(i)})}}}){padding->Box(Modifier.padding(padding)){content()}}
 }
 themeMonth?.let{m->
 AlertDialog(onDismissRequest={themeMonth=null},title={Text("Monthly artwork theme")},text={
 Column(Modifier.heightIn(max=420.dp).verticalScroll(rememberScrollState())){
 Text("Choose a theme before your first check. The picture remains a mystery.",style=MaterialTheme.typography.bodyMedium)
 themes.keys.forEach{label->
 Row(Modifier.fillMaxWidth().clickable{store.setTheme(m,label);refresh++;themeMonth=null}.padding(vertical=6.dp),verticalAlignment=Alignment.CenterVertically){
 RadioButton(selected=store.theme(m)==label,onClick={store.setTheme(m,label);refresh++;themeMonth=null})
 Text(label,Modifier.weight(1f))
 }
 }
 }
 },confirmButton={TextButton(onClick={themeMonth=null}){Text("Done")}})
 }
 if(addDialog)AlertDialog(onDismissRequest={addDialog=false},title={Text("A new hobby")},text={OutlinedTextField(value=name,onValueChange={name=it},label={Text("Hobby name")},singleLine=true)},confirmButton={TextButton(onClick={val clean=name.trim().replace("|","");if(clean.isNotEmpty()&&clean !in hobbies){hobbies=hobbies+clean;store.p.edit().putString("hobbies",hobbies.joinToString("|")).apply()};name="";addDialog=false}){Text("Add")}},dismissButton={TextButton(onClick={addDialog=false}){Text("Cancel")}})
}

@Composable private fun RepeatChecks(count:Int,modifier:Modifier=Modifier){
 Canvas(modifier.aspectRatio(1.5f).semantics{contentDescription="$count of six half-hour blocks"}){
 val cell=minOf(size.width/3,size.height/2)
 for(i in 0..5){
 val x=(i%3)*cell;val y=(i/3)*cell
 drawRoundRect(if(i<count)Color(0xFF719A79)else Color(0xFFB8C6B3).copy(alpha=.42f),Offset(x+2,y+2),Size((cell-4).coerceAtLeast(0f),(cell-4).coerceAtLeast(0f)),cornerRadius=androidx.compose.ui.geometry.CornerRadius(3f))
 if(i<count){drawLine(Color.White,Offset(x+cell*.23f,y+cell*.51f),Offset(x+cell*.43f,y+cell*.70f),cell*.09f);drawLine(Color.White,Offset(x+cell*.43f,y+cell*.70f),Offset(x+cell*.78f,y+cell*.30f),cell*.09f)}
 }
 }
}
@Composable private fun MonthlyArt(pattern:String,month:String,fraction:Float,modifier:Modifier=Modifier){
 val reveal=remember(month){(0 until 576).shuffled(Random(month.hashCode())).withIndex().associate{it.value to it.index}}
 Canvas(modifier.aspectRatio(1f).clip(RoundedCornerShape(14.dp)).semantics{contentDescription="Monthly mystery artwork, "+(fraction*100).toInt()+" percent revealed"}){
 val step=size.width/24f
 val limit=(fraction.coerceIn(0f,1f)*576).toInt()
 for(y in 0 until 24)for(x in 0 until 24){
 val i=y*24+x
 val col=when{
 x in 3..20 && y in 4..15 -> {
 val c=pattern.getOrElse(((y-4)/3)*6+(x-3)/3){'.'}
 if(c=='.')Color(0xFFE9F3E9) else Color(palette[c]?:0xFFE9DFCD)
 }
 y>=19 -> if((x+y)%7==0)Color(0xFF94B58A)else Color(0xFF74A48A)
 y>=16 -> if((x+y)%9==0)Color(0xFFBDD7C7)else Color(0xFFD4E7D8)
 (x==2||x==21)&&y in 6..8 -> Color(0xFFF1D690)
 (x==1||x==22)&&y==7 -> Color(0xFFF1D690)
 else -> Color(0xFFE9F3E9)
 }
 drawRect(if((reveal[i]?:576)<limit)col else Color(0xFF7DA387),Offset(x*step,y*step),Size(step+.3f,step+.3f))
 }
 }
}
@Composable private fun CozyRoom(night:Boolean,running:Boolean,modifier:Modifier=Modifier){
 Canvas(modifier.clip(RoundedCornerShape(20.dp)).semantics{contentDescription="Wooden study with books, window, plants and a sleeping cat"}){
 val sx=size.width/100f;val sy=size.height/100f
 fun r(x:Float,y:Float,w:Float,h:Float,c:Long){drawRect(Color(c),Offset(x*sx,y*sy),Size(w*sx,h*sy))}
 fun poly(c:Long,vararg pts:Pair<Float,Float>){val p=Path();pts.forEachIndexed{i,v->if(i==0)p.moveTo(v.first*sx,v.second*sy)else p.lineTo(v.first*sx,v.second*sy)};p.close();drawPath(p,Color(c))}
 fun line(x:Float,y:Float,x2:Float,y2:Float,c:Long,w:Float=1f){drawLine(Color(c),Offset(x*sx,y*sy),Offset(x2*sx,y2*sy),w*sx)}
 val beam=0xFF5F483A;val wood=0xFF956D4B;val trim=0xFFB28A5D
 r(0f,0f,100f,100f,if(night)0xFF514F50 else 0xFFD8C7A1)
 poly(0xFF9A7758,0f to 72f,100f to 72f,100f to 100f,0f to 100f)
 for(i in 0..9)line(i*11f,100f,50f+(i*11f-50f)*.45f,72f,0xFF78583F,.55f)
 for(i in 0..3)line(0f,76f+i*7f,100f,76f+i*7f,0xFF78583F,.4f)
 poly(0xFF877359,0f to 0f,100f to 0f,83f to 16f,17f to 16f)
 r(0f,0f,100f,4f,beam);r(0f,15f,100f,3f,beam)
 for(i in 0..4)line(i*25f,1f,12f+i*19f,16f,beam,2f)
 r(0f,0f,3f,73f,beam);r(97f,0f,3f,73f,beam)
 r(27f,20f,46f,43f,beam);r(29f,22f,42f,39f,trim)
 r(31f,24f,38f,35f,if(night)0xFF354663 else 0xFFBBD8CD)
 drawCircle(Color(if(night)0xFFE9D9A5 else 0xFFFFE2A0),5*sx,Offset(60*sx,32*sy))
 poly(if(night)0xFF49665B else 0xFF91AD85,31f to 49f,39f to 38f,46f to 46f,54f to 37f,69f to 51f,69f to 59f,31f to 59f)
 poly(if(night)0xFF334C45 else 0xFF6F8C65,31f to 55f,43f to 45f,51f to 53f,61f to 46f,69f to 52f,69f to 59f,31f to 59f)
 r(49f,23f,2f,37f,beam);r(30f,41f,40f,2f,beam);r(25f,61f,50f,3f,wood)
 val books=listOf(0xFF788E78,0xFFB67459,0xFFCFB279,0xFF718492,0xFF9E827C)
 r(3f,22f,19f,51f,beam);r(5f,24f,15f,46f,0xFF83654B)
 for(j in 0..3){val y=25f+j*11f
 for(i in 0..4){val h=5f+((i+j)%3)*1.2f;r(6f+i*2.7f,y+9f-h,2.25f,h,books[(i+j)%books.size]);r(6.2f+i*2.7f,y+8f-h,1.8f,.45f,0xFFE0CC9E)}
 r(3f,y+9f,19f,1.6f,trim)}
 r(79f,22f,18f,51f,beam);r(81f,24f,14f,46f,0xFF83654B)
 for(j in 0..3){val y=25f+j*11f;r(79f,y+9f,18f,1.6f,trim)
 for(i in 0..2){r(82f+i*4f,y+4f,3f,5f,books[(i+j+1)%books.size]);r(82.5f+i*4f,y+3f,2f,1f,0xFFD5C19B)}}
 poly(0xFFAE8358,22f to 65f,74f to 65f,83f to 76f,16f to 76f)
 r(16f,76f,67f,4f,beam);r(20f,80f,4f,14f,wood);r(75f,80f,4f,14f,wood)
 poly(0xFFC4A36E,34f to 68f,48f to 68f,53f to 73f,38f to 73f)
 poly(0xFFF1E2BC,48f to 68f,61f to 67f,65f to 72f,53f to 73f)
 line(48f,68f,53f,73f,beam,.5f)
 for(i in 0..2){line(39f+i,69f+i,47f+i,69f+i,0xFFB59A75,.35f);line(53f+i,69f+i,61f+i,68.5f+i,0xFFB59A75,.35f)}
 r(67f,67f,6f,5f,0xFFD8E2CF);r(73f,68f,2f,2.5f,0xFFD8E2CF);r(68f,66f,4f,1f,0xFF72533D)
 if(running){line(69f,64f,68f,62f,0xFFE9DDC0,.5f);line(71f,64f,72f,61f,0xFFE9DDC0,.5f)}
 r(25f,66f,6f,2f,0xFF704F37);r(27f,52f,1f,14f,beam)
 poly(0xFFDFB96C,23f to 51f,31f to 51f,34f to 57f,21f to 57f)
 if(night||running)poly(0x33FFD990,21f to 57f,34f to 57f,43f to 73f,13f to 73f)
 line(26f,17f,75f,22f,beam,.5f)
 for(i in 0..6){val x=28f+i*7f;val y=17f+i*.7f;poly(books[i%books.size],x to y,(x+4f) to (y+.4f),(x+2f) to (y+5f))}
 r(85f,76f,9f,9f,0xFFB67557);line(89f,76f,89f,62f,0xFF4A6E4F,1f)
 for(i in 0..3){val x=if(i%2==0)86f else 92f;drawOval(Color(0xFF7E9B66),Offset((x-3f)*sx,(63f+i*3f)*sy),Size(6*sx,3.5f*sy))}
 drawOval(Color(0xFF6F8170),Offset(29*sx,86*sy),Size(40*sx,11*sy))
 drawOval(Color(0xFFD6B188),Offset(42*sx,87*sy),Size(15*sx,7*sy))
 drawOval(Color(0xFFE1C29A),Offset(38*sx,84*sy),Size(10*sx,8*sy))
 poly(0xFFD6B188,38f to 87f,39f to 82f,42f to 85f);poly(0xFFD6B188,44f to 85f,47f to 82f,48f to 87f)
 line(40f,88f,42f,88f,beam,.6f);line(45f,88f,47f,88f,beam,.6f)
 drawArc(Color(0xFFAA8059),-70f,210f,false,Offset(49*sx,87*sy),Size(9*sx,6*sy),style=Stroke(1.5f*sx))
 if(!night)poly(0x27FFE8B2,32f to 62f,48f to 62f,78f to 100f,55f to 100f)
 }
}

private fun channel(ctx:Context){ctx.getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel("timer","Hobby timer",NotificationManager.IMPORTANCE_LOW));ctx.getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel("done","Session complete",NotificationManager.IMPORTANCE_DEFAULT))}
private fun notification(ctx:Context,id:String,title:String,body:String):Notification {
 val pi=PendingIntent.getActivity(ctx,0,Intent(ctx,MainActivity::class.java),PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
 return Notification.Builder(ctx,id).setSmallIcon(R.drawable.icon).setContentTitle(title).setContentText(body).setContentIntent(pi).setAutoCancel(id=="done").setOngoing(id=="timer").build()
}
private fun notifyDone(ctx:Context,mode:String){channel(ctx);if(Build.VERSION.SDK_INT<33||ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)==PackageManager.PERMISSION_GRANTED)ctx.getSystemService(NotificationManager::class.java).notify(2,notification(ctx,"done","Session complete",mode+" finished. A little time well spent."))}
class TimerService:Service(){
 override fun onBind(intent:Intent?) : IBinder?=null
 override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int{channel(this);startForeground(1,notification(this,"timer",intent?.getStringExtra("label")?:"Cozy corner","Your hobby session is running"));return START_NOT_STICKY}
}

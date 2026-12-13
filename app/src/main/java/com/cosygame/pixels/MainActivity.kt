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
).map{it.replace("/","")}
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
 fun picture(h:String,m:String):String {val k="art|"+m+"|"+h;val old=p.getInt(k,-1);val n=if(old>=0)old else Random.nextInt(art.size).also{p.edit().putInt(k,it).apply()};return art[n]}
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
 var name by remember{mutableStateOf("")}
 val duration=when(mode){"Pixel"->1800L;"Focus"->1500L;"Break"->300L;else->Long.MAX_VALUE}
 fun stopService(){ctx.stopService(Intent(ctx,TimerService::class.java))}
 fun credit(){if(mode!="Break"){store.add(hobby,sessionWeek,sessionMonth,elapsed-credited);credited=elapsed;refresh++}}
 LaunchedEffect(running){while(running){elapsed=(base+(SystemClock.elapsedRealtime()-anchor)/1000).coerceAtMost(duration);credit();if(elapsed>=duration){running=false;stopService();notifyDone(ctx,mode);break};delay(500)}}
 val labels=listOf("Calendar","Cozy corner","Collection")
 @Composable fun nav(i:Int){Text(labels[i],fontSize=12.sp)}
 @Composable fun content(){
 Column(Modifier.fillMaxSize().padding(16.dp)){
 Text(when(page){0->"A Life in Pixels";1->"The Cozy Corner";else->"Your collection"},style=MaterialTheme.typography.headlineMedium)
 Text(when(page){0->"A little time for what you love.";1->"Make space for yourself.";else->"A year of tiny artworks."},style=MaterialTheme.typography.bodyMedium)
 Spacer(Modifier.height(16.dp))
 if(page==0 || page==2){
 Row(verticalAlignment=Alignment.CenterVertically){TextButton(onClick={month=month.minusMonths(1)}){Text("‹ Previous")};Text(month.toString(),Modifier.weight(1f),style=MaterialTheme.typography.titleMedium);TextButton(onClick={month=month.plusMonths(1)}){Text("Next ›")}}
 if(page==0)Button(onClick={addDialog=true}){Text("+ Add hobby")}
 val months=if(page==2)(1..12).map{YearMonth.of(month.year,it).toString()} else listOf(month.toString())
 val entries=months.flatMap{m->hobbies.map{h->m to h}}
 LazyVerticalGrid(columns=GridCells.Adaptive(250.dp),verticalArrangement=Arrangement.spacedBy(12.dp),horizontalArrangement=Arrangement.spacedBy(12.dp)){
 items(entries){(m,h)->
 val counts=remember(refresh,m,h){(0..3).map{(store.seconds(h,it,m)/1800).toInt().coerceAtMost(6)}}
 ElevatedCard(Modifier.fillMaxWidth()){
 Column(Modifier.padding(16.dp)){
 Text(h,style=MaterialTheme.typography.titleLarge);Text(if(page==2)m else "${counts.sum()} / 24 pixels")
 Spacer(Modifier.height(8.dp));PixelArt(store.picture(h,m),counts,Modifier.fillMaxWidth())
 if(page==0){Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){(1..4).forEach{Text("W"+it,fontSize=12.sp)}}
 TextButton(onClick={if(!running){hobby=h;page=1}},enabled=!running){Text("Start a session")}
 TextButton(onClick={store.add(h,week(),monthKey(),1800);refresh++},enabled=m==monthKey()){Text("+ Log 30 min")}
 }
 }
 }
 }
 }
 }else{
 Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),horizontalAlignment=Alignment.CenterHorizontally){
 PixelArt("NNNYNN/NWNNNN/SSGGSS/SSYYSS".replace("/",""),listOf(6,6,6,6),Modifier.width(220.dp))
 Text("Choose a hobby")
 Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)){hobbies.forEach{h->FilterChip(selected=h==hobby,onClick={if(!running){hobby=h;elapsed=0;credited=0}},label={Text(h)},enabled=!running)}}
 Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf("Pixel","Focus","Free","Break").forEach{m->FilterChip(selected=mode==m,onClick={mode=m;elapsed=0;credited=0},label={Text(m)},enabled=!running)}}
 val shown=if(mode=="Free")elapsed else (duration-elapsed).coerceAtLeast(0)
 Text("%02d:%02d".format(shown/60,shown%60),fontSize=64.sp)
 Text(if(mode=="Break")"Rest for five minutes" else "Every 30 minutes reveals a pixel")
 Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){
 Button(onClick={if(running){credit();running=false;stopService()}else{if(elapsed>=duration){elapsed=0;credited=0};if(elapsed==0L){sessionMonth=monthKey();sessionWeek=week()};base=elapsed;anchor=SystemClock.elapsedRealtime();running=true;ctx.startForegroundService(Intent(ctx,TimerService::class.java).putExtra("label",hobby+" · "+mode))}}){Text(if(running)"Pause" else if(elapsed>0)"Resume" else "Start")}
 OutlinedButton(onClick={running=false;credit();stopService();elapsed=0;credited=0}){Text("Reset")}
 }
 Spacer(Modifier.height(20.dp))
 val counts=remember(refresh,hobby){(0..3).map{(store.seconds(hobby,it)/1800).toInt().coerceAtMost(6)}}
 PixelArt(store.picture(hobby,monthKey()),counts,Modifier.width(240.dp))
 Text("${counts.sum()} pixels this month")
 }
 }
 }
 }
 BoxWithConstraints(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)){
 if(maxWidth>=600.dp){Row(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)){NavigationRail{labels.indices.forEach{i->NavigationRailItem(selected=page==i,onClick={page=i},icon={Text(listOf("▦","◷","◇")[i],fontSize=24.sp)},label={nav(i)})}};Box(Modifier.weight(1f)){content()}}}
 else Scaffold(bottomBar={NavigationBar{labels.indices.forEach{i->NavigationBarItem(selected=page==i,onClick={page=i},icon={Text(listOf("▦","◷","◇")[i],fontSize=24.sp)},label={nav(i)})}}}){padding->Box(Modifier.padding(padding)){content()}}
 }
 if(addDialog)AlertDialog(onDismissRequest={addDialog=false},title={Text("A new hobby")},text={OutlinedTextField(value=name,onValueChange={name=it},label={Text("Hobby name")},singleLine=true)},confirmButton={TextButton(onClick={val clean=name.trim().replace("|","");if(clean.isNotEmpty()&&clean !in hobbies){hobbies=hobbies+clean;store.p.edit().putString("hobbies",hobbies.joinToString("|")).apply()};name="";addDialog=false}){Text("Add")}},dismissButton={TextButton(onClick={addDialog=false}){Text("Cancel")}})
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

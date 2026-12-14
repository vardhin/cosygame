package com.cosygame.pixels

import android.Manifest
import android.graphics.BitmapFactory
import android.graphics.Bitmap
import android.provider.Settings
import android.provider.DocumentsContract
import java.security.MessageDigest
import android.app.role.RoleManager
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.ln
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDateTime
import java.util.UUID
import android.app.*
import android.content.*
import android.os.*
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt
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
import androidx.compose.ui.draw.clipToBounds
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
private val artworkThemes=listOf("Paintings","Landscapes")
private fun validArtTheme(value:String?)=if(value=="Landscapes"||value=="Sky & nature")"Landscapes" else "Paintings"
private fun artCategory(p:android.content.SharedPreferences,name:String):String=
 validArtTheme(p.getString("artCategory|"+name,if(name.startsWith("zanin_"))"Landscapes"else "Paintings"))
// Artwork identity from the supplied PD Gallery and Museum Masterpieces credits.
// The original images are imported locally; this map contains only factual metadata.
private data class ArtworkLabel(val title:String,val credit:String)
private val paintingLabels=mapOf(
 "bierstadt_rocky_mountains" to ArtworkLabel("The Rocky Mountains, Lander's Peak","Albert Bierstadt"),
 "bingham_fur_traders" to ArtworkLabel("Fur Traders Descending the Missouri","George Caleb Bingham"),
 "bruegel_harvesters" to ArtworkLabel("The Harvesters","Pieter Bruegel the Elder"),
 "caravaggio_musicians" to ArtworkLabel("The Musicians","Caravaggio"),
 "cezanne_card_players" to ArtworkLabel("The Card Players","Paul Cézanne"),
 "cole_oxbow" to ArtworkLabel("The Oxbow","Thomas Cole"),
 "david_socrates" to ArtworkLabel("The Death of Socrates","Jacques Louis David"),
 "degas_dance_class" to ArtworkLabel("The Dance Class","Edgar Degas"),
 "el_greco_toledo" to ArtworkLabel("View of Toledo","El Greco"),
 "hokusai_great_wave" to ArtworkLabel("The Great Wave off Kanagawa","Katsushika Hokusai"),
 "holbein_portrait" to ArtworkLabel("Hermann von Wedigh III","Hans Holbein the Younger"),
 "homer_gulf_stream" to ArtworkLabel("The Gulf Stream","Winslow Homer"),
 "klimt_mada_primavesi" to ArtworkLabel("Mäda Primavesi","Gustav Klimt"),
 "rembrandt_aristotle" to ArtworkLabel("Aristotle with a Bust of Homer","Rembrandt van Rijn"),
 "rousseau_repast_lion" to ArtworkLabel("The Repast of the Lion","Henri Rousseau"),
 "sargent_madame_x" to ArtworkLabel("Madame X","John Singer Sargent"),
 "seurat_circus_sideshow" to ArtworkLabel("Circus Sideshow","Georges Seurat"),
 "turner_whale_ship" to ArtworkLabel("Whalers","Joseph Mallord William Turner"),
 "van_gogh_irises" to ArtworkLabel("Irises","Vincent van Gogh"),
 "van_gogh_straw_hat" to ArtworkLabel("Self-Portrait with a Straw Hat","Vincent van Gogh"),
 "velazquez_pareja" to ArtworkLabel("Juan de Pareja","Diego Velázquez"),
 "vermeer_water_pitcher" to ArtworkLabel("Young Woman with a Water Pitcher","Johannes Vermeer"),
 "vigee_le_brun_self" to ArtworkLabel("Madame Grand","Élisabeth Louise Vigée Le Brun"),
 "washington_delaware" to ArtworkLabel("Washington Crossing the Delaware","Emanuel Leutze"),
 "wheat_field_cypresses" to ArtworkLabel("Wheat Field with Cypresses","Vincent van Gogh"),
 "the-starry-night-gogh" to ArtworkLabel("The Starry Night","Vincent van Gogh"),
 "the-scream-munch" to ArtworkLabel("The Scream","Edvard Munch"),
 "the-kiss-klimt" to ArtworkLabel("The Kiss","Gustav Klimt"),
 "the-japanese-footbridge-monet" to ArtworkLabel("The Japanese Footbridge","Claude Monet"),
 "the-great-wave-off-kanagawa-hokusai" to ArtworkLabel("The Great Wave off Kanagawa","Katsushika Hokusai"),
 "great_wave" to ArtworkLabel("The Great Wave off Kanagawa","Katsushika Hokusai"),
 "girl-with-a-pearl-earring-vermeer" to ArtworkLabel("Girl with a Pearl Earring","Johannes Vermeer"),
 "american-gothic-wood" to ArtworkLabel("American Gothic","Grant Wood"),
 "sunflowers-gogh" to ArtworkLabel("Sunflowers","Vincent van Gogh"),
 "mona-lisa-vinci" to ArtworkLabel("Mona Lisa","Leonardo da Vinci"),
 "the-birth-of-venus-botticelli" to ArtworkLabel("The Birth of Venus","Sandro Botticelli")
)
private val landscapeLabels=mapOf(
 "creepyhouse" to "Creepy House",
 "largetown" to "Large Town",
 "smallcity" to "Small City",
 "industrialcars" to "Industrial Cars",
 "miningsite" to "Mining Site",
 "oilrig" to "Oil Rig",
 "hillyvillage" to "Hilly Village",
 "powerlines" to "Power Lines",
 "steamtrain" to "Steam Train",
 "rollingfields" to "Rolling Fields",
 "autumntrees" to "Autumn Trees",
 "sunnyranch" to "Sunny Ranch",
 "vintagetrain" to "Vintage Train",
 "beachshore" to "Beach Shore",
 "townwithchurch" to "Town with Church",
 "citywithchurch" to "City with Church",
 "creepybranches" to "Creepy Branches"
)
private fun artworkSourceName(ctx:Context,uri:Uri):String{
 return runCatching{
 ctx.contentResolver.query(uri,arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),null,null,null)?.use{c->if(c.moveToFirst())c.getString(0)else null}
 }.getOrNull()?.takeIf{it.isNotBlank()}?:uri.lastPathSegment.orEmpty().substringAfterLast('/')
}
private fun artworkLabel(p:android.content.SharedPreferences,file:File):ArtworkLabel?{
 val raw=p.getString("artSourceName|"+file.name,null)?:file.name
 val base=raw.substringBeforeLast('.').trim()
 val key=base.lowercase(Locale.ROOT).removePrefix("museum_").removePrefix("pd_").removePrefix("zanin_")
 val category=artCategory(p,file.name)
 if(category=="Paintings")paintingLabels[key]?.let{return it}
 if(key.matches(Regex("image_[a-f0-9]{64}"))||key.isBlank())return null
 val title=if(category=="Landscapes")landscapeLabels[key] else null
 val display=title?:base.removePrefix("museum_").removePrefix("pd_").removePrefix("zanin_").replace('_',' ').replace('-',' ').replace(Regex("([a-z])([A-Z])"),"$1 $2").trim().replaceFirstChar{it.titlecase(Locale.ROOT)}
 if(display.isBlank())return null
 return ArtworkLabel(display,if(category=="Landscapes")"Location not provided"else "Artist not provided")
}

private fun monthKey()=YearMonth.now().toString()
private fun week()=((LocalDate.now().dayOfMonth-1)/7).coerceAtMost(3)
private val parchment=Color(0xFFF0D9AC)
private val paperLight=Color(0xFFFBEACB)
private val frame=Color(0xFF5B3528)
private val frameLight=Color(0xFFB98553)
private val forest=Color(0xFF52684F)
private val inkBrown=Color(0xFF39291F)
class MainActivity:ComponentActivity(){
 var homeRequests by mutableIntStateOf(0)
 var resumeRequests by mutableIntStateOf(0)
 override fun onNewIntent(intent:Intent){super.onNewIntent(intent);setIntent(intent);if(intent.hasCategory(Intent.CATEGORY_HOME))homeRequests++}
 override fun onResume(){super.onResume();resumeRequests++}
 override fun onCreate(savedInstanceState:Bundle?){
 super.onCreate(savedInstanceState);enableEdgeToEdge()
 val st=Store(this)
 if(st.p.getBoolean("notify",true)&&Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS),1)
 val finished=syncTimer(st)
 if(finished)notifyDone(this,st.p.getString("timerMode","Focus")!!)
 if(st.p.getBoolean("timerRunning",false))startForegroundService(Intent(this,TimerService::class.java))
 setContent{MaterialTheme(colorScheme=lightColorScheme(primary=forest,onPrimary=paperLight,background=parchment,surface=paperLight,onSurface=inkBrown,secondary=frameLight,onSecondary=inkBrown,outline=frameLight),typography=Typography()){Cozy(this)}}
 }
}
private class Store(val context:Context){
 val p=context.getSharedPreferences("cosy",0)
 fun key(h:String,w:Int,m:String=monthKey())="time|"+m+"|"+h+"|"+w
 fun seconds(h:String,w:Int,m:String=monthKey())=p.getLong(key(h,w,m),0)
 fun add(h:String,w:Int,m:String,s:Long){if(s>0)p.edit().putLong(key(h,w,m),seconds(h,w,m)+s).apply()}
 fun totalSeconds()=p.all.entries.filter{it.key.startsWith("time|")}.sumOf{(it.value as? Long)?:0L}
 fun defaultTheme()=validArtTheme(p.getString("defaultTheme",null))
 fun theme(m:String)=validArtTheme(p.getString("monthlyTheme|"+m,defaultTheme()))
 fun hasImportedAssignment(m:String)=p.getString("importedArt|"+m,null)?.let{File(context.filesDir,"private_art/"+it).isFile}==true
 fun setTheme(m:String,t:String){p.edit().putString("monthlyTheme|"+m,t).remove("monthlyArt|"+m).remove("importedArt|"+m).apply()}
 fun roster(m:String,hobbies:List<String>):List<String>{
 val k="monthlyRoster|"+m
 val old=p.getString(k,null)?.split("|")?.filter{it.isNotBlank()}
 val prefix="time|"+m+"|"
 val logged=p.all.keys.filter{it.startsWith(prefix)}.map{it.removePrefix(prefix).substringBeforeLast('|')}.filter{it.isNotBlank()}
 val list=(old?.takeIf{it.isNotEmpty()}?:hobbies).union(logged).toList()
 if(old!=list)p.edit().putString(k,list.joinToString("|")).apply()
 return list
 }
 // Stable hobby keys preserve existing logs and timer credit. Names are month-local aliases.
 fun hobbyName(m:String,h:String)=p.getString("hobbyName|"+m+"|"+h,h)?:h
 fun renameHobby(m:String,h:String,name:String){p.edit().putString("hobbyName|"+m+"|"+h,name).apply()}
 fun addMonthlyHobby(m:String,hobbies:List<String>,name:String){
 val id="custom_"+UUID.randomUUID().toString()
 p.edit().putString("monthlyRoster|"+m,(roster(m,hobbies)+id).joinToString("|")).putString("hobbyName|"+m+"|"+id,name).apply()
 }
 fun monthlySeconds(h:String,m:String)=(0..3).sumOf{seconds(h,it,m)}
 fun completed(hobbies:List<String>,m:String)=hobbies.sumOf{(monthlySeconds(it,m)/1800).coerceIn(0,24).toInt()}
 fun creditedSeconds(hobbies:List<String>,m:String)=hobbies.sumOf{monthlySeconds(it,m).coerceIn(0,43200)}
 fun monthlyProgress(hobbies:List<String>,m:String)=creditedSeconds(hobbies,m).toFloat()/(hobbies.size.coerceAtLeast(1)*43200f)
 fun importedArt(m:String):File?{
 val dir=File(context.filesDir,"private_art")
 val key="importedArt|"+m
 p.getString(key,null)?.let{old->File(dir,old).takeIf{it.isFile}?.let{return it}}
 // Earlier months keep their original artwork. Future months are not assigned prematurely.
 if(m!=monthKey())return null
 val pool=dir.listFiles()?.filter{it.isFile&&it.extension=="png"&&artCategory(p,it.name)==theme(m)}?.sortedBy{it.name}.orEmpty()
 if(pool.isEmpty())return null
 val used=p.all.filterKeys{it.startsWith("importedArt|")}.values.toSet()
 val choices=pool.filter{it.name !in used}.ifEmpty{pool.filter{it.name!=p.getString("importedArt|"+YearMonth.parse(m).minusMonths(1).toString(),null)}.ifEmpty{pool}}
 val chosen=choices[Random(m.hashCode() xor p.getInt("artSeed",0)).nextInt(choices.size)]
 p.edit().putString(key,chosen.name).putString("monthlyTheme|"+m,theme(m)).apply()
 return chosen
 }
 fun picture(m:String):String{
 val k="monthlyArt|"+m
 val old=p.getInt(k,-1)
 if(old in art.indices)return art[old]
 val pool=art.indices.toList()
 val seed=if(p.contains("artSeed"))p.getInt("artSeed",0) else Random.nextInt().also{p.edit().putInt("artSeed",it).apply()}
 val n=pool[Random(seed xor m.hashCode()).nextInt(pool.size)]
 p.edit().putInt(k,n).apply()
 return art[n]
 }

}

private data class Session(val hobby:String,val mode:String,val elapsed:Long,val duration:Long,val running:Boolean)
private fun Store.session(fallback:String="Reading"):Session{
 val mode=p.getString("timerMode","Focus")!!
 val duration=p.getLong("timerDuration",durationFor(mode))
 return Session(p.getString("timerHobby",fallback)!!,mode,p.getLong("timerElapsed",0),duration,p.getBoolean("timerRunning",false))
}
private fun Store.durationFor(mode:String)=when(mode){
 "Focus"->p.getInt("focusMinutes",25)*60L
 "Break"->p.getInt("breakMinutes",5)*60L
 "Long Break"->p.getInt("longBreakMinutes",15)*60L
 "Free"->Long.MAX_VALUE
 else->1800L
}
private fun Store.configure(hobby:String,mode:String){
 p.edit().putString("timerHobby",hobby).putString("timerMode",mode).putLong("timerDuration",durationFor(mode)).putLong("timerElapsed",0).putLong("timerCredited",0).putBoolean("timerRunning",false).apply()
}
private fun syncTimer(st:Store):Boolean{
 val q=st.session()
 if(!q.running)return false
 val now=SystemClock.elapsedRealtime()
 val anchor=st.p.getLong("timerAnchor",now)
 if(now<anchor){st.p.edit().putBoolean("timerRunning",false).apply();return false}
 val elapsed=(st.p.getLong("timerBase",0)+(now-anchor)/1000).coerceAtMost(q.duration)
 val credit=st.p.getLong("timerCredited",0)
 val edit=st.p.edit().putLong("timerElapsed",elapsed).putLong("timerCredited",elapsed)
 if(q.mode!="Break"&&q.mode!="Long Break"&&elapsed>credit){
 val key=st.key(q.hobby,st.p.getInt("timerWeek",week()),st.p.getString("timerMonth",monthKey())!!)
 edit.putLong(key,st.p.getLong(key,0)+elapsed-credit)
 }
 val done=elapsed>=q.duration
 if(done)edit.putBoolean("timerRunning",false)
 edit.apply()
 return done
}
private fun Store.start(ctx:Context){
 var q=session()
 if(q.running)return
 if(q.elapsed>=q.duration){configure(q.hobby,q.mode);q=session()}
 val ed=p.edit().putBoolean("timerRunning",true).putLong("timerBase",q.elapsed).putLong("timerAnchor",SystemClock.elapsedRealtime())
 if(q.elapsed==0L)ed.putString("timerMonth",monthKey()).putInt("timerWeek",week())
 ed.apply()
 ctx.startForegroundService(Intent(ctx,TimerService::class.java))
}
private fun Store.pause(ctx:Context){
 val done=syncTimer(this)
 p.edit().putBoolean("timerRunning",false).apply()
 if(done)notifyDone(ctx,session().mode)
 ctx.stopService(Intent(ctx,TimerService::class.java))
}
private fun timeText(seconds:Long):String{
 val mins=seconds/60
 return (mins/60).toString()+" h "+(mins%60)+" m"
}
private fun clockText(s:Session):String{
 val v=if(s.mode=="Free")s.elapsed else (s.duration-s.elapsed).coerceAtLeast(0)
 return if(v>=3600)"%d:%02d:%02d".format(v/3600,v%3600/60,v%60)else "%02d:%02d".format(v/60,v%60)
}
private fun Modifier.pixelFrame(fill:Color=parchment,edge:Color=frame)=drawBehind{
 val k=4.dp.toPx().coerceAtMost(size.width/6).coerceAtMost(size.height/6)
 fun path(inset:Float):Path{
 val x=inset;val y=inset;val w=size.width-inset;val h=size.height-inset;val c=(k-inset/2).coerceAtLeast(1f)
 return Path().apply{moveTo(x+c,y);lineTo(w-c,y);lineTo(w-c,y+c);lineTo(w,y+c);lineTo(w,h-c);lineTo(w-c,h-c);lineTo(w-c,h);lineTo(x+c,h);lineTo(x+c,h-c);lineTo(x,h-c);lineTo(x,y+c);lineTo(x+c,y+c);close()}
 }
 drawPath(path(0f),Color(0xFF32251F))
 drawPath(path(1.5.dp.toPx()),edge)
 drawPath(path(3.dp.toPx()),frameLight)
 drawPath(path(5.dp.toPx()),fill)
}
@Composable private fun PixelText(value:String,modifier:Modifier=Modifier,size:Int=15,color:Color=inkBrown,bold:Boolean=false,align:TextAlign?=null){
 Text(value,modifier=modifier,fontFamily=FontFamily.Monospace,fontWeight=if(bold)FontWeight.Bold else FontWeight.Normal,fontSize=size.sp,color=color,textAlign=align)
}
// SVG paths from Pixelarticons by Gerrit Halfmann, MIT (see bundled license).
private val iconPaths=mapOf(
 "apps" to listOf("M6 6H4v2h2zm14 0H8v2h12zM4 11h2v2H4zm16 0H8v2h12zM4 16h2v2H4zm16 0H8v2h12z"),
 "clock" to listOf("M8 5h8v2H8zm0 14h8v2H8zM6 7h2v2H6zm0 10h2v2H6zM16 7h2v2h-2zm0 10h2v2h-2zM4 9h2v8H4zm14 0h2v8h-2zM4 2h2v2H4zm0 17h2v2H4zm14 0h2v2h-2zm0-17h2v2h-2zM2 4h2v2H2zm18 0h2v2h-2zm-9 5h2v4h-2zm2 4h2v2h-2z"),
 "pixels" to listOf("M4 2h16v2H4zm0 18h16v2H4zM2 4h2v16H2zm18 0h2v16h-2zM4 8h16v2H4zm0 6h16v2H4z","M8 4h2v16H8zm6 0h2v16h-2z"),
 "gallery" to listOf("M4 2h16v2H4zm0 18h16v2H4zM2 4h2v16H2zm18 0h2v16h-2zm-4 8h2v2h-2zm-2 2h2v2h-2zm4 0h2v2h-2zm-8 0h2v2h-2zm2 2h2v2h-2zm2 2h2v2h-2z","M20 16h2v2h-2zM8 16h2v2H8zm-2 2h2v2H6zM8 6h2v2H8zM6 8h2v2H6zm2 2h2v2H8zm2-2h2v2h-2z"),
 "book" to listOf("M2 3h9v2H2zM0 19h11v2H0zM13 3h9v2h-9zm0 16h11v2H13zM11 5h2v18h-2zM0 5h2v14H0zm22 0h2v14h-2zm-7 2h5v2h-5zm0 4h5v2h-5zm0 4h2v2h-2z"),
 "gear" to listOf("M4 14h2v6H4zm6 0h2v6h-2zm-4-2h4v2H6zm0 8h4v2H6zm-4-4h2v2H2zm20-8h-4V6h4z","M10 16h12v2H10zm4-8H2V6h12zm6-4v2h-2V4zm0 6V8h-2v2zm-6-8h4v2h-4zm0 10h4v-2h-4zm-2-8h2v2h-2zm0 6h2V8h-2z"),
 "back" to listOf("M20 11v2H4v-2zM8 13v2H6v-2zm2 2v2H8v-2zm2 2v2h-2v-2zm-4-6V9H6v2z","M10 15V7H8v8zm2 2V5h-2v12z"),
 "play" to listOf("M15 11h-2V9h2zm0 4h-2v-2h2zm-2 2h-2v-2h2zm0-8h-2V7h2zm-2-2H9V5h2zM9 21H7V3h2zm6-8h2v-2h-2zm-6 4h2v2H9z"),
 "pause" to listOf("M10 20H4V4h6v16Zm8-16v16h-6V4h6Zm-4 2v12h2V6h-2ZM6 18h2V6H6v12Z"),
 "reset" to listOf("M18 20h-6v-2h6v2Zm2-2h-2v-8h2v8Zm-10-4H8v-2H6v-2H4V8h2V6h2V4h2v4h8v2h-8v4Z"),
 "plus" to listOf("M13 11h7v2h-7v7h-2v-7H4v-2h7V4h2v7Z"),
 "hour" to listOf("M16 22H8v-2h8v2Zm-8-2H6v-4h2v4Zm10 0h-2v-4h2v4Zm-8-4H8v-2h2v2Zm6 0h-2v-2h2v2Zm-6-6h4v4h-4v-4Zm0 0H8V8h2v2Zm6 0h-2V8h2v2ZM8 8H6V4h2v4Zm10 0h-2V4h2v4Zm-2-4H8V2h8v2Z"),
 "camera" to listOf("M4 5h4v2H4zm4-2h8v2H8zm8 2h4v2h-4zM2 7h2v12H2zm2 12h16v2H4zM20 7h2v12h-2zM10 8h4v2h-4zm0 6h4v2h-4zm-2-4h2v4H8zm6 0h2v4h-2z"),
 "trash" to listOf("M18 22H6V20H18V22ZM9 6H15V4H17V6H22V8H20V20H18V8H6V20H4V8H2V6H7V4H9V6ZM15 4H9V2H15V4Z"),
 "close" to listOf("M7 19H5V17H7V19ZM19 19H17V17H19V19ZM9 15V17H7V15H9ZM17 17H15V15H17V17ZM11 15H9V13H11V15ZM15 15H13V13H15V15ZM13 13H11V11H13V13ZM11 11H9V9H11V11ZM15 11H13V9H15V11ZM9 9H7V7H9V9ZM17 9H15V7H17V9ZM7 7H5V5H7V7ZM19 7H17V5H19V7Z")
)
@Composable private fun PixelIcon(name:String,modifier:Modifier=Modifier,tint:Color=inkBrown){
 val paths=remember(name){(iconPaths[name]?:iconPaths.getValue("pixels")).map{PathParser().parsePathString(it).toPath()}}
 Canvas(modifier.aspectRatio(1f)){
 val factor=minOf(size.width,size.height)/24f
 scale(factor,factor,pivot=Offset.Zero){paths.forEach{drawPath(it,tint)}}
 }
}
@Composable private fun IconTile(icon:String,label:String,onClick:()->Unit,modifier:Modifier=Modifier,enabled:Boolean=true){
 Box(modifier.size(58.dp).pixelFrame(if(!enabled)Color(0xFFC6B393)else if(icon=="apps")inkBrown else parchment).clickable(enabled=enabled,role=Role.Button,onClick=onClick).semantics{contentDescription=label}.padding(11.dp),contentAlignment=Alignment.Center){PixelIcon(icon,Modifier.fillMaxSize(),if(icon=="apps"&&enabled)parchment else inkBrown)}
}
@Composable private fun PixelButton(label:String,onClick:()->Unit,modifier:Modifier=Modifier,enabled:Boolean=true){
 Box(modifier.heightIn(min=48.dp).pixelFrame(if(enabled)parchment else Color(0xFFC6B393)).clickable(enabled=enabled,role=Role.Button,onClick=onClick).padding(horizontal=15.dp,vertical=12.dp),contentAlignment=Alignment.Center){PixelText(label,bold=true,size=13)}
}
private val timerBackground=parchment
private val timerAccent=forest
private val timerEdge=inkBrown
private val timerPaper=paperLight
private fun Modifier.timerFrame(fill:Color=timerPaper)=this.padding(end=5.dp,bottom=5.dp).drawBehind{
 val shadow=5.dp.toPx();val stroke=2.5.dp.toPx()
 drawRect(timerEdge,Offset(shadow,shadow),size)
 drawRect(timerEdge)
 drawRect(fill,Offset(stroke,stroke),Size((size.width-stroke*2).coerceAtLeast(0f),(size.height-stroke*2).coerceAtLeast(0f)))
}
private val timerDigits=mapOf(
 '0' to listOf("01110","11011","11011","11011","11011","11011","01110"),
 '1' to listOf("00100","01100","00100","00100","00100","00100","01110"),
 '2' to listOf("01110","11011","00011","00110","01100","11000","11111"),
 '3' to listOf("11110","00011","00011","01110","00011","00011","11110"),
 '4' to listOf("00110","01110","11010","11010","11111","00010","00010"),
 '5' to listOf("11111","11000","11000","11110","00011","00011","11110"),
 '6' to listOf("01110","11000","11000","11110","11011","11011","01110"),
 '7' to listOf("11111","00011","00110","00110","01100","01100","01100"),
 '8' to listOf("01110","11011","11011","01110","11011","11011","01110"),
 '9' to listOf("01110","11011","11011","01111","00011","00011","01110"),
 ':' to listOf("00000","00000","00110","00110","00000","00110","00110")
)
@Composable private fun PixelClock(value:String,modifier:Modifier=Modifier){
 Canvas(modifier.semantics{contentDescription=value}){
 val units=value.length*6-1
 if(units>0){
 val p=kotlin.math.floor(minOf(size.width/units,size.height/7f)).coerceAtLeast(1f)
 val left=(size.width-units*p)/2;val top=(size.height-7*p)/2
 value.forEachIndexed{i,c->timerDigits[c]?.forEachIndexed{y,line->line.forEachIndexed{x,bit->if(bit=='1')drawRect(timerEdge,Offset(left+(i*6+x)*p,top+y*p),Size(p,p))}}}
 }
 }
}
@Composable private fun TimerKey(label:String,action:()->Unit,modifier:Modifier=Modifier,selected:Boolean=false,enabled:Boolean=true,large:Boolean=false){
 val fill=if(!enabled)Color(0xFFC6B393)else if(selected)timerAccent else timerPaper
 Box(modifier.heightIn(min=if(large)62.dp else 48.dp).timerFrame(fill).clickable(enabled=enabled,role=Role.Button,onClick=action).padding(horizontal=5.dp,vertical=9.dp),contentAlignment=Alignment.Center){
 PixelText(label,size=if(large)24 else 11,bold=true,align=TextAlign.Center,color=if(selected&&enabled)timerPaper else timerEdge)
 }
}
@Composable private fun TimerIconKey(name:String,label:String,action:()->Unit){
 Box(Modifier.size(56.dp).timerFrame().clickable(role=Role.Button,onClick=action).semantics{contentDescription=label}.padding(12.dp),contentAlignment=Alignment.Center){
 if(name=="expand"||name=="collapse")Canvas(Modifier.fillMaxSize()){
 val w=size.width;val h=size.height;val l=w*.30f;val t=(w*.12f).coerceAtLeast(2f)
 for(x in listOf(0f,w-t))for(y in listOf(0f,h-t)){drawRect(timerEdge,Offset(if(x==0f)0f else w-l,y),Size(l,t));drawRect(timerEdge,Offset(x,if(y==0f)0f else h-l),Size(t,l))}
 }else PixelIcon(name,Modifier.fillMaxSize(),timerEdge)
 }
}

@Composable private fun Scene(ctx:Context,land:Boolean,revision:Int,modifier:Modifier=Modifier){
 val id=if(land)R.drawable.cozy_landscape else R.drawable.cozy_portrait
 val bitmap=remember(land,revision){
 val file=File(ctx.filesDir,"portrait.img").let{if(it.exists()||!land)it else File(ctx.filesDir,"landscape.img")}
 val custom=if(file.exists())BitmapFactory.decodeFile(file.absolutePath)else null
 (custom?:BitmapFactory.decodeResource(ctx.resources,id))?.asImageBitmap()
 }
 if(bitmap!=null)Image(painter=BitmapPainter(bitmap,filterQuality=FilterQuality.None),contentDescription=null,contentScale=ContentScale.Crop,modifier=modifier)
 else Box(modifier.background(forest))
}
@Composable private fun HobbyProgress(seconds:Long,modifier:Modifier=Modifier){
 val fraction=(seconds/43200f).coerceIn(0f,1f)
 Box(modifier.height(23.dp).pixelFrame(paperLight).semantics{progressBarRangeInfo=ProgressBarRangeInfo(fraction,0f..1f)}.padding(5.dp)){
 Box(Modifier.fillMaxHeight().fillMaxWidth(fraction).background(forest))
 }
}
@Composable private fun MonthlyArt(pattern:String,month:String,fraction:Float,modifier:Modifier=Modifier){
 val reveal=remember(month){(0 until 576).shuffled(Random(month.hashCode())).withIndex().associate{it.value to it.index}}
 Canvas(modifier.aspectRatio(1f).semantics{contentDescription="Monthly mystery artwork, "+(fraction*100).toInt()+" percent revealed"}){
 val step=size.width/24f
 val limit=(fraction.coerceIn(0f,1f)*576).toInt()
 for(y in 0 until 24)for(x in 0 until 24){
 val i=y*24+x
 val col=when{
 x in 3..20&&y in 4..15->{val c=pattern.getOrElse(((y-4)/3)*6+(x-3)/3){'.'};if(c=='.')Color(0xFFE7EED3)else Color(palette[c]?:0xFFE9DFCD)}
 y>=19->if((x+y)%7==0)Color(0xFF94B58A)else Color(0xFF74A48A)
 y>=16->if((x+y)%9==0)Color(0xFFBDD7C7)else Color(0xFFD4E7D8)
 (x==2||x==21)&&y in 6..8->Color(0xFFF1D690)
 (x==1||x==22)&&y==7->Color(0xFFF1D690)
 else->Color(0xFFE7EED3)
 }
 drawRect(if((reveal[i]?:576)<limit)col else Color(0xFF7DA387),Offset(x*step,y*step),Size(step+.3f,step+.3f))
 }
 }
}


private data class ArtImportResult(val added:Int=0,val duplicates:Int=0,val skipped:Int=0)
private fun artworkDigest(file:File):String{
 val md=MessageDigest.getInstance("SHA-256")
 file.inputStream().buffered().use{input->
 val buffer=ByteArray(8192)
 while(true){val n=input.read(buffer);if(n<0)break;md.update(buffer,0,n)}
 }
 return md.digest().joinToString(""){ "%02x".format(it.toInt() and 255) }
}
private fun folderArtworkUris(ctx:Context,tree:Uri):List<Uri>{
 // Only direct children of the chosen folder: avoid importing alternate resolutions.
 val parent=DocumentsContract.getTreeDocumentId(tree)
 val children=DocumentsContract.buildChildDocumentsUriUsingTree(tree,parent)
 val projection=arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID,DocumentsContract.Document.COLUMN_DISPLAY_NAME,DocumentsContract.Document.COLUMN_MIME_TYPE)
 val result=mutableListOf<Uri>()
 ctx.contentResolver.query(children,projection,null,null,null)?.use{cursor->
 while(cursor.moveToNext()){
 val id=cursor.getString(0)
 val name=cursor.getString(1).orEmpty().lowercase(Locale.ROOT)
 val mime=cursor.getString(2).orEmpty()
 if(mime!=DocumentsContract.Document.MIME_TYPE_DIR&&(mime.startsWith("image/")||name.substringAfterLast('.') in setOf("png","jpg","jpeg","webp","bmp","gif"))){
 result.add(DocumentsContract.buildDocumentUriUsingTree(tree,id))
 if(result.size>=2000)break
 }
 }
 }
 return result
}
private fun importArtworkImages(ctx:Context,uris:List<Uri>,category:String):ArtImportResult{
 val dir=File(ctx.filesDir,"private_art").apply{mkdirs()}
 val prefs=ctx.getSharedPreferences("cosy",0)
 val known=dir.listFiles()?.filter{it.isFile&&it.extension=="png"}?.mapNotNull{file->runCatching{artworkDigest(file) to file.name}.getOrNull()}?.toMap()?.toMutableMap()?:mutableMapOf<String,String>()
 var added=0;var duplicates=0;var skipped=0
 for(uri in uris.distinct().take(2000)){
 val tmp=File(dir,"import-"+UUID.randomUUID().toString()+".tmp")
 try{
 val bounds=BitmapFactory.Options().apply{inJustDecodeBounds=true}
 ctx.contentResolver.openInputStream(uri)?.use{BitmapFactory.decodeStream(it,null,bounds)}
 if(bounds.outWidth !in 1..16000||bounds.outHeight !in 1..16000||bounds.outWidth.toLong()*bounds.outHeight>120000000L){skipped++;continue}
 var sample=1
 while(maxOf(bounds.outWidth,bounds.outHeight)/sample>1600)sample*=2
 val bitmap=ctx.contentResolver.openInputStream(uri)?.use{BitmapFactory.decodeStream(it,null,BitmapFactory.Options().apply{inSampleSize=sample})}
 if(bitmap==null){skipped++;continue}
 val ok=try{tmp.outputStream().use{bitmap.compress(Bitmap.CompressFormat.PNG,100,it)}}finally{bitmap.recycle()}
 if(!ok){skipped++;continue}
 val hash=artworkDigest(tmp)
 val sourceName=artworkSourceName(ctx,uri)
 if(hash in known){val existing=known.getValue(hash);prefs.edit().putString("artCategory|"+existing,category).putString("artSourceName|"+existing,sourceName).apply();duplicates++;continue}
 val destination=File(dir,"image_"+hash+".png")
 if(tmp.renameTo(destination)){known[hash]=destination.name;prefs.edit().putString("artCategory|"+destination.name,category).putString("artSourceName|"+destination.name,sourceName).apply();added++}else skipped++
 }catch(e:Exception){skipped++}
 finally{tmp.delete()}
 }
 return ArtImportResult(added,duplicates,skipped)
}
private fun gridDimensions(total:Int,ratio:Double):Pair<Int,Int>{
 var best=1 to total;var error=Double.MAX_VALUE
 for(h in 1..total){if(total%h!=0)continue
 val w=total/h
 val d=abs(ln((w.toDouble()/h)/ratio))
 if(d<error){best=w to h;error=d}
 }
 return best
}
@Composable private fun ImportedPainting(file:File,month:String,hobbyCount:Int,earned:Long,modifier:Modifier=Modifier,fitSlot:Boolean=false){
 val total=hobbyCount.coerceAtLeast(1)*1440
 val source=remember(file.absolutePath){BitmapFactory.decodeFile(file.absolutePath)}
 if(source==null){PixelText("Artwork unavailable",size=12);return}
 val dims=remember(file.absolutePath,total){gridDimensions(total,source.width.toDouble()/source.height)}
 val w=dims.first;val h=dims.second
 val pixels=remember(file.absolutePath,w,h){
 val canvas=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888)
 val c=android.graphics.Canvas(canvas)
 c.drawColor(0xFFF0D9AC.toInt())
 val scale=minOf(w.toDouble()/source.width,h.toDouble()/source.height)
 val dw=(source.width*scale).toFloat();val dh=(source.height*scale).toFloat()
 c.drawBitmap(source,null,android.graphics.RectF((w-dw)/2,(h-dh)/2,(w+dw)/2,(h+dh)/2),android.graphics.Paint().apply{isFilterBitmap=false;isAntiAlias=false})
 IntArray(total).also{canvas.getPixels(it,0,w,0,0,w,h);canvas.recycle()}
 }
 val order=remember(month,file.name,total){(0 until total).shuffled(Random(month.hashCode() xor file.name.hashCode())).toIntArray()}
 val revealed=(earned/30L).coerceIn(0L,total.toLong()).toInt()
 val shown=remember(file.absolutePath,total,revealed,month){
 val output=IntArray(total){0xFF7DA387.toInt()}
 for(i in 0 until revealed){val index=order[i];output[index]=pixels[index]}
 Bitmap.createBitmap(output,w,h,Bitmap.Config.ARGB_8888).asImageBitmap()
 }
 Image(painter=BitmapPainter(shown,filterQuality=FilterQuality.None),contentDescription="Monthly painting, "+revealed+" of "+total+" pixels revealed",modifier=(if(fitSlot)modifier else modifier.aspectRatio(w.toFloat()/h)).clipToBounds(),contentScale=ContentScale.Fit)
}
private data class LaunchItem(val label:String,val component:ComponentName,val icon:android.graphics.drawable.Drawable)
private fun launchItems(ctx:Context):List<LaunchItem>{
 val pm=ctx.packageManager
 return pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)
 .filter{it.activityInfo.packageName!=ctx.packageName}
 .mapNotNull{r->runCatching{LaunchItem(r.loadLabel(pm).toString(),ComponentName(r.activityInfo.packageName,r.activityInfo.name),r.loadIcon(pm))}.getOrNull()}
 .distinctBy{it.component}.sortedBy{it.label.lowercase(Locale.ROOT)}
}
private fun isHomeApp(ctx:Context):Boolean{
 if(Build.VERSION.SDK_INT>=29)return ctx.getSystemService(RoleManager::class.java)?.isRoleHeld(RoleManager.ROLE_HOME)==true
 return ctx.packageManager.resolveActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName==ctx.packageName
}

private data class Note(val id:String,val date:String,val body:String,val photo:String="")
private fun Store.notes():List<Note>{
 val arr=runCatching{JSONArray(p.getString("thoughts","[]"))}.getOrElse{JSONArray()}
 return (0 until arr.length()).mapNotNull{i->arr.optJSONObject(i)?.let{Note(it.optString("id"),it.optString("date"),it.optString("body"),it.optString("photo"))}}
}
private fun Store.saveNotes(notes:List<Note>){
 val arr=JSONArray()
 notes.forEach{arr.put(JSONObject().put("id",it.id).put("date",it.date).put("body",it.body).put("photo",it.photo))}
 p.edit().putString("thoughts",arr.toString()).apply()
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun Cozy(ctx:Context){
 val store=remember{Store(ctx)}
 val hobbies=remember{store.p.getString("hobbies","Guitar|Reading|Fitness|Sketching")!!.split("|").filter{it.isNotBlank()}.ifEmpty{listOf("Guitar","Reading","Fitness","Sketching")}}
 var page by rememberSaveable{mutableIntStateOf(0)}
 var monthString by rememberSaveable{mutableStateOf(monthKey())}
 val month=YearMonth.parse(monthString)
 var refresh by remember{mutableIntStateOf(0)}
 var sceneRevision by remember{mutableIntStateOf(0)}
 var artRevision by remember{mutableIntStateOf(0)}
 var importing by remember{mutableStateOf(false)}
 var importStatus by remember{mutableStateOf("")}
 var importCategory by rememberSaveable{mutableStateOf("Paintings")}
 val scope=rememberCoroutineScope()
 val libraryFiles=remember(artRevision){File(ctx.filesDir,"private_art").listFiles()?.filter{it.isFile&&it.extension=="png"}.orEmpty()}
 val libraryCount=libraryFiles.size
 val paintingCount=remember(artRevision){libraryFiles.count{artCategory(store.p,it.name)=="Paintings"}}
 fun importImages(tree:Uri?,images:List<Uri>){
 if(importing)return
 importing=true;importStatus="Importing artwork…"
 val category=importCategory
 scope.launch{
 val result=withContext(Dispatchers.IO){runCatching{
 val selected=if(tree!=null)folderArtworkUris(ctx,tree)else images
 importArtworkImages(ctx,selected,category)
 }}
 artRevision++;refresh++;importing=false
 importStatus=result.fold(
 onSuccess={r->if(r.added==0&&r.duplicates==0&&r.skipped==0)"No images in this folder. Choose the folder containing the pictures." else "Imported "+r.added+" · "+r.duplicates+" duplicates updated · "+r.skipped+" skipped"},
 onFailure={"Could not read the selected artwork."})
 }
 }
 val artFolderPicker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()){tree->if(tree!=null)importImages(tree,emptyList())}
 val artImagePicker=rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()){uris->if(uris.isNotEmpty())importImages(null,uris)}
 val activity=ctx as MainActivity
 val homeRequest=activity.homeRequests
 val resumed=activity.resumeRequests
 val homeApp=remember(resumed){isHomeApp(ctx)}
 val homeRole=rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()){}
 var appSearch by rememberSaveable{mutableStateOf("")}
 var launcherError by remember{mutableStateOf("")}
 val appList=remember(page,resumed){if(page==6)launchItems(ctx)else emptyList()}
 LaunchedEffect(homeRequest){if(homeRequest>0){page=0;appSearch=""}}
 fun chooseHome(){
 runCatching{
 if(Build.VERSION.SDK_INT>=29){
 val rm=ctx.getSystemService(RoleManager::class.java)
 if(rm!=null&&rm.isRoleAvailable(RoleManager.ROLE_HOME)&&!rm.isRoleHeld(RoleManager.ROLE_HOME))homeRole.launch(rm.createRequestRoleIntent(RoleManager.ROLE_HOME))
 else ctx.startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
 }else ctx.startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
 }.onFailure{launcherError="Open Android Settings → Default apps → Home app."}
 }
 val currentMonth=monthKey()
 val currentHobbies=remember(refresh,currentMonth){store.roster(currentMonth,hobbies)}
 var selectedHobby by remember{mutableStateOf(store.session(currentHobbies.first()).hobby.let{if(it in currentHobbies)it else currentHobbies.first()})}
 var session by remember{mutableStateOf(store.session(selectedHobby))}
 var addDialog by rememberSaveable{mutableStateOf(false)}
 var name by rememberSaveable{mutableStateOf("")}
 var hobbyEditMonth by rememberSaveable{mutableStateOf(monthKey())}
 var hobbyEditId by rememberSaveable{mutableStateOf<String?>(null)}
 var themeDialog by remember{mutableStateOf(false)}
 var defaultThemeDialog by remember{mutableStateOf(false)}
 var artworkImportDialog by rememberSaveable{mutableStateOf(false)}
 var notes by remember{mutableStateOf(store.notes())}
 var editing by rememberSaveable{mutableStateOf<String?>(null)}
 var draft by rememberSaveable{mutableStateOf("")}
 var draftPhoto by rememberSaveable{mutableStateOf("")}
 var pendingCapture by rememberSaveable{mutableStateOf("")}
 var snapDialog by remember{mutableStateOf(false)}
 var photoError by remember{mutableStateOf("")}
 var viewingPhoto by remember{mutableStateOf("")}
 val photoDir=remember{File(ctx.filesDir,"journal_photos").apply{mkdirs()}}
 fun discardDraftPhoto(){
 if(draftPhoto.isNotEmpty()&&notes.none{it.photo==draftPhoto})File(photoDir,draftPhoto).delete()
 draftPhoto=""
 }
 fun setDraftPhoto(newName:String){discardDraftPhoto();draftPhoto=newName;photoError=""}
 fun importPhoto(uri:Uri):String{
 val bounds=BitmapFactory.Options().apply{inJustDecodeBounds=true}
 ctx.contentResolver.openInputStream(uri)?.use{BitmapFactory.decodeStream(it,null,bounds)}
 if(bounds.outWidth<=0||bounds.outHeight<=0)error("Invalid image")
 var sample=1
 while(maxOf(bounds.outWidth,bounds.outHeight)/sample>2400)sample*=2
 val options=BitmapFactory.Options().apply{inSampleSize=sample}
 val bitmap=ctx.contentResolver.openInputStream(uri)?.use{BitmapFactory.decodeStream(it,null,options)}?:error("Unreadable image")
 val filename=UUID.randomUUID().toString()+".jpg"
 File(photoDir,filename).outputStream().use{if(!bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG,90,it))error("Save failed")}
 bitmap.recycle()
 return filename
 }
 val photoPicker=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()){uri->
 if(uri!=null)runCatching{setDraftPhoto(importPhoto(uri))}.onFailure{photoError="Could not attach that photo."}
 }
 val capture=rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()){success->
 if(pendingCapture.isNotEmpty()){
 val file=File(photoDir,pendingCapture)
 if(success&&file.length()>0){
 val capturedName=pendingCapture
 runCatching{
 val uri=FileProvider.getUriForFile(ctx,ctx.packageName+".photos",file)
 setDraftPhoto(importPhoto(uri))
 }.onFailure{photoError="Could not save photo."}
 File(photoDir,capturedName).delete()
 }else file.delete()
 pendingCapture=""
 }
 }
 fun takeSnap(){
 runCatching{
 pendingCapture=UUID.randomUUID().toString()+".jpg"
 val file=File(photoDir,pendingCapture).apply{createNewFile()}
 capture.launch(FileProvider.getUriForFile(ctx,ctx.packageName+".photos",file))
 }.onFailure{if(pendingCapture.isNotEmpty())File(photoDir,pendingCapture).delete();pendingCapture="";photoError="Camera unavailable. You can choose a photo instead."}
 }

 var deleteNote by remember{mutableStateOf<Note?>(null)}
 var notify by remember{mutableStateOf(store.p.getBoolean("notify",true))}
 var rain by remember{mutableStateOf(store.p.getBoolean("rain",false))}
 var rainVolume by remember{mutableFloatStateOf(store.p.getFloat("rainVolume",.35f))}
 var focusMins by remember{mutableIntStateOf(store.p.getInt("focusMinutes",25))}
 var breakMins by remember{mutableIntStateOf(store.p.getInt("breakMinutes",5))}
 var longBreakMins by remember{mutableIntStateOf(store.p.getInt("longBreakMinutes",15))}
 var timerExpanded by rememberSaveable{mutableStateOf(false)}
 var timerSettings by remember{mutableStateOf(false)}
 var activityPicker by remember{mutableStateOf(false)}
 var replaceError by remember{mutableStateOf("")}
 val picker=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()){uri->
 if(uri!=null){
 runCatching{
 val bitmap=ctx.contentResolver.openInputStream(uri)?.use{BitmapFactory.decodeStream(it)}?:error("Could not read image")
 val max=1600f/maxOf(bitmap.width,bitmap.height)
 val resized=if(max<1)android.graphics.Bitmap.createScaledBitmap(bitmap,(bitmap.width*max).toInt().coerceAtLeast(1),(bitmap.height*max).toInt().coerceAtLeast(1),false)else bitmap
 File(ctx.filesDir,"portrait.img").outputStream().use{resized.compress(android.graphics.Bitmap.CompressFormat.PNG,100,it)}
 sceneRevision++
 }.onFailure{replaceError="Could not load that image."}
 }
 }
 val permission=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){}
 LaunchedEffect(Unit){
 while(true){val q=store.session(selectedHobby);if(q!=session){session=q;refresh++};delay(400)}
 }
 fun open(p:Int){editing=null;page=p}
 fun change(h:String,m:String){val available=store.roster(monthKey(),hobbies);val id=h.takeIf{it in available}?:available.first();selectedHobby=id;store.configure(id,m);session=store.session(id);refresh++}
 fun pause(){store.pause(ctx);session=store.session();refresh++}
 fun start(){if(!session.running){val available=store.roster(monthKey(),hobbies);val id=selectedHobby.takeIf{it in available}?:available.first();if(session.hobby!=id||session.elapsed==0L||session.elapsed>=session.duration){if(session.hobby!=id)change(id,session.mode)};store.start(ctx);session=store.session();refresh++}}
 fun saveDraft(){
 val text=draft.trim()
 if(text.isNotEmpty()||draftPhoto.isNotEmpty()){
 val id=editing?:UUID.randomUUID().toString()
 val old=notes.firstOrNull{it.id==id}
 val date=old?.date?:LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy · HH:mm"))
 notes=listOf(Note(id,date,text,draftPhoto))+notes.filter{it.id!=id}
 store.saveNotes(notes)
 if(old!=null&&old.photo.isNotEmpty()&&old.photo!=draftPhoto)File(photoDir,old.photo).delete()
 }
 editing=null;draft="";draftPhoto="";photoError=""
 }
 BackHandler(page!=0||homeApp){if(editing!=null){saveDraft()}else if(page==1&&timerExpanded)timerExpanded=false else if(page!=0)open(0)}
 @Composable fun header(title:String,extra:(@Composable ()->Unit)?=null){
 Row(Modifier.fillMaxWidth().padding(bottom=12.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
 IconTile("back","Back to cozy corner",{if(editing!=null)saveDraft()else open(0)},Modifier.size(48.dp))
 PixelText(title,Modifier.weight(1f),size=19,bold=true,align=TextAlign.Center)
 if(extra!=null)extra()else Spacer(Modifier.width(48.dp))
 }
 }
 @Composable fun monthArt(m:String,people:List<String>){
 val done=remember(refresh,m,people){store.completed(people,m)}
 val total=(people.size*24).coerceAtLeast(1)
 val fraction=remember(refresh,m,people){store.monthlyProgress(people,m)}
 val imported=remember(artRevision,m){store.importedArt(m)}
 val picture=remember(refresh,m){store.picture(m)}
 val earned=remember(refresh,m,people){store.creditedSeconds(people,m)}
 Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally){
 Box(Modifier.widthIn(max=360.dp).fillMaxWidth().pixelFrame(frameLight).padding(7.dp)){if(imported!=null)ImportedPainting(imported,m,people.size,earned,Modifier.fillMaxWidth())else if(m==monthKey()){Box(Modifier.fillMaxWidth().aspectRatio(1.5f).background(forest).padding(12.dp),contentAlignment=Alignment.Center){PixelText("Import "+store.theme(m).lowercase(Locale.ROOT)+" in Settings",color=paperLight,size=13,align=TextAlign.Center)}}else MonthlyArt(picture,m,fraction,Modifier.fillMaxWidth())}
 Spacer(Modifier.height(8.dp))
 PixelText(if(fraction>=1f)"100%" else String.format(Locale.US,"%.1f%%",fraction*100),size=22,bold=true)
 Box(Modifier.fillMaxWidth().height(15.dp).pixelFrame(paperLight).padding(5.dp)){
 Box(Modifier.fillMaxHeight().fillMaxWidth(fraction.coerceIn(0f,1f)).background(forest))
 }
 val actual=remember(refresh,m,people){people.sumOf{store.monthlySeconds(it,m)}}
 PixelText(timeText(actual)+" logged · "+(total/2)+" h goal",size=12)
 if(fraction>=1f&&imported!=null){
 val label=remember(artRevision,imported.name){artworkLabel(store.p,imported)}
 if(label!=null){
 Spacer(Modifier.height(10.dp))
 PixelText(label.title,Modifier.fillMaxWidth(),size=16,bold=true,align=TextAlign.Center)
 PixelText(label.credit,Modifier.fillMaxWidth(),size=12,color=forest,align=TextAlign.Center)
 }
 }
 }
 }
 @Composable fun taskSheet(m:String,people:List<String>){
 Column(verticalArrangement=Arrangement.spacedBy(10.dp)){
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){PixelText("Hobbies",Modifier.weight(1f),size=17,bold=true);PixelButton("+ Hobby",{hobbyEditMonth=m;hobbyEditId=null;name="";addDialog=true})}
 PixelText("12 hours per hobby · anytime this month",size=12)
 people.forEach{h->
 val seconds=remember(refresh,m,h){store.monthlySeconds(h,m)}
 Column(Modifier.fillMaxWidth().pixelFrame(paperLight).padding(12.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
 fun editName(){hobbyEditMonth=m;hobbyEditId=h;name=store.hobbyName(m,h);addDialog=true}
 val displayName=remember(refresh,m,h){store.hobbyName(m,h)}
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
 PixelText(displayName,Modifier.weight(1f).clickable(role=Role.Button,onClickLabel="Rename hobby"){editName()}.padding(vertical=10.dp),bold=true)
 PixelButton("Edit name",{editName()})
 }
 PixelText(timeText(seconds)+" / 12 h",size=12)
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(9.dp)){
 HobbyProgress(seconds,Modifier.weight(1f))
 IconTile("plus","Log 30 minutes for "+store.hobbyName(m,h),{store.add(h,week(),m,1800);refresh++},Modifier.size(48.dp),enabled=m==monthKey())
 }
 }
 }
 }
 }
 @Composable fun timer(){
 BoxWithConstraints(Modifier.fillMaxSize().background(timerBackground).drawBehind{
 val step=9.dp.toPx();val dot=1.dp.toPx()
 var x=step/2;while(x<size.width){var y=step/2;while(y<size.height){drawRect(Color(0x245B3528),Offset(x,y),Size(dot,dot));y+=step};x+=step}
 }.windowInsetsPadding(WindowInsets.safeDrawing)){
 val compact=maxHeight<470.dp
 val panelWidth=if(compact)520.dp else 440.dp
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=if(compact)10.dp else 18.dp,vertical=if(compact)6.dp else 14.dp),horizontalAlignment=Alignment.CenterHorizontally){
 if(!timerExpanded)Row(Modifier.widthIn(max=panelWidth).fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
 TimerIconKey("back","Back to cozy corner",{open(0)})
 PixelText("Pomodoro",Modifier.weight(1f),size=15,bold=true,color=timerEdge,align=TextAlign.Center)
 Spacer(Modifier.width(56.dp))
 }
 Spacer(Modifier.weight(1f,fill=true))
 Column(Modifier.widthIn(max=panelWidth).fillMaxWidth().timerFrame().padding(horizontal=if(compact)12.dp else 15.dp,vertical=if(compact)12.dp else 22.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(if(compact)8.dp else 18.dp)){
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
 listOf("Focus" to "Pomodoro","Break" to "Short Break","Long Break" to "Long Break").forEach{(mode,label)->
 TimerKey(label,{if(session.mode!=mode)change(selectedHobby,mode)},Modifier.weight(1f),selected=session.mode==mode,enabled=!session.running||session.mode==mode)
 }
 }
 if(session.mode!="Break"&&session.mode!="Long Break"){
 TimerKey("Activity: "+store.hobbyName(if(session.elapsed>0&&session.elapsed<session.duration||session.running)store.p.getString("timerMonth",currentMonth)?:currentMonth else currentMonth,if(session.running||session.elapsed>0&&session.elapsed<session.duration)session.hobby else selectedHobby)+"  ▾",{activityPicker=true},Modifier.fillMaxWidth(),enabled=!session.running)
 }
 PixelClock(clockText(session),Modifier.fillMaxWidth(.92f).height(if(compact)60.dp else 104.dp))
 TimerKey(if(session.running)"PAUSE"else if(session.elapsed>0&&session.elapsed<session.duration)"RESUME"else "START",{if(session.running)pause()else start()},Modifier.fillMaxWidth(.66f),selected=true,large=true)
 Row(horizontalArrangement=Arrangement.spacedBy(10.dp),verticalAlignment=Alignment.CenterVertically){
 TimerIconKey("reset","Reset timer",{pause();change(selectedHobby,session.mode)})
 TimerIconKey("gear","Timer settings",{timerSettings=true})
 TimerIconKey(if(timerExpanded)"collapse"else "expand",if(timerExpanded)"Exit expanded timer"else "Expand timer",{timerExpanded=!timerExpanded})
 }
 }
 Spacer(Modifier.height(14.dp))
 val fraction=if(session.mode=="Free")0f else (1f-session.elapsed.toDouble().div(session.duration.coerceAtLeast(1L)).toFloat()).coerceIn(0f,1f)
 Box(Modifier.widthIn(max=panelWidth).fillMaxWidth().height(25.dp).timerFrame().padding(3.dp).semantics{progressBarRangeInfo=ProgressBarRangeInfo(fraction,0f..1f)}){
 Box(Modifier.fillMaxHeight().fillMaxWidth(fraction).background(timerAccent))
 }
 if(!timerExpanded){
 Spacer(Modifier.height(16.dp))
 Row(Modifier.widthIn(max=panelWidth).fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
 TimerKey("30 min Pixel",{if(session.mode!="Pixel")change(selectedHobby,"Pixel")},Modifier.weight(1f),selected=session.mode=="Pixel",enabled=!session.running||session.mode=="Pixel")
 TimerKey("Free timer",{if(session.mode!="Free")change(selectedHobby,"Free")},Modifier.weight(1f),selected=session.mode=="Free",enabled=!session.running||session.mode=="Free")
 }
 }
 Spacer(Modifier.weight(1f,fill=true))
 }
 }
 if(activityPicker)AlertDialog(
 onDismissRequest={activityPicker=false},
 containerColor=paperLight,
 title={PixelText("Choose activity",size=18,bold=true)},
 text={Column(Modifier.fillMaxWidth().heightIn(max=360.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){
 currentHobbies.forEach{h->TimerKey(store.hobbyName(currentMonth,h),{if(!session.running&&selectedHobby!=h)change(h,session.mode);activityPicker=false},Modifier.fillMaxWidth(),selected=selectedHobby==h,enabled=!session.running)}
 }},
 confirmButton={TextButton(onClick={activityPicker=false}){Text("Cancel")}}
 )
 if(timerSettings)AlertDialog(onDismissRequest={timerSettings=false},title={PixelText("Timer settings",size=18,bold=true)},text={
 Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){
 listOf(Triple("Pomodoro","Focus",focusMins),Triple("Short break","Break",breakMins),Triple("Long break","Long Break",longBreakMins)).forEach{(label,mode,value)->
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
 PixelText(label,Modifier.weight(1f),size=12)
 fun adjust(delta:Int){
 val n=(value+delta).coerceIn(1,if(mode=="Focus")120 else 60)
 when(mode){"Focus"->{focusMins=n;store.p.edit().putInt("focusMinutes",n).apply()};"Break"->{breakMins=n;store.p.edit().putInt("breakMinutes",n).apply()};else->{longBreakMins=n;store.p.edit().putInt("longBreakMinutes",n).apply()}}
 if(!session.running&&session.elapsed==0L&&session.mode==mode)change(selectedHobby,mode)
 }
 PixelButton("−",{adjust(-1)},enabled=!session.running)
 PixelText(value.toString()+"m",size=12)
 PixelButton("+",{adjust(1)},enabled=!session.running)
 }
 }
 Row(verticalAlignment=Alignment.CenterVertically){PixelText("Rain sound",Modifier.weight(1f),size=12);Switch(checked=rain,onCheckedChange={rain=it;store.p.edit().putBoolean("rain",it).apply()})}
 PixelText("Rain volume",size=12)
 Slider(value=rainVolume,onValueChange={rainVolume=it;store.p.edit().putFloat("rainVolume",it).apply()},enabled=rain)
 Row(verticalAlignment=Alignment.CenterVertically){PixelText("Completion notifications",Modifier.weight(1f),size=12);Switch(checked=notify,onCheckedChange={notify=it;store.p.edit().putBoolean("notify",it).apply();if(it&&Build.VERSION.SDK_INT>=33)permission.launch(Manifest.permission.POST_NOTIFICATIONS)})}
 }
 },confirmButton={TextButton(onClick={timerSettings=false}){Text("Done")}})
 }
 @Composable fun tracker(wide:Boolean){
 val m=monthString;val people=remember(refresh,m,hobbies){store.roster(m,hobbies)}
 val started=remember(refresh,m,people){people.any{store.monthlySeconds(it,m)>0}}
 Column(Modifier.fillMaxSize()){
 header(month.format(DateTimeFormatter.ofPattern("MMMM yyyy")))
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
 PixelButton("‹",{monthString=month.minusMonths(1).toString()})
 PixelButton(store.theme(m),{themeDialog=true},enabled=m==monthKey()&&(!started||!store.hasImportedAssignment(m)))
 PixelButton("›",{monthString=month.plusMonths(1).toString()})
 }
 Spacer(Modifier.height(12.dp))
 if(wide)Row(Modifier.fillMaxSize(),horizontalArrangement=Arrangement.spacedBy(18.dp)){
 Column(Modifier.weight(1f).verticalScroll(rememberScrollState())){monthArt(m,people)}
 Column(Modifier.weight(1f).verticalScroll(rememberScrollState())){taskSheet(m,people)}
 }else Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(16.dp)){monthArt(m,people);taskSheet(m,people)}
 }
 }
 @Composable fun gallery(){
 Column(Modifier.fillMaxSize()){
 header("Gallery")
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
 PixelButton("‹",{monthString=month.minusYears(1).toString()});PixelText(month.year.toString(),size=17,bold=true);PixelButton("›",{monthString=month.plusYears(1).toString()})
 }
 Spacer(Modifier.height(12.dp))
 LazyVerticalGrid(columns=GridCells.Adaptive(132.dp),verticalArrangement=Arrangement.spacedBy(12.dp),horizontalArrangement=Arrangement.spacedBy(12.dp)){
 items((1..12).toList()){n->
 val m=YearMonth.of(month.year,n).toString();val people=remember(refresh,m,hobbies){store.roster(m,hobbies)}
 val fraction=remember(refresh,m,people){store.monthlyProgress(people,m)}
 Column(Modifier.fillMaxWidth().clipToBounds().pixelFrame(paperLight).clickable{monthString=m;open(2)}.padding(10.dp),horizontalAlignment=Alignment.CenterHorizontally){
 val imported=remember(artRevision,m){store.importedArt(m)}
 Box(Modifier.fillMaxWidth().aspectRatio(1f).clipToBounds().background(parchment),contentAlignment=Alignment.Center){
 if(imported!=null)ImportedPainting(imported,m,people.size,remember(refresh,m,people){store.creditedSeconds(people,m)},Modifier.matchParentSize(),fitSlot=true)else if(m==monthKey()){Box(Modifier.fillMaxSize().background(forest))}else MonthlyArt(remember(refresh,m){store.picture(m)},m,fraction,Modifier.fillMaxSize())
 }
 Spacer(Modifier.height(5.dp));PixelText(YearMonth.parse(m).format(DateTimeFormatter.ofPattern("MMM")),size=12,bold=true)
 PixelText(String.format(Locale.US,"%.0f%%",fraction*100),size=11)
 }
 }
 }
 }
 }
 @Composable fun journal(){
 Column(Modifier.fillMaxSize()){
 header(if(editing==null)"Thoughts"else "Your thoughts"){
 if(editing==null)Spacer(Modifier.size(48.dp))
 else PixelButton("Save",{saveDraft()})
 }
 if(editing!=null){
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)){
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
 PixelText("A little space for your day.",Modifier.weight(1f),size=12)
 IconTile("camera","Add a snap",{snapDialog=true},Modifier.size(48.dp))
 }
 if(draftPhoto.isNotEmpty()){
 JournalPhoto(File(photoDir,draftPhoto),Modifier.fillMaxWidth().heightIn(max=270.dp).clickable{viewingPhoto=draftPhoto})
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.End){TextButton(onClick={discardDraftPhoto()}){PixelText("Remove photo",size=12)}}
 }
 if(photoError.isNotEmpty())PixelText(photoError,size=12)
 OutlinedTextField(value=draft,onValueChange={draft=it},modifier=Modifier.fillMaxWidth().heightIn(min=180.dp),placeholder={Text("Write freely...")})
 PixelButton("Save thought",{saveDraft()},Modifier.fillMaxWidth())
 }
 }else Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
 PixelText("Little moments",Modifier.weight(1f),size=15,bold=true)
 IconTile("camera","New photo thought",{editing=UUID.randomUUID().toString();draft="";draftPhoto="";photoError="";snapDialog=true},Modifier.size(48.dp))
 }
 PixelButton("Write a thought",{editing=UUID.randomUUID().toString();draft="";draftPhoto="";photoError=""},Modifier.fillMaxWidth())
 if(notes.isEmpty()){PixelText("No thoughts yet.",size=14)}
 notes.forEach{n->
 Column(Modifier.fillMaxWidth().pixelFrame(paperLight).clickable{editing=n.id;draft=n.body;draftPhoto=n.photo;photoError=""}.padding(13.dp)){
 PixelText(n.date,size=11,color=forest,bold=true)
 if(n.photo.isNotEmpty()){Spacer(Modifier.height(8.dp));JournalPhoto(File(photoDir,n.photo),Modifier.fillMaxWidth().heightIn(max=230.dp).clickable{viewingPhoto=n.photo})}
 if(n.body.isNotBlank()){Spacer(Modifier.height(6.dp));Text(n.body,maxLines=4,overflow=TextOverflow.Ellipsis,color=inkBrown)}
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.End){TextButton(onClick={deleteNote=n}){PixelText("Delete",size=11)}}
 }
 }
 }
 }
 }
 @Composable fun settings(){
 Column(Modifier.fillMaxSize()){
 header("Settings")
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(14.dp)){
 PixelButton("Import artwork",{artworkImportDialog=true},Modifier.fillMaxWidth())
 PixelButton("Change background",{replaceError="";picker.launch("image/*")},Modifier.fillMaxWidth())
 if(replaceError.isNotEmpty())PixelText(replaceError,size=12)
 PixelButton("Default launcher",{chooseHome()},Modifier.fillMaxWidth())
 if(launcherError.isNotEmpty())PixelText(launcherError,size=12)
 PixelButton("Themes: "+store.defaultTheme(),{defaultThemeDialog=true},Modifier.fillMaxWidth())
 }
 }
 if(artworkImportDialog)AlertDialog(onDismissRequest={artworkImportDialog=false},containerColor=paperLight,title={PixelText("Import artwork",size=18,bold=true)},text={
 Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(10.dp)){
 PixelText("Import as",size=13,bold=true)
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
 artworkThemes.forEach{t->FilterChip(selected=importCategory==t,onClick={importCategory=t},enabled=!importing,label={PixelText(t,size=12)})}
 }
 PixelButton("Choose folder",{artFolderPicker.launch(null)},Modifier.fillMaxWidth(),enabled=!importing)
 PixelButton("Choose images",{artImagePicker.launch(arrayOf("image/*"))},Modifier.fillMaxWidth(),enabled=!importing)
 PixelText("$paintingCount paintings · "+(libraryCount-paintingCount)+" landscapes",size=12)
 if(importStatus.isNotEmpty())PixelText(importStatus,size=12)
 }
 },confirmButton={TextButton(onClick={artworkImportDialog=false}){Text("Close")}})
 }
 @Composable fun appDrawer(){
 val launchPrefs=remember{ctx.getSharedPreferences("app_launch_counts",Context.MODE_PRIVATE)}
 val topApps=remember(appList){
 appList.groupBy{it.component.packageName}.values.map{it.first()}.sortedWith(
 compareByDescending<LaunchItem>{launchPrefs.getLong("count|"+it.component.packageName,0L)}
 .thenByDescending{launchPrefs.getLong("last|"+it.component.packageName,0L)}
 .thenBy{it.label.lowercase(Locale.ROOT)}
 ).take(3)
 }
 @Composable fun appTile(app:LaunchItem,modifier:Modifier=Modifier){
 Column(modifier.clickable(role=Role.Button){
 runCatching{
 ctx.startActivity(Intent.makeMainActivity(app.component).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
 val key="count|"+app.component.packageName
 launchPrefs.edit().putLong(key,launchPrefs.getLong(key,0L)+1L).putLong("last|"+app.component.packageName,System.currentTimeMillis()).apply()
 launcherError="";appSearch="";open(0)
 }.onFailure{launcherError="Could not open "+app.label}
 }.padding(5.dp),horizontalAlignment=Alignment.CenterHorizontally){
 val icon=remember(app.component){runCatching{app.icon.toBitmap(72,72).asImageBitmap()}.getOrNull()}
 if(icon!=null)Image(bitmap=icon,contentDescription=null,modifier=Modifier.size(48.dp))
 PixelText(app.label,size=11,align=TextAlign.Center)
 }
 }
 Column(Modifier.fillMaxSize()){
 header("Apps")
 OutlinedTextField(value=appSearch,onValueChange={appSearch=it},singleLine=true,modifier=Modifier.fillMaxWidth(),placeholder={Text("Search apps")})
 Spacer(Modifier.height(12.dp))
 if(launcherError.isNotEmpty())PixelText(launcherError,size=12)
 LazyVerticalGrid(columns=GridCells.Adaptive(88.dp),verticalArrangement=Arrangement.spacedBy(12.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){
 if(appSearch.isBlank()&&topApps.isNotEmpty()){
 item(span={GridItemSpan(maxLineSpan)}){
 Column(Modifier.fillMaxWidth().pixelFrame(paperLight).padding(10.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
 PixelText("Most used",size=13,bold=true)
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
 topApps.forEach{app->appTile(app,Modifier.weight(1f))}
 }
 }
 }
 item(span={GridItemSpan(maxLineSpan)}){PixelText("All apps",size=13,bold=true)}
 }
 items(appList.filter{it.label.contains(appSearch,true)},key={it.component.flattenToString()}){app->appTile(app,Modifier.fillMaxWidth())}
 }
 }
 }
 BoxWithConstraints(Modifier.fillMaxSize().background(forest)){
 val land=maxWidth>maxHeight;val wide=maxWidth>=720.dp&&land
 Scene(ctx,land,sceneRevision,Modifier.fillMaxSize())
 if(page==0){
 Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(12.dp)){
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)){
 Row(Modifier.weight(1f).heightIn(min=55.dp).pixelFrame(frame).padding(horizontal=12.dp,vertical=9.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
 PixelIcon("hour",Modifier.size(24.dp),paperLight)
 val total=remember(refresh){store.totalSeconds()}
 PixelText(timeText(total),size=if(wide)21 else 16,color=paperLight,bold=true)
 }
 IconTile("book","Thoughts journal",{open(4)})
 IconTile("gear","Settings",{open(5)})
 }
 val homeTime by produceState(initialValue=android.text.format.DateFormat.getTimeFormat(ctx).format(java.util.Date()),resumed){
 while(true){
 value=android.text.format.DateFormat.getTimeFormat(ctx).format(java.util.Date())
 delay(1000L)
 }
 }
 if(session.running||session.elapsed>0&&session.elapsed<session.duration){
 Row(Modifier.padding(top=7.dp).pixelFrame(frame).clickable{open(1)}.padding(horizontal=12.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)){
 PixelIcon("clock",Modifier.size(23.dp));PixelText(store.hobbyName(store.p.getString("timerMonth",currentMonth)?:currentMonth,session.hobby)+" · "+clockText(session),size=14,color=paperLight,bold=true)
 }
 }
 BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()){
 val orientation=if(land)"landscape"else "portrait"
 val xKey="homeClockX|"+orientation
 val yKey="homeClockY|"+orientation
 var clockX by remember(orientation){mutableFloatStateOf(store.p.getFloat(xKey,0f).coerceIn(0f,1f))}
 var clockY by remember(orientation){mutableFloatStateOf(store.p.getFloat(yKey,0f).coerceIn(0f,1f))}
 var clockSize by remember{mutableStateOf(IntSize.Zero)}
 val availableX=(constraints.maxWidth-clockSize.width).coerceAtLeast(0).toFloat()
 val availableY=(constraints.maxHeight-clockSize.height).coerceAtLeast(0).toFloat()
 fun saveClockPosition(){store.p.edit().putFloat(xKey,clockX).putFloat(yKey,clockY).apply()}
 PixelText(homeTime,Modifier
 .offset{IntOffset((clockX*availableX).roundToInt(),(clockY*availableY).roundToInt())}
 .onSizeChanged{clockSize=it}
 .pointerInput(orientation,availableX,availableY){
 detectDragGesturesAfterLongPress(
 onDragEnd={saveClockPosition()},
 onDragCancel={saveClockPosition()}
 ){change,amount->
 change.consume()
 if(availableX>0f)clockX=(clockX+amount.x/availableX).coerceIn(0f,1f)
 if(availableY>0f)clockY=(clockY+amount.y/availableY).coerceIn(0f,1f)
 }
 }
 .semantics{contentDescription="Clock, "+homeTime+". Long press and drag to reposition."}
 .padding(vertical=5.dp),
 size=if(wide)52 else 44,color=parchment,bold=true)
 }
 BoxWithConstraints(Modifier.fillMaxWidth().padding(bottom=4.dp)){
 val gap=if(wide)22.dp else 10.dp
 val tile=((maxWidth-gap*3)/4).coerceAtMost(if(wide)76.dp else 68.dp)
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(gap,Alignment.CenterHorizontally)){
 IconTile("clock","Pomodoro",{open(1)},Modifier.size(tile))
 IconTile("pixels","Pixel tracker",{open(2)},Modifier.size(tile))
 IconTile("gallery","Gallery",{open(3)},Modifier.size(tile))
 IconTile("apps","Apps",{appSearch="";open(6)},Modifier.size(tile))
 }
 }
 }
 }else if(page==1){
 timer()
 }else{
 Box(Modifier.fillMaxSize().background(Color(0x99261F19)).windowInsetsPadding(WindowInsets.safeDrawing).padding(if(wide)18.dp else 8.dp),contentAlignment=Alignment.Center){
 Column(Modifier.widthIn(max=if(wide&&page==2)1100.dp else if(wide)680.dp else 600.dp).fillMaxSize().pixelFrame(parchment).padding(if(wide)20.dp else 12.dp)){
 when(page){
 2->tracker(wide)
 3->gallery()
 4->journal()
 5->settings()
 6->appDrawer()
 }
 }
 }
 }
 }
 if(addDialog){
 val trimmed=name.trim()
 val existing=store.roster(hobbyEditMonth,hobbies)
 val valid=trimmed.isNotBlank()&&trimmed.length<=60&&!trimmed.contains('|')&&existing.none{it!=hobbyEditId&&store.hobbyName(hobbyEditMonth,it).equals(trimmed,true)}
 AlertDialog(onDismissRequest={addDialog=false},title={PixelText(if(hobbyEditId==null)"A new hobby"else "Rename hobby",size=18,bold=true)},text={
 Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
 PixelText(YearMonth.parse(hobbyEditMonth).format(DateTimeFormatter.ofPattern("MMMM yyyy")),size=12)
 OutlinedTextField(value=name,onValueChange={name=it},singleLine=true,label={Text("Hobby name")},isError=trimmed.isNotEmpty()&&!valid)
 }
 },confirmButton={TextButton(enabled=valid,onClick={
 val id=hobbyEditId
 if(id==null)store.addMonthlyHobby(hobbyEditMonth,hobbies,trimmed)else store.renameHobby(hobbyEditMonth,id,trimmed)
 refresh++;name="";hobbyEditId=null;addDialog=false
 }){Text(if(hobbyEditId==null)"Add"else "Save")}},dismissButton={TextButton(onClick={addDialog=false}){Text("Cancel")}})
 }
 if(themeDialog||defaultThemeDialog)AlertDialog(onDismissRequest={themeDialog=false;defaultThemeDialog=false},title={PixelText("Artwork theme",size=18,bold=true)},text={Column(Modifier.heightIn(max=380.dp).verticalScroll(rememberScrollState())){artworkThemes.forEach{t->Row(Modifier.fillMaxWidth().clickable{if(defaultThemeDialog)store.p.edit().putString("defaultTheme",t).apply()else store.setTheme(monthString,t);refresh++;artRevision++;themeDialog=false;defaultThemeDialog=false}.padding(12.dp)){PixelText(t,size=14)}}}},confirmButton={TextButton(onClick={themeDialog=false;defaultThemeDialog=false}){Text("Close")}})
 if(snapDialog)AlertDialog(onDismissRequest={snapDialog=false},title={PixelText("A little snap",size=18,bold=true)},text={
 Column(verticalArrangement=Arrangement.spacedBy(10.dp)){
 PixelButton("Take a photo",{snapDialog=false;takeSnap()},Modifier.fillMaxWidth())
 PixelButton("Choose from gallery",{snapDialog=false;photoPicker.launch("image/*")},Modifier.fillMaxWidth())
 }
 },confirmButton={TextButton(onClick={snapDialog=false}){Text("Cancel")}})
 if(viewingPhoto.isNotEmpty())androidx.compose.ui.window.Dialog(onDismissRequest={viewingPhoto=""}){
 Column(Modifier.fillMaxWidth().pixelFrame(paperLight).padding(10.dp)){
 JournalPhoto(File(photoDir,viewingPhoto),Modifier.fillMaxWidth().heightIn(max=520.dp))
 PixelButton("Close",{viewingPhoto=""},Modifier.fillMaxWidth())
 }
 }
 deleteNote?.let{n->AlertDialog(onDismissRequest={deleteNote=null},title={Text("Delete this thought?")},text={Text("This removes it from your journal.")},confirmButton={TextButton(onClick={notes=notes.filter{it.id!=n.id};store.saveNotes(notes);if(n.photo.isNotEmpty())File(photoDir,n.photo).delete();deleteNote=null}){Text("Delete")}},dismissButton={TextButton(onClick={deleteNote=null}){Text("Cancel")}})}
}
@Composable private fun JournalPhoto(file:File,modifier:Modifier=Modifier){
 val bitmap=remember(file.absolutePath,file.lastModified()){
 val bounds=BitmapFactory.Options().apply{inJustDecodeBounds=true}
 BitmapFactory.decodeFile(file.absolutePath,bounds)
 var sample=1
 while(maxOf(bounds.outWidth,bounds.outHeight)/sample>1600)sample*=2
 BitmapFactory.decodeFile(file.absolutePath,BitmapFactory.Options().apply{inSampleSize=sample})?.asImageBitmap()
 }
 if(bitmap!=null)Image(bitmap=bitmap,contentDescription="Journal photo",modifier=modifier.aspectRatio((bitmap.width.toFloat()/bitmap.height).coerceIn(.7f,2f)),contentScale=ContentScale.Fit)
 else PixelText("Photo unavailable",size=12)
}
private fun channel(ctx:Context){
 val manager=ctx.getSystemService(NotificationManager::class.java)
 manager.createNotificationChannel(NotificationChannel("timer","Hobby timer",NotificationManager.IMPORTANCE_LOW))
 manager.createNotificationChannel(NotificationChannel("done","Session complete",NotificationManager.IMPORTANCE_DEFAULT))
}
private fun notifyDone(ctx:Context,mode:String){
 if(!Store(ctx).p.getBoolean("notify",true))return
 channel(ctx)
 if(Build.VERSION.SDK_INT>=33&&ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)return
 val pi=PendingIntent.getActivity(ctx,0,Intent(ctx,MainActivity::class.java),PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
 ctx.getSystemService(NotificationManager::class.java).notify(2,Notification.Builder(ctx,"done").setSmallIcon(R.drawable.icon).setContentTitle("A little time well spent").setContentText(mode+" session complete").setContentIntent(pi).setAutoCancel(true).build())
}
class TimerService:Service(){
 private val handler=Handler(Looper.getMainLooper())
 private var audio:AudioTrack?=null
 private lateinit var st:Store
 private fun rain(){
 val enabled=st.p.getBoolean("rain",false)
 if(!enabled){audio?.release();audio=null;return}
 if(audio==null)runCatching{
 val rate=22050;val data=ShortArray(rate*4);val random=Random(981);var smooth=0f
 for(i in data.indices){smooth=.88f*smooth+.12f*(random.nextFloat()*2-1);data[i]=(smooth*18000+(random.nextFloat()*2-1)*1000).toInt().coerceIn(-32768,32767).toShort()}
 val a=AudioTrack.Builder().setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()).setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(rate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()).setBufferSizeInBytes(data.size*2).setTransferMode(AudioTrack.MODE_STATIC).build()
 a.write(data,0,data.size);a.setLoopPoints(0,data.size,-1);audio=a;a.setVolume(st.p.getFloat("rainVolume",.35f));a.play()
 }
 audio?.setVolume(st.p.getFloat("rainVolume",.35f))
 }
 private fun notice():Notification{
 val q=st.session()
 val pi=PendingIntent.getActivity(this,0,Intent(this,MainActivity::class.java),PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
 val pause=PendingIntent.getService(this,5,Intent(this,TimerService::class.java).setAction("pause"),PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
 val b=Notification.Builder(this,"timer").setSmallIcon(R.drawable.icon).setContentTitle(st.hobbyName(st.p.getString("timerMonth",monthKey())?:monthKey(),q.hobby)+" · "+q.mode).setContentText("Your quiet time").setContentIntent(pi).setOngoing(true).addAction(Notification.Action.Builder(android.graphics.drawable.Icon.createWithResource(this,R.drawable.icon),"Pause",pause).build()).setUsesChronometer(true)
 if(q.mode=="Free")b.setWhen(System.currentTimeMillis()-q.elapsed*1000)else b.setWhen(System.currentTimeMillis()+(q.duration-q.elapsed)*1000).setChronometerCountDown(true)
 return b.build()
 }
 private val tick=object:Runnable{override fun run(){
 val completed=syncTimer(st)
 if(completed){notifyDone(this@TimerService,st.session().mode);stopSelf();return}
 if(!st.session().running){stopSelf();return}
 rain();handler.postDelayed(this,500)
 }}
 override fun onCreate(){super.onCreate();st=Store(this);channel(this)}
 override fun onBind(intent:Intent?):IBinder?=null
 override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int{
 if(intent?.action=="pause"){st.pause(this);stopSelf();return START_NOT_STICKY}
 if(!st.session().running){stopSelf();return START_NOT_STICKY}
 startForeground(1,notice());handler.removeCallbacks(tick);handler.post(tick);return START_STICKY
 }
 override fun onDestroy(){handler.removeCallbacks(tick);audio?.release();audio=null;super.onDestroy()}
}

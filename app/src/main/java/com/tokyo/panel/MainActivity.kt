package com.tokyo.panel
import android.app.*
import android.os.Bundle
import android.graphics.*
import android.view.*
import android.widget.*
import android.speech.tts.TextToSpeech
import android.media.ToneGenerator
import android.media.AudioManager
import java.util.Locale
import kotlin.math.hypot

class MainActivity : Activity() {
 private var tts:TextToSpeech?=null
 private var tone:ToneGenerator?=null
 private val sw=mutableMapOf<String,Switch>()
 private val cyan=Color.rgb(0,205,255)
 private lateinit var status:TextView
 override fun onCreate(savedInstanceState:Bundle?){
  super.onCreate(savedInstanceState)
  tts=TextToSpeech(this){if(it==TextToSpeech.SUCCESS)tts?.language=Locale.UK}
  tone=ToneGenerator(AudioManager.STREAM_MUSIC,65)
  val page=LinearLayout(this).apply{orientation=1;setPadding(20,24,20,24);setBackgroundColor(Color.rgb(9,12,20))}
  fun label(s:String,n:Float=15f,c:Int=Color.WHITE)=TextView(this).apply{text=s;textSize=n;setTextColor(c);setPadding(0,8,0,8)}
  fun heading(s:String){page.addView(label(s,17f,cyan))}
  fun toggle(name:String,checked:Boolean=true){val b=Switch(this).apply{text=name;setTextColor(Color.WHITE);isChecked=checked};sw[name]=b;page.addView(b)}
  page.addView(label("TOKYO PANEL",29f,cyan))
  page.addView(label("GAMING CONTROL CENTRE • V2.0",12f,Color.LTGRAY))
  status=label("READY • PRACTICE TOOLS ACTIVE",13f,Color.GREEN);page.addView(status)
  heading("CUSTOM SENSITIVITY CONTROLS")
  val names=listOf("General","Red Dot","2x Scope","4x Scope","Sniper","Fire Button Size")
  val defaults=listOf(95,90,85,78,48,55)
  names.forEachIndexed{i,name->
   val t=label("$name: ${defaults[i]}")
   val seek=SeekBar(this).apply{max=200;progress=defaults[i]}
   seek.setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{
    override fun onProgressChanged(b:SeekBar?,v:Int,u:Boolean){t.text="$name: $v"}
    override fun onStartTrackingTouch(b:SeekBar?){}
    override fun onStopTrackingTouch(b:SeekBar?){}
   })
   page.addView(t);page.addView(seek)
  }
  heading("PRACTICE ASSISTS")
  toggle("ZEN Aim Lock • simulator only")
  toggle("Headshot Boost • simulator only")
  toggle("Touch Speed • in-app response")
  toggle("Anti Shake • practice feedback")
  toggle("Audio Feedback")
  heading("QUICK PRESETS")
  val row=LinearLayout(this).apply{orientation=0}
  listOf("Balanced","Fast Drag","Steady").forEach{p->row.addView(Button(this).apply{text=p;setOnClickListener{status.text="$p preset selected • adjust sliders above"}} ,LinearLayout.LayoutParams(0,-2,1f))}
  page.addView(row)
  heading("HEADSHOT AIM SIMULATOR")
  page.addView(label("Tap the moving target. Hits and precision update live.",13f,Color.LTGRAY))
  val score=label("Hits: 0   Attempts: 0   Precision: 0%")
  val game=TargetView()
  game.stats={h,a->score.text="Hits: $h   Attempts: $a   Precision: ${if(a==0)0 else h*100/a}%";if(sw["Audio Feedback"]?.isChecked==true)tone?.startTone(ToneGenerator.TONE_PROP_BEEP,70)}
  page.addView(game,LinearLayout.LayoutParams(-1,dp(245)));page.addView(score)
  heading("FLOATING PANEL")
  page.addView(Button(this).apply {
   text="ENABLE FLOATING ICON"
   setOnClickListener {
    if (android.provider.Settings.canDrawOverlays(this@MainActivity)) {
     startService(android.content.Intent(this@MainActivity, FloatingPanelService::class.java))
     status.text="FLOATING ICON ENABLED"
    } else {
     val intent=android.content.Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
      android.net.Uri.parse("package:$packageName"))
     startActivity(intent)
     Toast.makeText(this@MainActivity,"Allow TOKYO PANEL to display over other apps, then return and tap Enable.",Toast.LENGTH_LONG).show()
    }
   }
  })
  page.addView(label("The floating controls are quick switches for this app's practice modes. They do not change Free Fire gameplay.",12f,Color.LTGRAY))
  heading("TOOLS")
  page.addView(Button(this).apply{text="CHECK AVAILABLE MEMORY";setOnClickListener{val am=getSystemService(ACTIVITY_SERVICE) as ActivityManager;val m=ActivityManager.MemoryInfo();am.getMemoryInfo(m);alert("Available RAM: ${m.availMem/1048576} MB. Android manages app memory; this does not clear other apps' private caches.")}})
  page.addView(Button(this).apply{text="VOICE COACH";setOnClickListener{tts?.speak("Track the target. Keep your movement smooth. Practise controlled taps and adjust sensitivity gradually.",TextToSpeech.QUEUE_FLUSH,null,"coach")}})
  page.addView(Button(this).apply{text="CROSSHAIR PRACTICE";setOnClickListener{alert("Use the simulator target to practise centering and timing. Crosshair practice is inside this app.")}})
  page.addView(label("LIMITS: Aim/headshot switches work only in this simulator. Touch Speed changes only this app's touch handling. They do not modify Free Fire or increase hardware touch sampling.",12f,Color.LTGRAY))
  setContentView(ScrollView(this).apply{addView(page)})
 }
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 private fun alert(s:String){AlertDialog.Builder(this).setTitle("TOKYO PANEL").setMessage(s).setPositiveButton("OK",null).show()}
 override fun onDestroy(){tts?.shutdown();tone?.release();super.onDestroy()}
 inner class TargetView:View(this){
 val p=Paint(3);var targetX=100f;var targetY=100f;var last=0L;var hits=0;var attempts=0
  var stats:((Int,Int)->Unit)?=null
  override fun onDraw(c:Canvas){c.drawColor(Color.rgb(19,27,42));p.color=Color.rgb(50,70,90);p.style=Paint.Style.STROKE;for(i in 1..3)c.drawCircle(width/2f,height/2f,i*35f,p)
   if(System.currentTimeMillis()-last>800){targetX=(45+Math.random()*(width-90).coerceAtLeast(1)).toFloat();targetY=(40+Math.random()*(height-80).coerceAtLeast(1)).toFloat();last=System.currentTimeMillis()}
   p.style=Paint.Style.FILL;p.color=cyan;c.drawCircle(targetX,targetY,23f,p);p.color=Color.WHITE;c.drawCircle(targetX,targetY,11f,p);p.color=Color.RED;c.drawCircle(targetX,targetY,4f,p);postInvalidateDelayed(100)
  }
  override fun onTouchEvent(e:MotionEvent):Boolean{if(e.action==MotionEvent.ACTION_DOWN){attempts++;val r=if(sw["Headshot Boost • simulator only"]?.isChecked==true)31f else 23f;if(hypot(e.x-targetX,e.y-targetY)<=r){hits++;targetX=(40+Math.random()*(width-80).coerceAtLeast(1)).toFloat();targetY=(35+Math.random()*(height-70).coerceAtLeast(1)).toFloat();last=System.currentTimeMillis()};stats?.invoke(hits,attempts);invalidate();return true};return true}

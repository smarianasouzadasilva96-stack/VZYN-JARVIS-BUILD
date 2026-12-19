package com.vzyn.jarvis

import android.app.*
import android.content.*
import android.graphics.PixelFormat
import android.os.*
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.*
import android.widget.*
import android.media.AudioManager
import android.content.pm.ServiceInfo
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import java.util.Locale

class JarvisOverlayService : Service(), TextToSpeech.OnInitListener {
    private lateinit var wm: WindowManager
    private lateinit var orb: TextView
    private var panel: LinearLayout? = null
    private var recognizer: SpeechRecognizer? = null
    private lateinit var tts: TextToSpeech
    private var callMode=false
    private var ttsReady=false
    private var pendingSpeech:String?=null
    private val cyan = 0xFF00D9FF.toInt(); private val dark = 0xFF0B1020.toInt()

    override fun onCreate() { super.onCreate(); try { if(ContextCompat.checkSelfPermission(this,android.Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED) throw IllegalStateException("Permissão de microfone ausente"); tts=TextToSpeech(this,this); createChannel(); if(Build.VERSION.SDK_INT>=29) startForeground(91,notification(),ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE) else startForeground(91,notification()); wm=getSystemService(WINDOW_SERVICE) as WindowManager; if(android.provider.Settings.canDrawOverlays(this)) showOrb() else stopSelf() } catch(e:Exception) { android.widget.Toast.makeText(this,"J.A.R.V.I.S.: "+(e.message ?: "falha no microfone"),android.widget.Toast.LENGTH_LONG).show(); stopSelf() } }
    override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int { if(!::orb.isInitialized && ::wm.isInitialized) showOrb(); return START_STICKY }
    private fun createChannel(){ getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel("jarvis","J.A.R.V.I.S.",NotificationManager.IMPORTANCE_LOW)) }
    private fun notification()=Notification.Builder(this,"jarvis").setSmallIcon(android.R.drawable.ic_btn_speak_now).setContentTitle("J.A.R.V.I.S. ativo").setContentText("Toque na bolinha para falar").setOngoing(true).build()
    private fun params(w:Int,h:Int)=WindowManager.LayoutParams(w,h,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT).apply{gravity=Gravity.TOP or Gravity.START;x=24;y=260}
    private fun showOrb(){ orb=TextView(this).apply{ text="✦"; textSize=30f; gravity=Gravity.CENTER; setTextColor(cyan); setBackgroundColor(0xFF101A2A.toInt()); setOnClickListener{showPanel();speak("J.A.R.V.I.S. online.")} }; wm.addView(orb,params(92,92)); drag(orb) }
    private fun drag(v:View){ var sx=0;var sy=0;var moved=false; v.setOnTouchListener { _,e -> when(e.action){MotionEvent.ACTION_DOWN->{sx=e.rawX.toInt();sy=e.rawY.toInt();moved=false;true};MotionEvent.ACTION_MOVE->{if(kotlin.math.abs(e.rawX-sx)>8||kotlin.math.abs(e.rawY-sy)>8)moved=true;val p=v.layoutParams as WindowManager.LayoutParams;p.x+=(e.rawX-sx).toInt();p.y+=(e.rawY-sy).toInt();wm.updateViewLayout(v,p);sx=e.rawX.toInt();sy=e.rawY.toInt();true};MotionEvent.ACTION_UP->{if(!moved)v.performClick();true};else->true} } }
    private fun showPanel(){ if(panel!=null)return; panel=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(28,24,28,20);setBackgroundColor(dark); addView(TextView(context).apply{text="J.A.R.V.I.S.";textSize=22f;setTextColor(cyan)}); addView(TextView(context).apply{text="Núcleo online • voz e IA local";setTextColor(0xFFB0B8C8.toInt());setPadding(0,4,0,16)}); addView(Button(context).apply{text="🎙  Ouvir comando";setOnClickListener{callMode=false;listen()}}); addView(Button(context).apply{text="📞  Iniciar chamada contínua";setOnClickListener{callMode=true;speak("Chamada iniciada. Estou ouvindo.");Handler(Looper.getMainLooper()).postDelayed({listen()},1200)}}); addView(Button(context).apply{text="⏹  Encerrar chamada";setOnClickListener{callMode=false;recognizer?.stopListening()}}); addView(Button(context).apply{text="🔊  Testar voz";setOnClickListener{speak("Estou online. Todos os sistemas principais estão operacionais.")}}); addView(Button(context).apply{text="×  Minimizar";setOnClickListener{closePanel()}})}; val p=params(340,WindowManager.LayoutParams.WRAP_CONTENT);p.x=18;p.y=180;wm.addView(panel,p) }
    private fun closePanel(){panel?.let{wm.removeView(it)};panel=null}
    private fun listen(){ if(!SpeechRecognizer.isRecognitionAvailable(this)){speak("Reconhecimento de voz indisponível neste dispositivo.");return}; recognizer?.destroy();recognizer=SpeechRecognizer.createSpeechRecognizer(this);recognizer!!.setRecognitionListener(object:RecognitionListener{override fun onResults(b:Bundle){val q=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull() ?: "";val reply:(String)->Unit={answer->speak(answer);if(callMode)Handler(Looper.getMainLooper()).postDelayed({listen()},1800)};val quick=JarvisBrain.execute(this@JarvisOverlayService,q);if(quick.startsWith("Entendi:")) JarvisAiClient.ask(this@JarvisOverlayService,q){answer->Handler(Looper.getMainLooper()).post{reply(answer)}} else reply(quick)};override fun onError(e:Int){speak("Não consegui ouvir. Tente novamente.")};override fun onReadyForSpeech(p:Bundle?){};override fun onBeginningOfSpeech(){};override fun onRmsChanged(v:Float){};override fun onBufferReceived(b:ByteArray?){};override fun onEndOfSpeech(){};override fun onPartialResults(b:Bundle?){};override fun onEvent(t:Int,b:Bundle?){} });recognizer!!.startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply{putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR");putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)}) }
    private fun speak(text:String){if(!ttsReady){pendingSpeech=text;return};getSystemService(AudioManager::class.java).adjustStreamVolume(AudioManager.STREAM_MUSIC,AudioManager.ADJUST_UNMUTE,0);tts.speak(text,TextToSpeech.QUEUE_FLUSH,null,"jarvis")}
    override fun onInit(status:Int){if(status==TextToSpeech.SUCCESS){tts.language=Locale("pt","BR");tts.setSpeechRate(0.95f);ttsReady=true;pendingSpeech?.let{p->pendingSpeech=null;speak(p)}}}
    override fun onDestroy(){recognizer?.destroy();tts.stop();tts.shutdown();panel?.let{wm.removeView(it)};wm.removeView(orb);super.onDestroy()}
    override fun onBind(i:Intent?)=null
}

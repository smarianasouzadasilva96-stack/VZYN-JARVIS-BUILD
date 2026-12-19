package com.vzyn.jarvis

import android.content.Context
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

object JarvisAiClient {
    private const val ENDPOINT="http://127.0.0.1:11434/api/generate"
    private const val MODEL="llama3.2:3b"
    fun ask(context:Context,prompt:String,done:(String)->Unit){
        Thread { try { val c=URL(ENDPOINT).openConnection() as HttpURLConnection; c.requestMethod="POST";c.connectTimeout=1200;c.readTimeout=60000;c.doOutput=true;c.setRequestProperty("Content-Type","application/json"); val body=JSONObject().put("model",MODEL).put("prompt","Responda sempre em português brasileiro, de forma clara e útil. Você é J.A.R.V.I.S. VZYN. Pergunta: $prompt").put("stream",false).toString();c.outputStream.use{it.write(body.toByteArray())}; val text=c.inputStream.bufferedReader().readText(); done(JSONObject(text).optString("response","Não obtive resposta do modelo.")) } catch(_:Exception){ done("IA local offline. Inicie o Ollama no Termux e carregue o modelo $MODEL.") } }.start()
    }
}

package com.vzyn.jarvis

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.BatteryManager
import java.text.SimpleDateFormat
import java.util.*

object JarvisBrain {
    fun execute(context: Context, raw: String): String {
        val q=raw.trim().lowercase(Locale("pt","BR")); if(q.isBlank()) return "Não ouvi nenhum comando."
        if(q.contains("horas")||q.contains("horário")||q.contains("hora")) return "Agora são ${SimpleDateFormat("HH:mm",Locale("pt","BR")).format(Date())}."
        if(q.contains("bateria")){ val b=context.getSystemService(BatteryManager::class.java).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY); return "A bateria está em $b por cento." }
        if(q.contains("abrir youtube")){open(context,"https://youtube.com");return "Abrindo o YouTube."}
        if(q.contains("abrir google")){open(context,"https://google.com");return "Abrindo o Google."}
        if(q.contains("pesquisar")||q.contains("buscar")){val term=raw.replace(Regex("(?i)(pesquisar|buscar)"),"").trim();open(context,"https://www.google.com/search?q="+Uri.encode(term));return "Pesquisando por $term."}
        if(q.contains("configurações")){context.startActivity(Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));return "Abrindo as configurações."}
        if(q.contains("quem é você")||q.contains("quem você é"))return "Sou o J.A.R.V.I.S. VZYN, seu núcleo pessoal de comandos, voz e automação."
        if(q.contains("obrigado")||q.contains("valeu"))return "Sempre à disposição."
        return "Entendi: $raw. Posso abrir sites, pesquisar, informar hora e bateria e executar ações do sistema."
    }
    private fun open(c:Context,url:String){c.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))}
}

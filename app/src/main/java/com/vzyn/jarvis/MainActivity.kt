package com.vzyn.jarvis

import android.os.Bundle
import android.content.Intent
import android.provider.Settings
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext

private val Cyan = Color(0xFF00D9FF); private val Violet = Color(0xFF8A2BE2); private val Ink = Color(0xFF070A12)
private data class Message(val fromUser:Boolean, val text:String)

class MainActivity : ComponentActivity() {
    override fun onCreate(b:Bundle?) { super.onCreate(b); setContent { JarvisTheme { JarvisApp() } } }
    override fun onResume() { super.onResume(); if(Settings.canDrawOverlays(this)) startService(Intent(this,JarvisOverlayService::class.java)) }
}

@Composable private fun JarvisTheme(content:@Composable ()->Unit) { MaterialTheme(colorScheme=darkColorScheme(primary=Cyan, secondary=Violet, background=Ink, surface=Color(0xFF101522)), content=content) }

@Composable private fun JarvisApp() {
    var tab by remember { mutableIntStateOf(0) }
    Scaffold(containerColor=Ink, bottomBar={ NavigationBar(containerColor=Color(0xFF0B0F1A)) { listOf(Icons.Default.Home to "Núcleo", Icons.Default.Chat to "Chat", Icons.Default.Memory to "Memória", Icons.Default.Settings to "Sistema").forEachIndexed { i,(icon,label) -> NavigationBarItem(selected=tab==i,onClick={tab=i},icon={Icon(icon,label)},label={Text(label,fontSize=10.sp)}) } } }) { p -> Box(Modifier.padding(p).fillMaxSize()) { when(tab) { 0->Dashboard{tab=1}; 1->ChatScreen(); 2->MemoryScreen(); else->SystemScreen() } } }
}

@Composable private fun Header(title:String, sub:String) { Column(Modifier.padding(20.dp)) { Text("VZYN // J.A.R.V.I.S.", color=Cyan, fontWeight=FontWeight.Bold, letterSpacing=3.sp); Text(title,fontSize=30.sp,fontWeight=FontWeight.Bold); Text(sub,color=Color(0xFF8B9BB5)) } }
@Composable private fun Dashboard(openChat:()->Unit) { val context=LocalContext.current; LazyColumn(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF101A2D),Ink)))) { item { Header("Núcleo online","VZYN Intelligence Core • v1.0") }; item { Card(Modifier.padding(horizontal=16.dp).fillMaxWidth(), colors=CardDefaults.cardColors(Color(0xFF111A2A))) { Column(Modifier.padding(18.dp)) { Text("● SISTEMA OPERACIONAL",color=Color(0xFF42F5A7),fontWeight=FontWeight.Bold); Text("Pronto para executar comandos",fontSize=19.sp); Spacer(Modifier.height(12.dp)); LinearProgressIndicator({.86f},Modifier.fillMaxWidth(),color=Cyan); Text("Saúde do núcleo 86%  •  Memória local ativa",color=Color.Gray,fontSize=12.sp) } } }; item { Text("Ações rápidas",Modifier.padding(20.dp,24.dp,16.dp,8.dp),fontWeight=FontWeight.Bold) }; item { Row(Modifier.padding(horizontal=16.dp),horizontalArrangement=Arrangement.spacedBy(10.dp)) { Quick("Falar",Icons.Default.Mic){openChat()}; Quick("Chat",Icons.Default.Chat){openChat()}; Quick("Bolinha",Icons.Default.Bolt){if(!Settings.canDrawOverlays(context)) context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+context.packageName))) else context.startForegroundService(Intent(context,JarvisOverlayService::class.java))} } }; item { Text("Capacidades",Modifier.padding(20.dp,28.dp,16.dp,8.dp),fontWeight=FontWeight.Bold) }; item { listOf("Comandos naturais e voz","Bolinha flutuante com painel","Memória de projetos e preferências","Conexão com Ollama / LM Studio").forEach { Text("✓  $it",Modifier.padding(horizontal=20.dp,vertical=7.dp),color=Color.LightGray) } } } }
@Composable private fun Quick(t:String,i:androidx.compose.ui.graphics.vector.ImageVector,click:()->Unit) { ElevatedButton(onClick=click,modifier=Modifier.width(120.dp),shape=RoundedCornerShape(16.dp)) { Icon(i,null); Spacer(Modifier.width(5.dp)); Text(t) } }

@Composable private fun ChatScreen() { val context=LocalContext.current; var input by remember { mutableStateOf("") }; var busy by remember { mutableStateOf(false) }; val messages=remember { mutableStateListOf(Message(false,"Núcleo online. Comandos rápidos e IA local disponíveis.")) }; Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF111B31),Ink)))) { Header("Central de inteligência","IA local • comandos • voz") ; LazyColumn(Modifier.weight(1f).padding(horizontal=14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) { items(messages) { m -> Box(Modifier.fillMaxWidth(),contentAlignment=if(m.fromUser) Alignment.CenterEnd else Alignment.CenterStart) { Surface(color=if(m.fromUser) Color(0xFF07536A) else Color(0xFF182238),shape=RoundedCornerShape(20.dp)) { Text(m.text,Modifier.padding(14.dp),color=Color.White) } } } }; Row(Modifier.padding(10.dp),verticalAlignment=Alignment.CenterVertically) { OutlinedTextField(input,{input=it},Modifier.weight(1f),placeholder={Text(if(busy)"Processando no núcleo..." else "Pergunte qualquer coisa")},singleLine=true); IconButton(enabled=!busy,onClick={if(input.isNotBlank()){val q=input;messages.add(Message(true,q));input="";busy=true;JarvisAiClient.ask(context,q){answer->android.os.Handler(android.os.Looper.getMainLooper()).post{messages.add(Message(false,answer));busy=false}}}}){Icon(Icons.Default.Send,"Enviar",tint=Cyan)} } } }
@Composable private fun MemoryScreen() { LazyColumn(Modifier.fillMaxSize()) { item{Header("Memória","Contexto salvo no dispositivo")}; item{listOf("Perfil Vzyn dono","Projetos: VZYN Studio, Genesis e J.A.R.V.I.S.","Preferência: português do Brasil","Última sincronização: agora").forEach { ListItem(headlineContent={Text(it)},leadingContent={Icon(Icons.Default.CheckCircle,null,tint=Cyan)},colors=ListItemDefaults.colors(containerColor=Color.Transparent)) }}; item{Button({},Modifier.padding(20.dp).fillMaxWidth()){Text("Adicionar memória")}} } }
@Composable private fun SystemScreen() { LazyColumn(Modifier.fillMaxSize()) { item{Header("Sistema","Configurações do núcleo")}; item{listOf("Modelo de IA" to "Local / Ollama", "Modo privado" to "Ativado", "Voz e microfone" to "Pronto", "Notificações" to "Ativadas", "Tema" to "AMOLED neon").forEach { (a,b)->ListItem(headlineContent={Text(a)}, supportingContent={Text(b,color=Cyan)}, leadingContent={Icon(Icons.Default.Tune,null)},colors=ListItemDefaults.colors(containerColor=Color.Transparent)) }}; item{Text("Ponte de modelo",Modifier.padding(20.dp,24.dp,20.dp,8.dp),fontWeight=FontWeight.Bold);Text("Use Ollama ou LM Studio em localhost para conectar um modelo executado no próprio aparelho ou computador.",Modifier.padding(horizontal=20.dp),color=Color.Gray)}} }

package com.vzyn.optimizer

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext

data class AppInfo(val label:String,val pkg:String,val system:Boolean)
class MainActivity: ComponentActivity(){ override fun onCreate(b:Bundle?){super.onCreate(b);setContent{App()}} }
@Composable fun App(){
 val ctx=LocalContext.current; var query by remember{mutableStateOf("")}; var showSystem by remember{mutableStateOf(false)}
 val pm=ctx.packageManager
 val apps=remember{pm.getInstalledApplications(PackageManager.ApplicationInfoFlags.of(0)).filter{it.packageName!=ctx.packageName}.map{AppInfo(pm.getApplicationLabel(it).toString(),it.packageName,(it.flags and ApplicationInfo.FLAG_SYSTEM)!=0)}.sortedBy{it.label.lowercase()}}
 MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xFF00BFFF),background=Color(0xFF080A12),surface=Color(0xFF111624))){Surface{Column(Modifier.fillMaxSize().padding(16.dp)){Text("VZYN Optimizer",style=MaterialTheme.typography.headlineMedium);Text("Desinstalação e limpeza rápida",color=Color.LightGray);Spacer(Modifier.height(12.dp));OutlinedTextField(query,{query=it},Modifier.fillMaxWidth(),label={Text("Buscar aplicativo")});Row{Checkbox(showSystem,{showSystem=it});Text("Mostrar apps do sistema",Modifier.padding(top=12.dp))};LazyColumn{items(apps.filter{(showSystem||!it.system)&&(query.isBlank()||it.label.contains(query,true)||it.pkg.contains(query,true))}){a->Card(Modifier.fillMaxWidth().padding(vertical=4.dp)){Row(Modifier.padding(12.dp),horizontalArrangement=Arrangement.SpaceBetween){Column(Modifier.weight(1f)){Text(a.label);Text(a.pkg,style=MaterialTheme.typography.bodySmall,color=Color.Gray)};Button({ctx.startActivity(Intent(Intent.ACTION_DELETE, Uri.parse("package:${a.pkg}")))}){Text("Remover")};Spacer(Modifier.width(6.dp));OutlinedButton({ctx.startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:${a.pkg}")))}){Text("Gerir")}}}}}}}
}

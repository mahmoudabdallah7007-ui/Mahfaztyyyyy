package com.mahfazty.app

import android.os.Bundle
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.room.Room
import com.mahfazty.app.data.*
import kotlinx.coroutines.launch
import java.time.LocalDate

private val Ivory=Color(0xFFF7F4EC); private val Forest=Color(0xFF294B32); private val Gold=Color(0xFFC5A45D)
class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
  val db=Room.databaseBuilder(applicationContext,MahfaztyDatabase::class.java,"mahfazty.db").build()
  setContent { MahfaztyApp(db.dao()) }
 }
}
@Composable fun MahfaztyApp(dao:MahfaztyDao){
 val accounts by dao.accounts().collectAsState(initial= emptyList()); val entries by dao.entries().collectAsState(initial= emptyList()); val tasks by dao.tasks().collectAsState(initial= emptyList())
 val scope= rememberCoroutineScope(); var tab by remember { mutableStateOf("الرئيسية") }; var dialog by remember { mutableStateOf("") }
 var name by remember { mutableStateOf("") }; var amount by remember { mutableStateOf("") }; var category by remember { mutableStateOf("عام") }; var note by remember { mutableStateOf("") }
 val balance=accounts.sumOf{it.openingBalance}+entries.sumOf{if(it.kind=="income")it.amount else -it.amount}
 MaterialTheme(colorScheme=lightColorScheme(primary=Forest,secondary=Gold,background=Ivory,surface=Ivory)){
  Scaffold(containerColor=Ivory, topBar={TopAppBar(title={Text("MAHFAZTY | محفظتي",fontWeight=FontWeight.Bold)},colors=TopAppBarDefaults.topAppBarColors(containerColor=Ivory))},
   bottomBar={NavigationBar(containerColor=Color.White){ listOf("الرئيسية","المال","الوقت","أغراضي","المزيد").forEach { label->NavigationBarItem(selected=tab==label,onClick={tab=label},icon={Icon(Icons.Default.Circle,contentDescription=null)},label={Text(label)}) } }},
   floatingActionButton={ FloatingActionButton(onClick={dialog=when(tab){"المال"->"معاملة";"الوقت"->"مهمة";"أغراضي"->"غرض";else->"حساب"}},containerColor=Forest,contentColor=Color.White){Icon(Icons.Default.Add,contentDescription="إضافة")} }
  ){ pad-> LazyColumn(Modifier.padding(pad).padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
   item { Card(colors=CardDefaults.cardColors(containerColor=Forest),shape=RoundedCornerShape(24.dp)){Column(Modifier.fillMaxWidth().padding(20.dp)){Text("صافي الرصيد",color=Color.White);Text(String.format("%.2f EGP",balance),color=Color.White,style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold);Text("مالك • وقتك • حياتك",color=Color(0xFFE4D7B7))}} }
   item { Text(tab,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.titleLarge) }
   when(tab){
    "الرئيسية"->{ item { Text("الحسابات: ${accounts.size}  |  المهام: ${tasks.count{!it.done}}") }; item { Text("آخر المعاملات") }; items(entries.take(8)){e->SimpleCard("${e.kind} • ${e.category}","${e.amount} EGP  ${e.date}")} }
    "المال"->{item{Text("الحسابات")};items(accounts){a->SimpleCard(a.name,a.kind+" • "+a.openingBalance+" EGP")};item{Text("المعاملات")};items(entries){e->SimpleCard(e.category,e.kind+" • "+e.amount+" EGP")}}
    "الوقت"->{items(tasks){t->Row(verticalAlignment=Alignment.CenterVertically){Checkbox(t.done,{scope.launch{dao.updateTask(t.copy(done=it))}});Column{Text(t.title);Text(t.date,style=MaterialTheme.typography.bodySmall)}}}}
    "أغراضي"->item{Text("أضف أغراضك من زر +")}
    else->{item{Text("المزيد: الأهداف، الملاحظات، الإعدادات والنسخ الاحتياطي قيد استكمال التحويل.")}}
   }
  }}
  if(dialog.isNotEmpty()) AlertDialog(onDismissRequest={dialog=""},title={Text("إضافة $dialog")},text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
    OutlinedTextField(name,{name=it},label={Text(if(dialog=="حساب")"اسم الحساب" else "الاسم / العنوان")})
    if(dialog=="حساب") OutlinedTextField(amount,{amount=it},label={Text("الرصيد الافتتاحي")})
    if(dialog=="معاملة"){OutlinedTextField(amount,{amount=it},label={Text("المبلغ")});OutlinedTextField(category,{category=it},label={Text("الفئة")});OutlinedTextField(note,{note=it},label={Text("ملاحظة")})}
   }},confirmButton={TextButton(onClick={scope.launch{
    when(dialog){
     "حساب"->if(name.isNotBlank())dao.addAccount(Account(name=name,openingBalance=amount.toDoubleOrNull()?:0.0))
     "معاملة"->if(accounts.isNotEmpty()&&(amount.toDoubleOrNull()?:0.0)>0)dao.addEntry(Entry(accountId=accounts.first().id,amount=amount.toDouble(),kind="expense",category=category,note=note,date=LocalDate.now().toString()))
     "مهمة"->if(name.isNotBlank())dao.addTask(TaskItem(title=name,date=LocalDate.now().toString()))
    };name="";amount="";note="";dialog=""
   }){Text("حفظ")}},dismissButton={TextButton(onClick={dialog=""}){Text("إلغاء")}})
 }
 }
}
@Composable private fun SimpleCard(title:String,subtitle:String){Card(colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(16.dp)){Column(Modifier.fillMaxWidth().padding(16.dp)){Text(title,fontWeight=FontWeight.SemiBold);Text(subtitle,color=Color.Gray)}}}

package com.mahfazty.app.data

import androidx.room.*

@Entity
data class Account(@PrimaryKey(autoGenerate=true) val id:Long=0, val name:String, val kind:String="Cash", val openingBalance:Double=0.0)

@Entity
data class Entry(@PrimaryKey(autoGenerate=true) val id:Long=0, val accountId:Long, val amount:Double, val kind:String, val category:String, val note:String="", val date:String)

@Entity
data class TaskItem(@PrimaryKey(autoGenerate=true) val id:Long=0, val title:String, val date:String, val priority:String="Normal", val done:Boolean=false)

@Entity
data class NoteItem(@PrimaryKey(autoGenerate=true) val id:Long=0, val title:String, val body:String)

@Entity
data class Belonging(@PrimaryKey(autoGenerate=true) val id:Long=0, val name:String, val estimatedValue:Double=0.0, val category:String="Other")

@Entity
data class SavingsGoal(@PrimaryKey(autoGenerate=true) val id:Long=0, val title:String, val target:Double, val saved:Double=0.0)

@Dao interface MahfaztyDao {
 @Query("SELECT * FROM Account ORDER BY id DESC") fun accounts(): kotlinx.coroutines.flow.Flow<List<Account>>
 @Insert suspend fun addAccount(a:Account)
 @Query("SELECT * FROM Entry ORDER BY id DESC") fun entries(): kotlinx.coroutines.flow.Flow<List<Entry>>
 @Insert suspend fun addEntry(e:Entry)
 @Query("SELECT * FROM TaskItem ORDER BY date,id DESC") fun tasks(): kotlinx.coroutines.flow.Flow<List<TaskItem>>
 @Insert suspend fun addTask(t:TaskItem)
 @Update suspend fun updateTask(t:TaskItem)
 @Query("SELECT * FROM NoteItem ORDER BY id DESC") fun notes(): kotlinx.coroutines.flow.Flow<List<NoteItem>>
 @Insert suspend fun addNote(n:NoteItem)
 @Query("SELECT * FROM Belonging ORDER BY id DESC") fun belongings(): kotlinx.coroutines.flow.Flow<List<Belonging>>
 @Insert suspend fun addBelonging(b:Belonging)
 @Query("SELECT * FROM SavingsGoal ORDER BY id DESC") fun goals(): kotlinx.coroutines.flow.Flow<List<SavingsGoal>>
 @Insert suspend fun addGoal(g:SavingsGoal)
}
@Database(entities=[Account::class,Entry::class,TaskItem::class,NoteItem::class,Belonging::class,SavingsGoal::class],version=1,exportSchema=false)
abstract class MahfaztyDatabase:RoomDatabase(){abstract fun dao():MahfaztyDao}

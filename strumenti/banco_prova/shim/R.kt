@file:Suppress("unused")
package androidx.room
annotation class Entity(val tableName:String="",val indices:Array<String> =[],val primaryKeys:Array<String> =[])
annotation class PrimaryKey(val autoGenerate:Boolean=false)
annotation class ColumnInfo(val name:String="",val defaultValue:String="")

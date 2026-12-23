package android.content
import java.io.*
class Assets{fun open(n:String):InputStream=FileInputStream("/home/claude/androcalcio/app/src/main/assets/"+n)}
class Context{val assets=Assets()}

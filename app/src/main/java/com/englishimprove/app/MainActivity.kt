package com.englishimprove.app

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val Navy = Color(0xFF18264B)
private val Blue = Color(0xFF4263EB)
private val Pale = Color(0xFFF3F5FC)

class MainActivity : ComponentActivity() {
    private var speaker: TextToSpeech? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        speaker = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) speaker?.language = Locale.US
        }
        setContent { EnglishImprove { speaker?.speak(it, TextToSpeech.QUEUE_FLUSH, null, "ei") } }
    }
    override fun onDestroy() { speaker?.stop(); speaker?.shutdown(); super.onDestroy() }
}

private data class Word(val word:String,val meaning:String,val example:String)
private val words = listOf(
    Word("Improve","to make or become better","I practise every day to improve my English."),
    Word("Reluctant","not willing or eager to do something","She was reluctant to speak in public."),
    Word("Beyond","on the farther side; more than","The village is beyond the mountains."),
    Word("Decent","good enough; honest and kind","He found a decent place to study."),
    Word("Rigid","stiff or not willing to change","The rules are too rigid."),
    Word("Achieve","to succeed in reaching a goal","You can achieve your goals with practice.")
)
private data class Story(val level:String,val title:String,val body:String,val question:String)
private val stories = listOf(
    Story("A1","A New Morning","Mia wakes up at seven. She opens the window and sees the sun. She eats breakfast, takes her bag, and walks to school. She feels happy because today she will meet a new friend.","What time does Mia wake up?"),
    Story("A2","The Helpful Neighbour","When Adam moved into a new apartment, he did not know anyone. One evening, his neighbour noticed that he was carrying several heavy boxes. She offered to help. They finished quickly and talked over tea. Adam realised that a small act of kindness can begin a friendship.","What started the friendship?"),
    Story("B1","Learning from Mistakes","For months, Lina avoided speaking English because she was afraid of making mistakes. During a class presentation, she forgot a word and paused. Her teacher encouraged her to explain the idea another way. The audience understood. Lina learned that communication matters more than perfect sentences.","What did Lina learn?")
)
private data class Lesson(val title:String,val explanation:String,val question:String,val options:List<String>,val answer:Int)
private val lessons = listOf(
    Lesson("Present simple","Use the present simple for habits and facts. Add -s or -es with he, she, and it.","Choose the correct sentence:",listOf("She work every day.","She works every day.","She working every day."),1),
    Lesson("Past simple","Use the past simple for finished actions in the past. Regular verbs often end in -ed.","Yesterday, we ___ a film.",listOf("watch","watched","watching"),1),
    Lesson("Present perfect","Use have/has + past participle for experiences or actions connected to now.","I have ___ this book before.",listOf("read","reads","reading"),0)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EnglishImprove(speak:(String)->Unit) {
    var tab by remember { mutableStateOf("Home") }
    var learned by remember { mutableIntStateOf(0) }
    var quizScore by remember { mutableIntStateOf(0) }
    var selectedLevel by remember { mutableStateOf("Not assessed") }
    var wordIndex by remember { mutableIntStateOf(0) }
    var showMeaning by remember { mutableStateOf(false) }
    var storyIndex by remember { mutableIntStateOf(0) }
    var lessonIndex by remember { mutableIntStateOf(0) }
    var chosen by remember { mutableIntStateOf(-1) }
    var checked by remember { mutableStateOf(false) }
    var placementStep by remember { mutableIntStateOf(0) }
    var placementScore by remember { mutableIntStateOf(0) }
    val nav = listOf("Home","Words","Read","Listen","Grammar","Level")
    Scaffold(
        topBar = { TopAppBar(title={ Text("English Improve", fontWeight=FontWeight.Bold, color=Navy) },
            actions={ Text("FREE", color=Blue, fontWeight=FontWeight.Bold, modifier=Modifier.padding(end=18.dp)) }) },
        bottomBar = { NavigationBar(containerColor=Color.White) {
            nav.forEach { item -> NavigationBarItem(selected=tab==item,onClick={tab=item},icon={
                Text(when(item){"Home"->"⌂";"Words"->"A";"Read"->"▤";"Listen"->"♫";"Grammar"->"✎";else->"◎"},fontSize=18.sp)
            },label={Text(item,maxLines=1)}) }
        } },
        containerColor=Pale
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal=16.dp)) {
            when(tab) {
                "Home" -> HomeScreen(selectedLevel,learned,quizScore,{tab=it})
                "Words" -> Column(Modifier.fillMaxSize()) {
                    Header("Vocabulary","Build your English one word at a time")
                    val w=words[wordIndex]
                    CardBlock {
                        Text("WORD ${wordIndex+1} / ${words.size}",color=Blue,fontWeight=FontWeight.Bold)
                        Text(w.word,fontSize=30.sp,fontWeight=FontWeight.Bold,color=Navy)
                        if(showMeaning) {
                            Text(w.meaning,fontSize=18.sp)
                            Text("Example: ${w.example}",color=Color.DarkGray)
                        }
                        Button(onClick={showMeaning=!showMeaning},modifier=Modifier.fillMaxWidth()) { Text(if(showMeaning)"Hide meaning" else "Reveal meaning") }
                        OutlinedButton(onClick={speak(w.word)},modifier=Modifier.fillMaxWidth()) { Text("▶ Listen to pronunciation") }
                        Button(onClick={wordIndex=(wordIndex+1)%words.size;showMeaning=false;learned++},modifier=Modifier.fillMaxWidth()) { Text("I learned this · Next word") }
                    }
                    Text("Tip: Say the example sentence aloud, then create your own sentence.",color=Color.Gray)
                }
                "Read" -> Column(Modifier.fillMaxSize()) {
                    Header("Graded reading","Short stories from beginner to intermediate")
                    val s=stories[storyIndex]
                    CardBlock {
                        Text(s.level,color=Blue,fontWeight=FontWeight.Bold)
                        Text(s.title,fontSize=24.sp,fontWeight=FontWeight.Bold,color=Navy)
                        Text(s.body,fontSize=17.sp,lineHeight=25.sp)
                        Divider()
                        Text("Check understanding",fontWeight=FontWeight.Bold)
                        Text(s.question)
                        OutlinedButton(onClick={speak(s.body)},modifier=Modifier.fillMaxWidth()) { Text("▶ Listen to story") }
                        Button(onClick={storyIndex=(storyIndex+1)%stories.size},modifier=Modifier.fillMaxWidth()) { Text("Next story") }
                    }
                }
                "Listen" -> Column(Modifier.fillMaxSize()) {
                    Header("Listening practice","Listen, repeat, and improve your pronunciation")
                    CardBlock {
                        Text("Daily listening",fontSize=22.sp,fontWeight=FontWeight.Bold,color=Navy)
                        Text("Listen to this short passage. Try to understand the main idea before reading it.")
                        val passage="Learning a language takes time. A little practice every day is more effective than studying for many hours once a week. Listen carefully, repeat useful phrases, and do not be afraid of mistakes."
                        Button(onClick={speak(passage)},modifier=Modifier.fillMaxWidth()) { Text("▶ Play listening passage") }
                        OutlinedButton(onClick={speak("Learning a language takes time. A little practice every day is more effective than studying for many hours once a week.")},modifier=Modifier.fillMaxWidth()) { Text("↻ Play again") }
                        Text("Android text-to-speech voice is used. Internet is not required if an English voice is installed on your device.",fontSize=13.sp,color=Color.Gray)
                    }
                }
                "Grammar" -> Column(Modifier.fillMaxSize()) {
                    Header("Grammar lessons","Understand a rule, then practise it")
                    val l=lessons[lessonIndex]
                    CardBlock {
                        Text("LESSON ${lessonIndex+1} / ${lessons.size}",color=Blue,fontWeight=FontWeight.Bold)
                        Text(l.title,fontSize=24.sp,fontWeight=FontWeight.Bold,color=Navy)
                        Text(l.explanation)
                        Divider()
                        Text(l.question,fontWeight=FontWeight.Bold)
                        l.options.forEachIndexed { i,opt ->
                            Row(Modifier.fillMaxWidth().clickable { chosen=i;checked=false }.padding(8.dp),verticalAlignment=Alignment.CenterVertically) {
                                RadioButton(selected=chosen==i,onClick={chosen=i;checked=false})
                                Text(opt)
                            }
                        }
                        Button(onClick={checked=true},enabled=chosen>=0,modifier=Modifier.fillMaxWidth()) { Text("Check answer") }
                        if(checked) Text(if(chosen==l.answer) "Correct! Great work." else "Not quite. Correct answer: ${l.options[l.answer]}",color=if(chosen==l.answer) Color(0xFF16834A) else Color(0xFFB54708),fontWeight=FontWeight.Bold)
                        OutlinedButton(onClick={lessonIndex=(lessonIndex+1)%lessons.size;chosen=-1;checked=false},modifier=Modifier.fillMaxWidth()) { Text("Next lesson") }
                    }
                }
                else -> Column(Modifier.fillMaxSize()) {
                    Header("Find your level","A short starter check to estimate your English level")
                    CardBlock {
                        Text("Question ${placementStep+1} of 5",color=Blue,fontWeight=FontWeight.Bold)
                        val qs=listOf(
                            Triple("Choose the correct greeting:",listOf("Good morning","Goodly morning","Morning good"),0),
                            Triple("She ___ to work every day.",listOf("go","goes","going"),1),
                            Triple("I have lived here ___ 2020.",listOf("for","since","during"),1),
                            Triple("If I ___ more time, I would travel.",listOf("have","had","will have"),1),
                            Triple("The proposal was rejected because it was not ___ with the evidence.",listOf("consistent","consistency","consistently"),0)
                        )
                        val q=qs[placementStep]
                        Text(q.first,fontSize=20.sp,fontWeight=FontWeight.Bold,color=Navy)
                        var answer by remember(placementStep) { mutableIntStateOf(-1) }
                        q.second.forEachIndexed { i,opt ->
                            Row(Modifier.fillMaxWidth().clickable { answer=i }.padding(8.dp),verticalAlignment=Alignment.CenterVertically) {
                                RadioButton(selected=answer==i,onClick={answer=i}); Text(opt)
                            }
                        }
                        Button(onClick={
                            if(answer==q.third) placementScore++
                            if(placementStep<4) placementStep++ else {
                                selectedLevel=when(placementScore) {0,1->"A1–A2";2,3->"B1";else->"B2 (try advanced material)"}
                                placementStep=0;placementScore=0;tab="Home"
                            }
                        },enabled=answer>=0,modifier=Modifier.fillMaxWidth()) { Text(if(placementStep==4)"Finish assessment" else "Next question") }
                    }
                    Text("This is an initial estimate, not an official CEFR exam. More questions are needed to distinguish C1 and C2 accurately.",fontSize=13.sp,color=Color.Gray)
                }
            }
        }
    }
}

@Composable private fun Header(title:String,subtitle:String) {
    Spacer(Modifier.height(12.dp)); Text(title,fontSize=27.sp,fontWeight=FontWeight.Bold,color=Navy)
    Text(subtitle,color=Color.Gray); Spacer(Modifier.height(14.dp))
}
@Composable private fun CardBlock(content:@Composable ColumnScope.()->Unit) {
    Card(Modifier.fillMaxWidth().padding(bottom=14.dp),shape=RoundedCornerShape(22.dp),colors=CardDefaults.cardColors(containerColor=Color.White),elevation=CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp),content=content)
    }
}
@Composable private fun HomeScreen(level:String,learned:Int,score:Int,go:(String)->Unit) {
    LazyColumn(verticalArrangement=Arrangement.spacedBy(12.dp),contentPadding=PaddingValues(bottom=20.dp)) {
        item {
            Spacer(Modifier.height(10.dp))
            Text("Hello, learner! 👋",fontSize=27.sp,fontWeight=FontWeight.Bold,color=Navy)
            Text("Small steps every day lead to fluency.",color=Color.Gray)
        }
        item { CardBlock {
            Text("YOUR LEARNING LEVEL",color=Blue,fontWeight=FontWeight.Bold)
            Text(level,fontSize=28.sp,fontWeight=FontWeight.Bold,color=Navy)
            Button(onClick={go("Level")},modifier=Modifier.fillMaxWidth()) { Text("Take level assessment") }
        } }
        item { Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            Card(Modifier.weight(1f),colors=CardDefaults.cardColors(containerColor=Color.White)) { Column(Modifier.padding(16.dp)) { Text("Words learned",color=Color.Gray);Text("$learned",fontSize=27.sp,fontWeight=FontWeight.Bold,color=Navy) } }
            Card(Modifier.weight(1f),colors=CardDefaults.cardColors(containerColor=Color.White)) { Column(Modifier.padding(16.dp)) { Text("Quiz points",color=Color.Gray);Text("$score",fontSize=27.sp,fontWeight=FontWeight.Bold,color=Navy) } }
        } }
        item { Text("YOUR DAILY PLAN",fontSize=18.sp,fontWeight=FontWeight.Bold,color=Navy) }
        items(listOf("Learn 5 new words" to "Words","Read one short story" to "Read","Listen for 5 minutes" to "Listen","Complete a grammar lesson" to "Grammar")) { pair ->
            Card(Modifier.fillMaxWidth().clickable { go(pair.second) },colors=CardDefaults.cardColors(containerColor=Color.White)) {
                Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically) {
                    Text("○",fontSize=22.sp,color=Blue); Spacer(Modifier.width(12.dp)); Text(pair.first,Modifier.weight(1f),fontWeight=FontWeight.Medium); Text("›",fontSize=24.sp,color=Blue)
                }
            }
        }
        item { Text("All learning content is free. Your practice progress is kept during this session.",fontSize=13.sp,color=Color.Gray) }
    }
}

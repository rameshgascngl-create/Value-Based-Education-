package org.gasczoology.valueeducation

import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONObject
import org.json.JSONArray
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.testTag



import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private fun JSONObject.obj(k: String) = optJSONObject(k) ?: JSONObject()
private fun JSONObject.arr(k: String): List<JSONObject> = optJSONArray(k).objects()
private fun JSONArray?.objects(): List<JSONObject> = if (this == null) emptyList() else (0 until length()).mapNotNull { optJSONObject(it) }
private fun JSONObject.str(k: String) = optString(k, "")
private fun bilingual(o: JSONObject, lang: String): String = when(lang) {
    "ta" -> o.str("ta"); "both" -> listOf(o.str("en"),o.str("ta")).filter { it.isNotBlank() }.joinToString("\n\n"); else -> o.str("en")
}
private fun JSONObject.t(k:String,l:String) = bilingual(obj(k),l)
private fun tr(l:String,en:String,ta:String) = when(l){"ta"->ta;"both"->"$en / $ta";else->en}
private fun flatten(x:Any?):String = when(x){is JSONObject -> x.keys().asSequence().filterNot { it in setOf("id","referenceIds","chapterId","sectionId","sourceId","linkedCaseId") }.joinToString(" "){flatten(x.opt(it))};is JSONArray -> (0 until x.length()).joinToString(" "){flatten(x.opt(it))};is String -> x;else->""}
private class Content(val root:JSONObject){
    val units=root.arr("units")
    val chapters=units.flatMap{it.arr("chapters")}
    val byId=chapters.associateBy{it.str("id")}
    val refs=root.arr("references").associateBy{it.str("id")}
    val search=chapters.map{it to searchable(flatten(it))}
}
class MainActivity:ComponentActivity(){
    override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);enableEdgeToEdge();setContent{
        val dark=isSystemInDarkTheme()
        MaterialTheme(colorScheme=if(dark) darkColorScheme(primary=Color(0xFF8BD3CB)) else lightColorScheme(primary=Color(0xFF125B58),secondary=Color(0xFF69572D),surface=Color(0xFFFFFBF5))){
            var content by remember { mutableStateOf<Content?>(null) };var failed by remember{mutableStateOf(false)}
            LaunchedEffect(Unit){try{content=withContext(Dispatchers.IO){Content(parseBook(assets.open("content.json").bufferedReader(Charsets.UTF_8).use{it.readText()}))}}catch(e:Exception){failed=true}}
            if(content!=null) ValueApp(content!!) else Scaffold { p-> Box(Modifier.fillMaxSize().padding(p).padding(20.dp)){if(failed) Text("Content could not be loaded. / பாட உள்ளடக்கத்தைத் திறக்க இயலவில்லை.") else CircularProgressIndicator()} }
        }
    }}
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun ValueApp(data:Content){
    val context=LocalContext.current
    val prefs=remember{context.getSharedPreferences("study",Context.MODE_PRIVATE)}
    var lang by rememberSaveable{mutableStateOf(prefs.getString("language","both")?:"both")}
    var stack by rememberSaveable{mutableStateOf<List<String>>(listOf("home"))}
    var done by remember{mutableStateOf(prefs.getStringSet("completed",emptySet())?.toSet()?:emptySet())}
    var saved by remember{mutableStateOf(prefs.getStringSet("bookmarks",emptySet())?.toSet()?:emptySet())}
    var answers by remember{mutableStateOf(prefs.getString("answers","{}")?.let{runCatching{JSONObject(it)}.getOrNull()}?:JSONObject())}
    var searchQuery by rememberSaveable { mutableStateOf("") }
    fun go(route:String){if(route=="search") searchQuery="";stack=stack+route}
    fun back(){if(stack.size>1)stack=ArrayList(stack.dropLast(1))}
    fun toggle(id:String, old:Set<String>, key:String):Set<String>{val next=toggleId(old,id);prefs.edit().putStringSet(key,next).apply();return next}
    fun updateAnswers(edit: (JSONObject) -> Unit) {
        val next=JSONObject(answers.toString())
        edit(next)
        answers=next
        prefs.edit().putString("answers",next.toString()).apply()
    }
    val route=stack.last();val parts=route.split("|");val page=parts[0]
    val ch=data.byId[parts.getOrNull(1)]
    var recent by remember { mutableStateOf(prefs.getString("recent",null)) }
    LaunchedEffect(route) {
        if (page=="chapter" && ch!=null) {
            recent=ch.str("id")
            prefs.edit().putString("recent",recent).apply()
        }
    }
    BackHandler(stack.size>1){back()}
    Scaffold(topBar={TopAppBar(title={Text(if(page=="home")"VALUE EDUCATION" else tr(lang,"Study centre","கற்றல் மையம்"))},navigationIcon={if(stack.size>1)TextButton(onClick={back()}){Text(tr(lang,"Back","பின்"))}})}){p->
        Column(Modifier.fillMaxSize().padding(p)){
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal=12.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                listOf("en" to "English","ta" to "தமிழ்","both" to "Both").forEach{(code,label)->FilterChip(selected=lang==code,onClick={lang=code;prefs.edit().putString("language",code).apply()},label={Text(label)})}
            }
            key(route){when(page){
                "home"-> LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
                    item{Text("விழுமியக் கல்வி",style=MaterialTheme.typography.headlineMedium);Para(data.root.t("objective",lang));Text(tr(lang,"Completed chapters: ${done.size}/30","முடித்த பாடங்கள்: ${done.size}/30"));LinearProgressIndicator(progress={done.size/30f},modifier=Modifier.fillMaxWidth())}
                    item{Tile(tr(lang,"Search all chapters","அனைத்துப் பாடங்களிலும் தேடுக")){go("search")};Tile(tr(lang,"Bookmarks","பக்கக்குறிகள்")){go("saved")}
                        data.byId[recent]?.let { c ->
                            Tile(tr(lang,"Continue reading","தொடர்ந்து படிக்கவும்")+" · "+c.t("title",lang)){go("chapter|"+c.str("id"))}
                        }
                    }
                    items(data.units){u->Tile("${u.optInt("number")}. ${u.t("title",lang)}"){go("unit|${u.str("id")}")}}
                    item{listOf("constitution" to tr(lang,"Constitutional literacy","அரசமைப்பு அறிவு"),"reformers" to tr(lang,"Social reformers","சமூகச் சீர்திருத்தவாதிகள்"),"glossary" to tr(lang,"Glossary","சொற்களஞ்சியம்"),"allquiz" to tr(lang,"All assessment questions","அனைத்து மதிப்பீட்டு வினாக்கள்"),"teacher" to tr(lang,"Classroom guide","ஆசிரியர் வழிகாட்டி"),"resources" to tr(lang,"Marking guide and sources","மதிப்பீட்டு வழிகாட்டியும் ஆதாரங்களும்"),"privacy" to tr(lang,"Privacy and about","தனியுரிமையும் செயலி விவரமும்")).forEach{(r,t)->Tile(t){go(r)}}}
                }
                "unit"->{val u=data.units.firstOrNull{it.str("id")==parts.getOrNull(1)};if(u!=null) LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
                    item{Heading(u.t("title",lang));Para(u.t("learningOutcome",lang))};items(u.arr("chapters")){c->Tile("${c.optInt("number")}. ${c.t("title",lang)}${if(c.str("id") in done) " ✓" else ""}"){go("chapter|${c.str("id")}")}};item{Tile(tr(lang,"Unit review quiz","அலகு மீள்பார்வை வினாக்கள்")){go("unitquiz|${u.str("id")}")};Heading(tr(lang,"Summary","சுருக்கம்"));Para(u.t("summary",lang))}
                }}
                "chapter"->if(ch!=null) LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
                    item{Heading("${ch.optInt("number")}. ${ch.t("title",lang)}");Column{OutlinedButton(onClick={saved=toggle(ch.str("id"),saved,"bookmarks")}){Text(if(ch.str("id") in saved)tr(lang,"Saved","சேமிக்கப்பட்டது") else tr(lang,"Bookmark","பக்கக்குறி"))};OutlinedButton(onClick={done=toggle(ch.str("id"),done,"completed")}){Text(if(ch.str("id") in done)tr(lang,"Completed ✓","முடிந்தது ✓") else tr(lang,"Mark read","படித்தேன்"))}}}
                    items(ch.arr("sections"),key={it.str("id")}){s->Heading(s.t("heading",lang).ifBlank { tr(lang,"Section","பகுதி")+" "+(ch.arr("sections").indexOf(s)+1) })
                        Para(s.t("body",lang),Modifier.testTag(s.str("id")))
                        s.optJSONArray("referenceIds")?.let { ids ->
                            for(i in 0 until ids.length()) data.refs[ids.optString(i)]?.let { Ref(it) }
                        }
                    }
                    item{listOf("quiz" to tr(lang,"Check your understanding","புரிதலைச் சோதிக்கவும்"),"exam" to tr(lang,"Exam preparation","தேர்வுத் தயாரிப்பு"),"cases" to tr(lang,"Case studies","நிகழ்வு ஆய்வுகள்"),"decision" to tr(lang,"Decision laboratory","முடிவெடுக்கும் பயிற்சி"),"revision" to tr(lang,"Revision and misconceptions","மீள்பார்வையும் தவறான புரிதல்களும்"),"evidence" to tr(lang,"Evidence exercises","தரவுப் பயிற்சிகள்")).filter{it.first!="evidence"||ch.arr("evidenceLabs").isNotEmpty()}.forEach{(r,t)->Tile(t){go("$r|${ch.str("id")}")}};Heading(tr(lang,"Activity","செயல்பாடு"));Para(ch.t("activity",lang));Heading(tr(lang,"References","ஆதாரங்கள்"));val ids=ch.optJSONArray("referenceIds");if(ids!=null) for(i in 0 until ids.length())data.refs[ids.optString(i)]?.let{Ref(it)}
                        val index=data.chapters.indexOf(ch)
                        for (step in listOf(-1,1)) data.chapters.getOrNull(index+step)?.let { target ->
                            val label=if(step<0) tr(lang,"Previous chapter","முந்தைய பாடம்") else tr(lang,"Next chapter","அடுத்த பாடம்")
                            Tile(label+" · "+target.t("title",lang)){go("chapter|"+target.str("id"))}
                        }
                    }
                }
                "search"->{val query=norm(searchQuery);val matches=remember(query){if(query.isBlank())emptyList() else data.search.filter{(_,text)->matchesText(text,query)}.map{it.first}};LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){item{OutlinedTextField(searchQuery,{searchQuery=it},label={Text(tr(lang,"Search English or Tamil","ஆங்கிலம் அல்லது தமிழில் தேடுக"))},modifier=Modifier.fillMaxWidth(),singleLine=true);Text(tr(lang,"${matches.size} chapters","${matches.size} பாடங்கள்"))};items(matches){c->Tile(c.t("title",lang)){go("chapter|${c.str("id")}")}}}}
                "saved"->LazyColumn(contentPadding=PaddingValues(16.dp)){if(saved.isEmpty())item{Para(tr(lang,"No bookmarks yet.","பக்கக்குறிகள் இல்லை."))};items(data.chapters.filter{it.str("id") in saved}){c->Tile(c.t("title",lang)){go("chapter|${c.str("id")}")}
                    TextButton(onClick={saved=toggle(c.str("id"),saved,"bookmarks")}) {
                        Text(tr(lang,"Remove bookmark","பக்கக்குறியை நீக்கு"))
                    }
                }}
                "quiz","unitquiz","allquiz"->{val qs=when(page){"quiz"->ch?.arr("quiz").orEmpty();"unitquiz"->data.units.firstOrNull{it.str("id")==parts.getOrNull(1)}?.arr("reviewQuiz").orEmpty();else->data.units.flatMap{it.arr("chapters").flatMap{c->c.arr("quiz")}+it.arr("reviewQuiz")}};Quiz(qs,lang,answers,::updateAnswers)}
                "exam"->if(ch!=null) LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
                    items(ch.arr("examPrep")){e->Card(Modifier.fillMaxWidth()){Column(Modifier.padding(14.dp)){Heading("${e.optInt("marks")} ${tr(lang,"marks","மதிப்பெண்கள்")}");Para(listOf("cognitiveLevel","answerType","scenarioType").map { e.str(it) }.filter { it.isNotBlank() }.joinToString(" · "));Para(e.t("question",lang));Reveal(tr(lang,"Model answer","மாதிரி விடை"),e.t("modelAnswer",lang));Reveal(tr(lang,"Extended answer","விரிவான விடை"),e.t("extendedModelAnswer",lang))}}};item{Para(ch.obj("shortAnswer").t("question",lang));Reveal(tr(lang,"Short answer","சுருக்க விடை"),ch.obj("shortAnswer").t("modelAnswer",lang));Para(ch.obj("essay").t("question",lang));Reveal(tr(lang,"Essay framework","கட்டுரை விடைக் கட்டமைப்பு"),ch.obj("essay").t("answerFramework",lang))}
                }
                "cases"->if(ch!=null) LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){items(listOf(ch.obj("caseStudy"))+ch.arr("additionalCaseStudies")){c->Heading(c.t("title",lang));if(c.optBoolean("fictional")) Para(tr(lang,"Fictional case","கற்பனை நிகழ்வு"));Para(c.t("scenario",lang));Para(c.t("discussionQuestion",lang));Reveal(tr(lang,"Model reasoning","மாதிரி விளக்கம்"),c.t("modelResponse",lang));Para(c.t("preferredApproach",lang));Para(c.t("rationale",lang))}}
                "decision"->if(ch!=null) LazyColumn(contentPadding=PaddingValues(16.dp)){items(ch.arr("decisionLab")){d->
                    Decision(d,lang)
                    ch.arr("additionalCaseStudies").find { it.str("id")==d.str("linkedCaseId") }?.let { linked ->
                        Reveal(tr(lang,"Related case","தொடர்புடைய நிகழ்வு"),linked.t("scenario",lang))
                    }
                }}
                "revision"->if(ch!=null) LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){item{Heading(tr(lang,"Study path","மீள்பார்வைப் பாதை"));ch.obj("conceptMap").arr("nodes").forEachIndexed{i,n->Para("${i+1}. ${n.t("label",lang)}")};Para(ch.obj("conceptMap").t("note",lang))};items(ch.arr("commonMisconceptions")){m->Heading(m.t("claim",lang));Reveal(tr(lang,"Correction","சரியான விளக்கம்"),m.t("correction",lang))}}
                "evidence"->if(ch!=null) LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){items(ch.arr("evidenceLabs")){e->Heading(e.t("title",lang));Para(e.str("period")+" · "+e.str("dataType"));Para(e.t("population",lang));Para(e.t("metric",lang));e.arr("rows").forEach{r->Para("${r.t("label",lang)}: ${r.opt("value")}")};Para(e.t("question",lang));Reveal(tr(lang,"Worked answer","கணக்கீட்டு விடை"),e.t("modelAnswer",lang));Para(e.t("limitations",lang));data.refs[e.str("sourceId")]?.let{Ref(it)}}}
                "constitution"->LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){item{Heading(data.root.obj("constitutionalLiteracy").t("title",lang));Para(data.root.obj("constitutionalLiteracy").t("notice",lang))};items(data.root.obj("constitutionalLiteracy").arr("cards")){a->Heading("${a.str("provision")} • ${a.t("title",lang)}");Para(a.t("summary",lang));Para(a.t("caution",lang));val ids=a.optJSONArray("referenceIds");if(ids!=null)for(i in 0 until ids.length())data.refs[ids.optString(i)]?.let{Ref(it)}}}
                "reformers"->LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){item{Heading(data.root.obj("socialReformersGallery").t("title",lang))};items(data.root.obj("socialReformersGallery").arr("entries")){e->Heading(e.t("title",lang));val section=data.byId[e.str("chapterId")]?.arr("sections")?.find{it.str("id")==e.str("sectionId")};Para(section?.t("body",lang).orEmpty());Tile(tr(lang,"Read chapter","பாடத்தைப் படிக்கவும்")){go("chapter|${e.str("chapterId")}")}}}
                "glossary"->{var q by rememberSaveable{mutableStateOf("")};LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){item{OutlinedTextField(q,{q=it},label={Text(tr(lang,"Find a term","சொல்லைத் தேடுக"))},modifier=Modifier.fillMaxWidth())};items(data.root.arr("glossary").filter{q.isBlank() || matchesText(searchable(flatten(it)),q)}){g->Heading(g.t("term",lang));Para(g.t("definition",lang))}}}
                "teacher"->LazyColumn(contentPadding=PaddingValues(16.dp)){item{val t=data.root.obj("classroomLearningGuide");Heading(t.t("title",lang));Para(t.optInt("durationMinutes").toString()+tr(lang," minutes"," நிமிடங்கள்"));t.arr("steps").forEach{Para(bilingual(it,lang))};Para(t.t("safeguards",lang));t.arr("rubric").forEach{Para("${it.optInt("marks")} • ${it.t("criterion",lang)}")}}}
                "resources" -> LazyColumn(contentPadding=PaddingValues(16.dp)) {
                    item {
                        Heading(data.root.t("title",lang))
                        Para(data.root.t("audience",lang))
                        Para(data.root.str("editorialStatus"))
                        Heading(tr(lang,"Assessment rubric","மதிப்பீட்டு அளவுகோல்"))
                    }
                    items(data.root.arr("assessmentRubric")) { Para(it.optInt("marks").toString()+" · "+it.t("criterion",lang)) }
                    items(data.root.arr("examMarkingGuide")) { guide ->
                        Heading(guide.optInt("marks").toString()+tr(lang," marks"," மதிப்பெண்கள்"))
                        guide.arr("criteria").forEach { Para(it.optInt("marks").toString()+" · "+it.t("criterion",lang)) }
                    }
                    item { Heading(tr(lang,"References","ஆதாரங்கள்")) }
                    items(data.root.arr("references")) { Ref(it) }
                }
                "privacy"->LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){item{Heading(tr(lang,"Privacy and about","தனியுரிமையும் செயலி விவரமும்"));Para(tr(lang,"This development build reads bundled content offline. Language, last chapter, bookmarks, completion and quiz selections are stored on this device. No account, analytics, advertisements or network permission is included. Clear local data below or through Android Settings. References are displayed as text. This is an educational draft, not legal advice.","இந்த உருவாக்கப் பதிப்பு பாட உள்ளடக்கத்தை இணையமின்றிப் படிக்க உதவுகிறது. மொழி, கடைசிப் பாடம், பக்கக்குறிகள், பாட நிறைவு, வினா விடைகள் சாதனத்தில் சேமிக்கப்படுகின்றன. கணக்கு, விளம்பரம், பகுப்பாய்வு அல்லது இணைய அனுமதி இல்லை. கீழே அல்லது Android அமைப்புகளில் உள்ளகத் தரவை அழிக்கலாம். இது கல்விசார் வரைவு; சட்ட ஆலோசனை அல்ல."));Para("Content: ${data.root.str("contentVersion")}");var confirm by remember{mutableStateOf(false)};OutlinedButton(onClick={confirm=true}){Text(tr(lang,"Clear study data","கற்றல் தரவை அழிக்கவும்"))};if(confirm)AlertDialog(onDismissRequest={confirm=false},title={Text(tr(lang,"Clear all study progress?","கற்றல் முன்னேற்றத்தை அழிக்கவா?"))},confirmButton={TextButton(onClick={prefs.edit().clear().apply();recent=null;searchQuery="";done=emptySet();saved=emptySet();answers=JSONObject();lang="both";confirm=false}){Text(tr(lang,"Clear","அழிக்கவும்"))}},dismissButton={TextButton(onClick={confirm=false}){Text(tr(lang,"Cancel","வேண்டாம்"))}})}}
            }}
        }
    }
}
@Composable private fun Heading(text:String){if(text.isNotBlank())Text(text,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.SemiBold,lineHeight=34.sp,modifier=Modifier.semantics { heading() }.padding(top=12.dp,bottom=6.dp))}
@Composable private fun Para(text:String, modifier:Modifier=Modifier){if(text.isNotBlank())SelectionContainer{Text(text,style=MaterialTheme.typography.bodyLarge,fontSize=18.sp,lineHeight=31.sp,letterSpacing=0.sp,modifier=modifier.padding(vertical=8.dp))}}
@Composable private fun Tile(text:String,onClick:()->Unit){OutlinedCard(onClick=onClick,modifier=Modifier.fillMaxWidth().padding(vertical=4.dp)){Text(text,modifier=Modifier.padding(16.dp),style=MaterialTheme.typography.titleMedium)}}
@Composable private fun Reveal(label:String,text:String){if(text.isNotBlank()){var visible by rememberSaveable(text){mutableStateOf(false)};TextButton(onClick={visible=!visible}){Text(if(visible)"− $label" else "+ $label")};if(visible)Para(text)}}
@Composable private fun Ref(o:JSONObject){Para(o.str("title"));Para(o.str("url"))}
@Composable private fun Quiz(qs:List<JSONObject>,l:String,answers:JSONObject,update:((JSONObject)->Unit)->Unit){
    if(qs.isEmpty()){Para(tr(l,"No questions available.","வினாக்கள் இல்லை."));return}
    var pos by rememberSaveable{mutableIntStateOf(0)};var reset by remember{mutableStateOf(false)};val q=qs[pos.coerceIn(qs.indices)];val id=q.str("id");val selected=answers.optInt(id,-1);val correct=q.optInt("correctIndex",-1)
    val (score,attempted)=score(qs.associate { it.str("id") to it.optInt("correctIndex",-2) },answers)
    val quizList=androidx.compose.foundation.lazy.rememberLazyListState()
    LaunchedEffect(pos){quizList.scrollToItem(0)}
    LazyColumn(state=quizList,contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
        item{Text("${pos+1}/${qs.size} • ${tr(l,"Score","மதிப்பெண்")}: $score/$attempted");Heading(q.t("question",l));Para(q.str("cognitiveLevel"))};items(q.arr("options").size){i->val option=q.arr("options")[i];OutlinedCard(onClick={if(selected<0)update { it.put(id,i) }},modifier=Modifier.fillMaxWidth()){Row(Modifier.padding(10.dp)){RadioButton(selected=selected==i,onClick=null);Text(bilingual(option,l),modifier=Modifier.padding(8.dp))}}};if(selected>=0)item{Heading(if(selected==correct)tr(l,"Correct","சரி") else tr(l,"Review the answer","விடையை மீள்பார்க்கவும்"));Para(q.arr("options").getOrNull(correct)?.let{bilingual(it,l)}.orEmpty());Para(q.t("explanation",l))};item{Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){OutlinedButton(onClick={pos--},enabled=pos>0){Text(tr(l,"Previous","முந்தையது"))};Button(onClick={pos++},enabled=pos<qs.lastIndex){Text(tr(l,"Next","அடுத்தது"))}}}
        item { TextButton(onClick={reset=true}){ Text(tr(l,"Restart quiz","வினாடி வினாவை மீண்டும் தொடங்குக")) } }
    }
    if(reset) AlertDialog(onDismissRequest={reset=false},title={Text(tr(l,"Clear answers for this quiz?","இந்த வினாக்களுக்கான விடைகளை அழிக்கவா?"))},confirmButton={TextButton(onClick={update { copy -> qs.forEach { copy.remove(it.str("id")) } };pos=0;reset=false}){Text(tr(l,"Restart","மீண்டும் தொடங்குக"))}},dismissButton={TextButton(onClick={reset=false}){Text(tr(l,"Cancel","வேண்டாம்"))}})
}
@Composable private fun Decision(d:JSONObject,l:String){var selected by rememberSaveable(d.str("id")){mutableIntStateOf(-1)};Heading(d.t("title",l));if(d.optBoolean("fictional")) Para(tr(l,"Fictional case","கற்பனை நிகழ்வு"));Para(d.str("purpose"));Para(d.t("scenario",l));d.arr("choices").forEachIndexed{i,c->OutlinedCard(onClick={selected=i},modifier=Modifier.fillMaxWidth().padding(vertical=4.dp)){Row(Modifier.padding(12.dp)){RadioButton(selected=selected==i,onClick=null);Text(c.t("action",l),Modifier.padding(8.dp))}};if(selected==i)Para(c.t("feedback",l))};if(selected>=0){Para(tr(l,"Preferred approach","விரும்பத்தக்க அணுகுமுறை")+" · "+d.arr("choices").getOrNull(d.optInt("preferredIndex",-1))?.t("action",l).orEmpty());Para(d.t("reflection",l));TextButton(onClick={selected=-1}){Text(tr(l,"Try again","மீண்டும் முயல்க"))}}}

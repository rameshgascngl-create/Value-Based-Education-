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
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import android.os.SystemClock
import android.util.Log
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONObject
import org.json.JSONArray
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.Alignment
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
internal fun augment(root:JSONObject, extra:JSONObject):JSONObject {
    val edits=extra.obj("changes")
    for(c in root.arr("units").flatMap { it.arr("chapters") } + root.arr("units")) {
        val key=if(c.has("reviewQuiz")) "reviewQuiz" else "quiz"
        val updated=JSONArray()
        for(q in c.arr(key)) updated.put(edits.optJSONObject(q.str("id")) ?: q)
        extra.obj("extra").arr(c.str("id")).forEach { updated.put(it) }
        c.put(key,updated)
    }
    extra.arr("glossary").forEach { root.getJSONArray("glossary").put(it) }
    return root.put("revised",JSONArray(edits.keys().asSequence().toList())).put("papers",extra.getJSONArray("papers")).put("links",extra.obj("links"))
}

private inline fun <T> timed(name:String, block:()->T):T {
    val then=SystemClock.elapsedRealtimeNanos()
    return block().also { Log.i("ReaderTiming","$name="+(SystemClock.elapsedRealtimeNanos()-then)/1000+"us") }
}

private class Content(private val assets:android.content.res.AssetManager) {
    private fun load(name:String):JSONObject {
        val raw=timed("read-$name") { assets.open("$name.json").bufferedReader().use { it.readText() } }
        return timed("parse-$name") { JSONObject(raw) }
    }
    val catalog=load("catalog")
    val units=catalog.arr("units")
    val chapters=units.flatMap{it.arr("chapters")}
    val byId=timed("validation") {
        chapters.associateBy{it.str("id")}.also { require(it.size==30 && units.size==5 && "" !in it) }
    }
    private val books=byId.keys.associateWith { lazy { load(it) } }
    fun chapter(id:String)=books.getValue(id).value
    val root by lazy { load("resources") }
    val refs by lazy { root.arr("references").associateBy{it.str("id")} }
    val all by lazy {
        timed("assessmentIndex") {
            units.flatMap{u->u.arr("chapters").flatMap{chapter(it.str("id")).arr("quiz")}+u.arr("reviewQuiz")}
        }
    }
    val questions by lazy { all.associateBy{it.str("id")} }
    val glossary by lazy { root.arr("glossary").associateBy{it.str("id")} }
    val terms by lazy { glossary.values.map { it to searchable(flatten(it)) } }
    fun linked(c:JSONObject): List<JSONObject> {
        val ids=root.obj("links").getJSONArray(c.str("id"))
        return (0 until ids.length()).map { glossary.getValue(ids.getString(it)) }
    }
    val related by lazy { chapters.flatMap { c -> linked(c).map { g -> g.str("id") to c } }.groupBy({it.first},{it.second}) }
    val search by lazy {
        timed("searchIndex") {
            val index=load("search")
            chapters.map { it to index.getString(it.str("id")) }
        }
    }
    private val ready=java.util.Collections.newSetFromMap(java.util.concurrent.ConcurrentHashMap<String,Boolean>())
    fun available(route:String)=route.substringBefore("|") in setOf("home","unit","saved","unitquiz","privacy") || ready.contains(route)
    fun prepare(route:String) {
        val id=route.substringAfter("|","")
        if(id in books) chapter(id)
        when(route.substringBefore("|")) {
            "search" -> search
            "glossary" -> { terms; related }
            "allquiz","paper","studio" -> { root; questions }
            "reformers" -> root.obj("socialReformersGallery").arr("entries").forEach { chapter(it.str("chapterId")) }
            "revision","cards" -> glossary
            else -> refs
        }
        ready.add(route)
    }
}

@Volatile private var cache:Content?=null
private fun library(context:Context):Content = synchronized(Content::class.java) {
    cache ?: Content(context.applicationContext.assets).also { cache=it }
}

class MainActivity:ComponentActivity(){
    internal var stateObserver: ((Bundle)->Unit)?=null
    override fun onSaveInstanceState(outState:Bundle) {
        super.onSaveInstanceState(outState)
        stateObserver?.invoke(outState)
    }

    override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);enableEdgeToEdge();setContent{
        val dark=isSystemInDarkTheme()
        MaterialTheme(colorScheme=if(dark) darkColorScheme(primary=Color(0xFF8BD3CB)) else lightColorScheme(primary=Color(0xFF125B58),secondary=Color(0xFF69572D),surface=Color(0xFFFFFBF5))){
            var content by remember { mutableStateOf<Content?>(null) };var failed by remember{mutableStateOf(false)}
            LaunchedEffect(Unit){
                try { content=withContext(Dispatchers.IO){ library(applicationContext) } }
                catch(e:Exception){failed=true}
            }
            if(content!=null) ValueApp(content!!) else Scaffold { p-> Box(Modifier.fillMaxSize().padding(p).padding(20.dp)){if(failed) Text("Content could not be loaded. / பாட உள்ளடக்கத்தைத் திறக்க இயலவில்லை.") else CircularProgressIndicator()} }
        }
    }}
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun ValueApp(data:Content){
    val firstRender=remember { SystemClock.elapsedRealtime() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        withFrameNanos { }
        val now=SystemClock.elapsedRealtime()
        Log.i("ReaderTiming","home=$now renderMs="+(now-firstRender))
    }
    val restoreStart=remember { SystemClock.elapsedRealtimeNanos() }
    val context=LocalContext.current
    val prefs=remember{context.getSharedPreferences("study",Context.MODE_PRIVATE)}
    var lang by rememberSaveable{mutableStateOf(prefs.getString("language","both")?:"both")}
    var stack by rememberSaveable{mutableStateOf<List<String>>(listOf("home"))}
    var done by remember{mutableStateOf(prefs.getStringSet("completed",emptySet())?.toSet()?:emptySet())}
    var saved by remember{mutableStateOf(prefs.getStringSet("bookmarks",emptySet())?.toSet()?:emptySet())}
    var answers by remember {
        val current=prefs.getString("answers-v4",null)
        val stored=current ?: prefs.getString("answers-v3",null)
        val restored=runCatching { JSONObject(stored ?: prefs.getString("answers","{}") ?: "{}") }.getOrDefault(JSONObject())
        if(stored==null) {
            val revised=data.catalog.getJSONArray("revised")
            for(i in 0 until revised.length()) restored.remove(revised.getString(i))
        }
        if(current==null) {
            val ids=data.catalog.getJSONArray("changed")
            for(i in 0 until ids.length()) restored.remove(ids.getString(i))
        }
        mutableStateOf(restored)
    }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val history=rememberSaveableStateHolder()
    var dirty by rememberSaveable { mutableStateOf(false) }
    var confirmExit by remember { mutableStateOf(false) }
    fun go(route:String){
        if(route=="search") searchQuery=""
        if(stack.size>=24) {
            history.removeState(stack.size)
            stack=stack.dropLast(1)+route
        } else stack=stack+route
    }
    fun pop(){
        if(stack.size>1) {
            history.removeState(stack.size)
            stack=stack.dropLast(1)
        }
        dirty=false
        confirmExit=false
    }
    fun back(){if(dirty) confirmExit=true else pop()}
    if(confirmExit) AlertDialog(
        onDismissRequest={confirmExit=false},
        title={Text(tr(lang,"Discard this attempt?","இந்த முயற்சியைக் கைவிடவா?"))},
        text={Text(tr(lang,"Your unfinished answers will be lost.","முடிக்காத விடைகள் அழிந்துவிடும்."))},
        confirmButton={TextButton(onClick={pop()}){Text(tr(lang,"Discard","கைவிடுக"))}},
        dismissButton={TextButton(onClick={confirmExit=false}){Text(tr(lang,"Keep working","தொடர்க"))}}
    )
    fun toggle(id:String, old:Set<String>, key:String):Set<String>{val next=toggleId(old,id);prefs.edit().putStringSet(key,next).apply();return next}
    fun updateAnswers(edit: (JSONObject) -> Unit) {
        val next=JSONObject(answers.toString())
        edit(next)
        answers=next
        prefs.edit().putString("answers-v4",next.toString()).apply()
    }
    val route=stack.last();val parts=route.split("|");val page=parts[0]
    var ready by remember(route){mutableStateOf(data.available(route))}
    var failed by remember(route){mutableStateOf(false)}
    LaunchedEffect(route) {
        if(!ready) try {
            withContext(Dispatchers.IO) { data.prepare(route) }
            ready=true
        } catch(e:kotlinx.coroutines.CancellationException){throw e}
          catch(e:Exception){failed=true}
    }
    val ch=if(ready) parts.getOrNull(1)?.takeIf{it in data.byId}?.let{data.chapter(it)} else null
    var recent by remember { mutableStateOf(prefs.getString("recent",null)) }
    val restoreUs=remember { (SystemClock.elapsedRealtimeNanos()-restoreStart)/1000 }
    LaunchedEffect(Unit) { Log.i("ReaderTiming","restore="+restoreUs+"us") }
    LaunchedEffect(route,ready) {
        if (page=="chapter" && ch!=null) {
            recent=ch.str("id")
            prefs.edit().putString("recent",recent).apply()
        }
    }
    BackHandler(stack.size>1){back()}
    Scaffold(topBar = {
        Row(
            Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .heightIn(min = 56.dp).padding(horizontal = 8.dp)
                .semantics { isTraversalGroup = true; traversalIndex = -2f },
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (stack.size > 1) TextButton(
                onClick = { back() }, modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            ) { Text(tr(lang, "Back", "பின்")) }
            Text(
                if (page == "home") "VALUE EDUCATION" else tr(lang, "Study centre", "கற்றல் மையம்"),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f).padding(vertical = 4.dp).semantics { heading() }
            )
        }
    }) { p ->
        Column(Modifier.fillMaxSize().padding(p)){
            Row(Modifier.fillMaxWidth().semantics { isTraversalGroup=true; traversalIndex=-1f }.horizontalScroll(rememberScrollState()).padding(horizontal=12.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                listOf("en" to "English","ta" to "தமிழ்","both" to "Both").forEach{(code,label)->FilterChip(modifier=Modifier.sizeIn(minWidth=48.dp,minHeight=48.dp),selected=lang==code,onClick={lang=code;prefs.edit().putString("language",code).apply()},label={Text(label)})}
            }
            if(failed) Para(tr(lang,"Unable to load this section. Go back and retry.","இப்பகுதியைத் திறக்க இயலவில்லை. பின்சென்று மீண்டும் முயல்க."))
            else if(!ready) CircularProgressIndicator(Modifier.testTag("loading"))
            else history.SaveableStateProvider(stack.size){key(route){when(page){
                "home"-> LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
                    item{Text("விழுமியக் கல்வி",style=MaterialTheme.typography.headlineMedium);Para(data.catalog.t("objective",lang));Text(tr(lang,"Completed chapters: ${done.size}/30","முடித்த பாடங்கள்: ${done.size}/30"));LinearProgressIndicator(progress={done.size/30f},modifier=Modifier.fillMaxWidth())}
                    item{Tile(tr(lang,"Search all chapters","அனைத்துப் பாடங்களிலும் தேடுக")){go("search")};Tile(tr(lang,"Bookmarks","பக்கக்குறிகள்")){go("saved")}
                        recent?.let { data.byId[it] }?.let { c ->
                            Tile(tr(lang,"Continue reading","தொடர்ந்து படிக்கவும்")+" · "+c.t("title",lang)){go("chapter|"+c.str("id"))}
                        }
                    }
                    items(data.units){u->Tile("${u.optInt("number")}. ${u.t("title",lang)}"){go("unit|${u.str("id")}")}}
                    item{listOf("constitution" to tr(lang,"Constitutional literacy","அரசமைப்பு அறிவு"),"reformers" to tr(lang,"Social reformers","சமூகச் சீர்திருத்தவாதிகள்"),"glossary" to tr(lang,"Glossary","சொற்களஞ்சியம்"),"allquiz" to tr(lang,"All assessment questions","அனைத்து மதிப்பீட்டு வினாக்கள்"),"teacher" to tr(lang,"Classroom guide","ஆசிரியர் வழிகாட்டி"),"resources" to tr(lang,"Marking guide and sources","மதிப்பீட்டு வழிகாட்டியும் ஆதாரங்களும்"),"studio" to tr(lang,"Practice and examinations","பயிற்சியும் தேர்வுகளும்"),"privacy" to tr(lang,"Privacy and about","தனியுரிமையும் செயலி விவரமும்")).forEach{(r,t)->Tile(t){go(r)}}}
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
                    item{listOf("quiz" to tr(lang,"Check your understanding","புரிதலைச் சோதிக்கவும்"),"exam" to tr(lang,"Exam preparation","தேர்வுத் தயாரிப்பு"),"cases" to tr(lang,"Case studies","நிகழ்வு ஆய்வுகள்"),"decision" to tr(lang,"Decision laboratory","முடிவெடுக்கும் பயிற்சி"),"cards" to tr(lang,"Flashcards","நினைவட்டைகள்"),"revision" to tr(lang,"Revision and misconceptions","மீள்பார்வையும் தவறான புரிதல்களும்"),"evidence" to tr(lang,"Evidence exercises","தரவுப் பயிற்சிகள்")).filter{it.first!="evidence"||ch.arr("evidenceLabs").isNotEmpty()}.forEach{(r,t)->Tile(t){go("$r|${ch.str("id")}")}};Heading(tr(lang,"Activity","செயல்பாடு"));Para(ch.t("activity",lang));Heading(tr(lang,"References","ஆதாரங்கள்"));val ids=ch.optJSONArray("referenceIds");if(ids!=null) for(i in 0 until ids.length())data.refs[ids.optString(i)]?.let{Ref(it)}
                        val index=data.chapters.indexOfFirst { it.str("id")==ch.str("id") }
                        for (step in listOf(-1,1)) data.chapters.getOrNull(index+step)?.let { target ->
                            val label=if(step<0) tr(lang,"Previous chapter","முந்தைய பாடம்") else tr(lang,"Next chapter","அடுத்த பாடம்")
                            Tile(label+" · "+target.t("title",lang)){go("chapter|"+target.str("id"))}
                        }
                    }
                }
                "search"->{val matches = remember(data, searchQuery) {
                    val query = SearchQuery(searchQuery)
                    data.search.filter { query.matches(it.second) }.map { it.first }
                }
                LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){item{OutlinedTextField(searchQuery,{searchQuery=it.take(256)},label={Text(tr(lang,"Search English or Tamil","ஆங்கிலம் அல்லது தமிழில் தேடுக"))},modifier=Modifier.fillMaxWidth(),singleLine=true);Text(tr(lang,"${matches.size} chapters","${matches.size} பாடங்கள்"))};items(matches){c->Tile(c.t("title",lang)){go("chapter|${c.str("id")}")}}}}
                "saved"->LazyColumn(contentPadding=PaddingValues(16.dp)){if(saved.isEmpty())item{Para(tr(lang,"No bookmarks yet.","பக்கக்குறிகள் இல்லை."))};items(data.chapters.filter{it.str("id") in saved}){c->Tile(c.t("title",lang)){go("chapter|${c.str("id")}")}
                    TextButton(onClick={saved=toggle(c.str("id"),saved,"bookmarks")}) {
                        Text(tr(lang,"Remove bookmark","பக்கக்குறியை நீக்கு"))
                    }
                }}
                "quiz","unitquiz","allquiz"->{val qs=when(page){"quiz"->ch?.arr("quiz").orEmpty();"unitquiz"->data.units.firstOrNull{it.str("id")==parts.getOrNull(1)}?.arr("reviewQuiz").orEmpty();else->data.all};Quiz(qs,lang,answers,::updateAnswers)}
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
                "revision"->if(ch!=null) LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){item{Heading(tr(lang,"Study path","மீள்பார்வைப் பாதை"));ConceptPath(ch,data,lang,::go);Para(ch.obj("conceptMap").t("note",lang))};items(ch.arr("commonMisconceptions")){m->Heading(m.t("claim",lang));Reveal(tr(lang,"Correction","சரியான விளக்கம்"),m.t("correction",lang))}}
                "evidence"->if(ch!=null) LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){items(ch.arr("evidenceLabs")){e->Heading(e.t("title",lang));Para(e.str("period")+" · "+e.str("dataType"));Para(e.t("population",lang));Para(e.t("metric",lang));e.arr("rows").forEach{r->Para("${r.t("label",lang)}: ${r.opt("value")}")};Para(e.t("question",lang));Reveal(tr(lang,"Worked answer","கணக்கீட்டு விடை"),e.t("modelAnswer",lang));Para(e.t("limitations",lang));data.refs[e.str("sourceId")]?.let{Ref(it)}}}
                "constitution"->LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){item{Heading(data.root.obj("constitutionalLiteracy").t("title",lang));Para(data.root.obj("constitutionalLiteracy").t("notice",lang))};items(data.root.obj("constitutionalLiteracy").arr("cards")){a->Heading("${a.str("provision")} • ${a.t("title",lang)}");Para(a.t("summary",lang));Para(a.t("caution",lang));val ids=a.optJSONArray("referenceIds");if(ids!=null)for(i in 0 until ids.length())data.refs[ids.optString(i)]?.let{Ref(it)}}}
                "reformers"->LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){item{Heading(data.root.obj("socialReformersGallery").t("title",lang))};items(data.root.obj("socialReformersGallery").arr("entries")){e->Heading(e.t("title",lang));val section=data.chapter(e.str("chapterId")).arr("sections").find{it.str("id")==e.str("sectionId")};Para(section?.t("body",lang).orEmpty());Tile(tr(lang,"Read chapter","பாடத்தைப் படிக்கவும்")){go("chapter|${e.str("chapterId")}")}}}
                "glossary"->{var q by rememberSaveable{mutableStateOf("")}
                    val results = remember(data, q) {
                        val query = SearchQuery(q)
                        if (q.isBlank()) data.terms else data.terms.filter { query.matches(it.second) }
                    }
                    LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){item{OutlinedTextField(q,{q=it.take(256)},label={Text(tr(lang,"Find a term","சொல்லைத் தேடுக"))},modifier=Modifier.fillMaxWidth())};items(results){(g,_)->Heading(g.t("term",lang));Para(g.t("definition",lang));Para(g.t("example",lang));data.related[g.str("id")].orEmpty().forEach{c->Tile(c.t("title",lang)){go("chapter|"+c.str("id"))}}}}}
                "teacher"->LazyColumn(contentPadding=PaddingValues(16.dp)){item{val t=data.root.obj("classroomLearningGuide");Heading(t.t("title",lang));Para(t.optInt("durationMinutes").toString()+tr(lang," minutes"," நிமிடங்கள்"));t.arr("steps").forEach{Para(bilingual(it,lang))};Para(t.t("safeguards",lang));t.arr("rubric").forEach{Para("${it.optInt("marks")} • ${it.t("criterion",lang)}")}}}
                "cards" -> if(ch!=null) Flashcards(ch,data,lang)
                "studio" -> Studio(data,lang,answers,::go)
                "paper" -> Paper(data,lang,parts[1]){dirty=it}
                "article" -> LazyColumn(contentPadding=PaddingValues(16.dp)) {
                    items(data.root.obj("constitutionalLiteracy").arr("cards").filter { it.str("provision")==parts[1] }) { card ->
                        Heading(card.str("provision")+" · "+card.t("title",lang))
                        Para(card.t("summary",lang))
                        Para(card.t("caution",lang))
                        Tile(tr(lang,"Constitutional literacy","அரசமைப்பு அறிவு")){go("constitution")}
                    }
                }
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
                "privacy"->LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){item{Heading(tr(lang,"Privacy and about","தனியுரிமையும் செயலி விவரமும்"));Para(tr(lang,"This development build reads bundled content offline. Language, last chapter, bookmarks, completion and quiz selections are stored on this device. No account, analytics, advertisements or network permission is included. Clear local data below or through Android Settings. References are displayed as text. This is an educational draft, not legal advice.","இந்த உருவாக்கப் பதிப்பு பாட உள்ளடக்கத்தை இணையமின்றிப் படிக்க உதவுகிறது. மொழி, கடைசிப் பாடம், பக்கக்குறிகள், பாட நிறைவு, வினா விடைகள் சாதனத்தில் சேமிக்கப்படுகின்றன. கணக்கு, விளம்பரம், பகுப்பாய்வு அல்லது இணைய அனுமதி இல்லை. கீழே அல்லது Android அமைப்புகளில் உள்ளகத் தரவை அழிக்கலாம். இது கல்விசார் வரைவு; சட்ட ஆலோசனை அல்ல."));Para(tr(lang,"Practice scores stay on this device. Revised questions start a new score record. Exam answers are temporary and leave the screen with the paper.","பயிற்சி மதிப்பெண்கள் சாதனத்தில் இருக்கும். திருத்தப்பட்ட வினாக்களுக்கு புதிய மதிப்பீட்டுப் பதிவு தொடங்கும். தேர்வு விடைகள் தற்காலிகமானவை."));Para(tr(lang,"Privacy questions and grievances","தனியுரிமை குறித்த கேள்விகள் மற்றும் குறைகள்")+" · rameshgascngl@gmail.com");Para("Content: ${data.catalog.str("contentVersion")}");var confirm by remember{mutableStateOf(false)};OutlinedButton(onClick={confirm=true}){Text(tr(lang,"Clear study data","கற்றல் தரவை அழிக்கவும்"))};if(confirm)AlertDialog(onDismissRequest={confirm=false},title={Text(tr(lang,"Clear all study progress?","கற்றல் முன்னேற்றத்தை அழிக்கவா?"))},confirmButton={TextButton(onClick={prefs.edit().clear().apply();recent=null;searchQuery="";done=emptySet();saved=emptySet();answers=JSONObject();lang="both";confirm=false}){Text(tr(lang,"Clear","அழிக்கவும்"))}},dismissButton={TextButton(onClick={confirm=false}){Text(tr(lang,"Cancel","வேண்டாம்"))}})}}
            }}}
        }
    }
}
@Composable private fun Heading(text:String){if(text.isNotBlank())Text(text,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.SemiBold,lineHeight=34.sp,modifier=Modifier.semantics { heading() }.padding(top=12.dp,bottom=6.dp))}
@Composable private fun Para(text:String, modifier:Modifier=Modifier){if(text.isNotBlank())SelectionContainer{Text(text,style=MaterialTheme.typography.bodyLarge,fontSize=18.sp,lineHeight=31.sp,letterSpacing=0.sp,modifier=modifier.padding(vertical=8.dp))}}
@Composable private fun Tile(text:String,onClick:()->Unit){OutlinedCard(onClick=onClick,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp).padding(vertical=4.dp)){Text(text,modifier=Modifier.padding(16.dp),style=MaterialTheme.typography.titleMedium)}}
@Composable private fun Reveal(label:String,text:String){if(text.isNotBlank()){var visible by rememberSaveable{mutableStateOf(false)};TextButton(modifier=Modifier.semantics{stateDescription=if(visible)"Expanded / விரிந்துள்ளது" else "Collapsed / சுருங்கியுள்ளது"},onClick={visible=!visible}){Text(if(visible)"− $label" else "+ $label")};if(visible)Para(text)}}
@Composable private fun Ref(o:JSONObject){Para(o.str("title"));Para(o.str("url"))}
@Composable private fun Quiz(qs:List<JSONObject>,l:String,answers:JSONObject,update:((JSONObject)->Unit)->Unit){
    if(qs.isEmpty()){Para(tr(l,"No questions available.","வினாக்கள் இல்லை."));return}
    var pos by rememberSaveable{mutableIntStateOf(0)};var reset by remember{mutableStateOf(false)};val q=qs[pos.coerceIn(qs.indices)];val id=q.str("id");val selected=answers.optInt(id,-1);val correct=q.optInt("correctIndex",-1)
    val (score,attempted)=score(qs.associate { it.str("id") to it.optInt("correctIndex",-2) },answers)
    val quizList=androidx.compose.foundation.lazy.rememberLazyListState()
    LaunchedEffect(pos){quizList.scrollToItem(0)}
    LazyColumn(state=quizList,contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
        item{Text("${pos+1}/${qs.size} • ${tr(l,"Score","மதிப்பெண்")}: $score/$attempted");Heading(q.t("question",l));Para(q.str("cognitiveLevel"))};items(q.arr("options").size){i->val option=q.arr("options")[i];OutlinedCard(onClick={if(selected<0)update { it.put(id,i) }},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Row(Modifier.padding(10.dp)){RadioButton(selected=selected==i,onClick=null);Text(bilingual(option,l),modifier=Modifier.padding(8.dp))}}};if(selected>=0)item{Heading(if(selected==correct)tr(l,"Correct","சரி") else tr(l,"Review the answer","விடையை மீள்பார்க்கவும்"));Para(q.arr("options").getOrNull(correct)?.let{bilingual(it,l)}.orEmpty());Para(q.t("explanation",l))};item{Column{OutlinedButton(onClick={pos--},enabled=pos>0){Text(tr(l,"Previous","முந்தையது"))};Button(onClick={pos++},enabled=pos<qs.lastIndex){Text(tr(l,"Next","அடுத்தது"))}}}
        item { TextButton(onClick={reset=true}){ Text(tr(l,"Restart quiz","வினாடி வினாவை மீண்டும் தொடங்குக")) } }
    }
    if(reset) AlertDialog(onDismissRequest={reset=false},title={Text(tr(l,"Clear answers for this quiz?","இந்த வினாக்களுக்கான விடைகளை அழிக்கவா?"))},confirmButton={TextButton(onClick={update { copy -> qs.forEach { copy.remove(it.str("id")) } };pos=0;reset=false}){Text(tr(l,"Restart","மீண்டும் தொடங்குக"))}},dismissButton={TextButton(onClick={reset=false}){Text(tr(l,"Cancel","வேண்டாம்"))}})
}
@Composable private fun Decision(d:JSONObject,l:String){var selected by rememberSaveable(d.str("id")){mutableIntStateOf(-1)};Heading(d.t("title",l));if(d.optBoolean("fictional")) Para(tr(l,"Fictional case","கற்பனை நிகழ்வு"));Para(d.str("purpose"));Para(d.t("scenario",l));d.arr("choices").forEachIndexed{i,c->OutlinedCard(onClick={selected=i},modifier=Modifier.fillMaxWidth().padding(vertical=4.dp)){Row(Modifier.padding(12.dp)){RadioButton(selected=selected==i,onClick=null);Text(c.t("action",l),Modifier.padding(8.dp))}};if(selected==i)Para(c.t("feedback",l))};if(selected>=0){Para(tr(l,"Preferred approach","விரும்பத்தக்க அணுகுமுறை")+" · "+d.arr("choices").getOrNull(d.optInt("preferredIndex",-1))?.t("action",l).orEmpty());Para(d.t("reflection",l));TextButton(onClick={selected=-1}){Text(tr(l,"Try again","மீண்டும் முயல்க"))}}}


@Composable private fun ConceptPath(c:JSONObject,data:Content,l:String,go:(String)->Unit) {
    val nodes=c.obj("conceptMap").arr("nodes")
    var active by rememberSaveable { mutableIntStateOf(0) }
    val terms=data.linked(c)
    nodes.forEachIndexed { i,n ->
        if(i>0) Text("↓")
        FilterChip(selected=i==active,onClick={active=i},label={ Text(n.t("label",l)) })
        if(i==active) {
            val next=nodes.getOrNull(i+1)
            Para(if(next==null) tr(l,"Connect this outcome to the starting point.","இம்முடிவைத் தொடக்கக் கருத்துடன் இணைக்கவும்.")
                else tr(l,"How does this relate to "+next.t("label","en")+"?",next.t("label","ta")+" என்ற கருத்துடன் இது எவ்வாறு தொடர்புடையது?"))
            val previous=nodes.getOrNull(i-1)
            if(previous!=null) Para(tr(l,"From","முந்தைய கருத்து")+" · "+previous.t("label",l))
            Reveal(tr(l,"Apply to the chapter case","நிகழ்வில் பொருத்துக"),c.obj("caseStudy").t("scenario",l))
            if(next!=null) TextButton(onClick={active=i+1}) { Text(tr(l,"Follow link","தொடர்பைப் பின்தொடர்க")+" → "+next.t("label",l)) }
            else TextButton(onClick={active=0}) { Text(tr(l,"Start again","மீண்டும் தொடங்குக")) }
        }
    }
    Heading(tr(l,"Related terms","தொடர்புடைய சொற்கள்"))
    terms.forEach { Reveal(it.t("term",l),it.t("definition",l)) }
    Tile(tr(l,"Glossary","சொற்களஞ்சியம்")){go("glossary")}
    val articles=when(c.optInt("number")) {
        4 -> listOf("17","14")
        5 -> listOf("14","15")
        9 -> listOf("32","37","226")
        11 -> listOf("21A","24")
        12 -> listOf("29","30")
        18,19 -> listOf("25","28")
        28 -> listOf("51A")
        else -> listOf("Preamble")
    }
    data.root.obj("constitutionalLiteracy").arr("cards").filter{it.str("provision") in articles}.forEach {
        Tile(it.str("provision")+" · "+it.t("title",l)){go("article|"+it.str("provision"))}
    }
}

@Composable private fun Flashcards(c:JSONObject,data:Content,l:String) {
    val cards=data.linked(c)
    var i by rememberSaveable { mutableIntStateOf(0) }
    var flipped by rememberSaveable { mutableStateOf(false) }
    key(i) {
        LazyColumn(contentPadding=PaddingValues(16.dp)) {
            item {
                Heading(tr(l,"Flashcards","நினைவட்டைகள்")+" · ${i+1}/${cards.size}")
                Heading(cards[i].t("term",l))
                if(flipped) {
                    Para(cards[i].t("definition",l))
                    Para(cards[i].t("example",l))
                }
                Button(onClick={flipped=!flipped}) {
                    Text(if(flipped) tr(l,"Hide answer","விடையை மறை") else tr(l,"Show answer","விடையைக் காட்டு"))
                }
                Tile(tr(l,"Next card","அடுத்த அட்டை")) { i=(i+1)%cards.size;flipped=false }
                Tile(tr(l,"Previous card","முந்தைய அட்டை")) { i=(i+cards.size-1)%cards.size;flipped=false }
            }
        }
    }
}

@Composable private fun Studio(data:Content,l:String,answers:JSONObject,go:(String)->Unit) {
    LazyColumn(contentPadding=PaddingValues(16.dp)) {
        item {
            Heading(tr(l,"Examination mode","தேர்வு முறை"))
            Para(tr(l,"Practice papers only. No university pattern is claimed. Answers appear after submission.","பயிற்சி வினாத்தாள்கள் மட்டுமே. பல்கலைக்கழக முறை உறுதிசெய்யப்படவில்லை. சமர்ப்பித்த பின் விடைகள் தெரியும்."))
        }
        items(5){ i ->
            Tile(tr(l,"Practice paper","பயிற்சி வினாத்தாள்")+" ${i+1}"){go("paper|$i")}
        }
        item { Heading(tr(l,"Practice mode","பயிற்சி முறை")) }
        items(data.chapters){ c ->
            val questions=data.chapter(c.str("id")).arr("quiz")
            val (right,attempts)=score(questions.associate{it.str("id") to it.optInt("correctIndex")},answers)
            val id=c.str("id")
            Heading(c.t("title",l))
            Para(tr(l,"Attempted","விடையளித்தவை")+" $attempts/${questions.size} · "+tr(l,"Correct","சரி")+" $right")
            val review=right<attempts
            val tip=when {
                review -> tr(l,"Review missed questions","தவறவிட்ட வினாக்களை மீள்பார்க்கவும்")
                attempts<questions.size -> tr(l,"Continue practice","பயிற்சியைத் தொடர்க")
                else -> tr(l,"Recall with flashcards","அட்டைகளால் நினைவுகூர்க")
            }
            if(review) questions.filter{answers.has(it.str("id")) && answers.optInt(it.str("id"))!=it.optInt("correctIndex")}.forEach{
                Reveal(it.t("question",l),it.t("explanation",l))
            }
            Tile(tip){go(if(right==questions.size)"cards|$id" else "quiz|$id")}
            Tile(tr(l,"Concept map","கருத்து வரைபடம்")){go("revision|$id")}
        }
    }
}

@Composable private fun Paper(data:Content,l:String,index:String,onDirty:(Boolean)->Unit) {
    val paper=data.root.arr("papers")[index.toInt()]
    val ids=paper.getJSONArray("questions")
    val questions=(0 until ids.length()).map{data.questions.getValue(ids.getString(it))}
    var picks by rememberSaveable { mutableStateOf(IntArray(questions.size){-1}) }
    var written by rememberSaveable { mutableStateOf(arrayOf("","","")) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    val list=androidx.compose.foundation.lazy.rememberLazyListState()
    LaunchedEffect(submitted){list.scrollToItem(0)}
    LazyColumn(state=list,contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
        item {
            Heading(tr(l,"Practice paper","பயிற்சி வினாத்தாள்")+" "+(index.toInt()+1))
            Para(tr(l,"25 marks. Ten MCQs worth one each and three self-marked answers. Leaving discards this attempt.","25 மதிப்பெண்கள். தலா ஒரு மதிப்பெண் கொண்ட பத்து வினாக்கள் மற்றும் மூன்று சுயமதிப்பீட்டு விடைகள். வெளியேறினால் முயற்சி அழியும்."))
            if(submitted) Heading(tr(l,"MCQ score","தேர்வு வினா மதிப்பெண்")+" "+questions.indices.count{picks[it]==questions[it].optInt("correctIndex")}+"/10")
        }
        items(questions.size){ i ->
            val q=questions[i]
            Heading("${i+1}. "+q.t("question",l))
            q.arr("options").forEachIndexed { j,opt ->
                FilterChip(selected=picks[i]==j,onClick={onDirty(true);picks=picks.copyOf().also{it[i]=j}},enabled=!submitted,label={Text(bilingual(opt,l))})
            }
            if(submitted) {
                Para(tr(l,"Answer","விடை")+" · "+bilingual(q.arr("options")[q.optInt("correctIndex")],l))
                Para(q.t("explanation",l))
            }
        }
        items(3){ i ->
            val spec=paper.arr("written")[i]
            val marks=spec.optInt("marks")
            val prompt=data.chapter(spec.str("chapterId")).arr("examPrep").first{it.optInt("marks")==marks}
            Heading("${i+11}. $marks "+tr(l,"marks","மதிப்பெண்கள்"))
            Para(prompt.t("question",l))
            OutlinedTextField(value=written[i],onValueChange={value->onDirty(true);written=written.copyOf().also{it[i]=value.take(5000)}},
                readOnly=submitted,label={Text(tr(l,"Your answer","உங்கள் விடை")+" · "+written[i].length+"/5000")},modifier=Modifier.fillMaxWidth())
            if(submitted) {
                Para(prompt.t("extendedModelAnswer",l).ifBlank{prompt.t("modelAnswer",l)})
                data.root.arr("examMarkingGuide").first{it.optInt("marks")==marks}.arr("criteria").forEach{
                    Para(it.optInt("marks").toString()+" · "+it.t("criterion",l))
                }
            }
        }
        item {
            if(!submitted) Button(onClick={onDirty(false);submitted=true}) { Text(tr(l,"Submit paper","விடைகளைச் சமர்ப்பி")) }
            else Button(onClick={picks=IntArray(questions.size){-1};written=arrayOf("","","");submitted=false}) { Text(tr(l,"Try again","மீண்டும் முயல்க")) }
        }
    }
}

package org.gasczoology.valueeducation

import org.junit.Test
import org.junit.Assert.*
import org.json.JSONObject
import java.io.File
import java.text.Normalizer

class LearningTest {
    @Test fun search() {
        val index=searchable("சமூக நீதியின் பொருளும் தேவையும்")
        assertTrue(matchesText(index,Normalizer.normalize("பொருளும்",Normalizer.Form.NFD)))
        assertTrue(matchesText(index,"சமூகநீதியை"))
        assertTrue(matchesText(searchable("அரசமைப்பு"),"அரசியலமைப்பின்"))
        assertFalse(matchesText(index,"ஊடகம்"))
        assertFalse(matchesText(index,"  "))
    }
    @Test fun reusableQuery() {
        val query = SearchQuery("RIGHTS, சமூகநீதியை rights")
        assertTrue(query.matches(searchable("சமூக நீதி and rights")))
        assertFalse(query.matches(searchable("rights")))
        assertFalse(SearchQuery("…?!").matches("anything"))
    }
    @Test fun parse() {
        val units=parseBook(File("src/main/assets/content.json").readText()).getJSONArray("units")
        assertEquals(5,units.length())
        assertEquals(30,(0 until units.length()).sumOf { units.getJSONObject(it).getJSONArray("chapters").length() })
    }
    @Test(expected=IllegalArgumentException::class) fun rejectEmpty() {
        parseBook("""{"units":[]}""")
    }
    @Test fun scoring() {
        val answers=JSONObject().put("a",2).put("b",1).put("c",9).put("other",1)
        assertEquals(1 to 2,score(mapOf("a" to 2,"b" to 3,"c" to 0),answers))
    }
    @Test fun progress() {
        val before=setOf("first")
        val after=toggleId(before,"second")
        assertEquals(2,after.size)
        assertEquals(setOf("first"),before)
        assertEquals(before,toggleId(after,"second"))
    }

    @Test fun overlay() {
        val root=augment(parseBook(File("src/main/assets/content.json").readText()),
            JSONObject(File("src/main/assets/phase11.json").readText()))
        assertEquals(200,root.getJSONArray("glossary").length())
        assertEquals(5,root.getJSONArray("papers").length())
        val units=root.getJSONArray("units")
        var count=0
        for(i in 0 until units.length()){
            val u=units.getJSONObject(i)
            val chapters=u.getJSONArray("chapters")
            count+=u.getJSONArray("reviewQuiz").length()
            for(j in 0 until chapters.length()) count+=chapters.getJSONObject(j).getJSONArray("quiz").length()
        }
        assertEquals(300,count)
        assertTrue(matchesText(searchable("மனித உரிமைகளை"),"மனிதஉரிமைகள்"))
    }
}

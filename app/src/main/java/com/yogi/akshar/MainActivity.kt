package com.yogi.akshar

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.FrameLayout
import android.widget.GridView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity() {

    private var tab = 0          // 0 vowels, 1 consonants, 2 numbers, 3 game
    private var detail = -1      // which letter is open, -1 = the grid

    private lateinit var chips: LinearLayout
    private lateinit var content: FrameLayout
    private lateinit var stars: TextView

    private var tts: TextToSpeech? = null
    private var voice = 0        // 0 still loading, 1 ready, -1 no Nepali or Hindi voice
    private var told = false
    private val h = Handler(Looper.getMainLooper())

    // game
    private var target: Akshar? = null
    private var options: List<Akshar> = emptyList()
    private var firstTry = true
    private var locked = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Store.init(this)
        tab = Store.int("tab", 0).coerceIn(0, 3)

        val root = vbox().apply { setBackgroundColor(C.BG) }
        val head = hbox().apply { setPadding(dp(18), dp(14), dp(18), dp(6)) }
        head.addView(label("Yogi Akshar", 26f, C.ACCENT, true).lin(0, WRAP, 1f))
        stars = label("", 20f, C.ACCENT, true)
        head.addView(stars.lin(WRAP, WRAP))
        root.addView(head)
        chips = hbox().apply { setPadding(dp(14), dp(2), dp(8), dp(6)) }
        root.addView(chips)
        content = FrameLayout(this)
        root.addView(content.lin(MATCH, 0, 1f))
        setContentView(root)

        try {
            tts = TextToSpeech(applicationContext) { status ->
                voice = if (status == TextToSpeech.SUCCESS && pickVoice()) 1 else -1
            }
        } catch (_: Exception) {
            voice = -1
        }
        render()
    }

    private fun pickVoice(): Boolean {
        val t = tts ?: return false
        for (loc in arrayOf(Locale("ne", "NP"), Locale("hi", "IN"))) {
            try {
                if (t.isLanguageAvailable(loc) >= TextToSpeech.LANG_AVAILABLE &&
                    t.setLanguage(loc) >= TextToSpeech.LANG_AVAILABLE) {
                    t.setSpeechRate(0.8f)
                    return true
                }
            } catch (_: Exception) {}
        }
        return false
    }

    private fun say(s: String, quiet: Boolean = false) {
        if (voice == 1) {
            try { tts?.speak(s, TextToSpeech.QUEUE_FLUSH, null, "a") } catch (_: Exception) {}
        } else if (!quiet) {
            if (voice == 0) toast("The voice is still getting ready")
            else if (!told) {
                told = true
                android.app.AlertDialog.Builder(this)
                    .setTitle("No voice on this phone")
                    .setMessage("This phone has no Nepali or Hindi reading voice, so the letters cannot be spoken.\n\nTo add one: Settings, then Text-to-speech, then install Nepali or Hindi voice data. Everything else in the app works without it.")
                    .setPositiveButton("OK", null)
                    .show()
            } else toast("No Nepali or Hindi voice on this phone")
        }
    }

    override fun onDestroy() {
        h.removeCallbacksAndMessages(null)
        try { tts?.shutdown() } catch (_: Exception) {}
        super.onDestroy()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (detail >= 0) { detail = -1; render() } else super.onBackPressed()
    }

    private fun items(): List<Akshar> = when (tab) {
        0 -> Data.vowels
        1 -> Data.consonants
        else -> Data.numbers
    }

    private fun render() {
        chips.removeAllViews()
        val names = arrayOf("स्वर", "व्यञ्जन", "अंक", "खेल")
        for (i in names.indices) {
            chips.addView(chip(names[i], tab == i) {
                tab = i
                detail = -1
                Store.setInt("tab", i)
                render()
            }.lin(0, WRAP, 1f, r = dp(6)))
        }
        stars.text = "★ " + Store.int("stars", 0)
        try { tts?.stop() } catch (_: Exception) {}
        content.removeAllViews()
        val v = when {
            tab == 3 -> game()
            detail >= 0 -> letter()
            else -> grid()
        }
        content.addView(v, FrameLayout.LayoutParams(MATCH, MATCH))
    }

    // ------------------------------------------------------------------ grid of letters

    private fun tile(text: String, sp: Float, color: Int): Tile = Tile(this).apply {
        this.text = text
        setTextSize(TypedValue.COMPLEX_UNIT_SP, sp)
        background = ripple(color, 20f)
    }

    private fun grid(): View {
        val list = items()
        val g = GridView(this)
        g.numColumns = if (tab == 2) 3 else 4
        g.horizontalSpacing = dp(10)
        g.verticalSpacing = dp(10)
        g.setPadding(dp(14), dp(6), dp(14), dp(14))
        g.clipToPadding = false
        g.isVerticalScrollBarEnabled = false
        g.selector = android.graphics.drawable.ColorDrawable(Color.TRANSPARENT)
        g.adapter = object : BaseAdapter() {
            override fun getCount(): Int = list.size
            override fun getItem(position: Int): Any = list[position]
            override fun getItemId(position: Int): Long = position.toLong()
            override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
                val t = (convertView as? Tile) ?: Tile(this@MainActivity)
                t.text = list[position].ch
                t.setTextSize(TypedValue.COMPLEX_UNIT_SP, if (tab == 2) 44f else 36f)
                t.background = rounded(C.TILES[position % C.TILES.size], dpf(20f))
                return t
            }
        }
        g.setOnItemClickListener { _, _, pos, _ ->
            detail = pos
            render()
            speak(list[pos], true)
        }
        return g
    }

    // ------------------------------------------------------------------ one letter

    private fun speak(a: Akshar, quiet: Boolean = false) {
        say(if (tab == 2) a.word else a.ch + "। " + a.word, quiet)
    }

    private fun letter(): View {
        val list = items()
        val a = list[detail.coerceIn(0, list.size - 1)]
        val box = vbox()

        val pad = TracePad(this)
        pad.letter = a.ch
        box.addView(pad.lin(MATCH, 0, 1f, l = dp(14), t = dp(4), r = dp(14), b = dp(4)))
        box.addView(label("Draw over the letter with a finger", 14f, C.SUB).apply { gravity = Gravity.CENTER })

        val info = card()
        val top = hbox()
        top.addView(label(a.ch, 34f, C.ACCENT, true).lin(WRAP, WRAP, r = dp(14)))
        top.addView(label(a.roman, 26f, C.TEXT, true).lin(0, WRAP, 1f))
        top.addView(label("${detail + 1} / ${list.size}", 15f, C.SUB).lin(WRAP, WRAP))
        info.addView(top)
        val wordLine = hbox()
        wordLine.addView(label(a.word, 28f, C.TEXT, true).lin(WRAP, WRAP, r = dp(12)))
        wordLine.addView(label(a.wordRoman + "  ·  " + a.meaning, 18f, C.SUB).lin(0, WRAP, 1f))
        info.addView(wordLine.lin(MATCH, WRAP, t = dp(2)))
        box.addView(info)

        val row = hbox().apply { setPadding(dp(14), dp(2), dp(14), dp(12)) }
        row.addView(button("Back", C.CARD2, C.TEXT) { step(-1) }.lin(0, WRAP, 1f, r = dp(8)))
        row.addView(button("Hear", C.ACCENT, Color.BLACK) { speak(a) }.lin(0, WRAP, 1.2f, r = dp(8)))
        row.addView(button("Wipe", C.CARD2, C.TEXT) { pad.clear() }.lin(0, WRAP, 1f, r = dp(8)))
        row.addView(button("Next", C.GREEN, Color.BLACK) { step(1) }.lin(0, WRAP, 1f))
        box.addView(row)
        return box
    }

    private fun step(d: Int) {
        val list = items()
        detail = (detail + d + list.size) % list.size
        render()
        speak(list[detail], true)
    }

    // ------------------------------------------------------------------ game: find the letter

    private fun newRound() {
        val pool = Data.vowels + Data.consonants
        var t = pool.random()
        if (t === target) t = pool.random()
        val others = pool.filter { it.roman != t.roman }.shuffled().distinctBy { it.roman }.take(3)
        target = t
        options = (others + t).shuffled()
        firstTry = true
        locked = false
    }

    private fun game(): View {
        if (target == null) newRound()
        val t = target!!
        val box = vbox()

        val q = card()
        q.gravity = Gravity.CENTER_HORIZONTAL
        q.addView(label("Find this letter", 17f, C.SUB).apply { gravity = Gravity.CENTER })
        q.addView(label(t.roman, 44f, C.ACCENT, true).apply { gravity = Gravity.CENTER })
        q.addView(button("Hear it", C.CARD2, C.TEXT) { say(t.ch) }.lin(MATCH, WRAP, t = dp(6)))
        box.addView(q)

        for (r in 0..1) {
            val row = hbox().apply { setPadding(dp(14), dp(6), dp(4), 0) }
            for (c in 0..1) {
                val a = options[r * 2 + c]
                val tl = tile(a.ch, 64f, C.TILES[(r * 2 + c + 1) % C.TILES.size])
                tl.setOnClickListener {
                    if (locked) return@setOnClickListener
                    if (a === t) {
                        locked = true
                        tl.background = rounded(C.GREEN, dpf(20f))
                        if (firstTry) {
                            Store.setInt("stars", Store.int("stars", 0) + 1)
                            stars.text = "★ " + Store.int("stars", 0)
                        }
                        say(t.ch + "। " + t.word, true)
                        h.postDelayed({
                            newRound()
                            if (tab == 3) { render(); target?.let { say(it.ch, true) } }
                        }, 1400)
                    } else {
                        firstTry = false
                        tl.background = rounded(C.CARD2, dpf(20f))
                        tl.setTextColor(C.SUB)
                        tl.isClickable = false
                    }
                }
                row.addView(tl.lin(0, WRAP, 1f, r = dp(10)))
            }
            box.addView(row)
        }
        box.addView(label("A star for every letter found on the first try", 14f, C.SUB).apply {
            gravity = Gravity.CENTER
            setPadding(dp(14), dp(12), dp(14), dp(14))
        })
        val sv = ScrollView(this)
        sv.isVerticalScrollBarEnabled = false
        sv.addView(box, FrameLayout.LayoutParams(MATCH, WRAP))
        return sv
    }
}

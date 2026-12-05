package com.markouzelac.privacyhardening.ui

import android.app.Activity
import android.os.Bundle
import android.widget.LinearLayout
import com.markouzelac.privacyhardening.core.Prefs
import com.markouzelac.privacyhardening.core.tr

class ChecklistActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = Prefs(this)
        val col = Ui.screen(this, tr("Popis koraka privatnosti", "Privacy checklist"),
            tr("Aplikacija ne smije sama mijenjati sistemske postavke – otvara pravi ekran, a vi potvrdite. Označite korak kad ga odradite.",
                "Apps may not change system settings themselves – this opens the right screen and you confirm. Tick a step once done."))
        for (item in Checklist.items) {
            val card = Ui.card(this)
            card.addView(Ui.check(this, tr(item.titleHr, item.titleEn), prefs.checklistDone(item.id)) { prefs.setChecklistDone(item.id, it) })
            card.addView(Ui.text(this, tr(item.whyHr, item.whyEn), 13f, Ui.MUTED))
            card.addView(Ui.button(this, tr("Otvori postavku", "Open setting")) { item.open(this) })
            col.addView(card)
        }
    }
}

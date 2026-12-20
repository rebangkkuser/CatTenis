package org.bangkkuser.cattennis.game

import androidx.annotation.StringRes
import org.bangkkuser.cattennis.R

data class CatDialogueOption(
    @StringRes val labelRes: Int,
    @StringRes val replyRes: Int,
)

data class CatDialogue(
    @StringRes val greetingRes: Int,
    val options: List<CatDialogueOption>,
)

object CatDialogues {
    fun forCat(cat: Cat): CatDialogue = when (cat.id) {
        "mimi" -> dialogue(
            greeting = R.string.cat_talk_mimi_greeting,
            option1 = R.string.cat_talk_mimi_opt1,
            reply1 = R.string.cat_talk_mimi_reply1,
            option2 = R.string.cat_talk_mimi_opt2,
            reply2 = R.string.cat_talk_mimi_reply2,
        )
        "tigrao" -> dialogue(
            greeting = R.string.cat_talk_tigrao_greeting,
            option1 = R.string.cat_talk_tigrao_opt1,
            reply1 = R.string.cat_talk_tigrao_reply1,
            option2 = R.string.cat_talk_tigrao_opt2,
            reply2 = R.string.cat_talk_tigrao_reply2,
        )
        "luna" -> dialogue(
            greeting = R.string.cat_talk_luna_greeting,
            option1 = R.string.cat_talk_luna_opt1,
            reply1 = R.string.cat_talk_luna_reply1,
            option2 = R.string.cat_talk_luna_opt2,
            reply2 = R.string.cat_talk_luna_reply2,
        )
        "nuvem" -> dialogue(
            greeting = R.string.cat_talk_nuvem_greeting,
            option1 = R.string.cat_talk_nuvem_opt1,
            reply1 = R.string.cat_talk_nuvem_reply1,
            option2 = R.string.cat_talk_nuvem_opt2,
            reply2 = R.string.cat_talk_nuvem_reply2,
        )
        "zeca" -> dialogue(
            greeting = R.string.cat_talk_zeca_greeting,
            option1 = R.string.cat_talk_zeca_opt1,
            reply1 = R.string.cat_talk_zeca_reply1,
            option2 = R.string.cat_talk_zeca_opt2,
            reply2 = R.string.cat_talk_zeca_reply2,
        )
        "byte" -> dialogue(
            greeting = R.string.cat_talk_byte_greeting,
            option1 = R.string.cat_talk_byte_opt1,
            reply1 = R.string.cat_talk_byte_reply1,
            option2 = R.string.cat_talk_byte_opt2,
            reply2 = R.string.cat_talk_byte_reply2,
        )
        "fumaca" -> dialogue(
            greeting = R.string.cat_talk_fumaca_greeting,
            option1 = R.string.cat_talk_fumaca_opt1,
            reply1 = R.string.cat_talk_fumaca_reply1,
            option2 = R.string.cat_talk_fumaca_opt2,
            reply2 = R.string.cat_talk_fumaca_reply2,
        )
        "rei" -> dialogue(
            greeting = R.string.cat_talk_rei_greeting,
            option1 = R.string.cat_talk_rei_opt1,
            reply1 = R.string.cat_talk_rei_reply1,
            option2 = R.string.cat_talk_rei_opt2,
            reply2 = R.string.cat_talk_rei_reply2,
        )
        "estrela" -> dialogue(
            greeting = R.string.cat_talk_estrela_greeting,
            option1 = R.string.cat_talk_estrela_opt1,
            reply1 = R.string.cat_talk_estrela_reply1,
            option2 = R.string.cat_talk_estrela_opt2,
            reply2 = R.string.cat_talk_estrela_reply2,
        )
        else -> dialogue(
            greeting = R.string.cat_talk_bolinha_greeting,
            option1 = R.string.cat_talk_bolinha_opt1,
            reply1 = R.string.cat_talk_bolinha_reply1,
            option2 = R.string.cat_talk_bolinha_opt2,
            reply2 = R.string.cat_talk_bolinha_reply2,
        )
    }

    private fun dialogue(
        @StringRes greeting: Int,
        @StringRes option1: Int,
        @StringRes reply1: Int,
        @StringRes option2: Int,
        @StringRes reply2: Int,
    ): CatDialogue = CatDialogue(
        greetingRes = greeting,
        options = listOf(
            CatDialogueOption(option1, reply1),
            CatDialogueOption(option2, reply2),
        ),
    )
}

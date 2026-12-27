package ai.elimu.filamu.ui

import ai.elimu.model.v2.enums.content.LiteracySkill
import ai.elimu.model.v2.enums.content.NumeracySkill
import ai.elimu.model.v2.gson.content.VideoGson

/** The options for filtering the list of videos. */
sealed interface SkillFilter {

    fun matches(video: VideoGson): Boolean

    data object All : SkillFilter {
        override fun matches(video: VideoGson) = true
    }

    data class Literacy(val skill: LiteracySkill) : SkillFilter {
        override fun matches(video: VideoGson) = video.literacySkills?.contains(skill) == true
    }

    data class Numeracy(val skill: NumeracySkill) : SkillFilter {
        override fun matches(video: VideoGson) = video.numeracySkills?.contains(skill) == true
    }

    companion object {
        /** All options, in the order they are listed in the navigation drawer. */
        val entries: List<SkillFilter> = listOf(All) +
                LiteracySkill.values().map { Literacy(it) } +
                NumeracySkill.values().map { Numeracy(it) }
    }
}

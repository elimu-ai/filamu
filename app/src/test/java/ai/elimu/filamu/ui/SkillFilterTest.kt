package ai.elimu.filamu.ui

import ai.elimu.model.v2.enums.content.LiteracySkill
import ai.elimu.model.v2.enums.content.NumeracySkill
import ai.elimu.model.v2.gson.content.VideoGson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SkillFilterTest {

    private val letterVideo = VideoGson().apply {
        literacySkills = setOf(LiteracySkill.LETTER_IDENTIFICATION)
    }

    @Test
    fun all_matchesVideoWithoutSkills() {
        assertTrue(SkillFilter.All.matches(VideoGson()))
    }

    @Test
    fun literacy_matchesOnlyVideosWithThatSkill() {
        assertTrue(SkillFilter.Literacy(LiteracySkill.LETTER_IDENTIFICATION).matches(letterVideo))
        assertFalse(SkillFilter.Literacy(LiteracySkill.DICTATION).matches(letterVideo))
        assertFalse(SkillFilter.Literacy(LiteracySkill.DICTATION).matches(VideoGson()))
    }

    @Test
    fun numeracy_matchesOnlyVideosWithThatSkill() {
        val additionVideo = VideoGson().apply {
            numeracySkills = setOf(NumeracySkill.ADDITION)
        }

        assertTrue(SkillFilter.Numeracy(NumeracySkill.ADDITION).matches(additionVideo))
        assertFalse(SkillFilter.Numeracy(NumeracySkill.ADDITION).matches(letterVideo))
    }

    @Test
    fun fromSkillNames_returnsMatchingFilter() {
        assertEquals(
            SkillFilter.Literacy(LiteracySkill.SYLLABLE_NAMING),
            SkillFilter.fromSkillNames("SYLLABLE_NAMING", null)
        )
        assertEquals(
            SkillFilter.Numeracy(NumeracySkill.ADDITION),
            SkillFilter.fromSkillNames(null, "ADDITION")
        )
    }

    @Test
    fun fromSkillNames_defaultsToAll() {
        assertEquals(SkillFilter.All, SkillFilter.fromSkillNames(null, null))
        assertEquals(SkillFilter.All, SkillFilter.fromSkillNames("UNKNOWN", null))
    }

    @Test
    fun entries_includeEverySkill() {
        assertEquals(
            1 + LiteracySkill.values().size + NumeracySkill.values().size,
            SkillFilter.entries.size
        )
    }
}

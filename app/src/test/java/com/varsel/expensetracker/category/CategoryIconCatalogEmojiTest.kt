package com.varsel.expensetracker.category

import com.varsel.expensetracker.data.local.entity.CategoryEntity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryIconCatalogEmojiTest {

    @After
    fun tearDown() {
        CategoryIconCatalog.updateCategories(emptyList())
    }

    @Test
    fun `encodeEmoji and isEmojiKey handle prefixed and raw values`() {
        val encoded = CategoryIconCatalog.encodeEmoji("🍜")
        assertEquals("emoji:🍜", encoded)
        assertTrue(CategoryIconCatalog.isEmojiKey(encoded))
        assertTrue(CategoryIconCatalog.isEmojiKey("🍜"))
        assertFalse(CategoryIconCatalog.isEmojiKey("ic_restaurant"))
        assertFalse(CategoryIconCatalog.isEmojiKey("   "))
        assertFalse(CategoryIconCatalog.isEmojiKey("emoji:   "))
        assertFalse(CategoryIconCatalog.isEmojiKey(null))
    }

    @Test
    fun `emojiFor resolves prefixed raw and entity backed categories`() {
        assertEquals("🍜", CategoryIconCatalog.emojiFor("emoji:🍜"))
        assertEquals("🍕", CategoryIconCatalog.emojiFor("🍕"))
        assertNull(CategoryIconCatalog.emojiFor("ic_restaurant"))
        assertNull(CategoryIconCatalog.emojiFor("Dining & Food"))

        CategoryIconCatalog.updateCategories(
            listOf(
                CategoryEntity(
                    name = "Chai & Snacks",
                    iconName = CategoryIconCatalog.encodeEmoji("☕"),
                    colorHex = "#795548",
                    type = "EXPENSE"
                ),
                CategoryEntity(
                    name = "Legacy Raw Emoji",
                    iconName = "🚕",
                    colorHex = "#FF9800",
                    type = "EXPENSE"
                )
            )
        )

        assertEquals("☕", CategoryIconCatalog.emojiFor("Chai & Snacks"))
        assertEquals("🚕", CategoryIconCatalog.emojiFor("Legacy Raw Emoji"))
        assertNull(CategoryIconCatalog.emojiFor("Utilities"))
    }

    @Test
    fun `extractSingleEmoji supports standard variation ZWJ skin tone flag and keycap`() {
        assertEquals("🍜", CategoryIconCatalog.extractSingleEmoji("🍜"))
        assertEquals("🍽️", CategoryIconCatalog.extractSingleEmoji("🍽️"))
        assertEquals("🏋️‍♂️", CategoryIconCatalog.extractSingleEmoji("🏋️‍♂️"))
        assertEquals("👨‍👩‍👧", CategoryIconCatalog.extractSingleEmoji("👨‍👩‍👧"))
        assertEquals("👍🏽", CategoryIconCatalog.extractSingleEmoji("👍🏽"))
        assertEquals("🇮🇳", CategoryIconCatalog.extractSingleEmoji("🇮🇳"))
        assertEquals("1️⃣", CategoryIconCatalog.extractSingleEmoji("1️⃣"))
    }

    @Test
    fun `extractSingleEmoji keeps latest emoji and rejects plain text`() {
        assertEquals("☕", CategoryIconCatalog.extractSingleEmoji("🍕☕"))
        assertEquals("🍕", CategoryIconCatalog.extractSingleEmoji("food 🍕"))
        assertNull(CategoryIconCatalog.extractSingleEmoji("abc"))
        assertNull(CategoryIconCatalog.extractSingleEmoji("123"))
        assertNull(CategoryIconCatalog.extractSingleEmoji("!?@#"))
        assertNull(CategoryIconCatalog.extractSingleEmoji(""))
        assertNull(CategoryIconCatalog.extractSingleEmoji("   "))
    }
}

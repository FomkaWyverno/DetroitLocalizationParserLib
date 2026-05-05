package ua.wyverno.detroit.localization.spreadsheet

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class SpreadsheetKeyTest {
    private lateinit var key: SpreadsheetKey

    @BeforeEach
    fun setUp() {
        key = SpreadsheetKey(
            containerId = 123,
            key = "THIS_IS_KEY",
            text = "{S}{*1}... це найновіша модель, LT600. {*2}Це передовий домашній помічник. {*3}Може приготувати 10 000 страв та знає більше двохста мов. {*4-5}А ще допомагає з уроками від школи до університету. {*6}Наразі діє акція на всю лінійку за ціною 7999 доларів з кредитом на 48 місяців. {*7}Та дворічна гарантія на ремонт. {*8}Чудовий вибір. {*9}За мною, оформимо замовлення.",
            sheetName = "MySheet",
            actor = "Kara",
            translateText = "{S}{*1}... це найновіша модель, LT600. {*2}Це передовий домашній помічник. {*3}Може приготувати 10 000 страв та знає більше двохста мов. {*4-5}А ще допомагає з уроками від школи до університету. {*6}Наразі діє акція на всю лінійку за ціною 7999 доларів з кредитом на 48 місяців. {*7}Та дворічна гарантія на ремонт. {*8}Чудовий вибір. {*9}За мною, оформимо замовлення.",
            timing = "2:31",
            voice = "https://drive.com",
            dub = "https://drive.com/dub",
            noteDub = "https://drive.com/dub/note",
            context = "myContext"
        )
    }

    @Test
    fun `test parse raw text with tags to phrases`() {
        val expected = listOf(
            "... це найновіша модель, LT600.",
            "Це передовий домашній помічник.",
            "Може приготувати 10 000 страв та знає більше двохста мов.",
            "А ще допомагає з уроками від школи до університету.",
            "Наразі діє акція на всю лінійку за ціною 7999 доларів з кредитом на 48 місяців.",
            "Та дворічна гарантія на ремонт.",
            "Чудовий вибір.",
            "За мною, оформимо замовлення."
        )
        val actual = key.phrases

        assertAll(
            { assertEquals(8, actual.size, "Phrase must be 8") },
            { assertTrue(actual.first().startsWith("... це"), "First phare must be start with ...") },
            { assertEquals("За мною, оформимо замовлення.", actual.last(), "Last phare not correct") },
            { assertEquals(expected, actual, "Phares list not correct") },
        )
        assertEquals(expected, actual)
    }
}
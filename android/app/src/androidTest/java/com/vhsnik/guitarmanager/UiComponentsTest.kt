package com.vhsnik.guitarmanager

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.vhsnik.guitarmanager.presentation.components.DeleteDialog
import com.vhsnik.guitarmanager.presentation.components.EquipmentType
import com.vhsnik.guitarmanager.presentation.components.ErrorToast
import com.vhsnik.guitarmanager.presentation.components.sheets.AddEquipmentSheet
import com.vhsnik.guitarmanager.presentation.components.sheets.AiGenerateSheet
import com.vhsnik.guitarmanager.presentation.components.sheets.ProfileSheet
import com.vhsnik.guitarmanager.presentation.components.sheets.ProfileSheetType
import com.vhsnik.guitarmanager.presentation.theme.GuitarManagerTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class UiComponentsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun errorToast_displaysMessageAndDismissesOnClick() {
        var dismissed = false
        composeTestRule.setContent {
            GuitarManagerTheme {
                ErrorToast(
                    title = "Ошибка входа",
                    message = "Неверный пароль",
                    onDismiss = { dismissed = true }
                )
            }
        }
        composeTestRule.onNodeWithText("Ошибка входа").assertIsDisplayed()
        composeTestRule.onNodeWithText("Неверный пароль").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Dismiss error").performClick()
        assertTrue(dismissed)
    }

    @Test
    fun deleteDialog_confirmsAndCancelsCorrectly() {
        var confirmed = false
        var dismissed = false
        composeTestRule.setContent {
            GuitarManagerTheme {
                DeleteDialog(
                    onDismiss = { dismissed = true },
                    isLoading = false,
                    onConfirmDelete = { confirmed = true }
                )
            }
        }
        composeTestRule.onNodeWithText("Удалить элемент").assertIsDisplayed()
        composeTestRule.onNodeWithText("Удалить").assertIsEnabled().performClick()
        composeTestRule.onNodeWithText("Отмена").assertIsEnabled().performClick()
        assertTrue(confirmed)
        assertTrue(dismissed)
    }

    @Test
    fun deleteDialog_whenLoading_disablesActions() {
        composeTestRule.setContent {
            GuitarManagerTheme {
                DeleteDialog(
                    onDismiss = {},
                    isLoading = true,
                    onConfirmDelete = {}
                )
            }
        }
        composeTestRule.onNodeWithText("Удаление...").assertIsNotEnabled()
        composeTestRule.onNodeWithText("Отмена").assertIsNotEnabled()
    }

    @Test
    fun addEquipmentSheet_selectsChosenCategory() {
        var selectedType: EquipmentType? = null
        composeTestRule.setContent {
            GuitarManagerTheme {
                AddEquipmentSheet(
                    onDismiss = {},
                    onCardClick = { selectedType = it }
                )
            }
        }
        composeTestRule.onNodeWithText("Гитара").assertIsDisplayed()
        composeTestRule.onNodeWithText("Усилитель").assertIsDisplayed().performClick()
        assertEquals(EquipmentType.AMP, selectedType)
    }

    @Test
    fun aiGenerateSheet_enablesButtonAfterPromptInputAndSendsPrompt() {
        var submittedPrompt: String? = null
        composeTestRule.setContent {
            GuitarManagerTheme {
                AiGenerateSheet(
                    isGenerating = false,
                    onDismiss = {},
                    onGenerate = { submittedPrompt = it }
                )
            }
        }
        composeTestRule.onNodeWithText("Сгенерировать").assertIsNotEnabled()
        composeTestRule.onNode(hasSetTextAction()).performTextInput("Плотный металл Metallica")
        composeTestRule.onNodeWithText("Сгенерировать").assertIsEnabled().performClick()
        assertEquals("Плотный металл Metallica", submittedPrompt)
    }

    @Test
    fun profileSheet_updatesUsernameAndCallsSave() {
        var savedUsername: String? = null
        composeTestRule.setContent {
            GuitarManagerTheme {
                ProfileSheet(
                    sheetType = ProfileSheetType.USERNAME,
                    currentUsername = "old_user",
                    currentEmail = "user@test.com",
                    isSaving = false,
                    onDismiss = {},
                    onSaveUsername = { savedUsername = it },
                    onSaveEmail = {},
                    onSavePassword = { _, _ -> }
                )
            }
        }
        composeTestRule.onNode(hasSetTextAction()).performTextReplacement("new_guitarist")
        composeTestRule.onNodeWithText("Сохранить").assertIsEnabled().performClick()
        assertEquals("new_guitarist", savedUsername)
    }
}
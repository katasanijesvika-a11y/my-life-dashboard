package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.MealCategory
import com.example.ui.components.LinearNeonBar
import com.example.ui.components.NeonFilterChip
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.NeonProgressRing
import com.example.ui.components.SectionTitleRow
import com.example.ui.components.TopDashboardHeader
import com.example.ui.components.WaterIntakeTrackerWidget
import com.example.ui.theme.LocalNeonPalette
import com.example.ui.viewmodel.DashboardUiState

private data class MealPreset(
    val name: String,
    val category: MealCategory,
    val kcal: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int
)

private val QuickMealPresets = listOf(
    MealPreset("Grilled Chicken, Rice & Egg", MealCategory.LUNCH, 680, 54, 66, 20),
    MealPreset("Blueberry Yogurt & Nuts", MealCategory.BREAKFAST, 420, 32, 34, 18),
    MealPreset("Butterfly Whey Shaker", MealCategory.SNACK, 160, 30, 5, 2),
    MealPreset("Salmon Avocado Bowl", MealCategory.DINNER, 610, 44, 48, 26)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutritionScreen(
    uiState: DashboardUiState,
    onAdjustWater: (Int) -> Unit,
    onSelectWaterGlassSize: (Int) -> Unit,
    onShowStatusMessage: (String) -> Unit,
    onAddMeal: (String, MealCategory, Int, Int, Int, Int) -> Unit,
    onDeleteMeal: (Long) -> Unit,
    onOpenMusic: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNeonPalette.current
    var showAddSheet by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                TopDashboardHeader(
                    title = "Nutrition & Hydration",
                    subtitle = "Eat healthy • Stay strong • Fuel your goals",
                    avatarKey = uiState.preferences.avatarKey,
                    onOpenProgress = onOpenProgress,
                    onOpenSettings = onOpenSettings,
                    onOpenMusic = onOpenMusic
                )
            }

            // Interactive Water Intake Tracker Widget
            item {
                WaterIntakeTrackerWidget(
                    todayWaterMl = uiState.todayWaterMl,
                    dailyGoalMl = uiState.preferences.dailyWaterGoalMl,
                    glassSizeMl = uiState.preferences.waterGlassSizeMl,
                    onAdjustWater = onAdjustWater,
                    onSelectGlassSize = onSelectWaterGlassSize,
                    onPinWidgetFeedback = onShowStatusMessage,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                )
            }

            // Calorie & Macro Breakdown Card
            item {
                NeonGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    glowAccent = palette.neonPrimary
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NeonProgressRing(
                            progress = uiState.calorieRatio,
                            size = 96.dp,
                            strokeWidth = 9.dp,
                            primaryColor = palette.neonPrimary,
                            secondaryColor = palette.neonPink
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${uiState.todayCalories}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "/ ${uiState.preferences.dailyCalorieGoal}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MacroRow(
                                label = "Protein",
                                current = uiState.todayProtein,
                                goal = uiState.preferences.dailyProteinGoal,
                                color = palette.neonPink
                            )
                            MacroRow(
                                label = "Carbs",
                                current = uiState.todayCarbs,
                                goal = uiState.preferences.dailyCarbsGoal,
                                color = palette.neonPrimary
                            )
                            MacroRow(
                                label = "Fats",
                                current = uiState.todayFat,
                                goal = uiState.preferences.dailyFatGoal,
                                color = palette.warningGlow
                            )
                        }
                    }
                }
            }

            // Quick Fuel Presets
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionTitleRow(
                        title = "Quick Fuel Presets",
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(QuickMealPresets) { preset ->
                            NeonGlassCard(
                                modifier = Modifier.width(185.dp),
                                onClick = {
                                    onAddMeal(
                                        preset.name,
                                        preset.category,
                                        preset.kcal,
                                        preset.protein,
                                        preset.carbs,
                                        preset.fat
                                    )
                                }
                            ) {
                                Text(
                                    text = preset.category.label.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.neonPink
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = preset.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${preset.kcal} kcal • ${preset.protein}g P",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.waterGlow
                                )
                            }
                        }
                    }
                }
            }

            // Today's Meals List
            item {
                SectionTitleRow(
                    title = "Today's Meals",
                    actionLabel = "+ Custom Meal",
                    onActionClick = { showAddSheet = true },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            if (uiState.todayMeals.isEmpty()) {
                item {
                    NeonGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Restaurant,
                                contentDescription = null,
                                tint = palette.neonPink,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No meals logged today",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Tap a healthy preset above or + to log your meal.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(uiState.todayMeals, key = { it.id }) { meal ->
                    NeonGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.neonPrimary.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Restaurant,
                                    contentDescription = null,
                                    tint = palette.neonPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = meal.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${meal.mealType} • ${meal.calories} kcal",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.neonPink
                                )
                                Text(
                                    text = "P ${meal.proteinGrams}g • C ${meal.carbsGrams}g • F ${meal.fatGrams}g",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { onDeleteMeal(meal.id) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_delete_item),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddSheet = true },
            containerColor = palette.neonPrimary,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp)
                .testTag("add_meal_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.cd_add_item))
        }
    }

    if (showAddSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var name by remember { mutableStateOf("") }
        var category by remember { mutableStateOf(MealCategory.LUNCH) }
        var kcalText by remember { mutableStateOf("450") }
        var proteinText by remember { mutableStateOf("35") }
        var carbsText by remember { mutableStateOf("45") }
        var fatText by remember { mutableStateOf("14") }

        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Log Meal", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Meal name") },
                    placeholder = { Text("e.g., Chicken Teriyaki Bowl") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.neonPrimary,
                        unfocusedBorderColor = palette.subtleBorder,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MealCategory.entries) { cat ->
                        NeonFilterChip(
                            label = cat.label,
                            selected = category == cat,
                            onClick = { category = cat }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MacroInputField("kcal", kcalText, { kcalText = it }, Modifier.weight(1f))
                    MacroInputField("Protein g", proteinText, { proteinText = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MacroInputField("Carbs g", carbsText, { carbsText = it }, Modifier.weight(1f))
                    MacroInputField("Fat g", fatText, { fatText = it }, Modifier.weight(1f))
                }
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onAddMeal(
                                name,
                                category,
                                kcalText.toIntOrNull() ?: 0,
                                proteinText.toIntOrNull() ?: 0,
                                carbsText.toIntOrNull() ?: 0,
                                fatText.toIntOrNull() ?: 0
                            )
                            showAddSheet = false
                        }
                    },
                    enabled = name.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.neonPrimary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text("Save Meal", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun MacroRow(
    label: String,
    current: Int,
    goal: Int,
    color: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(
                text = "${current}g / ${goal}g",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LinearNeonBar(
            progress = current.toFloat() / goal.coerceAtLeast(1),
            color = color,
            height = 6.dp
        )
    }
}

@Composable
private fun MacroInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNeonPalette.current
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(it.filter(Char::isDigit)) },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = palette.neonPrimary,
            unfocusedBorderColor = palette.subtleBorder,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = modifier
    )
}

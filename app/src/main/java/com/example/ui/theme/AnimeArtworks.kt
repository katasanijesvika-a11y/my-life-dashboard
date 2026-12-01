package com.example.ui.theme

import androidx.annotation.DrawableRes
import com.example.R

data class AnimeArtwork(
    val key: String,
    val title: String,
    val subtitle: String,
    @DrawableRes val drawableRes: Int
)

object AnimeArtworks {
    val all: List<AnimeArtwork> = listOf(
        AnimeArtwork("home", "Moonlit Skyline", "Neon city night", R.drawable.bg_anime_home),
        AnimeArtwork("vibe", "Midnight Lo-Fi", "Headphones & aura", R.drawable.bg_anime_vibe),
        AnimeArtwork("study_plan", "Study Planner", "Goals & notebook", R.drawable.bg_anime_study_plan),
        AnimeArtwork("focus_boy", "Deep Focus", "Late night desk", R.drawable.bg_anime_focus_boy),
        AnimeArtwork("study_girl", "Cat Mug Study", "Butterfly lamp", R.drawable.bg_anime_study_girl),
        AnimeArtwork("fitness_boy", "Neon Gym", "Strength & grit", R.drawable.bg_anime_fitness_boy),
        AnimeArtwork("fitness_girl", "Power Session", "Cardio & shaker", R.drawable.bg_anime_fitness_girl),
        AnimeArtwork("nutrition", "Fuel & Macros", "Eat healthy goals", R.drawable.bg_anime_nutrition),
        AnimeArtwork("progress", "Crown Mastery", "Track milestones", R.drawable.bg_anime_progress),
        AnimeArtwork("profile", "Moon Window", "Cozy cat sanctuary", R.drawable.bg_anime_profile)
    )

    fun byKey(key: String): AnimeArtwork =
        all.firstOrNull { it.key == key } ?: all.first()
}

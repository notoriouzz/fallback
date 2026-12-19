package io.github.notoriouzz.fallback.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.graphics.vector.ImageVector
import io.github.notoriouzz.fallback.R

data class CategoryMeta(
    val id: String,
    val titleRes: Int,
    val subtitleRes: Int,
    val icon: ImageVector
)

val Categories = listOf(
    CategoryMeta("first-aid", R.string.category_first_aid, R.string.category_first_aid_subtitle, Icons.Filled.MedicalServices),
    CategoryMeta("children", R.string.category_children, R.string.category_children_subtitle, Icons.Filled.ChildCare),
    CategoryMeta("home", R.string.category_home, R.string.category_home_subtitle, Icons.Filled.Home),
    CategoryMeta("outdoors", R.string.category_outdoors, R.string.category_outdoors_subtitle, Icons.Filled.Forest),
    CategoryMeta("survival", R.string.category_survival, R.string.category_survival_subtitle, Icons.Filled.LocalFireDepartment),
    CategoryMeta("disasters", R.string.category_disasters, R.string.category_disasters_subtitle, Icons.Filled.Warning),
    CategoryMeta("natural", R.string.category_natural, R.string.category_natural_subtitle, Icons.Filled.Spa),
    CategoryMeta("preparedness", R.string.category_preparedness, R.string.category_preparedness_subtitle, Icons.Filled.Shield)
)

fun categoryMeta(id: String): CategoryMeta? = Categories.firstOrNull { it.id == id }

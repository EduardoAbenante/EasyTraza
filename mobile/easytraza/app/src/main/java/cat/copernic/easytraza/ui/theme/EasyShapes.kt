package cat.copernic.easytraza.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val EasyRadius = 8.dp
val EasyRadiusLg = 12.dp

val EasyShapes = Shapes(
    small = RoundedCornerShape(EasyRadius),
    medium = RoundedCornerShape(EasyRadiusLg),
    large = RoundedCornerShape(16.dp)
)

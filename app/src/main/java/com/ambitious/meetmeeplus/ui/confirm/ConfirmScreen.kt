package com.ambitious.meetmeeplus.ui.confirm

import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ambitious.meetmeeplus.R

val MontserratBold = FontFamily(Font(R.font.montserrat_bold, FontWeight.Bold))
val MontserratRegular = FontFamily(Font(R.font.montserrat_regular, FontWeight.Normal))

@Composable
fun ConfirmScreen(
    onOkClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .systemBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 12.dp)
        ) {
            // Hlavný nadpis obrazovky
            Text(
                text = stringResource(id = R.string.confirm_you_are_an_adult),
                color = Color(0xFF023C92),
                fontSize = 17.sp,
                fontFamily = MontserratBold,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, top = 36.dp, end = 24.dp)
            )

            // Uvítací text s podmienkami
            Text(
                text = stringResource(id = R.string.by_pressing_ok),
                color = Color.Black,
                fontSize = 12.sp,
                fontFamily = MontserratRegular,
                fontWeight = FontWeight.Normal,
                lineHeight = 18.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, top = 48.dp, end = 24.dp)
            )

            // Pokračovacie tlačidlo OK
            val buttonGradient = Brush.horizontalGradient(
                colors = listOf(Color(0xFFAE4FEA), Color(0xFF232CCF))
            )

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, top = 48.dp, end = 24.dp, bottom = 24.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(buttonGradient)
                    .clickable { onOkClick() }
            ) {
                Text(
                    text = stringResource(id = R.string.ok),
                    color = Color.White,
                    fontSize = 15.sp,
                    fontFamily = MontserratBold,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ConfirmScreenPreview() {
    ConfirmScreen(onOkClick = {})
}

fun setConfirmContent(
    activity: androidx.activity.ComponentActivity,
    onOkClick: Runnable
) {
    activity.setContent {
        ConfirmScreen(onOkClick = { onOkClick.run() })
    }
}

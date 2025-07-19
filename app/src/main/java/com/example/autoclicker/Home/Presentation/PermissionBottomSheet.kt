package com.example.autoclicker.Home.Presentation

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.autoclicker.Commons.Domain.Utils.fontFamily
import com.example.autoclicker.R
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionBottomSheet(onDismiss: () -> Unit) {
    val modalBottomSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true // this ensures it only expands fully
    )

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            modalBottomSheetState.show()
        }
    }

    ModalBottomSheet(
        onDismissRequest = { onDismiss() },
        sheetState = modalBottomSheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.ic_permission),
                contentDescription = null,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)

            )

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                text = "Why Accessibility Permission is Needed",
                fontFamily = fontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "This app uses the Accessibility Service to perform automated taps and interactions on your behalf. It helps you automate repetitive tasks, such as tapping, scrolling, or performing actions in other apps.",
                fontFamily = fontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Start
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Did we collect Any personal data",
                fontFamily = fontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text ="We do not collect or share any personal data through this service. The Accessibility Service is only used for automation purposes within your device.",
                fontFamily = fontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Start
            )


            Spacer(
                modifier = Modifier
                    .height(15.dp)
                    .fillMaxWidth()
            )


            Button(
                onClick = {
                    openAccessibilitySettings(context)
                    onDismiss.invoke()},
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(4.dp),
            ) {
                Text(text = "Allow", fontWeight = FontWeight.Normal)
            }


            Spacer(Modifier.height(15.dp))

            OutlinedButton(
                onClick = { onDismiss.invoke() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.dp, Color(0xFF566789).copy(alpha = 0.26f)) // 👈 Custom stroke width & color
            ) {
                Text(text = "Cancel")
            }


        }
    }
}



fun openAccessibilitySettings(context: Context) {
    val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
        addCategory(Intent.CATEGORY_DEFAULT)

        val serviceComponent =
            "com.example.autoclicker/com.example.autoclicker.services.MyAccessibilityService"
        val bundle = Bundle().apply {
            putString(":settings:fragment_args_key", serviceComponent)
        }

        putExtra(":settings:fragment_args_key", serviceComponent)
        putExtra(":settings:show_fragment_args", bundle)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK
    }

    context.startActivity(intent)
}


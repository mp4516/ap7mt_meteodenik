package cz.utb.meteodenik

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import cz.utb.meteodenik.ui.WeatherTheme
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource

class MainActivity: ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WeatherTheme { Text(stringResource(R.string.app_name)) } }
    }
}

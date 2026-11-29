package com.example.scoutinginputapp

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.fragment.app.FragmentActivity
import com.example.scoutinginputapp.ui.addteams.AddTeamScreen
import com.example.scoutinginputapp.ui.qrcode.QrCodeScreen
import com.example.scoutinginputapp.ui.teamlist.TeamListScreen
import com.example.scoutinginputapp.ui.theme.ScoutingInputAppTheme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ScoutingInputAppTheme {
                ScoutingInputApp()
            }
        }
    }
}

@PreviewScreenSizes
@Composable
fun ScoutingInputApp() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.TEAMS) }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach { destination ->
                item(
                    icon = {
                        Icon(
                            destination.icon,
                            contentDescription = destination.label
                        )
                    },
                    label = { Text(destination.label) },
                    selected = destination == currentDestination,
                    onClick = { currentDestination = destination }
                )
            }
        }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            Column(modifier = Modifier.padding(innerPadding)) {
                when (currentDestination) {
                    AppDestinations.TEAMS -> TeamListScreen()
                    AppDestinations.ADD_TEAM -> AddTeamScreen()
                    AppDestinations.QR_CODE -> QrCodeScreen()
                }
            }
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: ImageVector,
) {
    TEAMS("Teams", Icons.AutoMirrored.Filled.List),
    ADD_TEAM("Add Team", Icons.Default.Add),
    QR_CODE("QR Code", Icons.Default.Share),
}

package com.example.scoutinginputapp.ui.addteams

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.scoutinginputapp.Team

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTeamScreen(
    viewModel: AddTeamViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState() // watch state

    Scaffold(
        topBar = { TopAppBar(title= { Text("Add Teams") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = uiState.teamNumber,
                onValueChange = { viewModel.onTeamNumberChange(it) },
                label = { Text("Team Number") },
                modifier = Modifier.fillMaxWidth(),
                isError = (uiState.teamNumber.isNotEmpty() && uiState.teamNumber.toIntOrNull() == null) || (uiState.teamNumber.isEmpty())
            )
            OutlinedTextField(
                value = uiState.teamName,
                onValueChange = { viewModel.onTeamNameChange(it) },
                label = { Text("Team Name") },
                modifier = Modifier.fillMaxWidth(),
                isError = uiState.teamName.isBlank()
            )
            Button(
                onClick = { viewModel.onSaveTeam() }
            ) {
                Text(text = "Save Team")
            }
        }
    }
}

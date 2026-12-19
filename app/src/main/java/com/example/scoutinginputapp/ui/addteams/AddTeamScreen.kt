package com.example.scoutinginputapp.ui.addteams

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.scoutinginputapp.util.authenticateWithDeviceCredentials

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTeamScreen(
    viewModel: AddTeamViewModel = viewModel(factory = AddTeamViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val teams by viewModel.teams.collectAsState()
    val context = LocalContext.current

    if (uiState.showReplaceWarningDialog) {
        val submittedTeam = uiState.pendingTeamSave
        AlertDialog(
            onDismissRequest = { viewModel.onDismissDialog() },
            title = { Text("Team Already Exists") },
            text = {
                Text("Team ${submittedTeam?.teamNumber ?: uiState.teamNumber} already exists. Saving will replace the current team and all of its matches. Do you want to continue?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (uiState.isSubmissionInProgress) return@TextButton
                        val activity = context as? FragmentActivity
                        if (activity != null) {
                            authenticateWithDeviceCredentials(
                                activity = activity,
                                title = "Confirm Team Replacement",
                                subtitle = "Use your tablet PIN, Pattern, or Password to replace Team ${submittedTeam?.teamNumber ?: uiState.teamNumber}",
                                onSuccess = {
                                    viewModel.onConfirmReplace()
                                }
                            )
                        } else {
                            viewModel.onConfirmReplace()
                        }
                    }
                ) {
                    Text("Replace", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onDismissDialog() }) {
                    Text("Cancel")
                }
            }
        )
    }

    uiState.teamToDelete?.let { team ->
        val nameSuffix = if (team.teamName.isNotBlank()) " (${team.teamName})" else ""
        AlertDialog(
            onDismissRequest = { viewModel.onDismissDeleteDialog() },
            title = { Text("Delete Team ${team.teamNumber}") },
            text = {
                Text("Are you sure you want to delete Team ${team.teamNumber}$nameSuffix? This will also remove all of its associated matches. Tablet lockscreen confirmation is required.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val activity = context as? FragmentActivity
                        if (activity != null) {
                            authenticateWithDeviceCredentials(
                                activity = activity,
                                title = "Confirm Team Deletion",
                                subtitle = "Use your tablet PIN, Pattern, or Password to delete Team ${team.teamNumber}",
                                onSuccess = {
                                    viewModel.onConfirmDeleteTeam()
                                }
                            )
                        } else {
                            viewModel.onConfirmDeleteTeam()
                        }
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onDismissDeleteDialog() }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Add Teams") }) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.teamNumber,
                        onValueChange = { viewModel.onTeamNumberChange(it) },
                        enabled = !uiState.isSubmissionInProgress,
                        label = { Text("Team Number") },
                        placeholder = { Text("e.g. 695") },
                        modifier = Modifier.fillMaxWidth(),
                        isError = uiState.teamNumberError != null,
                        supportingText = {
                            uiState.teamNumberError?.let { errorText ->
                                Text(
                                    text = errorText,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = uiState.teamName,
                        onValueChange = { viewModel.onTeamNameChange(it) },
                        enabled = !uiState.isSubmissionInProgress,
                        label = { Text("Team Name (Optional)") },
                        placeholder = { Text("e.g. Bison Robotics") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Button(
                        onClick = { viewModel.onSaveTeam() },
                        enabled = !uiState.isSubmissionInProgress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Text(text = "Save Team")
                    }
                }
            }

            if (teams.isNotEmpty()) {
                item {
                    Text(
                        text = "Saved Teams (${teams.size})",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                    )
                }

                items(
                    items = teams,
                    key = { team -> team.teamNumber }
                ) { team ->
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Team ${team.teamNumber}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                if (team.teamName.isNotBlank()) {
                                    Text(
                                        text = team.teamName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(
                                onClick = { viewModel.onRequestDeleteTeam(team) }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Delete Team ${team.teamNumber}",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

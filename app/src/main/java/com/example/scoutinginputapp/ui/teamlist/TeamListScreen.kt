package com.example.scoutinginputapp.ui.teamlist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.scoutinginputapp.data.entity.DriveTrainOption
import com.example.scoutinginputapp.data.entity.AllianceColorOption
import com.example.scoutinginputapp.data.entity.MatchScoutingEntity
import com.example.scoutinginputapp.data.entity.PitScoutingEntity
import com.example.scoutinginputapp.data.entity.ShooterOption
import com.example.scoutinginputapp.ui.components.ExpandableCard
import com.example.scoutinginputapp.util.authenticateWithDeviceCredentials

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamListScreen(
    viewModel: TeamListViewModel = viewModel(factory = TeamListViewModel.Factory)
) {
    val teamsWithMatches by viewModel.teamsWithMatches.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    // Add Match Dialog
    uiState.addMatchTeam?.let { team ->
        AddOrEditMatchDialog(
            teamNumber = team.teamNumber,
            initialMatch = null,
            onDismiss = { viewModel.onDismissAddMatchDialog() },
            onSave = { match -> viewModel.onSaveMatch(match) }
        )
    }

    // Edit Match Dialog
    uiState.editMatch?.let { match ->
        AddOrEditMatchDialog(
            teamNumber = match.teamNumber,
            initialMatch = match,
            onDismiss = { viewModel.onDismissEditMatchDialog() },
            onSave = { updatedMatch -> viewModel.onSaveMatch(updatedMatch) }
        )
    }

    // Edit Pit Scouting Dialog
    uiState.editPitTeam?.let { team ->
        EditPitScoutingDialog(
            team = team,
            onDismiss = { viewModel.onDismissEditPitDialog() },
            onSave = { updatedTeam -> viewModel.onSavePitScouting(updatedTeam) }
        )
    }

    uiState.matchToReplace?.let { match ->
        AlertDialog(
            onDismissRequest = { viewModel.onDismissReplaceMatchDialog() },
            title = { Text("Replace Match ${match.matchNumber}?") },
            text = {
                Text("Match ${match.matchNumber} already exists for Team ${match.teamNumber}. Replacing it will overwrite its current scouting data. Do you want to continue?")
            },
            confirmButton = {
                TextButton(onClick = { viewModel.onConfirmReplaceMatch() }) {
                    Text("Replace")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onDismissReplaceMatchDialog() }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Delete Match Dialog with Device Lockscreen Confirmation
    uiState.matchToDelete?.let { match ->
        val context = LocalContext.current

        AlertDialog(
            onDismissRequest = { viewModel.onDismissDeleteMatchDialog() },
            title = { Text("Delete Match ${match.matchNumber}") },
            text = {
                Text("Are you sure you want to delete Match ${match.matchNumber} for Team ${match.teamNumber}? This requires tablet lockscreen confirmation.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val activity = context as? FragmentActivity
                        if (activity != null) {
                            authenticateWithDeviceCredentials(
                                activity = activity,
                                title = "Confirm Match Deletion",
                                subtitle = "Use your tablet PIN, Pattern, or Password to delete Match ${match.matchNumber}",
                                onSuccess = {
                                    viewModel.onConfirmDeleteMatch()
                                }
                            )
                        } else {
                            viewModel.onConfirmDeleteMatch()
                        }
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onDismissDeleteMatchDialog() }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Edit Teams") }) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                end = 16.dp,
                bottom = innerPadding.calculateBottomPadding() + 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(
                items = teamsWithMatches,
                key = { item -> item.team.teamNumber }
            ) { item ->
                val team = item.team
                val matches = item.matches

                ExpandableCard(
                    title = if (team.teamName.isNotBlank()) "Team ${team.teamNumber} (${team.teamName})" else "Team ${team.teamNumber}",
                    initiallyExpanded = false
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        PitScoutingSection(
                            team = team,
                            onEditClick = { viewModel.onOpenEditPitDialog(team) }
                        )

                        MatchScoutingSection(
                            matches = matches,
                            onAddMatchClick = { viewModel.onOpenAddMatchDialog(team) },
                            onEditMatchClick = { match -> viewModel.onOpenEditMatchDialog(match) },
                            onDeleteMatchClick = { match -> viewModel.onRequestDeleteMatch(match) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PitScoutingSection(
    team: PitScoutingEntity,
    onEditClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Pit Scouting",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            TextButton(onClick = onEditClick) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Pit Scouting",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Edit")
            }
        }
        HorizontalDivider(modifier = Modifier.padding(bottom = 4.dp))

        val statItems = remember(team) {
            listOf(
                "Can Climb" to if (team.canClimb) "Yes" else "No",
                "Dimensions" to "${team.robotLength}×${team.robotWidth}×${team.robotHeight} in",
                "Drivetrain" to DriveTrainOption.fromValue(team.driveTrain).displayName,
                "Shooter" to ShooterOption.fromValue(team.shooter).displayName,
                "Has Auto" to if (team.hasAuto) "Yes" else "No",
                "Score Moving" to if (team.scoreWhileMoving) "Yes" else "No",
                "Over Bump" to if (team.goesOverBump) "Yes" else "No",
                "Under Trench" to if (team.goesUnderTrench) "Yes" else "No",
                "Max Fuel" to "${team.maxFuel}"
            )
        }

        statItems.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                rowItems.forEach { (label, value) ->
                    Text(
                        text = "- $label: $value",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(3 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun MatchScoutingSection(
    matches: List<MatchScoutingEntity>,
    onAddMatchClick: () -> Unit,
    onEditMatchClick: (MatchScoutingEntity) -> Unit,
    onDeleteMatchClick: (MatchScoutingEntity) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Match Scouting",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            TextButton(onClick = onAddMatchClick) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Match")
            }
        }
        HorizontalDivider(modifier = Modifier.padding(bottom = 4.dp))

        if (matches.isEmpty()) {
            Text(
                text = "No match scouting records yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        } else {
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState)
            ) {
                // Table Header
                Row(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TableCell("Match #", isHeader = true, width = 75.dp)
                    TableCell("Alliance", isHeader = true, width = 80.dp)
                    TableCell("Auton Fuel", isHeader = true, width = 85.dp)
                    TableCell("Teleop Fuel", isHeader = true, width = 85.dp)
                    TableCell("Climbed", isHeader = true, width = 70.dp)
                    TableCell("No Show", isHeader = true, width = 70.dp)
                    TableCell("Disabled", isHeader = true, width = 70.dp)
                    TableCell("Beached", isHeader = true, width = 70.dp)
                    TableCell("Stuck Bump", isHeader = true, width = 85.dp)
                    TableCell("Other Problem", isHeader = true, width = 90.dp)
                    TableCell("Actions", isHeader = true, width = 90.dp)
                }

                // Table Rows
                matches.forEachIndexed { index, match ->
                    val bgColor = if (index % 2 == 0) {
                        MaterialTheme.colorScheme.surface
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    }
                    Row(
                        modifier = Modifier
                            .background(bgColor)
                            .padding(vertical = 4.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TableCell("match ${match.matchNumber}", width = 75.dp)
                        TableCell(AllianceColorOption.fromValue(match.allianceColor).displayName, width = 80.dp)
                        TableCell("${match.autonFuelScored}", width = 85.dp)
                        TableCell("${match.teleopFuelScored}", width = 85.dp)
                        TableCell(if (match.climbed) "Yes" else "No", width = 70.dp)
                        TableCell(if (match.noShow) "Yes" else "No", width = 70.dp)
                        TableCell(if (match.robotDisabled) "Yes" else "No", width = 70.dp)
                        TableCell(if (match.beached) "Yes" else "No", width = 70.dp)
                        TableCell(if (match.stuckOnBump) "Yes" else "No", width = 85.dp)
                        TableCell(if (match.otherProblem) "Yes" else "No", width = 90.dp)
                        Row(
                            modifier = Modifier.width(90.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { onEditMatchClick(match) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Match ${match.matchNumber}",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { onDeleteMatchClick(match) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete Match ${match.matchNumber}",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TableCell(
    text: String,
    isHeader: Boolean = false,
    width: Dp
) {
    Text(
        text = text,
        modifier = Modifier.width(width),
        style = if (isHeader) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodyMedium,
        fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
        textAlign = TextAlign.Center
    )
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun AddOrEditMatchDialog(
    teamNumber: Int,
    initialMatch: MatchScoutingEntity? = null,
    onDismiss: () -> Unit,
    onSave: (MatchScoutingEntity) -> Unit
) {
    val isEditMode = initialMatch != null

    var matchNumberStr by rememberSaveable { mutableStateOf(initialMatch?.matchNumber?.toString() ?: "") }
    var selectedAllianceColor by rememberSaveable { mutableStateOf(AllianceColorOption.fromValue(initialMatch?.allianceColor ?: 0)) }
    var allianceExpanded by remember { mutableStateOf(false) }
    var autonFuelStr by rememberSaveable { mutableStateOf(initialMatch?.autonFuelScored?.toString() ?: "0") }
    var teleopFuelStr by rememberSaveable { mutableStateOf(initialMatch?.teleopFuelScored?.toString() ?: "0") }
    var climbed by rememberSaveable { mutableStateOf(initialMatch?.climbed ?: false) }
    var noShow by rememberSaveable { mutableStateOf(initialMatch?.noShow ?: false) }
    var robotDisabled by rememberSaveable { mutableStateOf(initialMatch?.robotDisabled ?: false) }
    var beached by rememberSaveable { mutableStateOf(initialMatch?.beached ?: false) }
    var stuckOnBump by rememberSaveable { mutableStateOf(initialMatch?.stuckOnBump ?: false) }
    var otherProblem by rememberSaveable { mutableStateOf(initialMatch?.otherProblem ?: false) }

    var matchNumberError by rememberSaveable { mutableStateOf<String?>(null) }
    var autonFuelError by rememberSaveable { mutableStateOf<String?>(null) }
    var teleopFuelError by rememberSaveable { mutableStateOf<String?>(null) }

    val dialogTitle = if (initialMatch != null) {
        "Edit Match ${initialMatch.matchNumber} - Team $teamNumber"
    } else {
        "Add Match Scouting - Team $teamNumber"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(dialogTitle) },
        text = {
            val scrollState = rememberScrollState()
            var isLayoutSettled by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                delay(100)
                isLayoutSettled = true
            }
            val showScrollIndicator by remember {
                derivedStateOf { isLayoutSettled && scrollState.maxValue > 0 && scrollState.canScrollForward }
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = matchNumberStr,
                        onValueChange = {
                            matchNumberStr = it
                            matchNumberError = null
                        },
                        label = { Text("Match Number") },
                        placeholder = { Text("e.g. 1") },
                        enabled = !isEditMode,
                        modifier = Modifier.fillMaxWidth(),
                        isError = matchNumberError != null,
                        supportingText = {
                            matchNumberError?.let {
                                Text(it, color = MaterialTheme.colorScheme.error)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )

                    ExposedDropdownMenuBox(
                        expanded = allianceExpanded,
                        onExpandedChange = { allianceExpanded = !allianceExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = selectedAllianceColor.displayName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Alliance Color") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = allianceExpanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                            singleLine = true
                        )
                        ExposedDropdownMenu(expanded = allianceExpanded, onDismissRequest = { allianceExpanded = false }) {
                            AllianceColorOption.entries.forEach { option ->
                                DropdownMenuItem(text = { Text(option.displayName) }, onClick = {
                                    selectedAllianceColor = option
                                    allianceExpanded = false
                                })
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = autonFuelStr,
                            onValueChange = {
                                autonFuelStr = it
                                autonFuelError = null
                            },
                            label = { Text("Auton Fuel") },
                            modifier = Modifier.weight(1f),
                            isError = autonFuelError != null,
                            supportingText = {
                                autonFuelError?.let {
                                    Text(it, color = MaterialTheme.colorScheme.error)
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = teleopFuelStr,
                            onValueChange = {
                                teleopFuelStr = it
                                teleopFuelError = null
                            },
                            label = { Text("Teleop Fuel") },
                            modifier = Modifier.weight(1f),
                            isError = teleopFuelError != null,
                            supportingText = {
                                teleopFuelError?.let {
                                    Text(it, color = MaterialTheme.colorScheme.error)
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }

                    Text(
                        text = "Match Events / Status",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Row(modifier = Modifier.fillMaxWidth()) {
                        CheckboxRow(label = "Climbed", checked = climbed, onCheckedChange = { climbed = it }, modifier = Modifier.weight(1f))
                        CheckboxRow(label = "No Show", checked = noShow, onCheckedChange = { noShow = it }, modifier = Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        CheckboxRow(label = "Robot Disabled", checked = robotDisabled, onCheckedChange = { robotDisabled = it }, modifier = Modifier.weight(1f))
                        CheckboxRow(label = "Beached", checked = beached, onCheckedChange = { beached = it }, modifier = Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        CheckboxRow(label = "Stuck on Bump", checked = stuckOnBump, onCheckedChange = { stuckOnBump = it }, modifier = Modifier.weight(1f))
                        CheckboxRow(label = "Other Problem", checked = otherProblem, onCheckedChange = { otherProblem = it }, modifier = Modifier.weight(1f))
                    }
                }

                AnimatedVisibility(
                    visible = showScrollIndicator,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Scroll down for more options",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    var isValid = true

                    val matchNum = matchNumberStr.toIntOrNull()
                    if (matchNum == null || matchNum !in 1..255 || matchNumberStr.contains('.')) {
                        matchNumberError = "Must be 1 to 255"
                        isValid = false
                    }

                    val autonFuel = autonFuelStr.toIntOrNull()
                    if (autonFuel == null || autonFuel !in 0..127 || autonFuelStr.contains('.')) {
                        autonFuelError = "Must be 0 to 127"
                        isValid = false
                    }

                    val teleopFuel = teleopFuelStr.toIntOrNull()
                    if (teleopFuel == null || teleopFuel !in 0..511 || teleopFuelStr.contains('.')) {
                        teleopFuelError = "Must be 0 to 511"
                        isValid = false
                    }

                    if (!isValid) return@TextButton

                    onSave(
                        MatchScoutingEntity(
                            teamNumber = teamNumber,
                            matchNumber = matchNum!!,
                            allianceColor = selectedAllianceColor.value,
                            autonFuelScored = autonFuel!!,
                            teleopFuelScored = teleopFuel!!,
                            climbed = climbed,
                            noShow = noShow,
                            robotDisabled = robotDisabled,
                            beached = beached,
                            stuckOnBump = stuckOnBump,
                            otherProblem = otherProblem
                        )
                    )
                }
            ) {
                Text(if (isEditMode) "Save Changes" else "Save Match")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPitScoutingDialog(
    team: PitScoutingEntity,
    onDismiss: () -> Unit,
    onSave: (PitScoutingEntity) -> Unit
) {
    var teamName by rememberSaveable { mutableStateOf(team.teamName) }
    var robotLengthStr by rememberSaveable { mutableStateOf(team.robotLength.toString()) }
    var robotWidthStr by rememberSaveable { mutableStateOf(team.robotWidth.toString()) }
    var robotHeightStr by rememberSaveable { mutableStateOf(team.robotHeight.toString()) }
    var selectedDriveTrain by rememberSaveable { mutableStateOf(DriveTrainOption.fromValue(team.driveTrain)) }
    var selectedShooter by rememberSaveable { mutableStateOf(ShooterOption.fromValue(team.shooter)) }
    var driveTrainExpanded by remember { mutableStateOf(false) }
    var shooterExpanded by remember { mutableStateOf(false) }
    var maxFuelStr by rememberSaveable { mutableStateOf(team.maxFuel.toString()) }

    var canClimb by rememberSaveable { mutableStateOf(team.canClimb) }
    var hasAuto by rememberSaveable { mutableStateOf(team.hasAuto) }
    var scoreWhileMoving by rememberSaveable { mutableStateOf(team.scoreWhileMoving) }
    var goesOverBump by rememberSaveable { mutableStateOf(team.goesOverBump) }
    var goesUnderTrench by rememberSaveable { mutableStateOf(team.goesUnderTrench) }

    var lengthError by rememberSaveable { mutableStateOf<String?>(null) }
    var widthError by rememberSaveable { mutableStateOf<String?>(null) }
    var heightError by rememberSaveable { mutableStateOf<String?>(null) }
    var maxFuelError by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Pit Scouting - Team ${team.teamNumber}") },
        text = {
            val scrollState = rememberScrollState()
            var isLayoutSettled by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                delay(100)
                isLayoutSettled = true
            }
            val showScrollIndicator by remember {
                derivedStateOf { isLayoutSettled && scrollState.maxValue > 0 && scrollState.canScrollForward }
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = teamName,
                        onValueChange = { teamName = it },
                        label = { Text("Team Name (Optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Text(
                        text = "Robot Specifications",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = robotLengthStr,
                            onValueChange = {
                                robotLengthStr = it
                                lengthError = null
                            },
                            label = { Text("Length (in)") },
                            modifier = Modifier.weight(1f),
                            isError = lengthError != null,
                            supportingText = { lengthError?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = robotWidthStr,
                            onValueChange = {
                                robotWidthStr = it
                                widthError = null
                            },
                            label = { Text("Width (in)") },
                            modifier = Modifier.weight(1f),
                            isError = widthError != null,
                            supportingText = { widthError?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = robotHeightStr,
                            onValueChange = {
                                robotHeightStr = it
                                heightError = null
                            },
                            label = { Text("Height (in)") },
                            modifier = Modifier.weight(1f),
                            isError = heightError != null,
                            supportingText = { heightError?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExposedDropdownMenuBox(
                            expanded = driveTrainExpanded,
                            onExpandedChange = { driveTrainExpanded = !driveTrainExpanded },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = selectedDriveTrain.displayName,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Drivetrain") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = driveTrainExpanded) },
                                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth(),
                                singleLine = true
                            )
                            ExposedDropdownMenu(
                                expanded = driveTrainExpanded,
                                onDismissRequest = { driveTrainExpanded = false }
                            ) {
                                DriveTrainOption.entries.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option.displayName) },
                                        onClick = {
                                            selectedDriveTrain = option
                                            driveTrainExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        ExposedDropdownMenuBox(
                            expanded = shooterExpanded,
                            onExpandedChange = { shooterExpanded = !shooterExpanded },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = selectedShooter.displayName,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Shooter") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = shooterExpanded) },
                                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth(),
                                singleLine = true
                            )
                            ExposedDropdownMenu(
                                expanded = shooterExpanded,
                                onDismissRequest = { shooterExpanded = false }
                            ) {
                                ShooterOption.entries.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option.displayName) },
                                        onClick = {
                                            selectedShooter = option
                                            shooterExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = maxFuelStr,
                            onValueChange = {
                                maxFuelStr = it
                                maxFuelError = null
                            },
                            label = { Text("Max Fuel") },
                            modifier = Modifier.weight(1f),
                            isError = maxFuelError != null,
                            supportingText = { maxFuelError?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }

                    Text(
                        text = "Capabilities",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Row(modifier = Modifier.fillMaxWidth()) {
                        CheckboxRow(label = "Can Climb", checked = canClimb, onCheckedChange = { canClimb = it }, modifier = Modifier.weight(1f))
                        CheckboxRow(label = "Has Auto", checked = hasAuto, onCheckedChange = { hasAuto = it }, modifier = Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        CheckboxRow(label = "Score While Moving", checked = scoreWhileMoving, onCheckedChange = { scoreWhileMoving = it }, modifier = Modifier.weight(1f))
                        CheckboxRow(label = "Goes Over Bump", checked = goesOverBump, onCheckedChange = { goesOverBump = it }, modifier = Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        CheckboxRow(label = "Goes Under Trench", checked = goesUnderTrench, onCheckedChange = { goesUnderTrench = it }, modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                AnimatedVisibility(
                    visible = showScrollIndicator,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Scroll down for more options",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    var isValid = true

                    val length = robotLengthStr.toFloatOrNull()?.takeIf { it.isFinite() }
                    if (length == null || length < 0f || length >= 65520f) {
                        lengthError = "Must be 0 to 65519"
                        isValid = false
                    }

                    val width = robotWidthStr.toFloatOrNull()?.takeIf { it.isFinite() }
                    if (width == null || width < 0f || width >= 65520f) {
                        widthError = "Must be 0 to 65519"
                        isValid = false
                    }

                    val height = robotHeightStr.toFloatOrNull()?.takeIf { it.isFinite() }
                    if (height == null || height < 0f || height >= 65520f) {
                        heightError = "Must be 0 to 65519"
                        isValid = false
                    }

                    val maxFuel = maxFuelStr.toIntOrNull()
                    if (maxFuel == null || maxFuel !in 0..255 || maxFuelStr.contains('.')) {
                        maxFuelError = "Must be 0 to 255"
                        isValid = false
                    }

                    if (!isValid) return@TextButton

                    val updatedTeam = team.copy(
                        teamName = teamName.trim(),
                        robotLength = length!!,
                        robotWidth = width!!,
                        robotHeight = height!!,
                        driveTrain = selectedDriveTrain.value,
                        shooter = selectedShooter.value,
                        maxFuel = maxFuel!!,
                        canClimb = canClimb,
                        hasAuto = hasAuto,
                        scoreWhileMoving = scoreWhileMoving,
                        goesOverBump = goesOverBump,
                        goesUnderTrench = goesUnderTrench
                    )
                    onSave(updatedTeam)
                }
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun CheckboxRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
    }
}

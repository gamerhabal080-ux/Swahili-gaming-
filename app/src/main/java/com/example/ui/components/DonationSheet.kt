package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DonationUiState
import com.example.data.remote.AppConfig
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletDeep
import com.example.ui.theme.VioletSecondary

private val presetAmounts = listOf(1000, 2000, 5000, 10000)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonationSheet(
    state: DonationUiState,
    onDismiss: () -> Unit,
    onSubmit: (name: String, email: String, phone: String, amountTzs: Int) -> Unit,
    onCheckStatus: (orderId: String, phone: String) -> Unit,
    onReset: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by remember { mutableStateOf("2000") }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CyanPrimary,
        unfocusedBorderColor = CardBorder,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = CyanPrimary,
        unfocusedLabelColor = TextSecondary,
        cursorColor = CyanPrimary,
        focusedContainerColor = CardSurface,
        unfocusedContainerColor = CardSurface,
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(VioletSecondary, VioletDeep))),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.donate_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                    )
                    Text(
                        text = "ZenoPay • Tanzania",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyanPrimary,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("donation_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.close_cd),
                        tint = TextSecondary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.donate_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )

            if (!AppConfig.isZenoPayConfigured && state is DonationUiState.Idle) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = StatusWarning.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, StatusWarning.copy(alpha = 0.45f)),
                ) {
                    Text(
                        text = stringResource(R.string.donate_missing_key),
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusWarning,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            when (state) {
                is DonationUiState.Completed -> {
                    StatusCard(
                        icon = Icons.Rounded.CheckCircle,
                        accent = StatusSuccess,
                        title = stringResource(R.string.donate_success_title),
                        body = "${stringResource(R.string.donate_success_body)}\n\nKiasi: TZS ${state.amountTzs}\nOrder: ${state.orderId.take(12)}…",
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    GradientActionButton(
                        text = stringResource(R.string.close_cd),
                        onClick = onDismiss,
                        modifier = Modifier.testTag("donation_done_button"),
                    )
                }

                is DonationUiState.Pending -> {
                    StatusCard(
                        icon = Icons.Rounded.PhoneAndroid,
                        accent = CyanPrimary,
                        title = stringResource(R.string.donate_pending_title),
                        body = stringResource(R.string.donate_pending_body, state.phone),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Order ID: ${state.orderId}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    GradientActionButton(
                        text = stringResource(R.string.donate_check_status),
                        onClick = { onCheckStatus(state.orderId, state.phone) },
                        modifier = Modifier.testTag("donation_check_status_button"),
                    )
                    TextButton(
                        onClick = onReset,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    ) {
                        Text("Anza upya", color = TextSecondary)
                    }
                }

                is DonationUiState.Checking -> {
                    StatusCard(
                        icon = Icons.Rounded.HourglassTop,
                        accent = CyanPrimary,
                        title = "Inaangalia malipo…",
                        body = "Tafadhali subiri sekunde chache tunapothibitisha na ZenoPay.",
                        showSpinner = true,
                    )
                }

                is DonationUiState.Error -> {
                    StatusCard(
                        icon = Icons.Rounded.ErrorOutline,
                        accent = StatusError,
                        title = "Malipo hayajakamilika",
                        body = state.message,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    if (state.canRetryStatus != null) {
                        GradientActionButton(
                            text = stringResource(R.string.donate_check_status),
                            onClick = { onCheckStatus(state.canRetryStatus, phone) },
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    GradientActionButton(
                        text = "Jaribu Tena",
                        onClick = onReset,
                        modifier = Modifier.testTag("donation_retry_button"),
                    )
                }

                DonationUiState.Idle, DonationUiState.Submitting -> {
                    val isBusy = state is DonationUiState.Submitting
                    Text(
                        text = stringResource(R.string.donate_amount_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        presetAmounts.forEach { preset ->
                            val selected = amountText == preset.toString()
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) VioletSecondary else CardSurfaceElevated)
                                    .clickable(enabled = !isBusy) { amountText = preset.toString() }
                                    .padding(horizontal = 14.dp, vertical = 9.dp)
                                    .testTag("donate_preset_$preset"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "$preset TZS",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.White else TextSecondary,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { input -> amountText = input.filter { it.isDigit() } },
                        label = { Text(stringResource(R.string.donate_amount_label)) },
                        singleLine = true,
                        enabled = !isBusy,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = textFieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("donate_amount_input"),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(stringResource(R.string.donate_name_label)) },
                        singleLine = true,
                        enabled = !isBusy,
                        colors = textFieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("donate_name_input"),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(stringResource(R.string.donate_email_label)) },
                        singleLine = true,
                        enabled = !isBusy,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = textFieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("donate_email_input"),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text(stringResource(R.string.donate_phone_label)) },
                        singleLine = true,
                        enabled = !isBusy,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = textFieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("donate_phone_input"),
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    GradientActionButton(
                        text = if (isBusy) "Inatuma ombi…" else stringResource(R.string.donate_submit),
                        enabled = !isBusy,
                        onClick = {
                            onSubmit(
                                name,
                                email,
                                phone,
                                amountText.toIntOrNull() ?: 0,
                            )
                        },
                        leadingIcon = if (isBusy) {
                            {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                )
                            }
                        } else {
                            null
                        },
                        modifier = Modifier.testTag("donate_submit_button"),
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    title: String,
    body: String,
    showSpinner: Boolean = false,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = accent.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (showSpinner) {
                CircularProgressIndicator(
                    color = accent,
                    modifier = Modifier.size(38.dp),
                    strokeWidth = 3.dp,
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(44.dp),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

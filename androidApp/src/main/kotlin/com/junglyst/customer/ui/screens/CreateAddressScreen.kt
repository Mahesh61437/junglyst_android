package com.junglyst.customer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.junglyst.customer.sharedLogic.presentation.address.AddressViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateAddressScreen(
    onBackClick: () -> Unit,
    onAddressCreated: () -> Unit,
    viewModel: AddressViewModel,
    modifier: Modifier = Modifier,
) {
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val createState by viewModel.createState.collectAsStateWithLifecycle()
    val primaryDarkGreen = Color(0xFF132A23)

    LaunchedEffect(createState.isSuccess) {
        if (createState.isSuccess) {
            viewModel.consumeCreateSuccess()
            onAddressCreated()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Add address",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = Color.Black,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.Black,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
            ) {
                Button(
                    onClick = { viewModel.submitCreateAddress() },
                    enabled = !createState.isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = ButtonDefaults.buttonColors(containerColor = primaryDarkGreen),
                ) {
                    Text(
                        text = if (createState.isSubmitting) "SAVING..." else "SAVE ADDRESS",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        letterSpacing = 1.1.sp,
                    )
                }
                if (!createState.errorMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = createState.errorMessage.orEmpty(), color = MaterialTheme.colorScheme.error)
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = formState.fullName,
                onValueChange = { viewModel.updateFullName(it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Full Name") },
                isError = formState.errors.fullName != null,
                supportingText = { formState.errors.fullName?.let { Text(it) } },
            )
            OutlinedTextField(
                value = formState.phone,
                onValueChange = { viewModel.updatePhone(it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Phone Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                isError = formState.errors.phone != null,
                supportingText = { formState.errors.phone?.let { Text(it) } },
            )
            OutlinedTextField(
                value = formState.line1,
                onValueChange = { viewModel.updateLine1(it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Address Line 1") },
                placeholder = { Text("House No / Building") },
                isError = formState.errors.line1 != null,
                supportingText = { formState.errors.line1?.let { Text(it) } },
            )
            OutlinedTextField(
                value = formState.line2,
                onValueChange = { viewModel.updateLine2(it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Address Line 2") },
                placeholder = { Text("Area / Locality") },
                isError = formState.errors.line2 != null,
                supportingText = { formState.errors.line2?.let { Text(it) } },
            )
            OutlinedTextField(
                value = formState.city,
                onValueChange = { viewModel.updateCity(it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("City") },
                isError = formState.errors.city != null,
                supportingText = { formState.errors.city?.let { Text(it) } },
            )
            OutlinedTextField(
                value = formState.state,
                onValueChange = { viewModel.updateState(it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("State") },
                isError = formState.errors.state != null,
                supportingText = { formState.errors.state?.let { Text(it) } },
            )
            OutlinedTextField(
                value = formState.pincode,
                onValueChange = { viewModel.updatePincode(it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Pincode") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = formState.errors.pincode != null,
                supportingText = { formState.errors.pincode?.let { Text(it) } },
            )
            Spacer(modifier = Modifier.height(72.dp))
        }
    }
}

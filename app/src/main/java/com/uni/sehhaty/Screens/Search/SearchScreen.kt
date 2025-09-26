package com.uni.sehhaty.Screens.Search

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalFocusManager
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.uni.sehhaty.MyViewModel
import com.uni.sehhaty.Screens.Login.UiState

//@Preview(showBackground = true)
@Composable
fun SearchScreen(
    toProfile: () -> Unit = {},
    toResults: () -> Unit= {},
    navController: NavController = rememberNavController(),
    viewModel: MyViewModel

) {

    val focusManager = LocalFocusManager.current
    //val viewModel: SearchViewModel = SearchViewModel()
    val searchState by viewModel.searchResults.collectAsState()
    LaunchedEffect(searchState) {
        if (searchState is UiState.Success) {
            Log.d("SearchViewModel", "DINGGGGGGG")
            toResults()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Doctor / Hospitals Finder",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(100.dp))

            // Search by Clinic
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "By Clinic Name",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Switch(
                    checked = viewModel.searchByClinic,
                    onCheckedChange = { viewModel.searchByClinic = it }
                )
            }
            Spacer(modifier = Modifier.height(20.dp))

            // Search by Doctor
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "By Doctor Name",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Switch(
                    checked = viewModel.searchByDoctor,
                    onCheckedChange = { viewModel.searchByDoctor = it }
                )
            }
            Spacer(modifier = Modifier.height(100.dp))

            Button(
                onClick = {
                    focusManager.clearFocus()
                    Log.d("SearchScreen", "Search button clicked")
                    viewModel.search()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = searchState !is UiState.Loading
            ) {
                if (searchState is UiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Search")
                }
            }
        }
    }
}


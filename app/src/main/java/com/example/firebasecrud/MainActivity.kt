package com.example.firebasecrud

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.firebasecrud.ui.theme.FirebaseCrudTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FirebaseCrudTheme {
                ContentView()
            }
        }
    }
}

@Composable
fun Separador() {
    Spacer(modifier = Modifier.height(10.dp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContentView(viewModel: MainActivityViewModel = viewModel()) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        if (!viewModel.isFirebaseConfigured) {
            Toast.makeText(
                context,
                "Firebase no configurado: agrega google-services.json en app/",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Lista de personas") },
                actions = {

                    IconButton(onClick = {
                        viewModel.onAddClicked()
                    }) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null
                        )
                    }

                    IconButton(onClick = {
                        viewModel.onSaveClicked()
                    }) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = null
                        )
                    }

                    IconButton(onClick = {
                        viewModel.onDeleteClicked()
                    }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        val uiState by viewModel.uiState

        LaunchedEffect(uiState.mensaje) {
            uiState.mensaje?.let { texto ->
                Toast.makeText(context, texto, Toast.LENGTH_SHORT).show()
                viewModel.onMensajeMostrado()
            }
        }

        Column(
            modifier = Modifier.padding(innerPadding)
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            TextField(
                value = uiState.nombre,
                onValueChange = viewModel::onNombreChanged,
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth()
            )
            Separador()

            TextField(
                value = uiState.apellido,
                onValueChange = viewModel::onApellidoChanged,
                label = { Text("Apellido") },
                modifier = Modifier.fillMaxWidth()
            )
            Separador()

            TextField(
                value = uiState.correo,
                onValueChange = viewModel::onCorreoChanged,
                label = { Text("Correo") },
                modifier = Modifier.fillMaxWidth()
            )
            Separador()

            TextField(
                value = uiState.password,
                onValueChange = viewModel::onPasswordChanged,
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Separador()

            Text(
                text = "Personas agregadas",
                textAlign = TextAlign.Center,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth()
            )

            LazyColumn(modifier = Modifier) {
                items(uiState.personas, key = { persona -> persona.id }) { persona ->
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .padding(vertical = 10.dp)
                            .clickable { viewModel.onPersonaSelected(persona) }
                    ) {
                        Text(
                            text = "${persona.nombre} ${persona.apellido}",
                            fontSize = 18.sp
                        )
                        Text(text = "Correo: ${persona.correo}")
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}

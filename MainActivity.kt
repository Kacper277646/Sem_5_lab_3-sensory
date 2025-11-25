package com.example.sensoryapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sensoryapp.ui.theme.SensoryAppTheme
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color

object Screen{
    const val AKCELEROMETR = "akcelerometr"
    const val LIGHT = "light"
    const val GRAVITY = "gravity"
}

@Composable
fun rememberSensorState(sensorType: Int): State<List<Float>> {
    val context = LocalContext.current
    val sensorData = remember { mutableStateOf(emptyList<Float>()) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = sensorManager.getDefaultSensor(sensorType)

        val sensorListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {

                sensorData.value = event.values.toList()
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {

            }
        }


        sensor?.let {
            sensorManager.registerListener(
                sensorListener,
                it,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }

        onDispose {
            sensorManager.unregisterListener(sensorListener)
        }
    }

    return sensorData
}

@Composable
fun rememberAccelerometerState() = rememberSensorState(Sensor.TYPE_ACCELEROMETER)

@Composable
fun rememberLightSensorState() = rememberSensorState(Sensor.TYPE_LIGHT)

@Composable
fun rememberGravitySensorState() = rememberSensorState(Sensor.TYPE_GRAVITY)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SensoryAppTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp(){
    val navController = rememberNavController()

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->

        NavHost(
            navController = navController,
            startDestination = Screen.AKCELEROMETR, // Start z ekranu Akcelerometru
            modifier = Modifier.padding(paddingValues)
        ){
            composable(Screen.AKCELEROMETR) {
                AkcScreen(
                    onNavigateToLight = {
                        navController.navigate(Screen.LIGHT)
                    }
                )
            }
            composable(Screen.LIGHT) {
                LightScreen(
                    onNavigateToGravity = {
                        navController.navigate(Screen.GRAVITY)
                    },
                    onNavigateToAkc = {
                        navController.navigate(Screen.AKCELEROMETR)
                    }
                )
            }
            composable(Screen.GRAVITY) {
                GravityScreen(
                    onNavigateToLight = {
                        navController.navigate(Screen.LIGHT)
                    },
                    onNavigateToAkc = {
                        navController.navigate(Screen.AKCELEROMETR)
                    }
                )
            }
        }

    }
}

@Composable
fun AkcScreen(onNavigateToLight: () -> Unit) {
    val data by rememberAccelerometerState()
    val x = data.getOrNull(0) ?: 0f
    val y = data.getOrNull(1) ?: 0f
    val z = data.getOrNull(2) ?: 0f

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Wartość przyspieszenia (Akcelerometr)", fontSize = 20.sp, modifier = Modifier.padding(bottom = 16.dp))
        Text("Oś X: ${String.format("%.2f", x)} m/s²")
        Text("Oś Y: ${String.format("%.2f", y)} m/s²")
        Text("Oś Z: ${String.format("%.2f", z)} m/s²")

        Button(onClick = onNavigateToLight) {
            Text("Light")
        }
    }
}

@Composable
fun LightScreen(onNavigateToGravity: () -> Unit, onNavigateToAkc: () -> Unit){

    val data by rememberLightSensorState()
    val ambientLight = data.getOrNull(0) ?: 0f


    var color by remember {mutableStateOf(Color.LightGray)}

    if (ambientLight < 500 ){
        color = Color.LightGray
    }
    else{
        color = Color.White
    }

    Column (
        modifier = Modifier.fillMaxSize().padding(20.dp).background(color),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,

    ){
        Text("Wartość oświetlenia", fontSize = 20.sp, modifier = Modifier.padding(bottom = 16.dp))
        Text("Intensywność: ${String.format("%.0f", ambientLight)} lx")

        Button(onClick = onNavigateToGravity, modifier = Modifier.padding(top = 32.dp)) {
            Text("Gravity")
        }
        Button(onClick = onNavigateToAkc) {
            Text("Akcelerometr")
        }
    }
}

@Composable
fun GravityScreen(onNavigateToLight: () -> Unit, onNavigateToAkc: () -> Unit){
    val data by rememberGravitySensorState()
    val x = data.getOrNull(0) ?: 0f
    val y = data.getOrNull(1) ?: 0f
    val z = data.getOrNull(2) ?: 0f

    Column (
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ){
        Text("Wartość grawitacji", fontSize = 20.sp, modifier = Modifier.padding(bottom = 16.dp))
        Text("Oś X: ${String.format("%.2f", x)} m/s²")
        Text("Oś Y: ${String.format("%.2f", y)} m/s²")
        Text("Oś Z: ${String.format("%.2f", z)} m/s²")


        Button(onClick = onNavigateToLight, modifier = Modifier.padding(top = 32.dp)) {
            Text("Light")
        }
        Button(onClick = onNavigateToAkc) {
            Text("Akcelerometr")
        }
    }

}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    SensoryAppTheme {
        MainApp()
    }
}